package com.zaryxstudios.okaso.animation;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public class AnimationPlayer {

    private final OkasoAnimationRegistry registry;
    private final AnimationSessionManager sessionManager;

    public AnimationPlayer(OkasoAnimationRegistry registry, AnimationSessionManager sessionManager) {
        this.registry = registry;
        this.sessionManager = sessionManager;
    }

    public <T> boolean play(String id, Player player, Location location, T payload, Runnable onComplete) {
        if (registry == null || id == null || location == null) {
            return false;
        }
        OkasoAnimation<T> animation = registry.get(id);
        if (animation == null) {
            return false;
        }
        UUID playerId = player != null ? player.getUniqueId() : null;
        if (playerId != null && sessionManager != null && !sessionManager.startSession(playerId)) {
            return false;
        }
        Runnable wrappedComplete = () -> {
            if (playerId != null && sessionManager != null) {
                sessionManager.endSession(playerId);
            }
            if (onComplete != null) {
                onComplete.run();
            }
        };
        try {
            animation.play(player, location, payload, wrappedComplete);
            return true;
        } catch (Throwable t) {
            if (playerId != null && sessionManager != null) {
                sessionManager.endSession(playerId);
            }
            return false;
        }
    }
}
