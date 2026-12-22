package com.akashic.modern.util;

/** Regras do que se pode digitar no jogo moderno. */
public final class StringUtil {

    private StringUtil() {}

    public static boolean isAllowedChatCharacter(char c) {
        return c != '§' && c >= ' ' && c != 127;
    }

    public static boolean isAllowedInResourceLocation(char c) {
        return c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-' || c == '.' || c == '/' || c == ':';
    }

    public static String filterText(String text) {
        return filterText(text, false);
    }

    public static String filterText(String text, boolean keepLines) {
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) if (isAllowedChatCharacter(c) || keepLines && c == '\n') out.append(c);
        return out.toString();
    }

    /** Minutos e segundos, com as horas só quando houver. */
    public static String formatTickDuration(int ticks, float ticksPerSecond) {
        int seconds = (int) Math.floor(ticks / ticksPerSecond);
        int minutes = seconds / 60, hours = minutes / 60;
        return hours > 0 ? String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60)
            : String.format("%02d:%02d", minutes, seconds % 60);
    }

    public static boolean isNullOrEmpty(String text) {
        return text == null || text.isEmpty();
    }

    /** Corta sem partir um par de substitutos ao meio. */
    public static String truncate(String text, int length) {
        if (text.length() <= length) return text;
        if (length > 0 && Character.isHighSurrogate(text.charAt(length - 1))) length--;
        return text.substring(0, Math.max(length, 0));
    }
}
