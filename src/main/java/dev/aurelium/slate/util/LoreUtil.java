package dev.aurelium.slate.util;

import dev.aurelium.slate.lore.type.TextLore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiFunction;

public class LoreUtil {

    private static final Set<String> COLOR_NAMES = Set.of(
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "grey",
            "dark_gray", "dark_grey", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"
    );

    private record Style(String key, String text, boolean color) {}

    public static String getStyle(String input) {
        int firstColorCode = input.indexOf("§");
        if (firstColorCode != -1) {
            int currentPos = firstColorCode;
            while (input.charAt(currentPos) == '§') {
                currentPos += 2;
            }
            return input.substring(firstColorCode, currentPos);
        } else {
            return "";
        }
    }

    public static String wrapLore(String input, int maxLength) {
        return wrapLore(input, maxLength, "\n");
    }

    public static String wrapLore(String input, int maxLength, String insertion) {
        return wrapLore(input, maxLength, null, (line, lore) -> insertion);
    }

    public static String wrapLore(String input, int maxLength, TextLore textLore, BiFunction<String, TextLore, String> insertionFunction) {
        StringBuilder sb = new StringBuilder(input);

        int i = 0;
        List<String> lines = new ArrayList<>();
        while (i < input.length()) {
            String sub = substringIgnoreFormatting(sb.toString(), i, Math.min(i + maxLength, input.length()));
            int addedLength = 0;
            if (!sub.equals(" ")) {
                String added = substringIgnoreFormatting(sub, 0, Math.min(maxLength, sub.length()));
                int lastSpace = added.lastIndexOf(" ");
                if (lastSpace != -1) { // Check if section contains spaces
                    if (sb.charAt(Math.min(i + added.length(), sb.length() - 1)) == ' ' || i + added.length() == sb.length()) { // Complete word or last word
                        lines.add(added);
                        addedLength = added.length();
                    } else { // Cut off word
                        String addedCutOff = added.substring(0, lastSpace);
                        addedLength = addedCutOff.length();
                        lines.add(addedCutOff);
                    }
                } else { // Add the max number of characters and cut off word
                    lines.add(added);
                    addedLength = added.length();
                }
            }
            i = i + addedLength;
            if (i < sb.length()) {
                if (sb.charAt(i) == ' ') {
                    i++;
                }
            }
        }
        StringBuilder output = new StringBuilder();
        String lastInsertion = "";
        for (String line : lines) {
            String insertion = insertionFunction.apply(line, textLore);
            lastInsertion = insertion;
            output.append(line).append(insertion);
        }
        output.replace(output.length() - lastInsertion.length(), output.length(), "");
        return output.toString();
    }

