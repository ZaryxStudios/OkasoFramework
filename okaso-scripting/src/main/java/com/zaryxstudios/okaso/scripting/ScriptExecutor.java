package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.model3d.Model3DHandle;
import com.zaryxstudios.okaso.animation.model3d.Model3DManager;
import com.zaryxstudios.okaso.common.hologram.HologramManager;
import com.zaryxstudios.okaso.common.hologram.OkasoHologram;
import com.zaryxstudios.okaso.common.particle.ParticleManager;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import com.zaryxstudios.okaso.particle.ParticleBuilder;
import com.zaryxstudios.okaso.particle.ParticleShape;
import com.zaryxstudios.okaso.scripting.model.ScriptExpressionEvaluator;
import com.zaryxstudios.okaso.scripting.model.ScriptStep;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class ScriptExecutor {

    public static final Map<String, ScriptAction> ACTIONS = new ConcurrentHashMap<>();

    static {
        registerDefaultActions();
    }

    private ScriptExecutor() {
    }

    public static void registerAction(String name, ScriptAction action) {
        if (name != null && action != null) {
            ACTIONS.put(name.toUpperCase(), action);
        }
    }

    public static Map<String, Double> buildVars(int tick, int duration, Map<String, Double> customVars) {
        Map<String, Double> vars = new HashMap<>();
        if (customVars != null) {
            for (Map.Entry<String, Double> entry : customVars.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    vars.put(entry.getKey().toLowerCase(), entry.getValue());
                }
            }
        }
        double d = Math.max(1, duration);
        double progress = Math.min(1.0, tick / d);
        double remaining = Math.max(0.0, duration - tick);
        vars.put("tick", (double) tick);
        vars.put("t", (double) tick);
        vars.put("progress", progress);
        vars.put("p", progress);
        vars.put("duration", (double) duration);
        vars.put("remaining", remaining);
        return vars;
    }

    public static boolean matchesTick(ScriptStep step, int tick) {
        if (tick < step.getTick()) {
            return false;
        }
        if (step.getUntilTick() > 0 && tick > step.getUntilTick()) {
            return false;
        }
        if (step.getEvery() <= 0) {
            return tick == step.getTick();
        }
        return (tick - step.getTick()) % step.getEvery() == 0;
    }

    public static void executeStep(OkasoScriptContext context, UUID sessionId, Player player, Location center, ScriptStep step, Map<String, Double> vars) {
        if (!ScriptExpressionEvaluator.evaluateCondition(step.getConditionExpr(), vars)) {
            return;
        }
        String actionKey = step.getAction() != null ? step.getAction().toUpperCase() : "PARTICLE";
        ScriptAction action = ACTIONS.get(actionKey);
        if (action != null) {
            action.execute(context, sessionId, player, center, step, vars);
        }
    }

    public static String formatVariables(OkasoScriptContext context, String text, Player player, Map<String, Double> vars) {
        if (text == null) {
            return "";
        }
        String playerName = player != null ? player.getName() : "";
        int tick = vars != null && vars.containsKey("tick") ? vars.get("tick").intValue() : 0;
        int duration = vars != null && vars.containsKey("duration") ? vars.get("duration").intValue() : 0;
        int remaining = vars != null && vars.containsKey("remaining") ? vars.get("remaining").intValue() : 0;
        int progressPct = vars != null && vars.containsKey("progress") ? (int) Math.round(vars.get("progress") * 100.0) : 0;
        String formatted = text
                .replace("%player%", playerName)
                .replace("%progress%", String.valueOf(progressPct))
                .replace("%tick%", String.valueOf(tick))
                .replace("%duration%", String.valueOf(duration))
                .replace("%remaining%", String.valueOf(remaining));
        return context != null ? context.colorize(formatted) : formatted;
    }

    private static Location resolveLocation(Location center, ScriptStep step, Map<String, Double> vars) {
        double ox = ScriptExpressionEvaluator.evaluate(step.getOffsetXExpr(), vars, 0.0);
        double oy = ScriptExpressionEvaluator.evaluate(step.getOffsetYExpr(), vars, 0.0);
        double oz = ScriptExpressionEvaluator.evaluate(step.getOffsetZExpr(), vars, 0.0);
        return center.clone().add(ox, oy, oz);
    }

    private static void registerDefaultActions() {
        registerAction("PARTICLE", (context, sessionId, player, center, step, vars) -> {
            ParticleManager pm = context.getParticleManager();
            if (pm == null || center == null) {
                return;
            }
            Particle particle;
            try {
                particle = Particle.valueOf(step.getParticle().toUpperCase());
            } catch (Throwable e) {
                particle = Particle.END_ROD;
            }
            ParticleShape shape;
            try {
                shape = ParticleShape.valueOf(step.getShape().toUpperCase());
            } catch (Throwable e) {
                shape = ParticleShape.POINT;
            }
            double radius = ScriptExpressionEvaluator.evaluate(step.getRadiusExpr(), vars, 1.0);
            double height = ScriptExpressionEvaluator.evaluate(step.getHeightExpr(), vars, 2.0);
            Location loc = resolveLocation(center, step, vars);
            ParticleBuilder.create(particle)
                    .shape(shape)
                    .radius(radius)
                    .height(height)
                    .count(step.getCount())
                    .speed(step.getSpeed())
                    .play(pm, loc);
        });

        registerAction("SOUND", (context, sessionId, player, center, step, vars) -> {
            if (step.getSound() == null || center == null || center.getWorld() == null) {
                return;
            }
            try {
                Sound sound = Sound.valueOf(step.getSound().toUpperCase());
                float volume = (float) ScriptExpressionEvaluator.evaluate(step.getVolumeExpr(), vars, 1.0);
                float pitch = (float) ScriptExpressionEvaluator.evaluate(step.getPitchExpr(), vars, 1.0);
                center.getWorld().playSound(center, sound, volume, pitch);
            } catch (Throwable ignored) {
            }
        });

        registerAction("TITLE", (context, sessionId, player, center, step, vars) -> {
            if (player == null) {
                return;
            }
            String title = formatVariables(context, step.getTitle(), player, vars);
            String subtitle = formatVariables(context, step.getSubtitle(), player, vars);
            player.sendTitle(title, subtitle, 5, 20, 5);
        });

        registerAction("FIREWORK", (context, sessionId, player, center, step, vars) -> {
            if (center == null || center.getWorld() == null) {
                return;
            }
            Location loc = resolveLocation(center, step, vars);
            Firework fw = center.getWorld().spawn(loc, Firework.class);
            FireworkMeta meta = fw.getFireworkMeta();
            Color color = parseColor(step.getFireworkColor());
            FireworkEffect.Type type;
            try {
                type = FireworkEffect.Type.valueOf(step.getFireworkType().toUpperCase());
            } catch (Throwable e) {
                type = FireworkEffect.Type.BALL;
            }
            meta.addEffect(FireworkEffect.builder().withColor(color).with(type).build());
            meta.setPower(0);
            fw.setFireworkMeta(meta);
        });

        registerAction("COMMAND", (context, sessionId, player, center, step, vars) -> {
            if (step.getCommand() == null || step.getCommand().isEmpty()) {
                return;
            }
            String cmd = step.getCommand().replace("%player%", player != null ? player.getName() : "");
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        });

        registerAction("MESSAGE", (context, sessionId, player, center, step, vars) -> {
            if (player != null && step.getMessage() != null) {
                player.sendMessage(formatVariables(context, step.getMessage(), player, vars));
            }
        });

        registerAction("BROADCAST", (context, sessionId, player, center, step, vars) -> {
            if (step.getMessage() != null) {
                Bukkit.broadcastMessage(formatVariables(context, step.getMessage(), player, vars));
            }
        });

        registerAction("ACTIONBAR", (context, sessionId, player, center, step, vars) -> {
            if (player != null && step.getActionbar() != null) {
                String msg = formatVariables(context, step.getActionbar(), player, vars);
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(msg));
            }
        });

        registerAction("LIGHTNING", (context, sessionId, player, center, step, vars) -> {
            if (center != null && center.getWorld() != null) {
                center.getWorld().strikeLightningEffect(resolveLocation(center, step, vars));
            }
        });

        registerAction("HOLOGRAM", (context, sessionId, player, center, step, vars) -> {
            HologramManager hm = context.getHologramManager();
            TaskScheduler scheduler = context.getTaskScheduler();
            if (hm == null || center == null || step.getLines().isEmpty()) {
                return;
            }
            Location loc = resolveLocation(center, step, vars);
            List<String> lines = new ArrayList<>(step.getLines().size());
            for (String line : step.getLines()) {
                lines.add(formatVariables(context, line, player, vars));
            }
            String holoId = "script_" + UUID.randomUUID();
            OkasoHologram hologram = hm.createHologram(holoId);
            if (hologram != null) {
                for (String line : lines) {
                    hologram.addLine(line);
                }
                hologram.spawn(loc);
                if (scheduler != null && step.getDurationTicks() > 0) {
                    scheduler.runLater(() -> hm.removeHologram(holoId), step.getDurationTicks() * 50L, TimeUnit.MILLISECONDS);
                }
            }
        });

        registerAction("POTION", (context, sessionId, player, center, step, vars) -> {
            if (player == null || step.getPotionType() == null) {
                return;
            }
            PotionEffectType type = PotionEffectType.getByName(step.getPotionType().toUpperCase());
            if (type != null) {
                player.addPotionEffect(new PotionEffect(type, step.getDurationTicks(), step.getAmplifier()));
            }
        });

        registerAction("FLOATING_ITEM", (context, sessionId, player, center, step, vars) -> {
            if (center == null || center.getWorld() == null || step.getMaterial() == null) {
                return;
            }
            Material mat = Material.matchMaterial(step.getMaterial());
            if (mat == null) {
                return;
            }
            Location loc = resolveLocation(center, step, vars);
            World world = loc.getWorld();
            Item item = world.dropItem(loc, new ItemStack(mat));
            item.setPickupDelay(Integer.MAX_VALUE);
            item.setGravity(false);
            TaskScheduler scheduler = context.getTaskScheduler();
            if (scheduler != null && step.getDurationTicks() > 0) {
                scheduler.runLater(item::remove, step.getDurationTicks() * 50L, TimeUnit.MILLISECONDS);
            }
        });

        registerAction("SPAWN_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d == null || center == null) {
                return;
            }
            Material mat = step.getMaterial() != null ? Material.matchMaterial(step.getMaterial()) : Material.CHEST;
            ItemStack item = m3d.getProvider().resolve(step.getModelId(), mat, step.getCustomModelData());
            double scale = ScriptExpressionEvaluator.evaluate(step.getScaleExpr(), vars, 1.0);
            float yaw = (float) ScriptExpressionEvaluator.evaluate(step.getYawExpr(), vars, 0.0);
            float pitch = (float) ScriptExpressionEvaluator.evaluate(step.getPitchModelExpr(), vars, 0.0);
            float roll = (float) ScriptExpressionEvaluator.evaluate(step.getRollExpr(), vars, 0.0);
            Location loc = resolveLocation(center, step, vars);
            Model3DHandle handle = m3d.spawnSessionModel(sessionId, step.getTag(), loc, item, step.isSmall(), scale);
            if (handle != null) {
                handle.setTransform((float) scale, yaw, pitch, roll);
            }
        });

        registerAction("MOVE_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d == null || center == null) {
                return;
            }
            Model3DHandle handle = m3d.getSessionModel(sessionId, step.getTag());
            if (handle != null) {
                handle.teleport(resolveLocation(center, step, vars));
                float scale = (float) ScriptExpressionEvaluator.evaluate(step.getScaleExpr(), vars, 1.0);
                float yaw = (float) ScriptExpressionEvaluator.evaluate(step.getYawExpr(), vars, 0.0);
                float pitch = (float) ScriptExpressionEvaluator.evaluate(step.getPitchModelExpr(), vars, 0.0);
                float roll = (float) ScriptExpressionEvaluator.evaluate(step.getRollExpr(), vars, 0.0);
                handle.setTransform(scale, yaw, pitch, roll);
            }
        });

        registerAction("ROTATE_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d == null) {
                return;
            }
            Model3DHandle handle = m3d.getSessionModel(sessionId, step.getTag());
            if (handle != null) {
                float scale = (float) ScriptExpressionEvaluator.evaluate(step.getScaleExpr(), vars, 1.0);
                float yaw = (float) ScriptExpressionEvaluator.evaluate(step.getYawExpr(), vars, 0.0);
                float pitch = (float) ScriptExpressionEvaluator.evaluate(step.getPitchModelExpr(), vars, 0.0);
                float roll = (float) ScriptExpressionEvaluator.evaluate(step.getRollExpr(), vars, 0.0);
                handle.setTransform(scale, yaw, pitch, roll);
            }
        });

        registerAction("SWAP_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d == null) {
                return;
            }
            Model3DHandle handle = m3d.getSessionModel(sessionId, step.getTag());
            if (handle != null) {
                Material mat = step.getMaterial() != null ? Material.matchMaterial(step.getMaterial()) : Material.CHEST;
                ItemStack item = m3d.getProvider().resolve(step.getModelId(), mat, step.getCustomModelData());
                handle.setItem(item);
            }
        });

        registerAction("SCALE_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d == null) {
                return;
            }
            Model3DHandle handle = m3d.getSessionModel(sessionId, step.getTag());
            if (handle != null) {
                float scale = (float) ScriptExpressionEvaluator.evaluate(step.getScaleExpr(), vars, 1.0);
                handle.setScale(scale);
            }
        });

        registerAction("GLOW_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d != null) {
                m3d.setSessionModelGlowing(sessionId, step.getTag(), step.isGlowing());
            }
        });

        registerAction("DESPAWN_MODEL", (context, sessionId, player, center, step, vars) -> {
            Model3DManager m3d = context.getModel3DManager();
            if (m3d != null) {
                m3d.despawnSessionModel(sessionId, step.getTag());
            }
        });
    }

    private static Color parseColor(String value) {
        if (value == null || value.isEmpty()) {
            return Color.AQUA;
        }
        if (value.startsWith("#") && value.length() == 7) {
            try {
                int rgb = Integer.parseInt(value.substring(1), 16);
                return Color.fromRGB(rgb);
            } catch (NumberFormatException ignored) {
            }
        }
        switch (value.toUpperCase()) {
            case "RED":
                return Color.RED;
            case "BLUE":
                return Color.BLUE;
            case "GREEN":
                return Color.GREEN;
            case "YELLOW":
                return Color.YELLOW;
            case "ORANGE":
                return Color.ORANGE;
            case "PURPLE":
                return Color.PURPLE;
            case "WHITE":
                return Color.WHITE;
            case "BLACK":
                return Color.BLACK;
            default:
                return Color.AQUA;
        }
    }
}
