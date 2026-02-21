package dev.mps.common.util;

public final class SearchUtils {

    private SearchUtils() {}

    public static String escapeLike(String keyword) {
        return keyword
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
