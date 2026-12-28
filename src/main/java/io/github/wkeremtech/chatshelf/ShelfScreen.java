package io.github.wkeremtech.chatshelf;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ShelfScreen extends ListScreen {
    private boolean onlyPings;
    private ChatShelf.Line copied;
    private Button watch;

    public ShelfScreen(Screen parent) {
        super(Component.translatable("chat-shelf.title"), parent, true);
    }

    @Override
    protected Component emptyText() {
        return Component.translatable("chat-shelf.empty");
    }

    @Override
    protected List<Row> rows(String query) {
        if (watch != null) {
            watch.active = !query.isEmpty();
            watch.setMessage(Component.translatable(ChatShelf.words().contains(query) ? "chat-shelf.unwatch" : "chat-shelf.watch"));
        }
        List<Row> rows = new ArrayList<>();
        if (onlyPings && query.isEmpty() && !ChatShelf.words().isEmpty()) {
            rows.add(new Row(new ItemStack(Items.BELL), Component.translatable("chat-shelf.watching", String.join(", ", ChatShelf.words())),
                    Component.empty(), null, null));
        }
        DateFormat today = new SimpleDateFormat("HH:mm");
        DateFormat before = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        long dayAgo = System.currentTimeMillis() - 20 * 3600_000L;
        String[] words = query.split("\\s+");
        for (ChatShelf.Line line : ChatShelf.lines().reversed()) {
            if (onlyPings && !line.ping) continue;
            String lower = line.text.toLowerCase(Locale.ROOT);
            boolean all = true;
            for (String word : words) all &= lower.contains(word);
            if (!all) continue;
            // The second line shows the rest of a long message.
            String text = line.text.replace('\n', ' ');
            String first = font.plainSubstrByWidth(text, 280);
            // Break between words where there is a gap to break at.
            int gap = first.lastIndexOf(' ');
            if (first.length() < text.length() && gap > 20) first = first.substring(0, gap);
            MutableComponent detail = Component.literal((line.when > dayAgo ? today : before).format(new Date(line.when)) + "  ");
            if (line == copied) detail.append(Component.translatable("chat-shelf.copied").withColor(0x7CE06A));
            else detail.append(text.substring(first.length()).strip());
            rows.add(new Row(line.ping ? new ItemStack(Items.BELL) : ItemStack.EMPTY, Component.literal(first), detail, () -> {
                minecraft.keyboardHandler.setClipboard(line.text);
                copied = line;
            }, null));
        }
        return rows;
    }

    @Override
    protected List<Button> footer() {
        watch = Button.builder(Component.translatable("chat-shelf.watch"), b -> {
            ChatShelf.toggle(query());
            refresh();
        }).build();
        Button filter = Button.builder(filterLabel(), b -> {
            onlyPings = !onlyPings;
            b.setMessage(filterLabel());
            refresh();
        }).build();
        return List.of(watch, filter);
    }

    private Component filterLabel() {
        return Component.translatable(onlyPings ? "chat-shelf.all" : "chat-shelf.only");
    }
}
