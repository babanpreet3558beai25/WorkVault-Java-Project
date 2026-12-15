import java.util.ArrayList;
import java.util.List;

public class CsvUtil {
    public static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("|", "\\p")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }

    public static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (escaped) {
                if (c == 'n') result.append('\n');
                else if (c == 'p') result.append('|');
                else result.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else {
                result.append(c);
            }
        }
        if (escaped) result.append('\\');
        return result.toString();
    }

    public static String join(String... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) line.append('|');
            line.append(escape(values[i]));
        }
        return line.toString();
    }

    public static List<String> split(String line) {
        List<String> parts = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaped) {
                current.append('\\').append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '|') {
                parts.add(unescape(current.toString()));
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (escaped) current.append('\\');
        parts.add(unescape(current.toString()));
        return parts;
    }
}
// git add.
// git commit -m "idk" 
// git push
