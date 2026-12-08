package slooth.lowhealth;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

public class ConfigAuditGameTest implements FabricClientGameTest {
    private final AtomicInteger sounds = new AtomicInteger();
    private volatile float lastVolume;
    private volatile String lastSound;

    @Override public void runTest(ClientGameTestContext ctx) {
        checkCoreAndStorage();
        ctx.waitForScreen(TitleScreen.class);
        ctx.runOnClient(c -> check(LowHealthWarningClient.saveConfig(new WarningConfig()), "Initialize config"));
        SoundEventListener listener = (sound, event, range) -> {
            String soundId = sound.getIdentifier().toString();
            // Menu music and button clicks can arrive asynchronously during the audit.
            if (soundId.equals("minecraft:block.note_block.pling") || soundId.equals("minecraft:entity.experience_orb.pickup")) lastSound = soundId;
            if (sound.getIdentifier().toString().equals("minecraft:block.note_block.pling")) {
                sounds.incrementAndGet(); lastVolume = sound.getVolume();
            }
        };
        ctx.runOnClient(c -> c.getSoundManager().addListener(listener));
        try {
            checkSoundPicker(ctx);
            for (int[] size : new int[][]{{640,480,2},{1280,720,3},{1920,1080,4}}) {
                ctx.getInput().resizeWindow(size[0],size[1]);
                ctx.runOnClient(c -> {c.options.guiScale().set(size[2]); c.resizeGui();});
                ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
                ctx.runOnClient(c -> {
                    var widgets = ModernCompat.screen(c).children().stream().filter(x -> x instanceof AbstractWidget).map(x -> (AbstractWidget)x).toList();
                    for (var w : widgets) {
                        check(w.getX() >= 0 && w.getY() >= 0 && w.getRight() <= ModernCompat.screen(c).width && w.getBottom() <= ModernCompat.screen(c).height,"Clipped control");
                        for (var o : widgets) if (w != o) check(w.getRight() <= o.getX() || o.getRight() <= w.getX() || w.getBottom() <= o.getY() || o.getBottom() <= w.getY(),"Overlapping controls");
                    }
                    edit(ModernCompat.screen(c)).setValue("&c" + "Long warning ".repeat(9));
                });
                ctx.takeScreenshot("settings-"+size[0]+"-scale-"+size[2]);
                if(size[0]==640) {
                    hoverHelp(ctx,"option.lowhelthwarning.absorption");ctx.takeScreenshot("help-absorption-small");
                    hoverHelp(ctx,"gui.done");ctx.takeScreenshot("help-done-bottom-edge");
                }
                click(ctx,"mode"); click(ctx,"mode");
                slider(ctx,0,true);
                click(ctx,"preview");
                ctx.takeScreenshot("long-preview-"+size[0]);
                ctx.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
                ctx.waitForScreen(LowHealthConfigScreen.class);
                ctx.clickScreenButton("gui.cancel");
                if (size[2] <= 3) {
                    ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
                    click(ctx,"mode"); click(ctx,"mode");
                    for (int percent : new int[]{100, 200, 300}) {
                        if (percent != 100) sliderAt(ctx,0,(percent-50)/250.0);
                        ctx.runOnClient(c -> check(ModernCompat.screen(c).children().stream()
                                .anyMatch(w -> w instanceof AbstractSliderButton slider &&
                                    slider.getMessage().getString().equals("Title size: " + percent + "%")), "Title slider label"));
                        ctx.takeScreenshot("title-settings-"+percent+"-gui-"+size[2]);
                        click(ctx,"preview");
                        ctx.takeScreenshot("title-preview-"+percent+"-gui-"+size[2]);
                        ctx.clickScreenButton("lowhealth.preview.back");
                    }
                    ctx.clickScreenButton("gui.cancel");
                    ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().titleSizePercent==100,"Preview saved title size"));
                }
            }
            ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().warningMessage.equals("§cLow Health!"),"Cancel changed saved settings"));
            ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
            click(ctx,"enabled"); click(ctx,"absorption"); click(ctx,"sound"); click(ctx,"creative"); click(ctx,"interval"); click(ctx,"scale");
            ctx.runOnClient(c -> {var e=edit(ModernCompat.screen(c)); e.setValue(""); ModernCompat.screen(c).setFocused(e); e.setFocused(true);});
            ctx.getInput().typeChars("&aAudit &ltest&r!");
            slider(ctx,0,true); slider(ctx,1,true); slider(ctx,2,false);
            ctx.clickScreenButton("gui.done");
            ctx.runOnClient(c -> {
                var v=LowHealthWarningClient.getConfig();
                check(v.titleSizePercent==300 && !v.warningEnabled && v.includeAbsorption && v.soundEnabled && v.warnInCreative && v.scaleWithMaxHealth && v.soundIntervalSeconds==4 && v.warningThreshold==40 && v.soundVolume==0,"Settings did not apply");
                check(v.warningMessage.equals("&aAudit &ltest&r!"),"Text input failed");
                try {
                    var disk=ConfigStore.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("lowhealth_config.json"));
                    check(disk.titleSizePercent==300 && disk.warningMessage.equals(v.warningMessage) && disk.warningThreshold==40 && disk.soundEnabled && disk.warnInCreative && disk.includeAbsorption && disk.soundIntervalSeconds==4 && disk.soundVolume==0,"Persistence failed");
                } catch(Exception e) {throw new AssertionError(e);}
            });
            ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
            slider(ctx,0,false); slider(ctx,1,false); slider(ctx,2,true);
            ctx.clickScreenButton("gui.done");
            ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().titleSizePercent==50 && LowHealthWarningClient.getConfig().warningThreshold==1 && LowHealthWarningClient.getConfig().soundVolume==1,"Slider endpoints failed"));
            ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
            click(ctx,"reset"); ctx.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
            ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().titleSizePercent==50 && LowHealthWarningClient.getConfig().warningThreshold==1,"Escape saved reset draft"));
            ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
            click(ctx,"reset"); ctx.clickScreenButton("gui.done");
            ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().titleSizePercent==100 && LowHealthWarningClient.getConfig().warningThreshold==8 && !LowHealthWarningClient.getConfig().soundEnabled,"Reset failed"));
            for(int mode=0;mode<3;mode++) {
                final int m=mode;
                ctx.runOnClient(c -> {var v=new WarningConfig();v.warningEnabled=false;v.soundEnabled=true;v.warningMessage="&cTest &lwarning";v.displayMode=m;LowHealthWarningClient.saveConfig(v);});
                ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
                int before=sounds.get();
                click(ctx,"preview");ctx.waitTicks(5);
                check(sounds.get()==before+1,"Preview sound missing/repeated");
                ctx.takeScreenshot("preview-mode-"+mode);
                ctx.getInput().resizeWindow(1000+mode*20,700);
                ctx.waitTicks(3);check(sounds.get()==before+1,"Resize replayed sound");
                ctx.clickScreenButton("lowhealth.preview.back");ctx.clickScreenButton("gui.cancel");
            }
            // Keep software-rendered CI clients from competing with world generation.
            ctx.runOnClient(c -> {
                c.options.renderDistance().set(2);
                c.options.simulationDistance().set(5);
            });
            try(var world=ctx.worldBuilder().create()) {
                world.getClientLevel().waitForChunksRender();
                ctx.runOnClient(c -> {var v=new WarningConfig();v.warningThreshold=20;v.soundEnabled=true;v.soundIntervalSeconds=1;v.soundId="minecraft:entity.experience_orb.pickup";LowHealthWarningClient.saveConfig(v);});
                ctx.waitTicks(23);check("minecraft:entity.experience_orb.pickup".equals(lastSound),"Live warning ignored chosen sound");
                ctx.runOnClient(c -> {var v=new WarningConfig();v.warningThreshold=20;v.displayMode=2;v.soundEnabled=true;v.soundIntervalSeconds=1;v.soundVolume=.25f;LowHealthWarningClient.saveConfig(v);});
                int before=sounds.get();ctx.waitTicks(42);
                ctx.runOnClient(c -> check(active(),"Warning missing at threshold"));
                check(sounds.get()>=before+2 && Math.abs(lastVolume-.25f)<.001f,"Sound repeat/volume failed");
                ctx.takeScreenshot("live-warning-both");
                ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.soundEnabled=false;LowHealthWarningClient.saveConfig(v);});
                before=sounds.get();ctx.waitTicks(25);check(sounds.get()==before,"Disabled sound continued");
                ctx.getInput().resizeWindow(1280, 720);
                for (int gui : new int[]{2,3}) {
                    ctx.runOnClient(c -> {c.options.guiScale().set(gui); c.resizeGui();});
                    ctx.waitTicks(3);
                    ctx.runOnClient(c -> check(c.getWindow().getGuiScale()==gui,"Unexpected live GUI scale"));
                    for (int percent : new int[]{100,200,300}) {
                        ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.titleSizePercent=percent;LowHealthWarningClient.saveConfig(v);});
                        ctx.waitTicks(4);
                        ctx.runOnClient(c -> check(active(),"Resizing disabled live warning"));
                        ctx.takeScreenshot("title-live-"+percent+"-gui-"+gui);
                    }
                }
                world.getServer().runCommand("effect give @a minecraft:absorption 60 0 true");
                awaitClient(ctx, c -> c.player.getAbsorptionAmount()>0, "absorption packet");
                ctx.runOnClient(c -> check(active(),"Absorption incorrectly counted by default"));
                ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.includeAbsorption=true;LowHealthWarningClient.saveConfig(v);});
                ctx.waitTicks(3);ctx.runOnClient(c -> check(!active(),"Absorption toggle ignored"));
                world.getServer().runCommand("effect clear @a");
                awaitClient(ctx, c -> c.player.getAbsorptionAmount()==0, "absorption cleared");
                world.getServer().runCommand("gamemode creative @a");
                awaitClient(ctx, c -> c.player.getAbilities().instabuild && !c.player.isSpectator(), "Creative mode packet");
                ctx.runOnClient(c -> check(!active(),"Warning in Creative despite toggle off"));
                ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.warnInCreative=true;LowHealthWarningClient.saveConfig(v);});
                ctx.waitTicks(3);ctx.runOnClient(c -> check(active(),"Creative toggle ignored"));
                world.getServer().runCommand("gamemode spectator @a");
                awaitClient(ctx, c -> c.player.isSpectator(), "Spectator mode packet");
                ctx.runOnClient(c -> check(!active(),"Spectator warning"));
                world.getServer().runCommand("gamemode survival @a");
                awaitClient(ctx, c -> !c.player.getAbilities().instabuild && !c.player.isSpectator(), "Survival mode packet");
                ctx.getInput().pressKey(GLFW.GLFW_KEY_H);ctx.waitForScreen(LowHealthConfigScreen.class);
                click(ctx,"enabled");ctx.clickScreenButton("gui.done");ctx.waitTicks(3);
                ctx.runOnClient(c -> check(!active(),"Disable did not clear warning"));
                ctx.takeScreenshot("disabled-live-warning");
                float health=ctx.computeOnClient(c -> c.player.getHealth());
                for(int mode=0;mode<3;mode++) {
                    final int m=mode;
                    ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.displayMode=m;LowHealthWarningClient.saveConfig(v);});
                    ctx.setScreen(() -> new LowHealthConfigScreen(null));click(ctx,"preview");ctx.waitTicks(3);
                    ctx.takeScreenshot("world-preview-"+mode);
                    ctx.runOnClient(c -> check(c.player.getHealth()==health && !LowHealthWarningClient.getConfig().warningEnabled,"Preview mutated health/settings"));
                    ctx.clickScreenButton("lowhealth.preview.back");ctx.clickScreenButton("gui.cancel");
                }
                ctx.takeScreenshot("world-preview-closed");
                ctx.runOnClient(c -> {var v=LowHealthWarningClient.getConfig();v.warningEnabled=true;v.warningThreshold=19;LowHealthWarningClient.saveConfig(v);});
                ctx.waitTicks(3);ctx.runOnClient(c -> check(!active(),"Warning above threshold"));
            }
        } finally {ctx.runOnClient(c -> c.getSoundManager().removeListener(listener));}
    }
    private static void awaitClient(ClientGameTestContext ctx,
            java.util.function.Predicate<net.minecraft.client.Minecraft> condition, String label) {
        for (int i=0;i<200;i++) {
            if (ctx.computeOnClient(c -> c.player!=null && condition.test(c))) {
                // Observe production's end-of-tick update after the state packet arrived.
                ctx.waitTicks(2);
                return;
            }
            ctx.waitTicks(1);
        }
        throw new AssertionError("Timed out waiting for " + label);
    }
    private static boolean active() {
        try {var f=LowHealthWarningClient.class.getDeclaredField("STATE");f.setAccessible(true);return ((WarningState)f.get(null)).isActive();}
        catch(Exception e){throw new AssertionError(e);}
    }
    private static void hoverHelp(ClientGameTestContext ctx,String key) {
        double[] point=ctx.computeOnClient(c -> {var screen=ModernCompat.screen(c);
            var widget=screen.children().stream().filter(x->x instanceof AbstractWidget).map(x->(AbstractWidget)x)
                .filter(w->w.getMessage().getContents() instanceof TranslatableContents t&&t.getKey().equals(key)).findFirst().orElseThrow();
            check(net.minecraft.locale.Language.getInstance().has("help.lowhelthwarning."+key.substring(key.lastIndexOf('.')+1)),"Missing control description: "+key);
            return new double[]{(widget.getX()+widget.getWidth()-4.0)*c.getWindow().getScreenWidth()/screen.width,(widget.getY()+10.0)*c.getWindow().getScreenHeight()/screen.height};});
        ctx.getInput().setCursorPos(point[0],point[1]);ctx.waitTicks(15);
    }
    private static void clickSoundRow(ClientGameTestContext ctx,String name) {
        double[] point=ctx.computeOnClient(c -> {var screen=ModernCompat.screen(c);
            var button=screen.children().stream().filter(x->x instanceof Button).map(x->(Button)x)
                .filter(b->b.visible&&b.getMessage().getString().equals(name)).findFirst().orElseThrow();
            return new double[]{(button.getX()+8.0)*c.getWindow().getScreenWidth()/screen.width,(button.getY()+10.0)*c.getWindow().getScreenHeight()/screen.height};});
        ctx.getInput().setCursorPos(point[0],point[1]);ctx.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
    }
    private static int pickerOffset(SoundPickerScreen picker) {
        try {var field=SoundPickerScreen.class.getDeclaredField("offset");field.setAccessible(true);return field.getInt(picker);}
        catch(Exception e){throw new AssertionError(e);}
    }
    private void checkSoundPicker(ClientGameTestContext ctx) {
        ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));
        click(ctx,"choose_sound");
        ctx.waitForScreen(SoundPickerScreen.class);
        ctx.runOnClient(c -> {
            SoundPickerScreen picker=(SoundPickerScreen)ModernCompat.screen(c);
            net.minecraft.client.gui.screens.Screen screen=picker;
            screen.mouseScrolled(screen.width/2,100,0,-1);
            check(pickerOffset(picker)>0,"Wheel did not scroll sounds");
        });
        double[] bar=ctx.computeOnClient(c -> {var screen=ModernCompat.screen(c);int panel=Math.min(540,screen.width-24);
            return new double[]{((screen.width+panel)/2.0-15)*c.getWindow().getScreenWidth()/screen.width,
                (64+Math.max(1,(screen.height-136)/20)*20-3)*(double)c.getWindow().getScreenHeight()/screen.height};});
        ctx.getInput().setCursorPos(bar[0],bar[1]);ctx.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        ctx.runOnClient(c -> check(pickerOffset((SoundPickerScreen)ModernCompat.screen(c))>100,"Scrollbar did not reach end"));
        ctx.takeScreenshot("sound-picker-scrolled");
        ctx.runOnClient(c -> {edit(ModernCompat.screen(c)).setValue("bee");edit(ModernCompat.screen(c)).setValue("");});
        ctx.takeScreenshot("sound-picker-catalogue");
        ctx.runOnClient(c -> {
            check(LowHealthWarningClient.availableSounds().size()>100,"Minecraft sound catalogue missing");
            edit(ModernCompat.screen(c)).setValue("NOT_A_REAL_SOUND");
        });
        ctx.takeScreenshot("sound-picker-empty");
        ctx.runOnClient(c -> edit(ModernCompat.screen(c)).setValue("experience orb pickup"));
        ctx.waitTicks(2);
        clickSoundRow(ctx,"Experience Orb Pickup");
        ctx.clickScreenButton("lowhealth.sound.play");ctx.waitTicks(3);
        check("minecraft:entity.experience_orb.pickup".equals(lastSound),"Selected sound preview failed: " + lastSound);
        ctx.takeScreenshot("sound-picker-selected");
        hoverHelp(ctx,"lowhealth.sound.use");ctx.takeScreenshot("help-use-sound");
        ctx.clickScreenButton("lowhealth.sound.stop");
        ctx.clickScreenButton("lowhealth.sound.use");
        ctx.clickScreenButton("gui.cancel");
        ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().soundId.equals("minecraft:block.note_block.pling"),"Picker bypassed settings Cancel"));
        ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));click(ctx,"choose_sound");
        ctx.runOnClient(c -> edit(ModernCompat.screen(c)).setValue("entity.experience_orb.pickup"));ctx.waitTicks(2);
        clickSoundRow(ctx,"Experience Orb Pickup");
        ctx.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);ctx.clickScreenButton("gui.done");
        ctx.runOnClient(c -> check(LowHealthWarningClient.getConfig().soundId.equals("minecraft:block.note_block.pling"),"Picker Escape changed draft"));
        ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));click(ctx,"choose_sound");
        ctx.runOnClient(c -> edit(ModernCompat.screen(c)).setValue("entity.experience_orb.pickup"));ctx.waitTicks(2);
        clickSoundRow(ctx,"Experience Orb Pickup");ctx.clickScreenButton("lowhealth.sound.use");
        click(ctx,"sound");ctx.clickScreenButton("gui.done");
        ctx.runOnClient(c -> {
            try {check(ConfigStore.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("lowhealth_config.json")).soundId.equals("minecraft:entity.experience_orb.pickup"),"Sound selection persistence");}
            catch(Exception e) {throw new AssertionError(e);}
        });
        ctx.setScreen(() -> new LowHealthConfigScreen(new TitleScreen()));click(ctx,"preview");ctx.waitTicks(3);
        check("minecraft:entity.experience_orb.pickup".equals(lastSound),"Warning preview ignored chosen sound");
        ctx.clickScreenButton("lowhealth.preview.back");ctx.clickScreenButton("gui.cancel");
        ctx.runOnClient(c -> {var v=new WarningConfig();v.soundId="missing:removed_sound";LowHealthWarningClient.playSound(v);});ctx.waitTicks(2);
        check("minecraft:block.note_block.pling".equals(lastSound),"Unavailable sound fallback");
        ctx.runOnClient(c -> LowHealthWarningClient.saveConfig(new WarningConfig()));
    }
    private static EditBox edit(net.minecraft.client.gui.screens.Screen s) {return (EditBox)s.children().stream().filter(x->x instanceof EditBox).findFirst().orElseThrow();}
    private static void click(ClientGameTestContext ctx,String key) {
        String text=ctx.computeOnClient(c -> ModernCompat.screen(c).children().stream().filter(x->x instanceof Button).map(x->(Button)x)
            .filter(b->b.getMessage().getContents() instanceof TranslatableContents t && t.getKey().equals("option.lowhelthwarning."+key)).findFirst().orElseThrow().getMessage().getString());
        ctx.clickScreenButton(text);
    }
    private static void slider(ClientGameTestContext ctx,int index,boolean max) {
        sliderAt(ctx,index,max ? 1 : 0);
    }
    private static void sliderAt(ClientGameTestContext ctx,int index,double fraction) {
        double[] point=ctx.computeOnClient(c->{var w=ModernCompat.screen(c).children().stream().filter(x->x instanceof AbstractSliderButton).map(x->(AbstractSliderButton)x).toList().get(index);
            return new double[]{(w.getX()+4+(w.getWidth()-8)*fraction)*(double)c.getWindow().getScreenWidth()/ModernCompat.screen(c).width,(w.getY()+10.0)*c.getWindow().getScreenHeight()/ModernCompat.screen(c).height};});
        ctx.getInput().setCursorPos(point[0],point[1]);ctx.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
    }
    private static void checkCoreAndStorage() {
        check(SoundNames.display("minecraft:entity.bee.sting").equals("Bee Sting"),"Readable sound name");
        check(SoundNames.display("minecraft:ambient.cave").equals("Cave Ambience"),"Readable ambience name");
        var v=new WarningConfig();
        check(v.titleSizePercent==100 && v.titleScale()==2.0f, "Original title size");
        var title=new WarningConfig();
        for (int percent=50;percent<=300;percent+=10) {
            title.titleSizePercent=percent;
            check(title.copy().normalized().titleSizePercent==percent,"Title step lost");
        }
        title.titleSizePercent=144;
        check(title.normalized().titleSizePercent==140,"Title step rounding");
        title.titleSizePercent=Integer.MIN_VALUE;
        check(title.normalized().titleScale()==1.0f,"Minimum title scale");
        title.titleSizePercent=Integer.MAX_VALUE;
        check(title.normalized().titleScale()==6.0f,"Maximum title scale");
        check(v.warningEnabled && v.warningThreshold==8 && v.displayMode==0 && v.warningMessage.equals("§cLow Health!") && !v.soundEnabled && v.soundVolume==.5f && v.soundIntervalSeconds==3 && !v.includeAbsorption && !v.warnInCreative && !v.scaleWithMaxHealth,"Published defaults changed");
        check(WarningState.shouldWarn(v,8,4,20,true,false,false) && WarningState.shouldWarn(v,8,0,10,true,false,false),"Threshold equality");v.includeAbsorption=true;
        check(!WarningState.shouldWarn(v,8,4,20,true,false,false),"Absorption handling");
        check(!WarningState.shouldWarn(v,0,0,20,false,false,false) && !WarningState.shouldWarn(v,4,0,20,true,true,false),"Dead/spectator filtering");
        var scaled=new WarningConfig();scaled.scaleWithMaxHealth=true;
        check(WarningState.shouldWarn(scaled,8,0,20,true,false,false) && WarningState.shouldWarn(scaled,4,0,10,true,false,false) && !WarningState.shouldWarn(scaled,5,0,10,true,false,false) && WarningState.shouldWarn(scaled,16,0,40,true,false,false),"Max-health scaling");
        var state=new WarningState();int count=0;for(int i=0;i<61;i++)if(state.tick(true,true,3))count++;
        check(count==2,"Sound cadence");state.tick(false,true,3);check(!state.isActive(),"State reset");
        try {
            var dir=Files.createTempDirectory("lowhealth-config-test-");var file=dir.resolve("config.json");
            Files.writeString(file,"{\"warningMessage\":\"&cLegacy\",\"warningThreshold\":6,\"displayMode\":2,\"warningEnabled\":false}");
            var old=ConfigStore.load(file);check(old.titleSizePercent==100 && old.warningThreshold==6 && old.displayMode==2 && !old.warningEnabled && !old.soundEnabled && !old.includeAbsorption,"Old config migration");
            check(old.soundId.equals("minecraft:block.note_block.pling"),"Sound migration default");
            old.soundId="minecraft:entity.experience_orb.pickup";old.soundEnabled=true;old.soundVolume=.7f;old.includeAbsorption=true;old.warnInCreative=true;old.scaleWithMaxHealth=true;old.soundIntervalSeconds=7;ConfigStore.save(file,old);
            var reloaded=ConfigStore.load(file);check(reloaded.soundId.equals(old.soundId) && reloaded.soundEnabled && reloaded.soundVolume==.7f && reloaded.soundIntervalSeconds==7 && reloaded.includeAbsorption && reloaded.warnInCreative && reloaded.scaleWithMaxHealth,"Restored settings persistence");
            Files.writeString(file,"broken");boolean failed=false;try{ConfigStore.load(file);}catch(java.io.IOException expected){failed=true;}
            check(failed && Files.exists(dir.resolve("lowhealth_config.broken.json")) && !Files.exists(file),"Broken config backup");
            check(ConfigStore.load(file).warningThreshold==8 && Files.list(dir).count()==1,"Broken config backups accumulate");
        } catch(Exception e){throw new AssertionError(e);}
    }
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
