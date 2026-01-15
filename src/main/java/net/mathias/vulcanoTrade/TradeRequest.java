package net.mathias.vulcanoTrade;

import java.util.UUID;

public class TradeRequest {

    private final UUID requester;
    private final UUID target;
    private final long createdAt;

    public TradeRequest(UUID requester, UUID target, long createdAt) {
        this.requester = requester;
        this.target = target;
        this.createdAt = createdAt;
    }

    public UUID getRequester() {
        return requester;
    }

    public UUID getTarget() {
        return target;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
