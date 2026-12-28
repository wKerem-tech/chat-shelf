package io.github.wkeremtech.chatshelf;

import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public final class ChatShelf implements ClientModInitializer {
    public static final String ID = "chat-shelf";
    private static final int KEEP = 500;
    private static final Type LINES = new TypeToken<ArrayList<Line>>() { }.getType();
    private static final Type WORDS = new TypeToken<TreeSet<String>>() { }.getType();

    public static final class Line {
        public String text = "";
        public long when;
        public boolean ping;
    }

    public static KeyMapping open;
    private static Set<String> words = new TreeSet<>();
    private static List<Line> lines = new ArrayList<>();
    /** The world the lines belong to. */
    private static String loaded = "";
    private static boolean unsaved;
    private static int ticks;

    @Override
    public void onInitializeClient() {
        words = Store.load(Places.config("words.json"), WORDS, TreeSet::new);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.chat-shelf.open", GLFW.GLFW_KEY_Y, category));
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) ->
                add(message, message.getString(), sender));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) add(message, message.getString(), null);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (mc.level != null) mc.setScreen(new ShelfScreen(mc.screen));
            if (++ticks % 600 == 0 && unsaved) save();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> mc.execute(ChatShelf::save));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> save());
    }

    /** Oldest first. */
    public static List<Line> lines() {
        String world = Places.world();
        if (!world.isEmpty() && !world.equals(loaded)) {
            save();
            loaded = world;
            lines = Store.load(Places.config(file(world)), LINES, ArrayList::new);
        }
        return lines;
    }

    public static Set<String> words() {
        return words;
    }

    /** Starts or stops pinging for a word. */
    public static void toggle(String word) {
        String clean = word.strip().toLowerCase(Locale.ROOT);
        if (clean.isEmpty()) return;
        if (!words.remove(clean)) words.add(clean);
        Store.save(Places.config("words.json"), words);
    }

    private static String file(String world) {
        // The hash keeps names apart that look the same once the odd characters are gone.
        return "chat-" + world.replaceAll("[^A-Za-z0-9.-]+", "_") + "-" + Integer.toHexString(world.hashCode()) + ".json";
    }

    private static void save() {
        if (!unsaved || loaded.isEmpty()) return;
        unsaved = false;
        Store.save(Places.config(file(loaded)), lines);
    }

    private static void add(Component message, String text, GameProfile sender) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) {
            mc.execute(() -> add(message, text, sender));
            return;
        }
        if (mc.player == null || text.isBlank()) return;
        String me = mc.player.getGameProfile().name();
        boolean mine = sender != null && sender.id().equals(mc.player.getUUID());
        String said = Mentions.spoken(text);
        // A server that sends chat as system messages does not say who is talking, but the name stands in front.
        if (said != null && sender == null) mine = Mentions.contains(text.substring(0, text.length() - said.length()), me);
        Line line = new Line();
        line.text = text;
        line.when = System.currentTimeMillis();
        line.ping = !mine && Mentions.hit(said, me, words);
        List<Line> list = lines();
        list.add(line);
        while (list.size() > KEEP) list.removeFirst();
        unsaved = true;
        if (line.ping) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 1.3F, 0.7F));
    }
}
