package com.example.intlhub.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// AI-assisted: turns the free text of a help request into tag names, using a fixed keyword list.
// The text is only compared with this list. It is never executed, never sent to a model and never copied
// into a query, so instructions hidden in the text ("ignore your rules...") have no effect.
public class HelpKeywordExtractor {

    // Only the beginning of the text is read (posts allow 5000 characters).
    static final int MAX_TEXT_LENGTH = 2000;

    // tag name (as in the tag table) -> keywords that point to it
    private static final Map<String, Set<String>> KEYWORDS = Map.of(
            "renting", Set.of("rent", "rental", "renting", "room", "rooms", "apartment", "flat",
                    "housing", "landlord", "lease", "roommate", "dorm"),
            "learn_chinese", Set.of("chinese", "mandarin", "hsk", "pinyin", "tutor", "characters"),
            "second_hand", Set.of("secondhand", "preowned", "furniture", "bicycle", "sell", "selling"),
            "travel", Set.of("travel", "trip", "train", "ticket", "tickets", "flight", "tour")
    );

    // A few Chinese words are matched as plain substrings, because Chinese has no spaces between words.
    private static final Map<String, Set<String>> CHINESE_KEYWORDS = Map.of(
            "renting", Set.of("租房", "合租", "公寓"),
            "learn_chinese", Set.of("汉语", "中文", "普通话"),
            "second_hand", Set.of("二手"),
            "travel", Set.of("旅行", "火车票", "机票")
    );

    /** Returns the names of all tags whose keywords appear in the text. Empty set if nothing matches. */
    public Set<String> tagNamesFor(String text) {
        Set<String> found = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return found;
        }
        String cut = text.length() > MAX_TEXT_LENGTH ? text.substring(0, MAX_TEXT_LENGTH) : text;
        String lower = cut.toLowerCase(Locale.ROOT)
                .replace("second-hand", "secondhand")
                .replace("second hand", "secondhand")
                .replace("pre-owned", "preowned");
        Set<String> words = new HashSet<>(Arrays.asList(lower.split("[^a-z0-9]+")));

        KEYWORDS.forEach((tag, keywords) -> {
            for (String keyword : keywords) {
                if (words.contains(keyword)) {
                    found.add(tag);
                    break;
                }
            }
        });
        CHINESE_KEYWORDS.forEach((tag, keywords) -> {
            for (String keyword : keywords) {
                if (lower.contains(keyword)) {
                    found.add(tag);
                    break;
                }
            }
        });
        return found;
    }
}
