package slooth.lowhealth;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Selection is local until Use sound; the parent still owns Done/Cancel. */
public final class SoundPickerScreen extends Screen implements ConfigurationView {
    private final Screen parent;
    private final UiStyle.Help help = new UiStyle.Help();
    private final WarningConfig draft;
    private List<String> all;
    private List<String> filtered;
    private String query = "";
    private String selected;
    private int offset;
    private int left, panelWidth, listTop, listBottom, barX;
    private boolean draggingBar;
    private int rows;
    private Button[] entries;
    private Button play, use;

    public SoundPickerScreen(Screen parent, WarningConfig draft) {
        super(text("title"));
        this.parent = parent;
        this.draft = draft;
        this.selected = draft.soundId;
    }
    private static Component text(String key, Object... args) {
        return Component.translatable("lowhealth.sound." + key, args);
    }
    @Override protected void init() {
        LowHealthWarningClient.stopSound();
        all = LowHealthWarningClient.availableSounds();
        panelWidth = Math.min(540, width - 24);
        left = (width - panelWidth) / 2;
        listTop = 64;
        rows = Math.max(1, (height - 136) / 20);
        listBottom = listTop + rows * 20;
        barX = left + panelWidth - 18;
        addRenderableOnly((context, mx, my, delta) -> {
            context.fill(left, 12, left + panelWidth, height - 12, 0xF21A1D22);
            context.fill(left, 12, left + panelWidth, 14, 0xFF55B8F2);
            context.fill(left + 10, listTop - 2, left + panelWidth - 10, listBottom + 2, 0xFF101216);
        });
        var search = new EditBox(font, left + 12, 38, panelWidth - 24, 20, text("search"));
        search.setHint(text("search"));
        search.setMaxLength(256);
        search.setValue(query);
        addRenderableWidget(search);
        entries = new Button[rows];
        for (int i = 0; i < rows; i++) {
            final int row = i;
            entries[i] = addWidget(Button.builder(Component.empty(), b -> {
                selected = filtered.get(offset+row); LowHealthWarningClient.stopSound(); refresh();
            }).bounds(left+12,listTop+i*20,panelWidth-38,20).build());
        }
        int gap = 6, buttonWidth = (panelWidth - 24 - 3 * gap) / 4;
        addRenderableWidget(Button.builder(text("cancel"), b -> onClose()).bounds(left+12,height-40,buttonWidth,20).build());
        play = addRenderableWidget(Button.builder(text("play"), b -> {
            var preview = draft.copy(); preview.soundId = selected;
            LowHealthWarningClient.playSound(preview);
        }).bounds(left+12+buttonWidth+gap,height-40,buttonWidth,20).build());
        addRenderableWidget(Button.builder(text("stop"), b -> LowHealthWarningClient.stopSound()).bounds(left+12+2*(buttonWidth+gap),height-40,buttonWidth,20).build());
        use = addRenderableWidget(Button.builder(text("use"), b -> { draft.soundId = selected; onClose(); }).bounds(left+12+3*(buttonWidth+gap),height-40,buttonWidth,20).build());
        search.setResponder(value -> { query = value; offset = 0; filter(); });
        filter();
    }
    private void filter() {
        filtered = all.stream().filter(id -> SoundNames.matches(id, query)).toList();
        refresh();
    }
    private void refresh() {
        offset = Math.max(0, Math.min(offset, maxOffset()));
        for (int i=0; i<rows; i++) {
            int index = offset+i;
            entries[i].visible = index < filtered.size();
            if (entries[i].visible) {
                String id = filtered.get(index);
                entries[i].setMessage(Component.literal(SoundNames.display(id)));
            }
        }
        play.active = use.active = all.contains(selected);
    }
    private int maxOffset() { return Math.max(0, filtered.size() - rows); }
    private int thumbHeight() { return Math.min(listBottom-listTop, Math.max(18, (listBottom-listTop)*rows/Math.max(rows,filtered.size()))); }
    private int thumbTop() { return listTop + (int)Math.round((listBottom-listTop-thumbHeight()) * offset / (double)Math.max(1,maxOffset())); }
    private void dragBar(double y) {
        offset = (int)Math.round((y-listTop-thumbHeight()/2.0) / Math.max(1,listBottom-listTop-thumbHeight()) * maxOffset());
        refresh();
    }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (x >= left && x <= left+panelWidth && y >= listTop && y <= listBottom) {
            offset -= (int)Math.signum(vertical) * 3; refresh(); return true;
        }
        return false;
    }
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && event.x() >= barX-3 && event.x() <= barX+9 && event.y() >= listTop && event.y() <= listBottom) {
            draggingBar = true; dragBar(event.y()); return true;
        }
        return super.mouseClicked(event,doubleClick);
    }
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        if (draggingBar) { dragBar(event.y()); return true; }
        return super.mouseDragged(event,dx,dy);
    }
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        if (draggingBar) { draggingBar = false; return true; }
        return super.mouseReleased(event);
    }
    @Override public void removed() { LowHealthWarningClient.stopSound(); }
    @Override public void onClose() { ModernCompat.setScreen(minecraft, parent); }
    @Override public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        for (int row=0; row<rows; row++) {
            Button entry = entries[row];
            if (!entry.visible) continue;
            boolean chosen = filtered.get(offset+row).equals(selected);
            boolean hover = mouseX>=entry.getX() && mouseX<entry.getX()+entry.getWidth() && mouseY>=entry.getY() && mouseY<entry.getY()+entry.getHeight();
            int color = chosen ? 0xFF23475F : hover || entry.isFocused() ? 0xFF333D48 : (offset+row)%2==0 ? 0xFF20242B : 0xFF1B1F25;
            context.fill(entry.getX(),entry.getY(),entry.getX()+entry.getWidth(),entry.getY()+entry.getHeight(),color);
            if(chosen) context.fill(entry.getX(),entry.getY(),entry.getX()+2,entry.getY()+entry.getHeight(),0xFF66C7FF);
            context.text(font,Component.literal(font.plainSubstrByWidth(entry.getMessage().getString(),entry.getWidth()-16)),entry.getX()+8,entry.getY()+6,chosen?0xFFBFE8FF:0xFFE1E5EA);
        }
        context.text(font,title,left+12,22,0xFFFFFFFF);
        Component count = text("count",filtered.size());
        context.text(font,count,left+panelWidth-12-font.width(count),22,0xFF9BA8B5);
        if(filtered.isEmpty()) context.centeredText(font,text("empty"),width/2,listTop+12,0xFFAAAAAA);
        UiStyle.buttons(context,java.util.List.of(play,use),mouseX,mouseY,use);
        for(var child:children()) if(child instanceof Button button && button.getY()==height-40 && button!=play && button!=use) UiStyle.control(context,button,mouseX,mouseY,false);
        context.fill(barX,listTop,barX+6,listBottom,0xFF292F38);
        if(maxOffset()>0) context.fill(barX,thumbTop(),barX+6,thumbTop()+thumbHeight(),draggingBar?0xFF8AD2FF:0xFF698394);
        context.text(font,Component.literal(font.plainSubstrByWidth(text("selected",SoundNames.display(selected)).getString(),panelWidth-24)),left+12,height-58,all.contains(selected)?0xFFBFE8FF:0xFFFFAA55);
        if(mouseX>=barX-3&&mouseX<=barX+9&&mouseY>=listTop&&mouseY<=listBottom)
            help.draw(context,this,UiStyle.Help.helpText("scroll"),mouseX,mouseY,width,height);
        else help.draw(context,children(),mouseX,mouseY,width,height,true);
    }
}
