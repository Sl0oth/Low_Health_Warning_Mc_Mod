package slooth.lowhealth.forge;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import slooth.lowhealth.SoundNames;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import slooth.lowhealth.ConfigurationView;
import slooth.lowhealth.WarningConfig;

final class SoundPickerScreen extends GuiScreen implements ConfigurationView {
    private final GuiScreen parent;
    private final UiStyle.Help help = new UiStyle.Help();
    private final WarningConfig draft;
    private List<String> all, filtered;
    private String selected, query = "";
    private int offset, rows, left, panelWidth, listTop, listBottom, barX;
    private boolean draggingBar;
    private GuiTextField search;
    private GuiButton play, use;
    private GuiButton[] entries;

    SoundPickerScreen(GuiScreen parent, WarningConfig draft) {
        this.parent = parent; this.draft = draft; selected = draft.soundId;
    }
    public void initGui() {
        LowHealthForge.stopSound();
        Keyboard.enableRepeatEvents(true);
        all = LowHealthForge.availableSounds();
        buttonList.clear();
        panelWidth=Math.min(540,width-24);left=(width-panelWidth)/2;
        listTop=64;rows=Math.max(1,(height-136)/20);listBottom=listTop+rows*20;barX=left+panelWidth-18;
        search = new GuiTextField(100,fontRendererObj,left+12,38,panelWidth-24,20);
        search.setMaxStringLength(256); search.setText(query);
        entries = new GuiButton[rows];
        for(int i=0;i<rows;i++) {
            entries[i] = new GuiButton(100+i,left+12,listTop+i*20,panelWidth-38,20,"") {
                @Override public void drawButton(net.minecraft.client.Minecraft client,int x,int y) {
                    if(!visible)return;
                    boolean chosen=filtered.get(offset+id-100).equals(selected);
                    boolean hover=x>=xPosition&&x<xPosition+width&&y>=yPosition&&y<yPosition+height;
                    int color=chosen?0xFF23475F:hover?0xFF333D48:(offset+id-100)%2==0?0xFF20242B:0xFF1B1F25;
                    drawRect(xPosition,yPosition,xPosition+width,yPosition+height,color);
                    if(chosen)drawRect(xPosition,yPosition,xPosition+2,yPosition+height,0xFF66C7FF);
                    drawString(fontRendererObj,fontRendererObj.trimStringToWidth(displayString,width-16),xPosition+8,yPosition+6,chosen?0xBFE8FF:0xE1E5EA);
                }
            };
            buttonList.add(entries[i]);
        }
        int gap=6,bw=(panelWidth-24-3*gap)/4;
        add(3,left+12,height-40,bw,"Cancel");
        play=add(1,left+12+bw+gap,height-40,bw,"Play");
        add(4,left+12+2*(bw+gap),height-40,bw,"Stop");
        use=add(5,left+12+3*(bw+gap),height-40,bw,"Use sound");
        filter();
    }
    private GuiButton add(int id,int x,int y,int w,String label) {
        GuiButton button=new GuiButton(id,x,y,w,20,label);buttonList.add(button);return button;
    }
    private void filter() {
        filtered=new ArrayList<>();
        for(String id:all) if(SoundNames.matches(id,query)) filtered.add(id);
        refresh();
    }
    private void refresh() {
        offset=Math.max(0,Math.min(offset,maxOffset()));
        for(int i=0;i<rows;i++) {
            int index=offset+i;
            entries[i].visible=index<filtered.size();
            if(entries[i].visible) {
                String id=filtered.get(index);
                entries[i].displayString=SoundNames.display(id);
            }
        }
        play.enabled=use.enabled=all.contains(selected);
    }
    protected void actionPerformed(GuiButton button) {
        if(button.id>=100) {selected=filtered.get(offset+button.id-100);LowHealthForge.stopSound();refresh();return;}
        switch(button.id) {
            case 1:WarningConfig preview=draft.copy();preview.soundId=selected;LowHealthForge.playSound(preview);break;
            case 3:mc.displayGuiScreen(parent);break;
            case 4:LowHealthForge.stopSound();break;
            case 5:draft.soundId=selected;mc.displayGuiScreen(parent);break;
        }
    }
    protected void keyTyped(char c,int key) throws IOException {
        if(key==1) {mc.displayGuiScreen(parent);return;}
        if(search.textboxKeyTyped(c,key)) {query=search.getText();offset=0;filter();}
        else super.keyTyped(c,key);
    }
    private int maxOffset(){return Math.max(0,filtered.size()-rows);}
    private int thumbHeight(){return Math.min(listBottom-listTop,Math.max(18,(listBottom-listTop)*rows/Math.max(rows,filtered.size())));}
    private int thumbTop(){return listTop+(int)Math.round((listBottom-listTop-thumbHeight())*offset/(double)Math.max(1,maxOffset()));}
    private void dragBar(double y){offset=(int)Math.round((y-listTop-thumbHeight()/2.0)/Math.max(1,listBottom-listTop-thumbHeight())*maxOffset());refresh();}
    boolean scroll(double x,double y,int amount){
        if(x<left||x>left+panelWidth||y<listTop||y>listBottom)return false;
        offset-=Integer.signum(amount)*3;refresh();return true;
    }
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel=org.lwjgl.input.Mouse.getEventDWheel();
        if(wheel!=0)scroll(org.lwjgl.input.Mouse.getEventX()*width/(double)mc.displayWidth,height-org.lwjgl.input.Mouse.getEventY()*height/(double)mc.displayHeight-1,wheel);
    }
    protected void mouseClicked(int x,int y,int button) throws IOException {
        if(button==0&&x>=barX-3&&x<=barX+9&&y>=listTop&&y<=listBottom){draggingBar=true;dragBar(y);return;}
        super.mouseClicked(x,y,button);search.mouseClicked(x,y,button);
    }
    protected void mouseClickMove(int x,int y,int button,long elapsed){if(draggingBar)dragBar(y);else super.mouseClickMove(x,y,button,elapsed);}
    protected void mouseReleased(int x,int y,int button){draggingBar=false;super.mouseReleased(x,y,button);}
    public void updateScreen() {search.updateCursorCounter();}
    public void onGuiClosed() {Keyboard.enableRepeatEvents(false);LowHealthForge.stopSound();}
    public void drawScreen(int x,int y,float delta) {
        drawDefaultBackground();
        drawRect(left,12,left+panelWidth,height-12,0xF21A1D22);
        drawRect(left,12,left+panelWidth,14,0xFF55B8F2);
        drawRect(left+10,listTop-2,left+panelWidth-10,listBottom+2,0xFF101216);
        drawString(fontRendererObj,"Choose warning sound",left+12,22,0xFFFFFF);
        String count=filtered.size()+" sounds";
        drawString(fontRendererObj,count,left+panelWidth-12-fontRendererObj.getStringWidth(count),22,0x9BA8B5);
        search.drawTextBox();
        if(query.isEmpty()&&!search.isFocused()) drawString(fontRendererObj,"Search sounds",left+16,44,0x777777);
        if(filtered.isEmpty()) drawCenteredString(fontRendererObj,"No matching sounds",width/2,listTop+12,0xAAAAAA);
        drawRect(barX,listTop,barX+6,listBottom,0xFF292F38);
        if(maxOffset()>0)drawRect(barX,thumbTop(),barX+6,thumbTop()+thumbHeight(),draggingBar?0xFF8AD2FF:0xFF698394);
        drawString(fontRendererObj,fontRendererObj.trimStringToWidth("Selected: "+SoundNames.display(selected),panelWidth-24),left+12,height-58,all.contains(selected)?0xBFE8FF:0xFFAA55);
        super.drawScreen(x,y,delta);
        for(GuiButton button:buttonList)if(button.id<100)UiStyle.button(button,x,y,button==use);
        Object target=null;String key=null;
        for(GuiButton button:buttonList)if(UiStyle.hovered(button,x,y)){
            target=button;key=button.id>=100?"sound_row":button.id==1?"play":button.id==3?"cancel":button.id==4?"stop":"use";break;
        }
        if(x>=left+12&&x<left+panelWidth-12&&y>=38&&y<58){target=search;key="search";}
        if(x>=barX-3&&x<=barX+9&&y>=listTop&&y<=listBottom){target=this;key="scroll";}
        help.draw(target,key,x,y,width,height);
    }
}
