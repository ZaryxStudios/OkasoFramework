package com.zaryxstudios.okaso.animation.model3d;

import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class Model3DManager {

    private final Model3DProvider provider;
    private final Map<String, PersistentModel> persistentModels = new ConcurrentHashMap<>();
    private final Map<UUID, String> entityToModelKey = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, Model3DHandle>> sessionModels = new ConcurrentHashMap<>();
    private final AtomicLong tickCounter = new AtomicLong(0);
    private TaskHandle tickTask;

    public Model3DManager() {
        this(Model3DProvider.createDefault());
    }

    public Model3DManager(Model3DProvider provider) {
        this.provider = provider != null ? provider : Model3DProvider.createDefault();
    }

    public Model3DProvider getProvider() {
        return provider;
    }

    public void start(TaskScheduler scheduler) {
        if (tickTask != null || scheduler == null) {
            return;
        }
        tickTask = scheduler.runTimer(() -> {
            long tick = tickCounter.getAndIncrement();
            for (PersistentModel model : persistentModels.values()) {
                model.tick(tick);
            }
        }, 0L, 50L, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }
        for (PersistentModel model : persistentModels.values()) {
            model.handle.remove();
        }
        persistentModels.clear();
        entityToModelKey.clear();
        for (UUID sessionId : sessionModels.keySet()) {
            despawnSession(sessionId);
        }
        sessionModels.clear();
    }

    public Model3DHandle spawnPersistentModel(String key, Location blockLocation, Model3DSpec spec) {
        if (key == null || blockLocation == null || spec == null || !spec.isEnabled()) {
            return null;
        }
        removePersistentModel(key);
        Location spawnLoc = blockLocation.clone().add(
                0.5 + spec.getOffsetX(),
                spec.getOffsetY(),
                0.5 + spec.getOffsetZ()
        );
        ItemStack item = provider.resolve(spec.getModelId(), spec.getMaterial(), spec.getCustomModelData());
        Model3DHandle handle = Model3DHandle.spawn(spawnLoc, item, spec.isSmall(), spec.getScale());
        if (handle == null) {
            return null;
        }
        handle.setTransform((float) spec.getScale(), spec.getYaw(), spec.getPitch(), 0.0f);
        PersistentModel persistent = new PersistentModel(key, spawnLoc, spec, handle);
        persistentModels.put(key, persistent);
        if (handle.getUniqueId() != null) {
            entityToModelKey.put(handle.getUniqueId(), key);
        }
        return handle;
    }

    public void removePersistentModel(String key) {
        if (key == null) {
            return;
        }
        PersistentModel removed = persistentModels.remove(key);
        if (removed != null) {
            if (removed.handle.getUniqueId() != null) {
                entityToModelKey.remove(removed.handle.getUniqueId());
            }
            removed.handle.remove();
        }
    }

    public String getModelKeyByEntity(UUID entityId) {
        return entityId == null ? null : entityToModelKey.get(entityId);
    }

    public Model3DHandle spawnSessionModel(UUID sessionId, String tag, Location location, ItemStack item, boolean small, double scale) {
        if (sessionId == null || tag == null || location == null) {
            return null;
        }
        despawnSessionModel(sessionId, tag);
        Model3DHandle handle = Model3DHandle.spawn(location, item, small, scale);
        if (handle != null) {
            sessionModels.computeIfAbsent(sessionId, k -> new ConcurrentHashMap<>()).put(tag, handle);
        }
        return handle;
    }

    public Model3DHandle getSessionModel(UUID sessionId, String tag) {
        if (sessionId == null || tag == null) {
            return null;
        }
        Map<String, Model3DHandle> map = sessionModels.get(sessionId);
        return map == null ? null : map.get(tag);
    }

    public void setSessionModelGlowing(UUID sessionId, String tag, boolean glowing) {
        Model3DHandle handle = getSessionModel(sessionId, tag);
        if (handle != null) {
            handle.setGlowing(glowing);
        }
    }

    public void despawnSessionModel(UUID sessionId, String tag) {
        if (sessionId == null || tag == null) {
            return;
        }
        Map<String, Model3DHandle> map = sessionModels.get(sessionId);
        if (map != null) {
            Model3DHandle handle = map.remove(tag);
            if (handle != null) {
                handle.remove();
            }
        }
    }

    public void despawnSession(UUID sessionId) {
        if (sessionId == null) {
            return;
        }
        Map<String, Model3DHandle> map = sessionModels.remove(sessionId);
        if (map != null) {
            for (Model3DHandle handle : map.values()) {
                handle.remove();
            }
            map.clear();
        }
    }

    private static final class PersistentModel {
        private final String key;
        private final Location baseLocation;
        private final Model3DSpec spec;
        private final Model3DHandle handle;

        private PersistentModel(String key, Location baseLocation, Model3DSpec spec, Model3DHandle handle) {
            this.key = key;
            this.baseLocation = baseLocation;
            this.spec = spec;
            this.handle = handle;
        }

        private void tick(long tick) {
            if (!handle.isValid()) {
                return;
            }
            World world = baseLocation.getWorld();
            if (world == null || !world.isChunkLoaded(baseLocation.getBlockX() >> 4, baseLocation.getBlockZ() >> 4)) {
                return;
            }
            double bobOffset = Math.sin(tick * spec.getBobSpeed()) * spec.getBobAmplitude();
            Location target = baseLocation.clone().add(0.0, bobOffset, 0.0);
            handle.teleport(target);
            float yaw = (float) ((spec.getYaw() + tick * spec.getSpinSpeed()) % 360.0);
            handle.setTransform((float) spec.getScale(), yaw, spec.getPitch(), 0.0f);
        }
    }
}
