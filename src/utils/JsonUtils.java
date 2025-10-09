package src.utils;

public class JsonUtils {
    // Very simple structural validation for JSON
    public static boolean isValidJson(String json) {
        if (json == null || json.isEmpty()) return false;

        json = json.trim();

        // Must start and end with object or array brackets
        if ((json.startsWith("{") && json.endsWith("}")) ||
            (json.startsWith("[") && json.endsWith("]"))) {
            try {
                // Check brackets and quotes balance
                int braces = 0, brackets = 0;
                boolean inQuotes = false;

                for (int i = 0; i < json.length(); i++) {
                    char c = json.charAt(i);

                    if (c == '"') {
                        inQuotes = !inQuotes;
                    }
                    if (!inQuotes) {
                        if (c == '{') braces++;
                        if (c == '}') braces--;
                        if (c == '[') brackets++;
                        if (c == ']') brackets--;
                        if (braces < 0 || brackets < 0) return false;
                    }
                }
                return !inQuotes && braces == 0 && brackets == 0;
            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }
}