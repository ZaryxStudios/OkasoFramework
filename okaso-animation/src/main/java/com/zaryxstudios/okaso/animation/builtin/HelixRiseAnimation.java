package com.zaryxstudios.okaso.animation.builtin;

import com.zaryxstudios.okaso.animation.OkasoAnimation;
import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class HelixRiseAnimation implements OkasoAnimation<AnimationPayload> {

    private final TaskScheduler scheduler;

    public HelixRiseAnimation(TaskScheduler scheduler) {
        this.scheduler = scheduler;
    }

    @Override
    public void play(Player player, Location location, AnimationPayload payload, Runnable onComplete) {
        if (scheduler == null || location == null || location.getWorld() == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        AnimationPayload data = payload != null ? payload : AnimationPayload.builder().build();
        Location base = location.clone().add(0.5, 0.2, 0.5);
        AtomicInteger tickCounter = new AtomicInteger(0);
        int duration = 40;
        final TaskHandle[] handleRef = new TaskHandle[1];
        handleRef[0] = scheduler.runTimer(() -> {
            int tick = tickCounter.getAndIncrement();
            if (tick >= duration || (player != null && !player.isOnline())) {
                if (handleRef[0] != null) {
                    handleRef[0].cancel();
                }
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }
            double progress = tick / (double) duration;
            double angle = tick * 0.45;
            double y = progress * 2.5;
            double radius = 1.0 - progress * 0.5;
            Location p1 = base.clone().add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
            Location p2 = base.clone().add(Math.cos(angle + Math.PI) * radius, y, Math.sin(angle + Math.PI) * radius);
            location.getWorld().spawnParticle(data.getParticle(), p1, 2, 0.0, 0.0, 0.0, 0.01);
            location.getWorld().spawnParticle(data.getParticle(), p2, 2, 0.0, 0.0, 0.0, 0.01);
            if (tick % 8 == 0) {
                location.getWorld().playSound(base, data.getSound(), 0.7f, (float) (0.8 + progress));
            }
        }, 0L, 50L, TimeUnit.MILLISECONDS);
    }
}
