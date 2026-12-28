package io.github.wkeremtech.chatshelf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class MentionsTest {
    @Test
    void wholeWordsOnly() {
        assertTrue(Mentions.contains("hey Kai!", "kai"));
        assertTrue(Mentions.contains("@Kai's base", "Kai"));
        assertFalse(Mentions.contains("Kaiser is here", "Kai"));
        assertFalse(Mentions.contains("Kai_2 is here", "Kai"));
        assertTrue(Mentions.contains("Kaiser and Kai", "Kai"));
        assertFalse(Mentions.contains("anything", " "));
    }

    @Test
    void findsWhatWasSaid() {
        assertEquals("hello", Mentions.spoken("<Ada> hello"));
        assertEquals("hi: there", Mentions.spoken("[VIP] Ada: hi: there"));
        assertEquals("hello", Mentions.spoken("Ada » hello"));
        assertNull(Mentions.spoken("Ada joined the game"));
        assertNull(Mentions.spoken("Ada was slain by Zombie"));
    }

    @Test
    void namesInFrontDoNotCount() {
        assertFalse(Mentions.hit(Mentions.spoken("<Kai> hello"), "Kai", Set.of()));
        assertTrue(Mentions.hit(Mentions.spoken("<Ada> hello Kai"), "Kai", Set.of()));
        assertTrue(Mentions.hit(Mentions.spoken("<Ada> selling Mending"), "Kai", Set.of("mending")));
        assertFalse(Mentions.hit(Mentions.spoken("Kai joined the game"), "Kai", Set.of()));
    }
}
