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
import java.util.concurrent.atomic.AtomicInteger;

public class Model3DOrbitAnimation implements OkasoAnimation<AnimationPayload> {

    private final TaskScheduler scheduler;
    private final Model3DManager model3DManager;

    public Model3DOrbitAnimation(TaskScheduler scheduler, Model3DManager model3DManager) {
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
        Model3DHandle satellite = model3DManager.spawnSessionModel(sessionId, "satellite", base.clone().add(1.2, 0.0, 0.0), new ItemStack(Material.TRIPWIRE_HOOK), true, 0.7);
        AtomicInteger tickCounter = new AtomicInteger(0);
        int duration = 45;
        final TaskHandle[] handleRef = new TaskHandle[1];
        handleRef[0] = scheduler.runTimer(() -> {
            int tick = tickCounter.getAndIncrement();
            if (tick >= duration || (player != null && !player.isOnline())) {
                if (handleRef[0] != null) {
                    handleRef[0].cancel();
                }
                location.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, base.clone().add(0.0, 1.5, 0.0), 1, 0.0, 0.0, 0.0, 0.0);
                location.getWorld().playSound(base, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.2f);
                model3DManager.despawnSession(sessionId);
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }
            double progress = tick / (double) duration;
            double rise = progress * 1.5;
            Location coreLoc = base.clone().add(0.0, rise, 0.0);
            if (core != null) {
                core.teleport(coreLoc);
                core.setTransform(1.0f, tick * 12.0f, 0.0f, 0.0f);
            }
            double angle = tick * 0.35;
            double radius = 1.2 * (1.0 - progress * 0.6);
            if (satellite != null) {
                satellite.teleport(coreLoc.clone().add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius));
                satellite.setTransform(0.7f, -tick * 18.0f, 0.0f, 0.0f);
            }
            location.getWorld().spawnParticle(Particle.END_ROD, coreLoc, 4, 0.3, 0.1, 0.3, 0.01);
            if (tick % 5 == 0) {
                location.getWorld().playSound(coreLoc, data.getSound(), 0.6f, (float) (0.7 + progress * 1.1));
            }
        }, 0L, 50L, java.util.concurrent.TimeUnit.MILLISECONDS);
    }
}
