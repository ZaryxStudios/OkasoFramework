package com.zaryxstudios.okaso.animation.decoration;

import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class DecorationManager {

    private final Map<String, DecorationEffect> effects = new ConcurrentHashMap<>();
    private final Map<String, AnchorEntry> anchors = new ConcurrentHashMap<>();
    private final AtomicLong tickCounter = new AtomicLong(0);
    private TaskHandle tickTask;

    public void registerEffect(String id, DecorationEffect effect) {
        if (id != null && effect != null) {
            effects.put(id.toUpperCase(), effect);
        }
    }

    public DecorationEffect getEffect(String id) {
        return id == null ? null : effects.get(id.toUpperCase());
    }

    public void unregisterEffect(String id) {
        if (id != null) {
            effects.remove(id.toUpperCase());
        }
    }

    public void addAnchor(String key, Location location, String effectId) {
        if (key != null && location != null && effectId != null) {
            anchors.put(key, new AnchorEntry(location.clone(), effectId.toUpperCase()));
        }
    }

    public void removeAnchor(String key) {
        if (key != null) {
            anchors.remove(key);
        }
    }

    public int getAnchorCount() {
        return anchors.size();
    }

    public Set<String> getRegisteredEffectIds() {
        return Collections.unmodifiableSet(effects.keySet());
    }

    public void start(TaskScheduler scheduler, long intervalMs) {
        if (tickTask != null || scheduler == null) {
            return;
        }
        tickTask = scheduler.runTimer(() -> {
            long tick = tickCounter.getAndIncrement();
            for (AnchorEntry entry : anchors.values()) {
                Location loc = entry.location;
                World world = loc.getWorld();
                if (world == null || !world.isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                    continue;
                }
                DecorationEffect effect = effects.get(entry.effectId);
                if (effect != null) {
                    effect.render(loc, tick);
                }
            }
        }, 0L, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        anchors.clear();
    }

    private static final class AnchorEntry {
        private final Location location;
        private final String effectId;

        private AnchorEntry(Location location, String effectId) {
            this.location = location;
            this.effectId = effectId;
        }
    }
}
