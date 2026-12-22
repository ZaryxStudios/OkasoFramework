package com.zaryxstudios.okaso.animation.decoration;

import org.bukkit.Location;
import org.bukkit.Particle;

public class HelixAuraDecoration implements DecorationEffect {

    @Override
    public void render(Location location, long tick) {
        if (location == null || location.getWorld() == null || tick % 2 != 0) {
            return;
        }
        double angle = (tick * 0.2) % (Math.PI * 2.0);
        double y = ((tick % 40) / 40.0) * 2.2;
        double radius = 0.9;
        Location p1 = location.clone().add(0.5 + Math.cos(angle) * radius, y, 0.5 + Math.sin(angle) * radius);
        Location p2 = location.clone().add(0.5 + Math.cos(angle + Math.PI) * radius, y, 0.5 + Math.sin(angle + Math.PI) * radius);
        location.getWorld().spawnParticle(Particle.SPELL_WITCH, p1, 1, 0.0, 0.0, 0.0, 0.0);
        location.getWorld().spawnParticle(Particle.SPELL_WITCH, p2, 1, 0.0, 0.0, 0.0, 0.0);
    }
}
