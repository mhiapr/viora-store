package ir.platform.notification.application;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TelegramDevInbox {

    private static final int MAX_MESSAGES = 30;

    private final Map<Long, Deque<DevMessage>> byChat = new ConcurrentHashMap<>();

    public void recordToChat(long chatId, String text) {
        if (text == null) {
            return;
        }
        append(byChat.computeIfAbsent(chatId, key -> new ArrayDeque<>()), text);
    }

    public List<DevMessage> messagesForChat(long chatId) {
        Deque<DevMessage> queue = byChat.get(chatId);
        if (queue == null) {
            return List.of();
        }
        synchronized (queue) {
            return new ArrayList<>(queue);
        }
    }

    private void append(Deque<DevMessage> queue, String text) {
        synchronized (queue) {
            if (queue.size() >= MAX_MESSAGES) {
                queue.pollFirst();
            }
            queue.addLast(new DevMessage(text, OffsetDateTime.now()));
        }
    }

    public record DevMessage(String text, OffsetDateTime sentAt) {
    }
}
