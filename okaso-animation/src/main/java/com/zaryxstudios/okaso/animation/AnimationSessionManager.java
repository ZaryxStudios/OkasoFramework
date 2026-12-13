package com.zaryxstudios.okaso.animation;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AnimationSessionManager {

    private final Set<UUID> activePlayers = ConcurrentHashMap.newKeySet();

    public boolean isActive(UUID playerId) {
        return playerId != null && activePlayers.contains(playerId);
    }

    public boolean startSession(UUID playerId) {
        return playerId != null && activePlayers.add(playerId);
    }

    public void endSession(UUID playerId) {
        if (playerId != null) {
            activePlayers.remove(playerId);
        }
    }

    public void clearAll() {
        activePlayers.clear();
    }
}
