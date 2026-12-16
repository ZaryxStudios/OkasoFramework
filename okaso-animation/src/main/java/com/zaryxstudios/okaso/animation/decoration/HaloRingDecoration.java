package com.zaryxstudios.okaso.animation.decoration;

import org.bukkit.Location;
import org.bukkit.Particle;

public class HaloRingDecoration implements DecorationEffect {

    @Override
    public void render(Location location, long tick) {
        if (location == null || location.getWorld() == null || tick % 2 != 0) {
            return;
        }
        double angle = (tick * 0.15) % (Math.PI * 2.0);
        double radius = 1.1;
        Location p1 = location.clone().add(0.5 + Math.cos(angle) * radius, 1.8, 0.5 + Math.sin(angle) * radius);
        Location p2 = location.clone().add(0.5 + Math.cos(angle + Math.PI) * radius, 1.8, 0.5 + Math.sin(angle + Math.PI) * radius);
        location.getWorld().spawnParticle(Particle.END_ROD, p1, 1, 0.0, 0.0, 0.0, 0.0);
        location.getWorld().spawnParticle(Particle.END_ROD, p2, 1, 0.0, 0.0, 0.0, 0.0);
    }
}
