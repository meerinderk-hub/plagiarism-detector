package com.plagiarism.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Highlights exact matching sequences of 3+ normalized words in a short text preview. */
public final class MatchHighlighter {
    public static final int MAX_PREVIEW_CHARS = 4500;
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+(?:['’][\\p{L}\\p{N}]+)*");
    private MatchHighlighter() { }

    private record Token(String value, int start, int end) { }

    private static List<Token> tokens(String source) {
        List<Token> result = new ArrayList<>();
        Matcher matcher = WORD.matcher(source);
        while (matcher.find()) {
            String w = TextProcessor.normalize(matcher.group());
            if (!w.isEmpty()) result.add(new Token(w, matcher.start(), matcher.end()));
        }
        return result;
    }

    private static String key(List<Token> t, int index) {
        return t.get(index).value() + "\u0000" + t.get(index+1).value() + "\u0000" + t.get(index+2).value();
    }

    /** HTML-safe preview with mark spans; phrase match is lexical (not semantic). */
    public static String[] highlightedPair(String textA, String textB) {
        String a = textA == null ? "" : textA.substring(0, Math.min(textA.length(), MAX_PREVIEW_CHARS));
        String b = textB == null ? "" : textB.substring(0, Math.min(textB.length(), MAX_PREVIEW_CHARS));
        List<Token> ta = tokens(a), tb = tokens(b);
        Set<String> gramsA = new HashSet<>(), common = new HashSet<>();
        for (int i = 0; i + 2 < ta.size(); i++) gramsA.add(key(ta, i));
        for (int i = 0; i + 2 < tb.size(); i++) {
            String gram = key(tb, i);
            if (gramsA.contains(gram)) common.add(gram);
        }
        return new String[]{render(a, ta, common), render(b, tb, common)};
    }

    private static String render(String text, List<Token> tokens, Set<String> common) {
        boolean[] highlight = new boolean[tokens.size()];
        for (int i = 0; i + 2 < tokens.size(); i++) {
            if (common.contains(key(tokens, i))) {
                highlight[i] = highlight[i+1] = highlight[i+2] = true;
            }
        }
        StringBuilder sb = new StringBuilder();
        int previous = 0;
        boolean open = false;
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            if (open && !highlight[i]) { sb.append("</mark>"); open = false; }
            // Include punctuation between consecutive highlighted words in the marked span.
            if (!open && highlight[i]) { sb.append(com.plagiarism.view.HtmlPages.escape(text.substring(previous, t.start()))); sb.append("<mark>"); open = true; }
            else sb.append(com.plagiarism.view.HtmlPages.escape(text.substring(previous, t.start())));
            sb.append(com.plagiarism.view.HtmlPages.escape(text.substring(t.start(), t.end())));
            previous = t.end();
        }
        if (open) sb.append("</mark>");
        sb.append(com.plagiarism.view.HtmlPages.escape(text.substring(previous)));
        return sb.toString();
    }
}
