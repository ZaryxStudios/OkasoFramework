package com.zaryxstudios.okaso.animation.builtin;

import com.zaryxstudios.okaso.animation.OkasoAnimation;
import com.zaryxstudios.okaso.animation.model3d.Model3DHandle;
import com.zaryxstudios.okaso.animation.model3d.Model3DManager;
import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Model3DPhoenixAnimation implements OkasoAnimation<AnimationPayload> {

    private final TaskScheduler scheduler;
    private final Model3DManager model3DManager;

    public Model3DPhoenixAnimation(TaskScheduler scheduler, Model3DManager model3DManager) {
        this.scheduler = scheduler;
        this.model3DManager = model3DManager;
    }

    @Override
    public void play(Player player, Location location, AnimationPayload payload, Runnable onComplete) {
        if (scheduler == null || model3DManager == null || location == null || location.getWorld() == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        AnimationPayload data = payload != null ? payload : AnimationPayload.builder().build();
        UUID sessionId = player != null ? player.getUniqueId() : UUID.randomUUID();
        Location base = location.clone().add(0.5, 0.5, 0.5);
        Model3DHandle core = model3DManager.spawnSessionModel(sessionId, "core", base, data.getPrimaryItem(), false, 1.0);
        Model3DHandle wingA = model3DManager.spawnSessionModel(sessionId, "wing_a", base, new ItemStack(Material.BLAZE_POWDER), true, 0.6);
        Model3DHandle wingB = model3DManager.spawnSessionModel(sessionId, "wing_b", base, new ItemStack(Material.BLAZE_POWDER), true, 0.6);
        AtomicInteger tickCounter = new AtomicInteger(0);
        int duration = 50;
        final TaskHandle[] handleRef = new TaskHandle[1];
        handleRef[0] = scheduler.runTimer(() -> {
            int tick = tickCounter.getAndIncrement();
            if (tick >= duration || (player != null && !player.isOnline())) {
                if (handleRef[0] != null) {
                    handleRef[0].cancel();
                }
                location.getWorld().spawnParticle(Particle.FLAME, base.clone().add(0.0, 1.6, 0.0), 30, 0.4, 0.4, 0.4, 0.08);
                location.getWorld().playSound(base, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.1f);
                model3DManager.despawnSession(sessionId);
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }
            double progress = tick / (double) duration;
            Location coreLoc = base.clone().add(0.0, progress * 1.6, 0.0);
            if (core != null) {
                core.teleport(coreLoc);
                core.setTransform(1.0f, tick * 14.0f, 0.0f, 0.0f);
                if (tick == 34) {
                    core.setItem(data.getSecondaryItem());
                    core.setGlowing(true);
                    if (data.getDisplayName() != null && !data.getDisplayName().isEmpty()) {
                        core.setCustomName(data.getDisplayName());
                    }
                    location.getWorld().playSound(coreLoc, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
                }
            }
            double angle = tick * 0.4;
            if (wingA != null) {
                wingA.teleport(coreLoc.clone().add(Math.cos(angle) * 1.1, 0.0, Math.sin(angle) * 1.1));
            }
            if (wingB != null) {
                wingB.teleport(coreLoc.clone().add(Math.cos(-angle) * 1.1, 0.0, Math.sin(-angle) * 1.1));
            }
            location.getWorld().spawnParticle(Particle.FLAME, coreLoc, 5, 0.35, 0.15, 0.35, 0.02);
        }, 0L, 50L, TimeUnit.MILLISECONDS);
    }
}
