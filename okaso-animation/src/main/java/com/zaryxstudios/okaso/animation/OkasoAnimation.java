package com.zaryxstudios.okaso.animation;

import org.bukkit.Location;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface OkasoAnimation<T> {
    void play(Player player, Location location, T payload, Runnable onComplete);
}
