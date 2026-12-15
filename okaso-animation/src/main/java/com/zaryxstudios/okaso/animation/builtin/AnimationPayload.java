package com.zaryxstudios.okaso.animation.builtin;

import lombok.Builder;
import lombok.Data;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;

@Data
@Builder
public class AnimationPayload {
    @Builder.Default
    private ItemStack primaryItem = new ItemStack(Material.ENDER_CHEST);
    @Builder.Default
    private ItemStack secondaryItem = new ItemStack(Material.NETHER_STAR);
    @Builder.Default
    private String displayName = "";
    @Builder.Default
    private Particle particle = Particle.END_ROD;
    @Builder.Default
    private Sound sound = Sound.ENTITY_EXPERIENCE_ORB_PICKUP;
}
