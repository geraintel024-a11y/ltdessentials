package ru.lt.ltdessentials.command;

import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory TPA queue. Requests expire automatically when read. */
final class PendingRequests {
    private static final Map<UUID, Queue<Request>> REQUESTS = new ConcurrentHashMap<>();
    private static final long DEFAULT_TIMEOUT_MILLIS = 60_000L;
    private PendingRequests() {}

    static void set(ServerPlayer target, ServerPlayer requester) {
        Queue<Request> queue = REQUESTS.computeIfAbsent(target.getUUID(), ignored -> new ArrayDeque<>());
        synchronized (queue) {
            queue.removeIf(request -> request.requester.equals(requester.getUUID()));
            queue.add(new Request(requester.getUUID(), System.currentTimeMillis() + DEFAULT_TIMEOUT_MILLIS));
        }
    }

    static UUID take(ServerPlayer target) {
        Queue<Request> queue = REQUESTS.get(target.getUUID());
        if (queue == null) return null;
        synchronized (queue) {
            long now = System.currentTimeMillis();
            while (!queue.isEmpty()) {
                Request request = queue.remove();
                if (request.expiresAt > now) {
                    if (queue.isEmpty()) REQUESTS.remove(target.getUUID(), queue);
                    return request.requester;
                }
            }
            REQUESTS.remove(target.getUUID(), queue);
            return null;
        }
    }

    private record Request(UUID requester, long expiresAt) {}
}
