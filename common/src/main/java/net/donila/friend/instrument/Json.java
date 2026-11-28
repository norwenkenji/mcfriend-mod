package net.donila.friend.instrument;

/**
 * Экранирование строки в JSON.
 *
 * <p>Живёт в релизном коде, потому что этим пользуется рабочая логика: снимок состояния сущности
 * собирается как JSON-строка в любом случае, а не только при открытой панели.
 */
public final class Json {

    private Json() {
    }

    /** Строка в кавычках, с экранированием того, что ломает JSON. */
    public static String quote(String raw) {
        if (raw == null) {
            return "\"\"";
        }

        StringBuilder out = new StringBuilder(raw.length() + 2);
        out.append('"');
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
        return out.toString();
    }
}
