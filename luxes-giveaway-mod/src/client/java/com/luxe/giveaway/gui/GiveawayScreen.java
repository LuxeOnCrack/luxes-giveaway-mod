package com.luxe.giveaway.gui;

import com.luxe.giveaway.LuxesGiveawayClient;
import com.luxe.giveaway.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GiveawayScreen extends Screen {
    private final ModConfig config;
    private EditBox keyword, prize, duration, twitchChannel, youtubeChannel;
    private boolean classic, last, lucky;
    public GiveawayScreen(ModConfig config) { super(Component.literal("Luxe's Giveaway Mod")); this.config=config; classic=config.classicGame; last=config.lastEntrantGame; lucky=config.luckyPickGame; }
    @Override protected void init() {
        int left=width/2-205, top=height/2-125;
        keyword=field(left+155,top+42,235,20,config.keyword,"Entry keyword");
        prize=field(left+155,top+70,235,20,config.prize,"Prize");
        duration=field(left+155,top+98,235,20,Integer.toString(config.durationSeconds),"Duration (seconds)");
        twitchChannel=field(left+155,top+126,235,20,config.twitchChannel,"Twitch channel");
        youtubeChannel=field(left+155,top+154,235,20,config.youtubeChannel,"YouTube channel URL or @handle");
        addRenderableWidget(Button.builder(Component.literal("Classic: " + on(classic)), b->{classic=!classic;b.setMessage(Component.literal("Classic: "+on(classic)));}).bounds(left,top+190,125,20).build());
        addRenderableWidget(Button.builder(Component.literal("Last entrant: " + on(last)), b->{last=!last;b.setMessage(Component.literal("Last entrant: "+on(last)));}).bounds(left+130,top+190,125,20).build());
        addRenderableWidget(Button.builder(Component.literal("Lucky pick: " + on(lucky)), b->{lucky=!lucky;b.setMessage(Component.literal("Lucky pick: "+on(lucky)));}).bounds(left+260,top+190,130,20).build());
        addRenderableWidget(Button.builder(Component.literal("Save settings"), b->save()).bounds(left,top+220,125,22).build());
        addRenderableWidget(Button.builder(Component.literal("Start giveaway"), b->{save();LuxesGiveawayClient.startGiveaway();}).bounds(left+132,top+220,125,22).build());
        addRenderableWidget(Button.builder(Component.literal("Stop giveaway"), b->LuxesGiveawayClient.stopGiveaway()).bounds(left+265,top+220,125,22).build());
        addRenderableWidget(Button.builder(Component.literal("Connect chats"), b->{save();LuxesGiveawayClient.connectChats();}).bounds(left,top+250,190,20).build());
        addRenderableWidget(Button.builder(Component.literal("Edit HUD"), b->{save();minecraft.gui.setScreen(new HudEditScreen(this));}).bounds(left+200,top+250,190,20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b->onClose()).bounds(left+150,top+278,90,20).build());
    }
    private EditBox field(int x,int y,int w,int h,String value,String hint){EditBox e=new EditBox(font,x,y,w,h,Component.literal(hint));e.setValue(value==null?"":value);e.setMaxLength(180);addRenderableWidget(e);return e;}
    private static String on(boolean v){return v?"ON":"OFF";}
    private void save(){config.keyword=keyword.getValue().trim();config.prize=prize.getValue().trim();try{config.durationSeconds=Math.max(10,Integer.parseInt(duration.getValue().trim()));}catch(Exception ignored){}config.twitchChannel=twitchChannel.getValue().trim();config.youtubeChannel=youtubeChannel.getValue().trim();config.classicGame=classic;config.lastEntrantGame=last;config.luckyPickGame=lucky;config.save();}
    @Override protected void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float delta){super.extractRenderState(g,mouseX,mouseY,delta);int x=width/2-215,y=height/2-140;g.fill(x,y,x+430,y+310,0xF21B1726);g.fill(x,y,x+430,y+3,0xFFFFC400);g.fill(x,y+3,x+430,y+5,0xFF21C6B7);g.text(font,"Luxe's Giveaway Mod",x+14,y+13,0xFFFFC400);g.text(font,"MIDNIGHT  •  CLIENT-SIDE GIVEAWAYS",x+14,y+29,0xFFBEB2D0);g.text(font,"Entry keyword",x+14,y+48,0xFFFFFFFF);g.text(font,"Prize (DonutSMP $)",x+14,y+76,0xFFFFFFFF);g.text(font,"Duration (seconds)",x+14,y+104,0xFFFFFFFF);g.text(font,"Twitch channel",x+14,y+132,0xFFFFFFFF);g.text(font,"YouTube channel",x+14,y+160,0xFFFFFFFF);}
    @Override public boolean isPauseScreen(){return false;}
}
