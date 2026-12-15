package com.zaryxstudios.okaso.animation.builtin;

import com.zaryxstudios.okaso.animation.OkasoAnimation;
import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class FireworkShowAnimation implements OkasoAnimation<AnimationPayload> {

    private final TaskScheduler scheduler;

    public FireworkShowAnimation(TaskScheduler scheduler) {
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
        Location base = location.clone().add(0.5, 1.0, 0.5);
        AtomicInteger burstCounter = new AtomicInteger(0);
        int bursts = 3;
        final TaskHandle[] handleRef = new TaskHandle[1];
        handleRef[0] = scheduler.runTimer(() -> {
            int burst = burstCounter.getAndIncrement();
            if (burst >= bursts || (player != null && !player.isOnline())) {
                if (handleRef[0] != null) {
                    handleRef[0].cancel();
                }
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }
            Firework fw = location.getWorld().spawn(base, Firework.class);
            FireworkMeta meta = fw.getFireworkMeta();
            Color[] colors = {Color.AQUA, Color.YELLOW, Color.FUCHSIA};
            meta.addEffect(FireworkEffect.builder().withColor(colors[burst % colors.length]).with(FireworkEffect.Type.BALL).build());
            meta.setPower(0);
            fw.setFireworkMeta(meta);
        }, 0L, 300L, TimeUnit.MILLISECONDS);
    }
}
