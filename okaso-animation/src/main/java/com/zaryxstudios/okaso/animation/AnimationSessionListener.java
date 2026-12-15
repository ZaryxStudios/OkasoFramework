package com.zaryxstudios.okaso.animation;

import com.zaryxstudios.okaso.animation.model3d.Model3DManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class AnimationSessionListener implements Listener {

    private final AnimationSessionManager sessionManager;
    private final Model3DManager model3DManager;

    public AnimationSessionListener(AnimationSessionManager sessionManager, Model3DManager model3DManager) {
        this.sessionManager = sessionManager;
        this.model3DManager = model3DManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        if (sessionManager != null) {
            sessionManager.endSession(playerId);
        }
        if (model3DManager != null) {
            model3DManager.despawnSession(playerId);
        }
    }
}
