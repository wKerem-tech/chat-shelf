package io.github.wkeremtech.chatshelf;

import java.util.Collection;
import java.util.Locale;

/** Decides whether a message is about the player. */
public final class Mentions {
    private Mentions() {
    }

    /** Whole words only: "Kai" is not in "Kaiser", but is in "@Kai!" and "Kai's". */
    public static boolean contains(String text, String word) {
        if (word.isBlank()) return false;
        String where = text.toLowerCase(Locale.ROOT);
        String what = word.strip().toLowerCase(Locale.ROOT);
        for (int at = where.indexOf(what); at >= 0; at = where.indexOf(what, at + 1)) {
            int end = at + what.length();
            boolean before = at == 0 || !isWord(where.charAt(at - 1)) || !isWord(what.charAt(0));
            boolean after = end == where.length() || !isWord(where.charAt(end)) || !isWord(what.charAt(what.length() - 1));
            if (before && after) return true;
        }
        return false;
    }

    private static boolean isWord(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    /**
     * What a player said, without the "<name>" or "[Rank] name:" in front. Servers often send chat as plain system
     * messages, so the sign after the name is all there is to go by. Null when nobody seems to be talking.
     */
    public static String spoken(String line) {
        if (line.startsWith("<")) {
            int end = line.indexOf("> ");
            return end < 0 ? null : line.substring(end + 2);
        }
        int best = -1;
        for (String sign : new String[] {": ", " » ", " > ", " ➜ ", " → "}) {
            int at = line.indexOf(sign);
            if (at > 0 && at < 60 && (best < 0 || at + sign.length() < best)) best = at + sign.length();
        }
        return best < 0 ? null : line.substring(best);
    }

    public static boolean hit(String said, String name, Collection<String> words) {
        if (said == null) return false;
        if (contains(said, name)) return true;
        for (String word : words) if (contains(said, word)) return true;
        return false;
    }
}
