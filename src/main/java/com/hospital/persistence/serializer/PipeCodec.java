package com.hospital.persistence.serializer;

import java.util.ArrayList;
import java.util.List;

public class PipeCodec {
    public static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n").replace("\r", "\\r");
    }

    public static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\') {
                if (++i == value.length()) throw new IllegalArgumentException("Incomplete escape");
                c = value.charAt(i);
                if (c == 'n') c = '\n';
                else if (c == 'r') c = '\r';
                else if (c != '\\' && c != '|') throw new IllegalArgumentException("Invalid escape");
            }
            result.append(c);
        }
        return result.toString();
    }

    public static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\') {
                field.append(c);
                if (++i == line.length()) throw new IllegalArgumentException("Incomplete escape");
                field.append(line.charAt(i));
            } else if (c == '|') {
                fields.add(unescape(field.toString()));
                field.setLength(0);
            } else field.append(c);
        }
        fields.add(unescape(field.toString()));
        return fields;
    }

    public static String join(List<String> fields) {
        List<String> encoded = new ArrayList<>();
        for (String field : fields) encoded.add(escape(field));
        return String.join("|", encoded);
    }
}
