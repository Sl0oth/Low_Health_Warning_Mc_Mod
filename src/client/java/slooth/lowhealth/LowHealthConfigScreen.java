package slooth.lowhealth;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Draft settings match the published mod: Done saves, Cancel/Escape discard. */
public class LowHealthConfigScreen extends Screen implements ConfigurationView {
    private final Screen parent;
    private final UiStyle.Help help = new UiStyle.Help();
    private WarningConfig draft = LowHealthWarningClient.getConfig();
    private boolean saveFailed;
    private int top, left, panelWidth, columnWidth;
    private Button done;
    private final java.util.Map<AbstractSliderButton,java.util.function.DoubleSupplier> sliders = new java.util.LinkedHashMap<>();

    public LowHealthConfigScreen(Screen parent) {
        super(Component.translatable("screen.lowhelthwarning.title"));
        this.parent = parent;
    }
    private static Component label(String key, Object... args) {
        return Component.translatable("option.lowhelthwarning." + key, args);
    }
    private static Component onOff(boolean on) { return Component.translatable(on ? "options.on" : "options.off"); }

    @Override
    protected void init() {
        LowHealthWarningClient.stopSound();
        top = Math.max(4, (height - 232) / 2);
        panelWidth = Math.min(540,width-24);
        left = (width-panelWidth)/2+12;
        columnWidth = (panelWidth-30)/2;
        sliders.clear();
        addRenderableOnly((context,mx,my,delta) -> UiStyle.panel(context,left-12,top,panelWidth,232));
        var message = new EditBox(font, left, top + 33, panelWidth-24, 18, label("message"));
        message.setMaxLength(120);
        message.setValue(draft.warningMessage);
        message.setResponder(text -> draft.warningMessage = text);
        addRenderableWidget(message);
        int y = top + 55;
        button(left, y, () -> label("enabled", onOff(draft.warningEnabled)), () -> draft.warningEnabled = !draft.warningEnabled);
        button(left + columnWidth + 6, y, () -> label("mode", label("mode." + draft.displayMode)), () -> draft.displayMode = (draft.displayMode + 1) % 3);
        y += 21;
        slider(left, y, panelWidth - 24, draft.titleSliderPosition(), draft::setTitleSliderPosition,
                draft::titleSliderPosition, () -> label("title_size", draft.titleSizePercent));
        y += 21;
        slider(left, y, columnWidth, (draft.warningThreshold - 1) / 39.0, value -> draft.warningThreshold = 1 + (int)Math.round(value * 39), () -> (draft.warningThreshold-1)/39.0,
                () -> draft.scaleWithMaxHealth ? label("threshold_percent", draft.warningThreshold * 5) : label("threshold", draft.warningThreshold / 2.0));
        // Rebuild so the threshold slider switches between hearts and percent.
        button(left + columnWidth + 6, y, () -> label("scale", onOff(draft.scaleWithMaxHealth)), () -> { draft.scaleWithMaxHealth = !draft.scaleWithMaxHealth; clearWidgets(); init(); });
        y += 21;
        button(left, y, () -> label("absorption", onOff(draft.includeAbsorption)), () -> draft.includeAbsorption = !draft.includeAbsorption);
        button(left + columnWidth + 6, y, () -> label("creative", onOff(draft.warnInCreative)), () -> draft.warnInCreative = !draft.warnInCreative);
        y += 21;
        button(left, y, () -> label("sound", onOff(draft.soundEnabled)), () -> draft.soundEnabled = !draft.soundEnabled);
        slider(left + columnWidth + 6, y, columnWidth, draft.soundVolume, value -> draft.soundVolume = value.floatValue(), () -> draft.soundVolume, () -> label("volume", Math.round(draft.soundVolume * 100)));
        y += 21;
        button(left, y, () -> label("interval", draft.soundIntervalSeconds), () -> draft.soundIntervalSeconds = draft.soundIntervalSeconds % 10 + 1);
        button(left + columnWidth + 6, y, () -> label("choose_sound"), () -> ModernCompat.setScreen(minecraft, new SoundPickerScreen(this, draft)));
        y += 21;
        button(left, y, () -> label("preview"), () -> ModernCompat.setScreen(minecraft, new LowHealthPreviewScreen(this, draft)));
        button(left + columnWidth + 6, y, () -> label("reset"), () -> { draft = new WarningConfig(); clearWidgets(); init(); });
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose()).bounds(left, y + 25, columnWidth, 20).build());
        done = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            if (LowHealthWarningClient.saveConfig(draft)) onClose(); else saveFailed = true;
        }).bounds(left + columnWidth + 6, y + 25, columnWidth, 20).build());
    }
    private void button(int x, int y, Supplier<Component> text, Runnable action) {
        addRenderableWidget(Button.builder(text.get(), b -> { action.run(); b.setMessage(text.get()); }).bounds(x,y,columnWidth,20).build());
    }
    private void slider(int x, int y, int width, double initial, Consumer<Double> change, java.util.function.DoubleSupplier current, Supplier<Component> text) {
        var slider = addRenderableWidget(new AbstractSliderButton(x,y,width,20,text.get(),initial) {
            @Override protected void updateMessage() { setMessage(text.get()); }
            @Override protected void applyValue() { change.accept(value); updateMessage(); }
        });
        sliders.put(slider,current);
    }
    @Override public void onClose() { ModernCompat.setScreen(minecraft, parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        UiStyle.buttons(context,children(),mouseX,mouseY,done);
        for(var entry:sliders.entrySet()) {
            var slider=entry.getKey();
            UiStyle.control(context,slider,mouseX,mouseY,false);
            int x=slider.getX()+2, y=slider.getY()+slider.getHeight()-3;
            int end=x+(int)Math.round((slider.getWidth()-4)*entry.getValue().getAsDouble());
            context.fill(x,y,slider.getX()+slider.getWidth()-2,y+2,0xFF17212A);
            context.fill(x,y,end,y+2,0xFF66C7FF);
        }
        context.text(font,saveFailed?label("save_failed"):title,left,top+8,saveFailed?0xFFFF7777:0xFFFFFFFF);
        context.text(font,label("message"),left,top+21,0xFF9BA8B5);
        help.draw(context,children(),mouseX,mouseY,width,height,false);
    }
}
