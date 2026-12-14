package com.luxe.giveaway.hud;

import com.luxe.giveaway.LuxesGiveawayClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HudEditScreen extends Screen {
    private final Screen parent; private String dragging=""; private int grabX,grabY;
    public HudEditScreen(Screen parent){super(Component.literal("Edit Giveaway HUD"));this.parent=parent;}
    @Override protected void init(){addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Done"),b->minecraft.gui.setScreen(parent)).bounds(width/2-45,height-32,90,20).build());}
    @Override protected void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){super.extractRenderState(g,mx,my,delta);int x=LuxesGiveawayClient.config.giveawayX,y=LuxesGiveawayClient.config.giveawayY;g.fill(x,y,x+210,y+66,0xD9211A30);g.fill(x,y,x+210,y+2,0xFFFFC400);g.text(font,"LUXE'S GIVEAWAY",x+8,y+7,0xFFFFC400);g.text(font,"$1,000,000  •  02:00",x+8,y+25,0xFFFFFFFF);g.text(font,"32 entrants  •  drag to move",x+8,y+43,0xFFBFB2D0);int cx=LuxesGiveawayClient.config.chatX,cy=LuxesGiveawayClient.config.chatY;g.fill(cx,cy,cx+260,cy+96,0xD9211A30);g.fill(cx,cy,cx+260,cy+2,0xFF7D4BC2);g.text(font,"TWITCH  LuxeFan: !enter",cx+8,cy+8,0xFFCE8BFF);g.text(font,"YOUTUBE  viewer123: !enter",cx+8,cy+26,0xFFFF5555);g.text(font,"Drag either panel to reposition",cx+8,cy+76,0xFFBFB2D0);}
    @Override public boolean mouseClicked(double mx,double my,int button){if(button==0){var c=LuxesGiveawayClient.config; if(mx>=c.giveawayX&&mx<=c.giveawayX+210&&my>=c.giveawayY&&my<=c.giveawayY+66){dragging="giveaway";grabX=(int)mx-c.giveawayX;grabY=(int)my-c.giveawayY;return true;}if(mx>=c.chatX&&mx<=c.chatX+260&&my>=c.chatY&&my<=c.chatY+96){dragging="chat";grabX=(int)mx-c.chatX;grabY=(int)my-c.chatY;return true;}}return super.mouseClicked(mx,my,button);}
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){if(!dragging.isEmpty()){if(dragging.equals("giveaway")){LuxesGiveawayClient.config.giveawayX=(int)mx-grabX;LuxesGiveawayClient.config.giveawayY=(int)my-grabY;}else{LuxesGiveawayClient.config.chatX=(int)mx-grabX;LuxesGiveawayClient.config.chatY=(int)my-grabY;}return true;}return super.mouseDragged(mx,my,button,dx,dy);}
    @Override public boolean mouseReleased(double mx,double my,int button){dragging="";LuxesGiveawayClient.config.save();return super.mouseReleased(mx,my,button);}
    @Override public boolean isPauseScreen(){return false;}
}
