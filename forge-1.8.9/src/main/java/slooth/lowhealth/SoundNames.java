package slooth.lowhealth;

import java.util.Locale;

/** Keep identifiers for storage; use readable names in the picker. */
public final class SoundNames {
    private SoundNames() {}

    public static String display(String id) {
        int colon = id.indexOf(':');
        String namespace = colon < 0 ? "minecraft" : id.substring(0, colon);
        String path = colon < 0 ? id : id.substring(colon + 1);
        String category = path.contains(".") ? path.substring(0, path.indexOf('.')) : "";
        if (category.matches("block|entity|item|ambient|music|ui|event|weather")) {
            path = path.substring(category.length() + 1);
        }
        String words = path.replace('_', ' ').replace('.', ' ').replace('/', ' ').trim();
        StringBuilder name = new StringBuilder();
        for (String word : words.split(" +")) {
            if (word.isEmpty()) continue;
            if (name.length() > 0) name.append(' ');
            name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        if (category.equals("ambient")) name.append(" Ambience");
        if (category.equals("music")) name.append(" Music");
        if (name.length() == 0) name.append("Unnamed Sound");
        if (!namespace.equals("minecraft")) name.append(" (").append(namespace.replace('_', ' ')).append(')');
        return name.toString();
    }

    public static boolean matches(String id, String query) {
        String needle = query.toLowerCase(Locale.ROOT).trim();
        return display(id).toLowerCase(Locale.ROOT).contains(needle)
                || id.toLowerCase(Locale.ROOT).contains(needle.replace(' ', '_'));
    }
}
