package slooth.lowhealth;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

/** Shared visual treatment; native widgets keep their input and narration. */
final class UiStyle {
    static void panel(GuiGraphicsExtractor context,int x,int y,int width,int height) {
        context.fill(x,y,x+width,y+height,0xF21A1D22);
        context.fill(x,y,x+width,y+2,0xFF55B8F2);
    }
    static void control(GuiGraphicsExtractor context,AbstractWidget widget,int mouseX,int mouseY,boolean primary) {
        if(!widget.visible)return;
        boolean hover=mouseX>=widget.getX()&&mouseX<widget.getX()+widget.getWidth()&&mouseY>=widget.getY()&&mouseY<widget.getY()+widget.getHeight();
        int color=!widget.active?0xFF22262C:primary?0xFF23475F:hover||widget.isFocused()?0xFF394754:0xFF2B333D;
        context.fill(widget.getX(),widget.getY(),widget.getX()+widget.getWidth(),widget.getY()+widget.getHeight(),color);
        context.fill(widget.getX(),widget.getY()+widget.getHeight()-1,widget.getX()+widget.getWidth(),widget.getY()+widget.getHeight(),primary?0xFF66C7FF:0xFF4B5B69);
        var font=Minecraft.getInstance().font;
        context.centeredText(font,Component.literal(font.plainSubstrByWidth(widget.getMessage().getString(),widget.getWidth()-10)),widget.getX()+widget.getWidth()/2,widget.getY()+6,!widget.active?0xFF75818B:primary?0xFFBFE8FF:0xFFE1E5EA);
    }
    static void buttons(GuiGraphicsExtractor context,Iterable<? extends GuiEventListener> children,int mouseX,int mouseY,Button primary) {
        for(var child:children)if(child instanceof Button button)control(context,button,mouseX,mouseY,button==primary);
    }
    static final class Help {
        private Object hovered;
        private long since;
        void draw(GuiGraphicsExtractor context,Iterable<? extends GuiEventListener> children,int mouseX,int mouseY,int width,int height,boolean soundRows) {
            Object target=null;Component description=null;
            for(var child:children) if(child instanceof AbstractWidget widget && widget.visible
                    && mouseX>=widget.getX() && mouseX<widget.getX()+widget.getWidth()
                    && mouseY>=widget.getY() && mouseY<widget.getY()+widget.getHeight()) {
                String key=null;
                if(widget.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents translated) {
                    String full=translated.getKey();
                    key=full.substring(full.lastIndexOf('.')+1);
                } else if(soundRows && widget instanceof Button) key="sound_row";
                description=key==null?null:helpText(key);
                if(description!=null)target=widget;
                break;
            }
            draw(context,target,description,mouseX,mouseY,width,height);
        }
        /** Translatable hover help, or null when the control has none. */
        static Component helpText(String key) {
            String full="help.lowhelthwarning."+key;
            return net.minecraft.locale.Language.getInstance().has(full)?Component.translatable(full):null;
        }
        void draw(GuiGraphicsExtractor context,Object target,Component description,int mouseX,int mouseY,int width,int height) {
            if(target!=hovered){hovered=target;since=System.nanoTime();}
            if(target==null||description==null||System.nanoTime()-since<350_000_000L)return;
            var font=Minecraft.getInstance().font;
            int wrap=Math.min(250,width-24);
            var lines=font.split(description,wrap);
            int boxWidth=lines.stream().mapToInt(font::width).max().orElse(0)+12;
            int boxHeight=lines.size()*(font.lineHeight+2)+10;
            int x=Math.max(4,Math.min(mouseX+12,width-boxWidth-4));
            int y=mouseY+16;
            if(y+boxHeight>height-4)y=mouseY-boxHeight-10;
            y=Math.max(4,Math.min(y,height-boxHeight-4));
            context.fill(x-1,y-1,x+boxWidth+1,y+boxHeight+1,0xFF54758C);
            context.fill(x,y,x+boxWidth,y+boxHeight,0xFF151B22);
            for(var line:lines){context.text(font,line,x+6,y+5,0xFFE1EAF2);y+=font.lineHeight+2;}
        }
    }

}
