package Client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// A very small JSON reader and writer, so the console app needs no extra libraries.
// JSON object -> Map, JSON array -> List, text -> String, number -> Double, true/false -> Boolean, null -> null
public final class Json {

    private final String text;
    private int pos;

    private Json(String text) {
        this.text = text;
    }

    // ---------- reading ----------

    public static Object parse(String text) {
        Json reader = new Json(text);
        reader.skipSpaces();
        Object value = reader.readValue();
        reader.skipSpaces();
        if (reader.pos != text.length()) {
            throw reader.error("Extra text after the JSON value");
        }
        return value;
    }

    private Object readValue() {
        skipSpaces();
        if (pos >= text.length()) {
            throw error("JSON ended too early");
        }
        char c = text.charAt(pos);
        if (c == '{') return readObject();
        if (c == '[') return readArray();
        if (c == '"') return readString();
        if (text.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
        if (text.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
        if (text.startsWith("null", pos)) { pos += 4; return null; }
        return readNumber();
    }

    private Map<String, Object> readObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++;   // skip {
        skipSpaces();
        if (peek() == '}') { pos++; return map; }
        while (true) {
            skipSpaces();
            String key = readString();
            skipSpaces();
            expect(':');
            map.put(key, readValue());
            skipSpaces();
            if (peek() == ',') { pos++; continue; }
            expect('}');
            return map;
        }
    }

    private List<Object> readArray() {
        List<Object> list = new ArrayList<>();
        pos++;   // skip [
        skipSpaces();
        if (peek() == ']') { pos++; return list; }
        while (true) {
            list.add(readValue());
            skipSpaces();
            if (peek() == ',') { pos++; continue; }
            expect(']');
            return list;
        }
    }

    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            char esc = text.charAt(pos++);
            switch (esc) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u': sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16)); pos += 4; break;
                default: sb.append(esc);   // \" \\ \/
            }
        }
        throw error("Text was not closed with \"");
    }

    private Double readNumber() {
        int start = pos;
        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
        if (start == pos) throw error("Unexpected character '" + text.charAt(pos) + "'");
        return Double.parseDouble(text.substring(start, pos));
    }

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) pos++;
    }

    private char peek() {
        return pos < text.length() ? text.charAt(pos) : '\0';
    }

    private void expect(char c) {
        if (peek() != c) throw error("Expected '" + c + "'");
        pos++;
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException("Bad JSON at position " + pos + ": " + message);
    }

    // ---------- writing ----------

    // Puts quotes around a text value and escapes special characters
    public static String quote(String value) {
        if (value == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
