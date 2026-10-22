package com.archyx.slate.test;

import dev.aurelium.slate.lore.type.TextLore;
import dev.aurelium.slate.util.LoreUtil;
import dev.aurelium.slate.util.LoreUtil.TagToken;
import dev.aurelium.slate.util.LoreUtil.VisibleToken;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoreUtilTest {

    @Test
    void testTokenize() {
        assertEquals(
                List.of(
                        new VisibleToken("Some text "),
                        new TagToken("<yellow>", false),
                        new VisibleToken(" here is "),
                        new TagToken("</yellow>", true),
                        new VisibleToken(" encased in "),
                        new TagToken("<blue>", false),
                        new VisibleToken("TAGS<<><OK")
                ),
                LoreUtil.tokenize("Some text <yellow> here is </yellow> encased in <blue>TAGS<<><OK")
        );

        assertEquals(List.of(), LoreUtil.tokenize(""));

        assertEquals(
                List.of(new VisibleToken("just plain text")),
                LoreUtil.tokenize("just plain text")
        );

        assertEquals(
                List.of(new TagToken("<red>", false), new TagToken("<bold>", false), new VisibleToken("x")),
                LoreUtil.tokenize("<red><bold>x")
        );

        assertEquals(
                List.of(new TagToken("&f", false), new VisibleToken("Hello")),
                LoreUtil.tokenize("&fHello")
        );

        assertEquals(
                List.of(new VisibleToken("Hello "), new TagToken("&c", false), new VisibleToken("world")),
                LoreUtil.tokenize("Hello &cworld")
        );

        assertEquals(
                List.of(new TagToken("§a", false), new TagToken("§l", false), new VisibleToken("Bold")),
                LoreUtil.tokenize("§a§lBold")
        );

        assertEquals(
                List.of(new VisibleToken("&p &q &z &F &")),
                LoreUtil.tokenize("&p &q &z &F &")
        );

        assertEquals(
                List.of(new VisibleToken("a&")),
                LoreUtil.tokenize("a&")
        );

        assertEquals(
                List.of(new VisibleToken("a < b and more > text")),
                LoreUtil.tokenize("a < b and more > text")
        );

        assertEquals(
                List.of(new VisibleToken("<> empty")),
                LoreUtil.tokenize("<> empty")
        );

        assertEquals(
                List.of(new VisibleToken("<a "), new TagToken("<b>", false)),
                LoreUtil.tokenize("<a <b>")
        );

        assertEquals(
                List.of(new VisibleToken("<red>not a tag")),
                LoreUtil.tokenize("\\<red>not a tag")
        );

        assertEquals(
                List.of(new TagToken("<hover:show_text:'<red>hi'>", false), new VisibleToken("x")),
                LoreUtil.tokenize("<hover:show_text:'<red>hi'>x")
        );

        assertEquals(
                List.of(new VisibleToken("<hover:show_text:'unterminated>")),
                LoreUtil.tokenize("<hover:show_text:'unterminated>")
        );

        assertEquals(
                List.of(new TagToken("</red>", true), new TagToken("<reset>", false)),
                LoreUtil.tokenize("</red><reset>")
        );
    }

    @Test
    void testWrapLoreKeepingStyle() {
        BiFunction<String, TextLore, String> newline = (line, lore) -> "\n";

        assertEquals(
                "hello world\nfoo",
                LoreUtil.wrapLoreKeepingStyle("hello world foo", 11, null, newline)
        );

        assertEquals(
                "<red>hello\n<red>world",
                LoreUtil.wrapLoreKeepingStyle("<red>hello world", 5, null, newline)
        );

        assertEquals(
                "&bhello\n&bworld",
                LoreUtil.wrapLoreKeepingStyle("&bhello world", 5, null, newline)
        );

        assertEquals(
                "<red><b>hello\n<red><b>world",
                LoreUtil.wrapLoreKeepingStyle("<red><b>hello world", 5, null, newline)
        );

        assertEquals(
                "<red>hello</red>\nworld",
                LoreUtil.wrapLoreKeepingStyle("<red>hello</red> world", 5, null, newline)
        );
    }
}
