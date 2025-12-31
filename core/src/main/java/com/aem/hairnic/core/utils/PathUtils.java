package com.aem.hairnic.core.utils;

public class PathUtils {

    /**
     * Returns a sanitized page path:
     * - trims spaces
     * - ensures it ends with .html
     *
     * @param path The input page path
     * @return sanitized page path
     */
    public static String sanitizePagePath(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }

        // Trim leading/trailing whitespace
        String trimmed = path.trim();

        // Add .html if missing
        if (!trimmed.endsWith(".html")) {
            trimmed = trimmed + ".html";
        }

        return trimmed;
    }
}
