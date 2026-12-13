package com.zaryxstudios.okaso.animation.model3d;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;

public interface Model3DProvider {

    ItemStack resolve(String modelId, Material fallbackMaterial, int customModelData);

    static Model3DProvider createDefault() {
        return (modelId, fallbackMaterial, customModelData) -> {
            if (modelId != null && !modelId.isEmpty()) {
                ItemStack external = resolveExternal(modelId);
                if (external != null) {
                    return external;
                }
            }
            Material mat = fallbackMaterial != null ? fallbackMaterial : Material.CHEST;
            ItemStack item = new ItemStack(mat);
            if (customModelData > 0) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setCustomModelData(customModelData);
                    item.setItemMeta(meta);
                }
            }
            return item;
        };
    }

    static ItemStack resolveExternal(String modelId) {
        String lower = modelId.toLowerCase();
        if (lower.startsWith("itemsadder:")) {
            return resolveItemsAdder(modelId.substring("itemsadder:".length()));
        }
        if (lower.startsWith("oraxen:")) {
            return resolveOraxen(modelId.substring("oraxen:".length()));
        }
        ItemStack ia = resolveItemsAdder(modelId);
        if (ia != null) {
            return ia;
        }
        return resolveOraxen(modelId);
    }

    static ItemStack resolveItemsAdder(String id) {
        try {
            Class<?> customStackClass = Class.forName("dev.lone.itemsadder.api.CustomStack");
            Method getInstance = customStackClass.getMethod("getInstance", String.class);
            Object instance = getInstance.invoke(null, id);
            if (instance != null) {
                Method getItemStack = customStackClass.getMethod("getItemStack");
                Object result = getItemStack.invoke(instance);
                if (result instanceof ItemStack) {
                    return ((ItemStack) result).clone();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static ItemStack resolveOraxen(String id) {
        try {
            Class<?> oraxenItemsClass = Class.forName("io.th0rgal.oraxen.api.OraxenItems");
            Method getItemById = oraxenItemsClass.getMethod("getItemById", String.class);
            Object builder = getItemById.invoke(null, id);
            if (builder != null) {
                Method build = builder.getClass().getMethod("build");
                Object result = build.invoke(builder);
                if (result instanceof ItemStack) {
                    return ((ItemStack) result).clone();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
