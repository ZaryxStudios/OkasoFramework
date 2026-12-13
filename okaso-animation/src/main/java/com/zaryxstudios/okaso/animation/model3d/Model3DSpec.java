package com.zaryxstudios.okaso.animation.model3d;

import lombok.Data;
import org.bukkit.Material;

@Data
public class Model3DSpec {
    private boolean enabled = false;
    private String modelId = "";
    private Material material = Material.CHEST;
    private int customModelData = 0;
    private double scale = 1.0;
    private double offsetX = 0.0;
    private double offsetY = 0.5;
    private double offsetZ = 0.0;
    private float yaw = 0.0f;
    private float pitch = 0.0f;
    private boolean small = false;
    private double spinSpeed = 2.0;
    private double bobAmplitude = 0.1;
    private double bobSpeed = 0.15;
}
