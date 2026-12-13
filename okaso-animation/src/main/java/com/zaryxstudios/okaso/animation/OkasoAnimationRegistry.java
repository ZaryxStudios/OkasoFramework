package com.zaryxstudios.okaso.animation;

public interface OkasoAnimationRegistry {
    <T> void register(String id, OkasoAnimation<T> animation);

    <T> OkasoAnimation<T> get(String id);

    void unregister(String id);

    void clear();
}
