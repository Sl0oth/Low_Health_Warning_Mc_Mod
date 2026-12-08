package slooth.lowhealth.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

final class UiStyle {
    static void panel(int x,int y,int width,int height) {
        Gui.drawRect(x,y,x+width,y+height,0xF21A1D22);
        Gui.drawRect(x,y,x+width,y+2,0xFF55B8F2);
    }
    static void button(GuiButton button,int mouseX,int mouseY,boolean primary) {
        if(!button.visible)return;
        boolean hover=mouseX>=button.xPosition&&mouseX<button.xPosition+button.width&&mouseY>=button.yPosition&&mouseY<button.yPosition+button.height;
        int color=!button.enabled?0xFF22262C:primary?0xFF23475F:hover?0xFF394754:0xFF2B333D;
        Gui.drawRect(button.xPosition,button.yPosition,button.xPosition+button.width,button.yPosition+button.height,color);
        Gui.drawRect(button.xPosition,button.yPosition+button.height-1,button.xPosition+button.width,button.yPosition+button.height,primary?0xFF66C7FF:0xFF4B5B69);
        net.minecraft.client.gui.FontRenderer font=Minecraft.getMinecraft().fontRendererObj;
        String label=font.trimStringToWidth(button.displayString,button.width-10);
        font.drawStringWithShadow(label,button.xPosition+(button.width-font.getStringWidth(label))/2,button.yPosition+6,!button.enabled?0x75818B:primary?0xBFE8FF:0xE1E5EA);
    }
    static boolean hovered(GuiButton button,int x,int y) {
        return button.visible&&x>=button.xPosition&&x<button.xPosition+button.width&&y>=button.yPosition&&y<button.yPosition+button.height;
    }
    static final class Help {
        private Object hovered;
        private long since;
        void draw(Object target,String key,int mouseX,int mouseY,int width,int height) {
            if(target!=hovered){hovered=target;since=System.nanoTime();}
            String description=key==null?null:slooth.lowhealth.ControlDescriptions.get(key);
            if(target==null||description==null||System.nanoTime()-since<350_000_000L)return;
            net.minecraft.client.gui.FontRenderer font=Minecraft.getMinecraft().fontRendererObj;
            java.util.List<String> lines=font.listFormattedStringToWidth(description,Math.min(250,width-24));
            int boxWidth=0;
            for(String line:lines)boxWidth=Math.max(boxWidth,font.getStringWidth(line));
            boxWidth+=12;
            int boxHeight=lines.size()*(font.FONT_HEIGHT+2)+10;
            int x=Math.max(4,Math.min(mouseX+12,width-boxWidth-4)),y=mouseY+16;
            if(y+boxHeight>height-4)y=mouseY-boxHeight-10;
            y=Math.max(4,Math.min(y,height-boxHeight-4));
            Gui.drawRect(x-1,y-1,x+boxWidth+1,y+boxHeight+1,0xFF54758C);
            Gui.drawRect(x,y,x+boxWidth,y+boxHeight,0xFF151B22);
            for(String line:lines){font.drawStringWithShadow(line,x+6,y+5,0xE1EAF2);y+=font.FONT_HEIGHT+2;}
        }
    }

}
