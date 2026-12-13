package com.zaryxstudios.okaso.animation.decoration;

import org.bukkit.Location;

@FunctionalInterface
public interface DecorationEffect {
    void render(Location location, long tick);
}
