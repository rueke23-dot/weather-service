package ru.promoit.weather;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Json {

    private final String text;
    private int pos;

    private Json(String text) {
        this.text = text;
    }

    public static Object parse(String text) {
        Json parser = new Json(text);
        parser.skipWhitespace();
        Object root = parser.parseValue();
        parser.skipWhitespace();
        if (parser.pos != parser.text.length()) {
            throw parser.error("лишние данные после корня документа");
        }
        return root;
    }

    public static Optional<Object> path(Object root, String... fields) {
        Object node = root;
        for (String field : fields) {
            if (!(node instanceof Map<?, ?> object) || !object.containsKey(field)) {
                return Optional.empty();
            }
            node = object.get(field);
        }
        return Optional.of(node);
    }

    public static Optional<Double> asDouble(Object node) {
        return node instanceof Double number ? Optional.of(number) : Optional.empty();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asArray(Object node) {
        return node instanceof List<?> array ? (List<Object>) array : List.of();
    }

    private Object parseValue() {
        char c = peek();
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseKeyword("true", Boolean.TRUE);
            case 'f' -> parseKeyword("false", Boolean.FALSE);
            case 'n' -> parseKeyword("null", null);
            default -> {
                if (c == '-' || Character.isDigit(c)) {
                    yield parseNumber();
                }
                throw error("неожиданный символ '" + c + "'");
            }
        };
    }

    private Map<String, Object> parseObject() {
        pos++;
        Map<String, Object> object = new LinkedHashMap<>();
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return object;
        }
        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw error("ожидался ключ-строка");
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            object.put(key, parseValue());
            skipWhitespace();
            char c = peek();
            if (c == ',') {
                pos++;
            } else if (c == '}') {
                pos++;
                return object;
            } else {
                throw error("ожидалась ',' или '}'");
            }
        }
    }

    private List<Object> parseArray() {
        pos++;
        List<Object> array = new ArrayList<>();
        skipWhitespace();
        if (peek() == ']') {
            pos++;
            return array;
        }
        while (true) {
            skipWhitespace();
            array.add(parseValue());
            skipWhitespace();
            char c = peek();
            if (c == ',') {
                pos++;
            } else if (c == ']') {
                pos++;
                return array;
            } else {
                throw error("ожидалась ',' или ']'");
            }
        }
    }

    private String parseString() {
        pos++;
        StringBuilder value = new StringBuilder();
        while (true) {
            char c = peek();
            pos++;
            if (c == '"') {
                return value.toString();
            }
            if (c != '\\') {
                if (c < 0x20) {
                    throw error("управляющий символ внутри строки");
                }
                value.append(c);
                continue;
            }
            char escape = peek();
            pos++;
            value.append(switch (escape) {
                case '"' -> '"';
                case '\\' -> '\\';
                case '/' -> '/';
                case 'b' -> '\b';
                case 'f' -> '\f';
                case 'n' -> '\n';
                case 'r' -> '\r';
                case 't' -> '\t';
                case 'u' -> parseUnicodeEscape();
                default -> throw error("неизвестная escape-последовательность '\\" + escape + "'");
            });
        }
    }

    private char parseUnicodeEscape() {
        if (pos + 4 > text.length()) {
            throw error("обрезанная \\u-последовательность");
        }
        String hex = text.substring(pos, pos + 4);
        pos += 4;
        try {
            return (char) Integer.parseInt(hex, 16);
        } catch (NumberFormatException e) {
            throw error("некорректная \\u-последовательность: " + hex);
        }
    }

    private Object parseNumber() {
        int start = pos;
        while (pos < text.length() && isNumberChar(text.charAt(pos))) {
            pos++;
        }
        String token = text.substring(start, pos);
        try {
            return Double.parseDouble(token);
        } catch (NumberFormatException e) {
            throw error("некорректное число '" + token + "'");
        }
    }

    private Object parseKeyword(String keyword, Object value) {
        if (!text.startsWith(keyword, pos)) {
            throw error("ожидалось '" + keyword + "'");
        }
        pos += keyword.length();
        return value;
    }

    private void expect(char expected) {
        char c = peek();
        if (c != expected) {
            throw error("ожидался '" + expected + "', встречен '" + c + "'");
        }
        pos++;
    }

    private void skipWhitespace() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private char peek() {
        if (pos >= text.length()) {
            throw error("неожиданный конец документа");
        }
        return text.charAt(pos);
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException("JSON: " + message + " (позиция " + pos + ")");
    }

    private static boolean isNumberChar(char c) {
        return c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E' || Character.isDigit(c);
    }
}
