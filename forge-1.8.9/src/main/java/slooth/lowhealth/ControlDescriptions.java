package slooth.lowhealth;

/** Shared help text for the Fabric and Forge interfaces. */
public final class ControlDescriptions {
    private ControlDescriptions() {}
    public static String get(String key) {
        switch(key) {
            case "message": return "Text shown when your health is low. Use & or § color codes, such as &c for red. Maximum 120 characters.";
            case "enabled": return "Turn the low-health warning on or off. Your other settings are kept.";
            case "mode": return "Overlay shows the warning above your hotbar. Title shows it in the center. Both shows it in both places.";
            case "title_size": return "Resize the center warning in Title or Both mode. 100% is the original size. Long messages shrink to fit. The overlay stays the same size.";
            case "threshold": return "Warn when your health is at or below this many hearts. One heart equals two health points.";
            case "scale": return "Treat the threshold as a percentage of your maximum health instead of a fixed number of hearts. Useful when your maximum health changes, such as on lifesteal servers.";
            case "absorption": return "Include yellow absorption hearts when checking your health. Extra hearts can keep the warning from appearing.";
            case "sound": return "Play your chosen sound while the low-health warning is active.";
            case "volume": return "How loud the warning sound plays. Minecraft's Master Volume also affects it.";
            case "interval": return "How often the warning sound repeats while your health stays low.";
            case "creative": return "Allow low-health warnings in Creative mode. Spectator mode never shows warnings.";
            case "preview": return "Preview your unsaved message, display mode, and sound without changing your health or saving settings.";
            case "reset": return "Restore default values in this draft. Choose Done to save them, or Cancel to keep your previous settings.";
            case "choose_sound": return "Browse and search Minecraft sounds, including sounds added by resource packs and mods.";
            case "cancel": return "Discard changes made on this screen and return.";
            case "done": return "Save all your changes and use them for future low-health warnings.";
            case "search": return "Filter sounds by their readable name. Sound IDs also work. Clear this box to show all sounds.";
            case "play": return "Listen to the selected sound at your configured volume. This works even when warning sounds are turned off.";
            case "stop": return "Stop the sound preview.";
            case "use": return "Use this sound in your settings draft. Choose Done on the settings screen to save it.";
            case "back": return "Return to settings with your unsaved changes intact.";
            case "sound_row": return "Select this sound, then choose Play to hear it or Use sound to keep it in your draft.";
            case "scroll": return "Drag this bar to browse the sound list. You can also scroll with your mouse wheel.";
            default: return null;
        }
    }
}
