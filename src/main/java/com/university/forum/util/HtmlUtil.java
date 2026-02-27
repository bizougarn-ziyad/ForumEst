package com.university.forum.util;

/**
 * Simple HTML escaping helper for JSP output.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }

        StringBuilder escaped = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            switch (c) {
            case '&':
                escaped.append("&amp;");
                break;
            case '<':
                escaped.append("&lt;");
                break;
            case '>':
                escaped.append("&gt;");
                break;
            case '"':
                escaped.append("&quot;");
                break;
            case '\'':
                escaped.append("&#39;");
                break;
            default:
                escaped.append(c);
            }
        }
        return escaped.toString();
    }
}
