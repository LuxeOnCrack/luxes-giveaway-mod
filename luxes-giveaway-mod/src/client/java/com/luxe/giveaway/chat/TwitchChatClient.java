package com.luxe.giveaway.chat;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.regex.*;

/** Anonymous read-only Twitch IRC connection. No OAuth token is needed for public chat. */
public final class TwitchChatClient {
    private WebSocket socket;
    private volatile boolean running;
    private final String channel;
    public TwitchChatClient(String channel) { this.channel = channel.replace("#", "").trim().toLowerCase(Locale.ROOT); }
    public void start() {
        if (channel.isBlank() || running) return;
        running = true;
        HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(URI.create("wss://irc-ws.chat.twitch.tv:443"), new WebSocket.Listener() {
            private final StringBuilder buffer = new StringBuilder();
            @Override public void onOpen(WebSocket ws) {
                socket = ws; ws.sendText("CAP REQ :twitch.tv/tags twitch.tv/commands", true);
                ws.sendText("PASS SCHMOOPIIE", true);
                ws.sendText("NICK justinfan" + ThreadLocalRandom.current().nextInt(10000, 999999), true);
                ws.sendText("JOIN #" + channel, true); ws.request(1);
            }
            @Override public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                buffer.append(data);
                int p; while ((p = buffer.indexOf("\r\n")) >= 0) { String line = buffer.substring(0,p); buffer.delete(0,p+2); parse(line, ws); }
                ws.request(1); return null;
            }
            @Override public void onError(WebSocket ws, Throwable error) { running = false; }
        });
    }
    private void parse(String line, WebSocket ws) {
        if (line.startsWith("PING")) { ws.sendText("PONG :tmi.twitch.tv", true); return; }
        Matcher m = Pattern.compile("^:([^!]+)!.* PRIVMSG #[^ ]+ :(.*)$").matcher(line);
        if (m.matches()) ChatHub.add("TWITCH", m.group(1), m.group(2));
    }
    public void stop() { running = false; if (socket != null) socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye"); }
}