    private static String substringIgnoreFormatting(String input, int start, int end) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        if (start < 0 || end > input.length() || start > end) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        boolean insideBrackets = false;
        int count = 0;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '<') {
                insideBrackets = true;
            }
            if (c == '>') {
                insideBrackets = false;
            }
            if (!insideBrackets || count <= start) {
                count++;
            }
            if (count > start && count <= end) {
                result.append(c);
            }
            if (count > end) {
                break;
            }
        }

        return result.toString();
    }

    public static String toNewlineString(List<String> lore) {
        StringBuilder sb = new StringBuilder();
        for (String line : lore) {
            sb.append(line);
            sb.append("\n");
        }
        sb.delete(sb.length() - 2, sb.length());
        return sb.toString();
    }

    public static String wrapLoreKeepingStyle(String input, int maxLength) {
        return wrapLoreKeepingStyle(input, maxLength, "\n");
    }

    public static String wrapLoreKeepingStyle(String input, int maxLength, String insertion) {
        return wrapLoreKeepingStyle(input, maxLength, null, (line, lore) -> insertion);
    }

    public static String wrapLoreKeepingStyle(String input, int maxLength, TextLore textLore, BiFunction<String, TextLore, String> insertionFunction) {
        int max = Math.max(1, maxLength);
        List<String> lines = new ArrayList<>();
        List<Style> active = new ArrayList<>();
        List<Style> fresh = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        int width = 0;
        int breakIndex = -1;
        int breakWidth = 0;
        List<Style> breakState = null;
        boolean wrapPending = false;

        for (Token token : tokenize(input)) {
            if (token instanceof TagToken tag) {
                applyTag(active, fresh, tag.text());
                line.append(tag.text());
                continue;
            }

            String text = token.text();
            for (int j = 0; j < text.length(); j++) {
                char c = text.charAt(j);
                fresh.clear();

                if (c == ' ') {
                    if (wrapPending) {
                        continue;
                    }
                    if (width >= max) {
                        wrapPending = true;
                        continue;
                    }
                    if (width > 0) {
                        breakIndex = line.length();
                        breakWidth = width;
                        breakState = new ArrayList<>(active);
                    }
                    line.append(' ');
                    width++;
                    continue;
                }

                if (wrapPending) {
                    lines.add(line.toString());
                    line = new StringBuilder(prefix(active));
                    width = 0;
                    breakIndex = -1;
                    wrapPending = false;
                } else if (width >= max) {
                    if (breakIndex != -1) {
                        String rest = line.substring(breakIndex + 1);
                        lines.add(line.substring(0, breakIndex));
                        line = new StringBuilder(prefix(breakState)).append(rest);
                        width = width - breakWidth - 1;
                    } else {
                        lines.add(line.toString());
                        line = new StringBuilder(prefix(active));
                        width = 0;
                    }
                    breakIndex = -1;
                }

                if (c == '<' && j + 1 < text.length() && (isTagStart(text.charAt(j + 1)) || text.charAt(j + 1) == '/')) {
                    line.append('\\');
                }
                line.append(c);
                width++;
            }
        }
        lines.add(line.toString());

        StringBuilder output = new StringBuilder();
        for (int k = 0; k < lines.size(); k++) {
            String current = lines.get(k);
            String insertion = insertionFunction.apply(current, textLore);
            output.append(current);
            if (k < lines.size() - 1) {
                output.append(insertion);
            }
        }
        return output.toString();
    }

    private static String prefix(List<Style> active) {
        String color = null;
        String decoration = null;
        for (Style style : active) {
            if (style.color()) {
                color = style.text();
            } else {
                decoration = style.text();
            }
        }
        StringBuilder sb = new StringBuilder();
        if (color != null) {
            sb.append(color);
        }
        if (decoration != null) {
            sb.append(decoration);
        }
        return sb.toString();
    }

    private static void addDecoration(List<Style> active, List<Style> fresh, Style style) {
        active.removeIf(s -> !s.color());
        active.add(style);
        fresh.add(style);
    }

    private static void applyTag(List<Style> active, List<Style> fresh, String tag) {
        if (tag.length() == 2 && (tag.charAt(0) == '&' || tag.charAt(0) == '§')) {
            char code = tag.charAt(1);
            if (code == 'r') {
                active.clear();
            } else if (code >= 'k' && code <= 'o') {
                addDecoration(active, fresh, new Style(legacyDecoration(code), tag, false));
            } else {
                active.removeIf(s -> s.color() || !fresh.contains(s));
                active.add(new Style("legacy_color", tag, true));
            }
            return;
        }

        String inner = tag.substring(1, tag.length() - 1);
        boolean closing = inner.startsWith("/");
        boolean negated = inner.startsWith("!");
        if (closing || negated) {
            inner = inner.substring(1);
        }
        int colon = inner.indexOf(':');
        String name = (colon == -1 ? inner : inner.substring(0, colon)).trim().toLowerCase(Locale.ROOT);

        if (name.equals("reset")) {
            if (!closing) {
                active.clear();
            }
            return;
        }

        String decoration = decorationKey(name);
        boolean color = decoration == null && isColorName(name);
        if (decoration == null && !color) {
            return;
        }
        String key = decoration != null ? decoration : name;

        if (negated) {
            if (decoration != null) {
                active.removeIf(style -> style.key().equals(decoration));
            }
            return;
        }

        if (closing) {
            for (int k = active.size() - 1; k >= 0; k--) {
                if (active.get(k).key().equals(key)) {
                    active.remove(k);
                    break;
                }
            }
            return;
        }

        Style style = new Style(key, tag, color);
        if (color) {
            active.add(style);
        } else {
            addDecoration(active, fresh, style);
        }
    }

    private static String legacyDecoration(char code) {
        return switch (code) {
            case 'k' -> "obfuscated";
            case 'l' -> "bold";
            case 'm' -> "strikethrough";
            case 'n' -> "underlined";
            default -> "italic";
        };
    }

    private static String decorationKey(String name) {
        return switch (name) {
            case "b", "bold" -> "bold";
            case "em", "i", "italic" -> "italic";
            case "u", "underlined" -> "underlined";
            case "st", "strikethrough" -> "strikethrough";
            case "obf", "obfuscated" -> "obfuscated";
            default -> null;
        };
    }

    private static boolean isColorName(String name) {
        return name.startsWith("#") || name.equals("color") || name.equals("colour") || name.equals("c") || COLOR_NAMES.contains(name);
    }

    public static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        StringBuilder curr = new StringBuilder();
        int i = 0;
        int n = input.length();

        while (i < n) {
            char c = input.charAt(i);

            if (c == '\\' && i + 1 < n && input.charAt(i + 1) == '<') {
                curr.append('<');
                i += 2;
                continue;
            }

            if ((c == '&' || c == '§') && i + 1 < n && isLegacyCode(input.charAt(i + 1))) {
                flush(tokens, curr);
                tokens.add(new TagToken(input.substring(i, i + 2), false));
                i += 2;
                continue;
            }

            if (c == '<') {
                int end = findTagEnd(input, i);
                if (end != -1) {
                    flush(tokens, curr);
                    String tag = input.substring(i, end + 1);
                    tokens.add(new TagToken(tag, tag.startsWith("</")));
                    i = end + 1;
                    continue;
                }
            }

            curr.append(c);
            i++;
        }

        flush(tokens, curr);
        return tokens;
    }

    private static void flush(List<Token> tokens, StringBuilder curr) {
        if (!curr.isEmpty()) {
            tokens.add(new VisibleToken(curr.toString()));
            curr.setLength(0);
        }
    }

    private static boolean isLegacyCode(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'k' && c <= 'o') || c == 'r';
    }

    private static int findTagEnd(String s, int start) {
        int first = start + 1;
        if (first < s.length() && s.charAt(first) == '/') {
            first++;
        }
        if (first >= s.length() || !isTagStart(s.charAt(first))) {
            return -1;
        }
        char quote = 0;
        for (int j = first; j < s.length(); j++) {
            char ch = s.charAt(j);
            if (quote != 0) {
                if (ch == quote) quote = 0;
            } else if (ch == '\'' || ch == '"') {
                quote = ch;
            } else if (ch == '>') {
                return j;
            } else if (ch == '<') {
                return -1;
            }
        }
        return -1;
    }

    private static boolean isTagStart(char c) {
        return Character.isLetter(c) || c == '#' || c == '!';
    }

    public sealed interface Token permits VisibleToken, TagToken {

        String text();
    }

    public record VisibleToken(String text) implements Token {}

    public record TagToken(String text, boolean closing) implements Token {}
}
