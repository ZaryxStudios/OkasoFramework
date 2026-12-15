package com.zaryxstudios.okaso.animation.model3d;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.UUID;

public class Model3DHandle {

    private static final boolean ITEM_DISPLAY_SUPPORTED;
    private static Class<?> itemDisplayClass;
    private static Method setItemStackMethod;
    private static Method setTransformationMethod;
    private static Class<?> transformationClass;
    private static Constructor<?> transformationConstructor;
    private static Class<?> vector3fClass;
    private static Constructor<?> vector3fConstructor;
    private static Class<?> quaternionfClass;
    private static Method rotateYXZMethod;
    private static Class<?> billboardClass;
    private static Method setBillboardMethod;
    private static Method setViewRangeMethod;

    static {
        boolean supported = false;
        try {
            itemDisplayClass = Class.forName("org.bukkit.entity.ItemDisplay");
            setItemStackMethod = itemDisplayClass.getMethod("setItemStack", ItemStack.class);
            transformationClass = Class.forName("org.bukkit.util.Transformation");
            setTransformationMethod = itemDisplayClass.getMethod("setTransformation", transformationClass);
            vector3fClass = Class.forName("org.joml.Vector3f");
            quaternionfClass = Class.forName("org.joml.Quaternionf");
            vector3fConstructor = vector3fClass.getConstructor(float.class, float.class, float.class);
            transformationConstructor = transformationClass.getConstructor(
                    vector3fClass, quaternionfClass, vector3fClass, quaternionfClass
            );
            rotateYXZMethod = quaternionfClass.getMethod("rotateYXZ", float.class, float.class, float.class);
            billboardClass = Class.forName("org.bukkit.entity.Display$Billboard");
            setBillboardMethod = itemDisplayClass.getMethod("setBillboard", billboardClass);
            setViewRangeMethod = itemDisplayClass.getMethod("setViewRange", float.class);
            supported = true;
        } catch (Throwable ignored) {
        }
        ITEM_DISPLAY_SUPPORTED = supported;
    }

    private final Entity entity;
    private final boolean usingItemDisplay;
    private float currentScale = 1.0f;
    private float currentYaw = 0.0f;
    private float currentPitch = 0.0f;
    private float currentRoll = 0.0f;

    private Model3DHandle(Entity entity, boolean usingItemDisplay) {
        this.entity = entity;
        this.usingItemDisplay = usingItemDisplay;
    }

    public static Model3DHandle spawn(Location location, ItemStack item, boolean small, double scale) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        World world = location.getWorld();
        if (ITEM_DISPLAY_SUPPORTED) {
            try {
                EntityType type = EntityType.valueOf("ITEM_DISPLAY");
                Entity entity = world.spawnEntity(location, type);
                Model3DHandle handle = new Model3DHandle(entity, true);
                handle.setItem(item);
                handle.setTransform((float) scale, 0.0f, 0.0f, 0.0f);
                return handle;
            } catch (Throwable ignored) {
            }
        }
        ArmorStand stand = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        stand.setSmall(small || scale < 0.75);
        Model3DHandle handle = new Model3DHandle(stand, false);
        handle.setItem(item);
        return handle;
    }

    public void setItem(ItemStack item) {
        if (entity == null || !entity.isValid()) {
            return;
        }
        if (usingItemDisplay) {
            try {
                setItemStackMethod.invoke(entity, item);
            } catch (Throwable ignored) {
            }
        } else if (entity instanceof ArmorStand) {
            EntityEquipment equipment = ((ArmorStand) entity).getEquipment();
            if (equipment != null) {
                equipment.setHelmet(item);
            }
        }
    }

    public void setTransform(float scale, float yawDeg, float pitchDeg, float rollDeg) {
        this.currentScale = scale;
        this.currentYaw = yawDeg;
        this.currentPitch = pitchDeg;
        this.currentRoll = rollDeg;
        if (entity == null || !entity.isValid()) {
            return;
        }
        if (usingItemDisplay) {
            try {
                Object translation = vector3fConstructor.newInstance(0.0f, 0.0f, 0.0f);
                Object scaleVec = vector3fConstructor.newInstance(scale, scale, scale);
                Object leftRot = quaternionfClass.getConstructor().newInstance();
                rotateYXZMethod.invoke(
                        leftRot,
                        (float) Math.toRadians(yawDeg),
                        (float) Math.toRadians(pitchDeg),
                        (float) Math.toRadians(rollDeg)
                );
                Object rightRot = quaternionfClass.getConstructor().newInstance();
                Object transformation = transformationConstructor.newInstance(translation, leftRot, scaleVec, rightRot);
                setTransformationMethod.invoke(entity, transformation);
            } catch (Throwable ignored) {
            }
        } else if (entity instanceof ArmorStand) {
            ArmorStand stand = (ArmorStand) entity;
            stand.setSmall(scale < 0.75f);
            stand.setHeadPose(new EulerAngle(
                    Math.toRadians(pitchDeg),
                    Math.toRadians(yawDeg),
                    Math.toRadians(rollDeg)
            ));
        }
    }

    public void setScale(float scale) {
        setTransform(scale, currentYaw, currentPitch, currentRoll);
    }

    public void setRotation(float yawDeg, float pitchDeg, float rollDeg) {
        setTransform(currentScale, yawDeg, pitchDeg, rollDeg);
    }

    public void setGlowing(boolean glowing) {
        if (entity != null && entity.isValid()) {
            entity.setGlowing(glowing);
        }
    }

    public void setCustomName(String name) {
        if (entity != null && entity.isValid()) {
            entity.setCustomName(name);
            entity.setCustomNameVisible(name != null && !name.isEmpty());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setBillboard(String mode) {
        if (!usingItemDisplay || entity == null || !entity.isValid() || mode == null || setBillboardMethod == null) {
            return;
        }
        try {
            Object enumVal = Enum.valueOf((Class<Enum>) billboardClass, mode.toUpperCase());
            setBillboardMethod.invoke(entity, enumVal);
        } catch (Throwable ignored) {
        }
    }

    public void setViewRange(float range) {
        if (!usingItemDisplay || entity == null || !entity.isValid() || setViewRangeMethod == null) {
            return;
        }
        try {
            setViewRangeMethod.invoke(entity, range);
        } catch (Throwable ignored) {
        }
    }

    public void teleport(Location location) {
        if (entity != null && entity.isValid() && location != null) {
            entity.teleport(location);
        }
    }

    public void remove() {
        if (entity != null && entity.isValid()) {
            entity.remove();
        }
    }

    public boolean isValid() {
        return entity != null && entity.isValid();
    }

    public UUID getUniqueId() {
        return entity == null ? null : entity.getUniqueId();
    }

    public Location getLocation() {
        return entity == null ? null : entity.getLocation();
    }
}
