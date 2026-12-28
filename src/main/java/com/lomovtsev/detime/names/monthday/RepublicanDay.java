package com.lomovtsev.detime.names.monthday;

import java.util.Locale;

/**
 * A named day of the French Republican calendar.
 */
public interface RepublicanDay {

    /**
     * Raw enum-style name, for example {@code POMME_DE_TERRE}.
     */
    String getName();

    /**
     * Human-readable French name, for example {@code Pomme de terre}.
     */
    default String getDisplayName() {
        String[] words = getName().toLowerCase(Locale.ROOT).split("_");
        StringBuilder result = new StringBuilder(getName().length());
        boolean afterApostrophe = false;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isEmpty()) {
                continue;
            }
            if (i > 0 && !afterApostrophe) {
                result.append(' ');
            }
            if (i > 0 && ("d".equals(word) || "l".equals(word))) {
                result.append(word).append('\'');
                afterApostrophe = true;
            } else {
                if (i == 0) {
                    result.append(Character.toUpperCase(word.charAt(0)));
                    if (word.length() > 1) {
                        result.append(word.substring(1));
                    }
                } else {
                    result.append(word);
                }
                afterApostrophe = false;
            }
        }
        return result.toString();
    }
}
