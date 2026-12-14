package com.luxe.giveaway;

import com.luxe.giveaway.chat.*;
import com.luxe.giveaway.config.ModConfig;
import com.luxe.giveaway.gui.GiveawayScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

public final class LuxesGiveawayClient implements ClientModInitializer {
    public static ModConfig config;
    public static final GiveawayManager GIVEAWAY = new GiveawayManager();
    private static TwitchChatClient twitch;
    private static YoutubeChatClient youtube;
    private static KeyMapping openMenu;

    @Override public void onInitializeClient() {
        config=ModConfig.load();
        openMenu=KeyBindingHelper.registerKeyBinding(new KeyMapping("key.luxesgiveaway.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.luxesgiveaway"));
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            while(openMenu.consumeClick()) client.gui.setScreen(new GiveawayScreen(config));
            if(GIVEAWAY.expired()) finishGiveaway(client);
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ResourceLocation.fromNamespaceAndPath("luxesgiveaway","overlay"), LuxesGiveawayClient::renderHud);
    }
    public static void connectChats() {
        disconnectChats();
        if(!config.twitchChannel.isBlank()){twitch=new TwitchChatClient(config.twitchChannel);twitch.start();config.twitchEnabled=true;}
        if(!config.youtubeChannel.isBlank()){youtube=new YoutubeChatClient(config.youtubeChannel);youtube.start();config.youtubeEnabled=true;}
        config.save(); local("§a[Luxe] Chat connections starting. Check the log if a platform fails.");
    }
    private static void disconnectChats(){if(twitch!=null)twitch.stop();if(youtube!=null)youtube.stop();twitch=null;youtube=null;}
    public static void onExternalChat(ChatMessage message) {
        Minecraft client=Minecraft.getInstance();
        client.execute(()->{
            if(message.message().trim().equalsIgnoreCase(config.keyword.trim()) && GIVEAWAY.enter(message.username()))
                local("§7["+message.platform()+"] §f"+message.username()+" §ahas entered the giveaway! §8("+GIVEAWAY.entrantCount()+")");
        });
    }
    public static void startGiveaway(){GIVEAWAY.start(config.durationSeconds,config.prize,config.classicGame,config.lastEntrantGame,config.luckyPickGame);local("§6[Luxe's Giveaway] §eA giveaway has started! §fPrize: §a"+config.prize+" §7| Type §e"+config.keyword+" §7in Twitch/YouTube chat. Game: §d"+GIVEAWAY.game());}
    public static void stopGiveaway(){if(GIVEAWAY.isActive())finishGiveaway(Minecraft.getInstance());}
    private static void finishGiveaway(Minecraft client){String winner=GIVEAWAY.finish();if(winner==null)local("§6[Luxe's Giveaway] §cGiveaway ended with no entrants.");else local("§6[Luxe's Giveaway] §eWINNER: §a"+winner+" §e— Prize: §a"+GIVEAWAY.prize()+" §e(DonutSMP money)");}
    private static void local(String message){Minecraft c=Minecraft.getInstance();if(c.player!=null)c.player.displayClientMessage(Component.literal(message.replace('§','§')),false);}
    private static void renderHud(GuiGraphicsExtractor g, net.minecraft.client.DeltaTracker delta) {
        if(config==null)return;
        if(config.showGiveaway && GIVEAWAY.isActive()){
            int x=config.giveawayX,y=config.giveawayY;g.fill(x,y,x+212,y+70,0xD91B1726);g.fill(x,y,x+212,y+3,0xFFFFC400);g.fill(x,y+3,x+212,y+5,0xFF18BFAE);
            g.text(Minecraft.getInstance().font,"LUXE'S GIVEAWAY",x+9,y+10,0xFFFFC400);g.text(Minecraft.getInstance().font,GIVEAWAY.prize()+" DonutSMP $",x+9,y+28,0xFFFFFFFF);g.text(Minecraft.getInstance().font,"Time: "+format(GIVEAWAY.secondsLeft())+"  Entrants: "+GIVEAWAY.entrantCount(),x+9,y+48,0xFFBFB2D0);
        }
        if(config.showChat){ChatMessage[] all=ChatHub.snapshot();int count=Math.min(config.maxMessages,all.length);int x=config.chatX,y=config.chatY;int h=count*14+22;g.fill(x,y,x+280,y+h,0xC91B1726);g.fill(x,y,x+280,y+2,0xFF7C4CC2);g.text(Minecraft.getInstance().font,"STREAM CHAT",x+8,y+7,0xFFFFC400);for(int i=0;i<count;i++){ChatMessage m=all[all.length-count+i];int yy=y+23+i*14;int color=m.platform().equals("TWITCH")?0xFFCE8BFF:0xFFFF6969;String line="["+m.platform()+"] "+m.username()+": "+m.message();if(line.length()>42)line=line.substring(0,39)+"...";g.text(Minecraft.getInstance().font,line,x+8,yy,color);}}
    }
    private static String format(long s){return String.format("%02d:%02d",s/60,s%60);}
}
