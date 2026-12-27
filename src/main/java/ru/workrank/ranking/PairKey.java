package ru.workrank.ranking;

import java.util.Objects;

/** Stable key for an unordered pair of entries. */
public final class PairKey {
    private PairKey() {}

    public static String of(String firstId, String secondId) {
        Objects.requireNonNull(firstId, "firstId");
        Objects.requireNonNull(secondId, "secondId");
        if (firstId.equals(secondId)) throw new IllegalArgumentException("An entry cannot be compared with itself");
        return firstId.compareTo(secondId) < 0
                ? firstId + "|" + secondId
                : secondId + "|" + firstId;
    }
}
