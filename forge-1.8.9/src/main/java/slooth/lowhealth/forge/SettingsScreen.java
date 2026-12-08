package slooth.lowhealth.forge;

import java.io.IOException;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import slooth.lowhealth.ConfigurationView;
import slooth.lowhealth.WarningConfig;
import slooth.lowhealth.forge.LowHealthForge;

class SettingsScreen
extends GuiScreen
implements ConfigurationView {
    private final LowHealthForge mod;
    private final UiStyle.Help help = new UiStyle.Help();
    private final GuiScreen parent;
    private WarningConfig draft;
    private GuiTextField message;
    private GuiButton titleSize;
    private boolean draggingTitleSize;
    private String error;
    private int left;
    private int top, panelWidth, columnWidth;

    SettingsScreen(LowHealthForge mod, GuiScreen parent) {
        this.mod = mod;
        this.parent = parent;
        this.draft = mod.draft();
    }

    public void initGui() {
        LowHealthForge.stopSound();
        Keyboard.enableRepeatEvents((boolean)true);
        this.panelWidth = Math.min(540,width-24);
        this.left = (width-panelWidth)/2+12;
        this.columnWidth = (panelWidth-30)/2;
        this.top = Math.max(4, (height - 232) / 2) + 24;
        draggingTitleSize = false;
        this.buttonList.clear();
        this.message = new GuiTextField(20, this.fontRendererObj, this.left + 2, this.top + 2, panelWidth-28, 18);
        this.message.setMaxStringLength(120);
        this.message.setText(this.draft.warningMessage);
        addRow(24, 0, 1);
        titleSize = new GuiButton(16, left, top + 44, panelWidth - 24, 20, "");
        this.buttonList.add(titleSize);
        addRow(64, 2, 3);
        addRow(84, 4, 5);
        addRow(104, 6, 7);
        addRow(124, 8, 9);
        addRow(144, 10, 11);
        addRow(164, 15, 14);
        addRow(188, 13, 12);
        this.labels();
    }

    private void addRow(int y, int leftId, int rightId) {
        buttonList.add(new GuiButton(leftId, left, top + y, columnWidth, 20, ""));
        buttonList.add(new GuiButton(rightId, left + columnWidth + 6, top + y, columnWidth, 20, ""));
    }

    private static String on(boolean value) {
        return value ? "On" : "Off";
    }

    private void labels() {
        boolean scaled = this.draft.scaleWithMaxHealth;
        String hearts = scaled ? this.draft.warningThreshold * 5 + "%" : String.format(Locale.ROOT, "%.1f", Float.valueOf((float)this.draft.warningThreshold / 2.0f));
        String step = scaled ? "5%" : "Half heart";
        String[] labels = new String[]{"Warning: " + SettingsScreen.on(this.draft.warningEnabled), "Display: " + (new String[]{"Overlay", "Title", "Both"})[this.draft.displayMode], "- " + step + " (" + hearts + ")", "+ " + step + " (" + hearts + ")", "Sound: " + SettingsScreen.on(this.draft.soundEnabled), "Volume: " + Math.round(this.draft.soundVolume * 100.0f) + "%", "Repeat: " + this.draft.soundIntervalSeconds + "s", "Count absorption: " + SettingsScreen.on(this.draft.includeAbsorption), "Creative: " + SettingsScreen.on(this.draft.warnInCreative), "Preview", "Reset defaults", "Sound test", "Done", "Cancel", "Choose warning sound…", "% of max health: " + SettingsScreen.on(scaled)};
        for (GuiButton button : this.buttonList) {
            button.displayString = button == titleSize ? "Title size: " + draft.titleSizePercent + "%" : labels[button.id];
        }
    }

    protected void actionPerformed(GuiButton button) {
        this.draft.warningMessage = this.message.getText();
        switch (button.id) {
            case 0: {
                this.draft.warningEnabled = !this.draft.warningEnabled;
                break;
            }
            case 1: {
                this.draft.displayMode = (this.draft.displayMode + 1) % 3;
                break;
            }
            case 2: {
                this.draft.warningThreshold = Math.max(1, this.draft.warningThreshold - 1);
                break;
            }
            case 3: {
                this.draft.warningThreshold = Math.min(40, this.draft.warningThreshold + 1);
                break;
            }
            case 4: {
                this.draft.soundEnabled = !this.draft.soundEnabled;
                break;
            }
            case 5: {
                this.draft.soundVolume = (float)((Math.round(this.draft.soundVolume * 10.0f) + 1) % 11) / 10.0f;
                break;
            }
            case 6: {
                this.draft.soundIntervalSeconds = this.draft.soundIntervalSeconds % 10 + 1;
                break;
            }
            case 7: {
                this.draft.includeAbsorption = !this.draft.includeAbsorption;
                break;
            }
            case 8: {
                this.draft.warnInCreative = !this.draft.warnInCreative;
                break;
            }
            case 9: {
                this.mc.displayGuiScreen((GuiScreen)new Preview(this, this.draft.copy().normalized()));
                return;
            }
            case 10: {
                this.draft = new WarningConfig();
                this.message.setText(this.draft.warningMessage);
                break;
            }
            case 11: {
                LowHealthForge.playSound(this.draft);
                break;
            }
            case 12: {
                if (this.mod.save(this.draft)) {
                    this.mc.displayGuiScreen(this.parent);
                } else {
                    this.error = "Save failed. Check the game log; edits are still here.";
                }
                return;
            }
            case 15: {
                this.draft.scaleWithMaxHealth = !this.draft.scaleWithMaxHealth;
                break;
            }
            case 14: {
                this.mc.displayGuiScreen(new SoundPickerScreen(this, this.draft));
                return;
            }
            case 13: {
                this.mc.displayGuiScreen(this.parent);
                return;
            }
        }
        this.labels();
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        UiStyle.panel(left-12,top-24,panelWidth,232);
        this.drawString(fontRendererObj,error==null?"Low Health Warning":error,left,top-19,error==null?0xFFFFFF:0xFF7777);
        this.drawString(fontRendererObj,"Warning message",left,top-9,0x9BA8B5);
        this.message.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
        for(GuiButton button:buttonList)UiStyle.button(button,mouseX,mouseY,button.id==12);
        int x = titleSize.xPosition + 2, y = titleSize.yPosition + titleSize.height - 3;
        int track = titleSize.width - 4;
        drawRect(x, y, x + track, y + 2, 0xFF17212A);
        drawRect(x, y, x + (int)Math.round(track * draft.titleSliderPosition()), y + 2, 0xFF66C7FF);
        Object target=null;String key=null;
        String[] descriptions={"enabled","mode","threshold","threshold","sound","volume","interval","absorption","creative","preview","reset","play","done","cancel","choose_sound","scale","title_size"};
        for(GuiButton button:buttonList)if(UiStyle.hovered(button,mouseX,mouseY)){target=button;key=descriptions[button.id];break;}
        if(mouseX>=left+2&&mouseX<left+panelWidth-26&&mouseY>=top+2&&mouseY<top+20){target=message;key="message";}
        help.draw(target,key,mouseX,mouseY,width,height);
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(this.parent);
            return;
        }
        if (this.message.textboxKeyTyped(typedChar, keyCode)) {
            this.draft.warningMessage = this.message.getText();
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }

    protected void mouseClicked(int x, int y, int button) throws IOException {
        draggingTitleSize = button == 0 && UiStyle.hovered(titleSize, x, y);
        if (draggingTitleSize) updateTitleSize(x);
        super.mouseClicked(x, y, button);
        this.message.mouseClicked(x, y, button);
    }

    private void updateTitleSize(int x) {
        draft.setTitleSliderPosition((x - titleSize.xPosition - 4.0) / (titleSize.width - 8));
        titleSize.displayString = "Title size: " + draft.titleSizePercent + "%";
    }

    @Override protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (draggingTitleSize && button == 0) updateTitleSize(x);
        else super.mouseClickMove(x, y, button, elapsed);
    }

    @Override protected void mouseReleased(int x, int y, int button) {
        if (button == 0) draggingTitleSize = false;
        super.mouseReleased(x, y, button);
    }

    public void updateScreen() {
        this.message.updateCursorCounter();
    }

    public void onGuiClosed() {
        Keyboard.enableRepeatEvents((boolean)false);
    }

    private static final class Preview
    extends GuiScreen
    implements ConfigurationView {
        private final SettingsScreen parent;
        private final UiStyle.Help help = new UiStyle.Help();
        private final WarningConfig config;
        private boolean played;

        Preview(SettingsScreen parent, WarningConfig config) {
            this.parent = parent;
            this.config = config;
        }

        public void initGui() {
            this.buttonList.clear();
            this.buttonList.add(new GuiButton(0, this.width / 2 - 75, this.height - 35, 150, 20, "Back to settings"));
            if (!this.played && this.config.soundEnabled) {
                LowHealthForge.playSound(this.config);
            }
            this.played = true;
        }

        public void onGuiClosed() { LowHealthForge.stopSound(); }

        public void drawScreen(int x, int y, float partialTicks) {
            this.drawDefaultBackground();
            UiStyle.panel(12,12,width-24,52);
            UiStyle.panel(12,height-42,width-24,34);
            this.drawCenteredString(this.fontRendererObj, "Warning preview", this.width / 2, 22, 0xFFFFFF);
            this.drawCenteredString(this.fontRendererObj, "Preview only. Your health and settings are unchanged.", width/2,38,0x9BA8B5);
            LowHealthForge.drawWarning(this.config, this.width, this.height);
            super.drawScreen(x, y, partialTicks);
            for(GuiButton button:buttonList)UiStyle.button(button,x,y,false);
            GuiButton back=buttonList.get(0);
            help.draw(UiStyle.hovered(back,x,y)?back:null,"back",x,y,width,height);
        }

        protected void actionPerformed(GuiButton button) {
            this.mc.displayGuiScreen((GuiScreen)this.parent);
        }

        protected void keyTyped(char c, int key) throws IOException {
            if (key == 1) {
                this.mc.displayGuiScreen((GuiScreen)this.parent);
            } else {
                super.keyTyped(c, key);
            }
        }
    }
}

