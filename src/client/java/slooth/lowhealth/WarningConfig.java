package slooth.lowhealth;

public final class WarningConfig {
    public boolean warningEnabled = true;
    public int warningThreshold = 8;
    public int displayMode = 0;
    public int titleSizePercent = 100;
    public String warningMessage = "\u00a7cLow Health!";
    public boolean soundEnabled = false;
    public String soundId = "minecraft:block.note_block.pling";
    public float soundVolume = 0.5f;
    public int soundIntervalSeconds = 3;
    public boolean includeAbsorption = false;
    public boolean warnInCreative = false;
    public boolean scaleWithMaxHealth = false;

    // The original title was drawn at twice the normal GUI text size.
    public float titleScale() {
        return 2.0f * titleSizePercent / 100.0f;
    }

    public double titleSliderPosition() {
        return (titleSizePercent - 50.0) / 250.0;
    }

    public void setTitleSliderPosition(double position) {
        titleSizePercent = 50 + 10 * (int)Math.round(Math.max(0.0, Math.min(1.0, position)) * 25);
    }

    public WarningConfig normalized() {
        setTitleSliderPosition(titleSliderPosition());
        this.warningThreshold = this.warningThreshold < 1 ? 8 : Math.min(this.warningThreshold, 40);
        if (this.displayMode < 0 || this.displayMode > 2) {
            this.displayMode = 0;
        }
        if (this.warningMessage == null || this.warningMessage.isBlank()) {
            this.warningMessage = "\u00a7cLow Health!";
        }
        this.warningMessage = this.warningMessage.replace('\n', ' ').replace('\r', ' ');
        if (this.warningMessage.length() > 120) {
            this.warningMessage = this.warningMessage.substring(0, 120);
        }
        if (soundId == null || !soundId.matches("[a-z0-9_.-]+:[a-z0-9/._-]+") || soundId.length() > 256) soundId = "minecraft:block.note_block.pling";
        this.soundVolume = Float.isFinite(this.soundVolume) ? Math.max(0.0f, Math.min(this.soundVolume, 1.0f)) : 0.5f;
        this.soundIntervalSeconds = Math.max(1, Math.min(this.soundIntervalSeconds, 10));
        return this;
    }

    public WarningConfig copy() {
        WarningConfig c = new WarningConfig();
        c.warningEnabled = this.warningEnabled;
        c.warningThreshold = this.warningThreshold;
        c.displayMode = this.displayMode;
        c.titleSizePercent = this.titleSizePercent;
        c.warningMessage = this.warningMessage;
        c.soundEnabled = this.soundEnabled;
        c.soundId = this.soundId;
        c.soundVolume = this.soundVolume;
        c.soundIntervalSeconds = this.soundIntervalSeconds;
        c.includeAbsorption = this.includeAbsorption;
        c.warnInCreative = this.warnInCreative;
        c.scaleWithMaxHealth = this.scaleWithMaxHealth;
        return c;
    }
}

