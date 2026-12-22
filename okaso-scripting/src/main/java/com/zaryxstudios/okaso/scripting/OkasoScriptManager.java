package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.OkasoAnimationRegistry;
import com.zaryxstudios.okaso.animation.decoration.DecorationManager;
import com.zaryxstudios.okaso.scripting.model.AnimationScript;
import com.zaryxstudios.okaso.scripting.model.ScriptStep;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class OkasoScriptManager {

    private final OkasoScriptContext context;
    private final Map<String, AnimationScript> openingScripts = new ConcurrentHashMap<>();
    private final Map<String, AnimationScript> decorationScripts = new ConcurrentHashMap<>();

    public OkasoScriptManager(OkasoScriptContext context) {
        this.context = context;
    }

    public void loadDirectory(File directory, OkasoAnimationRegistry animationRegistry, DecorationManager decorationManager) {
        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return;
        }
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".yml"));
        if (files == null) {
            return;
        }
        for (File file : files) {
            AnimationScript script = parseScript(file);
            registerCustomScript(script, animationRegistry, decorationManager);
        }
    }

    public void registerCustomScript(AnimationScript script, OkasoAnimationRegistry animationRegistry, DecorationManager decorationManager) {
        if (script == null || script.getId() == null) {
            return;
        }
        String id = script.getId().toUpperCase();
        if (script.getMode() == AnimationScript.Mode.DECORATION) {
            decorationScripts.put(id, script);
            if (decorationManager != null) {
                decorationManager.registerEffect(id, new ScriptedDecorationEffect(context, script));
            }
        } else {
            openingScripts.put(id, script);
            if (animationRegistry != null) {
                animationRegistry.register(id, new ScriptedOpeningAnimation(context, script));
            }
        }
    }

    public boolean playOpening(String id, Player player, Location location, Runnable onComplete) {
        AnimationScript script = getOpeningScript(id);
        if (script == null) {
            return false;
        }
        new ScriptedOpeningAnimation(context, script).play(player, location, null, onComplete);
        return true;
    }

    public AnimationScript getOpeningScript(String id) {
        return id == null ? null : openingScripts.get(id.toUpperCase());
    }

    public AnimationScript getDecorationScript(String id) {
        return id == null ? null : decorationScripts.get(id.toUpperCase());
    }

    public Set<String> getOpeningScriptIds() {
        return Collections.unmodifiableSet(openingScripts.keySet());
    }

    public Set<String> getDecorationScriptIds() {
        return Collections.unmodifiableSet(decorationScripts.keySet());
    }

    public void reload(File directory, OkasoAnimationRegistry animationRegistry, DecorationManager decorationManager) {
        for (String id : openingScripts.keySet()) {
            if (animationRegistry != null) {
                animationRegistry.unregister(id);
            }
        }
        for (String id : decorationScripts.keySet()) {
            if (decorationManager != null) {
                decorationManager.unregisterEffect(id);
            }
        }
        clear();
        loadDirectory(directory, animationRegistry, decorationManager);
    }

    public void clear() {
        openingScripts.clear();
        decorationScripts.clear();
    }

    private AnimationScript parseScript(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        String defaultId = file.getName().replaceFirst("\\.yml$", "");
        String id = config.getString("id", defaultId);
        String modeRaw = config.getString("mode", "OPENING").toUpperCase();
        AnimationScript.Mode mode;
        try {
            mode = AnimationScript.Mode.valueOf(modeRaw);
        } catch (IllegalArgumentException e) {
            mode = AnimationScript.Mode.OPENING;
        }

        AnimationScript script = new AnimationScript();
        script.setId(id);
        script.setMode(mode);
        script.setDurationTicks(config.getInt("duration-ticks", 40));
        script.setTickIntervalMs(config.getLong("tick-interval-ms", 50L));

        ConfigurationSection varsSection = config.getConfigurationSection("variables");
        if (varsSection != null) {
            Map<String, Double> vars = new HashMap<>();
            for (String key : varsSection.getKeys(false)) {
                vars.put(key.toLowerCase(), varsSection.getDouble(key));
            }
            script.setVariables(vars);
        }

        List<Map<?, ?>> rawSteps = config.getMapList("steps");
        List<ScriptStep> steps = new ArrayList<>(rawSteps.size());
        for (Map<?, ?> map : rawSteps) {
            steps.add(parseStep(map));
        }
        script.setSteps(steps);
        return script;
    }

    private ScriptStep parseStep(Map<?, ?> map) {
        ScriptStep step = new ScriptStep();
        step.setTick(getInt(map, "tick", 0));
        step.setEvery(getInt(map, "every", 0));
        step.setUntilTick(getInt(map, "until-tick", 0));
        step.setConditionExpr(getString(map, "condition", null));
        step.setAction(getString(map, "action", "PARTICLE"));
        step.setParticle(getString(map, "particle", "END_ROD"));
        step.setShape(getString(map, "shape", "POINT"));
        step.setRadiusExpr(getString(map, "radius", "1.0"));
        step.setHeightExpr(getString(map, "height", "2.0"));
        step.setCount(getInt(map, "count", 8));
        step.setSpeed(getDouble(map, "speed", 0.02));
        step.setOffsetXExpr(getString(map, "offset-x", "0"));
        step.setOffsetYExpr(getString(map, "offset-y", "0"));
        step.setOffsetZExpr(getString(map, "offset-z", "0"));
        step.setSound(getString(map, "sound", null));
        step.setVolumeExpr(getString(map, "volume", "1.0"));
        step.setPitchExpr(getString(map, "pitch", "1.0"));
        step.setTitle(getString(map, "title", null));
        step.setSubtitle(getString(map, "subtitle", null));
        step.setFireworkColor(getString(map, "firework-color", "AQUA"));
        step.setFireworkType(getString(map, "firework-type", "BALL"));
        step.setCommand(getString(map, "command", null));
        step.setMessage(getString(map, "message", null));
        step.setActionbar(getString(map, "actionbar", null));
        step.setLines(getStringList(map, "lines"));
        step.setDurationTicks(getInt(map, "duration-ticks", 20));
        step.setPotionType(getString(map, "potion-type", null));
        step.setAmplifier(getInt(map, "amplifier", 0));
        step.setMaterial(getString(map, "material", null));
        step.setModelId(getString(map, "model-id", null));
        step.setCustomModelData(getInt(map, "custom-model-data", 0));
        step.setTag(getString(map, "tag", "default"));
        step.setScaleExpr(getString(map, "scale", "1.0"));
        step.setYawExpr(getString(map, "yaw", "0"));
        step.setPitchModelExpr(getString(map, "pitch", "0"));
        step.setRollExpr(getString(map, "roll", "0"));
        step.setSmall(getBoolean(map, "small", false));
        step.setGlowing(getBoolean(map, "glowing", false));
        step.setVarName(getString(map, "var-name", null));
        step.setVarValueExpr(getString(map, "var-value", "0"));
        step.setVelocityXExpr(getString(map, "velocity-x", "0"));
        step.setVelocityYExpr(getString(map, "velocity-y", "0"));
        step.setVelocityZExpr(getString(map, "velocity-z", "0"));
        return step;
    }

    private String getString(Map<?, ?> map, String key, String def) {
        Object val = map.get(key);
        return val != null ? String.valueOf(val) : def;
    }

    private int getInt(Map<?, ?> map, String key, int def) {
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        if (val != null) {
            try {
                return Integer.parseInt(String.valueOf(val));
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    private double getDouble(Map<?, ?> map, String key, double def) {
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        if (val != null) {
            try {
                return Double.parseDouble(String.valueOf(val));
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    private boolean getBoolean(Map<?, ?> map, String key, boolean def) {
        Object val = map.get(key);
        if (val instanceof Boolean) {
            return (Boolean) val;
        }
        if (val != null) {
            return Boolean.parseBoolean(String.valueOf(val));
        }
        return def;
    }

    private List<String> getStringList(Map<?, ?> map, String key) {
        Object val = map.get(key);
        if (val instanceof List<?>) {
            List<?> raw = (List<?>) val;
            List<String> result = new ArrayList<>(raw.size());
            for (Object item : raw) {
                if (item != null) {
                    result.add(String.valueOf(item));
                }
            }
            return result;
        }
        return Collections.emptyList();
    }
}
