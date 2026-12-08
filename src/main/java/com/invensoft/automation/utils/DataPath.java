package com.invensoft.automation.utils;

public final class DataPath {
    private DataPath() {}

    public static String[] parse(String token) {
        String t = token == null ? "" : token.trim();
        if (t.startsWith("@")) t = t.substring(1);
        String[] parts = t.split("\\.");   // Java-side regex, fine here
        if (parts.length < 2 || java.util.Arrays.stream(parts).anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Capture target must look like @section.key, got: " + token);
        }
        return parts;
    }

    public static String normalize(String token) {
        return String.join(".", parse(token));
    }
}