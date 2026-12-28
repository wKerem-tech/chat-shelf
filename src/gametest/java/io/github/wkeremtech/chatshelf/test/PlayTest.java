package io.github.wkeremtech.chatshelf.test;

import io.github.wkeremtech.chatshelf.ChatShelf;
import io.github.wkeremtech.chatshelf.ShelfScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getClientWorld().waitForChunksRender();
            String me = context.computeOnClient(mc -> mc.player.getGameProfile().name());
            String[] said = {"<Ada> anyone up for the End?", "<Bram> base is at 1200 70 -340", "<Ada> " + me + " are you there?",
                "<Bram> selling Mending books, 10 emeralds each, come to the market next to the spawn portal before it gets dark",
                me + " joined the game"};
            for (String line : said) {
                world.getServer().runCommand("tellraw @a \"" + line + "\"");
                context.waitTicks(3);
            }
            context.waitTicks(5);
            check(pings(context) == 1, "only the message with my name pings");
            context.runOnClient(mc -> mc.player.connection.sendChat("I am " + me));
            context.waitTicks(10);
            check(pings(context) == 1, "my own messages do not");

            context.getInput().pressKey(ChatShelf.open);
            context.waitForScreen(ShelfScreen.class);
            context.waitTicks(3);
            context.takeScreenshot("shelf");
            context.getInput().typeChars("base");
            context.waitTicks(3);
            context.getInput().setCursorPos(context.computeOnClient(mc -> mc.getWindow().getScreenWidth() / 2.0), 125);
            context.getInput().pressMouse(0);
            context.waitTicks(3);
            check(context.computeOnClient(mc -> mc.keyboardHandler.getClipboard()).contains("1200 70 -340"), "a click copies the message");
            context.takeScreenshot("copied");
            context.clickScreenButton("chat-shelf.watch");
            context.setScreen(() -> null);
            world.getServer().runCommand("tellraw @a \"<Ada> which base?\"");
            context.waitTicks(5);
            check(pings(context) == 2, "watched words ping too");
        }
    }

    private static long pings(ClientGameTestContext context) {
        return context.computeOnClient(mc -> ChatShelf.lines().stream().filter(line -> line.ping).count());
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
