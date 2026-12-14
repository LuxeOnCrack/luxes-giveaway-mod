package com.luxe.giveaway.chat;

import com.luxe.giveaway.LuxesGiveawayClient;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class ChatHub {
    private static final ConcurrentLinkedDeque<ChatMessage> MESSAGES = new ConcurrentLinkedDeque<>();
    private ChatHub() { }
    public static void add(String platform, String user, String message) {
        ChatMessage m = new ChatMessage(platform, user, message, System.currentTimeMillis());
        MESSAGES.addLast(m);
        while (MESSAGES.size() > 80) MESSAGES.pollFirst();
        LuxesGiveawayClient.onExternalChat(m);
    }
    public static ChatMessage[] snapshot() { return MESSAGES.toArray(ChatMessage[]::new); }
}
