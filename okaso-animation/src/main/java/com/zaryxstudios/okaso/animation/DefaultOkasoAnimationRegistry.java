package com.zaryxstudios.okaso.animation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultOkasoAnimationRegistry implements OkasoAnimationRegistry {

    private final Map<String, OkasoAnimation<?>> animations = new ConcurrentHashMap<>();

    @Override
    public <T> void register(String id, OkasoAnimation<T> animation) {
        if (id == null || animation == null) {
            return;
        }
        animations.put(id.toUpperCase(), animation);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> OkasoAnimation<T> get(String id) {
        if (id == null) {
            return null;
        }
        return (OkasoAnimation<T>) animations.get(id.toUpperCase());
    }

    @Override
    public void unregister(String id) {
        if (id != null) {
            animations.remove(id.toUpperCase());
        }
    }

    @Override
    public void clear() {
        animations.clear();
    }
}
