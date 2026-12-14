package com.luxe.giveaway.chat;

import com.google.gson.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** Best-effort public live-chat reader. Uses the public YouTube watch page/Innertube web client, not an API key. */
public final class YoutubeChatClient {
    private final String channel;
    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r,"Luxe-YouTube-Chat"); t.setDaemon(true); return t; });
    private volatile boolean running;
    private String continuation, apiKey, videoId;
    private static final Gson GSON = new Gson();
    public YoutubeChatClient(String channel) { this.channel = channel.trim(); }
    public void start() { if (running || channel.isBlank()) return; running = true; executor.execute(this::connectAndPoll); }
    private void connectAndPoll() {
        try {
            String url = channel.startsWith("http") ? channel : "https://www.youtube.com/@" + channel;
            HttpRequest req = HttpRequest.newBuilder(URI.create(url.replaceAll("/$", "") + "/live")).header("User-Agent","Mozilla/5.0").GET().build();
            String html = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
            Matcher id = Pattern.compile("(?:watch\\?v=|\\\"videoId\\\":\\\")([A-Za-z0-9_-]{11})").matcher(html);
            if (!id.find()) throw new IllegalStateException("No active public livestream found for that channel.");
            videoId = id.group(1);
            Matcher key = Pattern.compile("\\\"INNERTUBE_API_KEY\\\":\\\"([^\\\"]+)\\\"").matcher(html);
            if (!key.find()) throw new IllegalStateException("YouTube did not expose a public chat endpoint on the channel page.");
            apiKey = key.group(1);
            Matcher data = Pattern.compile("ytInitialData\\s*=\\s*(\\{.*?\\})\\s*;", Pattern.DOTALL).matcher(html);
            if (!data.find()) throw new IllegalStateException("Could not read the public YouTube live page.");
            JsonObject initial = JsonParser.parseString(data.group(1)).getAsJsonObject();
            continuation = findContinuation(initial);
            if (continuation == null) throw new IllegalStateException("Live chat is disabled, members-only, or unavailable.");
            while (running) { pollOnce(); Thread.sleep(1800); }
        } catch (Exception e) { System.err.println("[Luxe Giveaway] YouTube chat: " + e.getMessage()); running = false; }
    }
    private void pollOnce() throws Exception {
        String endpoint = "https://www.youtube.com/youtubei/v1/live_chat/get_live_chat?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        JsonObject context = new JsonObject(); JsonObject client = new JsonObject();
        client.addProperty("clientName", "WEB"); client.addProperty("clientVersion", "2.20251201.00.00"); context.add("client", client);
        JsonObject body = new JsonObject(); body.add("context", context); body.addProperty("continuation", continuation);
        HttpRequest req = HttpRequest.newBuilder(URI.create(endpoint)).header("Content-Type","application/json").header("User-Agent","Mozilla/5.0").POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body))).build();
        JsonObject response = JsonParser.parseString(http.send(req, HttpResponse.BodyHandlers.ofString()).body()).getAsJsonObject();
        JsonArray actions = findArray(response, "actions");
        if (actions != null) for (JsonElement action : actions) parseAction(action);
        String next = findContinuation(response); if (next != null) continuation = next;
    }
    private void parseAction(JsonElement e) {
        JsonObject renderer = findObject(e, "liveChatTextMessageRenderer"); if (renderer == null) return;
        String author = text(renderer.get("authorName"));
        JsonArray runs = renderer.has("message") && renderer.get("message").isJsonObject() ? renderer.getAsJsonObject("message").getAsJsonArray("runs") : null; StringBuilder msg = new StringBuilder();
        if (runs != null) for (JsonElement run : runs) { if (run.isJsonObject() && run.getAsJsonObject().has("text")) msg.append(run.getAsJsonObject().get("text").getAsString()); }
        if (!author.isBlank() && !msg.isEmpty()) ChatHub.add("YOUTUBE", author, msg.toString());
    }
    private static String text(JsonElement e) { if (e == null || !e.isJsonObject()) return ""; JsonObject o=e.getAsJsonObject(); return o.has("simpleText") ? o.get("simpleText").getAsString() : ""; }
    private static String findContinuation(JsonElement e) {
        if (e == null) return null;
        if (e.isJsonObject()) {
            JsonObject o=e.getAsJsonObject();
            if (o.has("continuation") && o.get("continuation").isJsonPrimitive()) return o.get("continuation").getAsString();
            if (o.has("token") && o.get("token").isJsonPrimitive()) return o.get("token").getAsString();
            for (var entry:o.entrySet()) { String v=findContinuation(entry.getValue()); if(v!=null)return v; }
        } else if(e.isJsonArray()) for(JsonElement child:e.getAsJsonArray()){String v=findContinuation(child);if(v!=null)return v;}
        return null;
    }
    private static JsonObject findObject(JsonElement e,String key) { if(e==null)return null; if(e.isJsonObject()){JsonObject o=e.getAsJsonObject();if(o.has(key)&&o.get(key).isJsonObject())return o.getAsJsonObject(key);for(var x:o.entrySet()){JsonObject f=findObject(x.getValue(),key);if(f!=null)return f;}}else if(e.isJsonArray())for(JsonElement x:e.getAsJsonArray()){JsonObject f=findObject(x,key);if(f!=null)return f;}return null; }
    private static JsonArray findArray(JsonElement e,String key) { if(e==null)return null;if(e.isJsonObject()){JsonObject o=e.getAsJsonObject();if(o.has(key)&&o.get(key).isJsonArray())return o.getAsJsonArray(key);for(var x:o.entrySet()){JsonArray f=findArray(x.getValue(),key);if(f!=null)return f;}}else if(e.isJsonArray())for(JsonElement x:e.getAsJsonArray()){JsonArray f=findArray(x,key);if(f!=null)return f;}return null; }
    public void stop() { running=false; executor.shutdownNow(); }
}
