package com.luxe.giveaway.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("luxes-giveaway.json");
    public String keyword = "!enter";
    public String prize = "$1,000,000";
    public int durationSeconds = 120;
    public boolean twitchEnabled = false;
    public String twitchChannel = "";
    public boolean youtubeEnabled = false;
    public String youtubeChannel = "";
    public boolean showChat = true;
    public boolean showGiveaway = true;
    public int chatX = 12, chatY = 100, giveawayX = 12, giveawayY = 12;
    public String theme = "Midnight";
    public int maxMessages = 8;
    public boolean classicGame = true;
    public boolean lastEntrantGame = true;
    public boolean luckyPickGame = true;

    public static ModConfig load() {
        try { if (Files.exists(FILE)) return GSON.fromJson(Files.readString(FILE), ModConfig.class); }
        catch (Exception e) { System.err.println("[Luxe Giveaway] Could not load config: " + e.getMessage()); }
        return new ModConfig();
    }
    public void save() {
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this)); }
        catch (Exception e) { System.err.println("[Luxe Giveaway] Could not save config: " + e.getMessage()); }
    }
}
