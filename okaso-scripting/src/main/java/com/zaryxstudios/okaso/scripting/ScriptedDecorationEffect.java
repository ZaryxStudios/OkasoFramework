package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.decoration.DecorationEffect;
import com.zaryxstudios.okaso.scripting.model.AnimationScript;
import com.zaryxstudios.okaso.scripting.model.ScriptStep;
import org.bukkit.Location;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

public class ScriptedDecorationEffect implements DecorationEffect {

    private final OkasoScriptContext context;
    private final AnimationScript script;

    public ScriptedDecorationEffect(OkasoScriptContext context, AnimationScript script) {
        this.context = context;
        this.script = script;
    }

    @Override
    public void render(Location location, long tick) {
        if (script == null || location == null || location.getWorld() == null) {
            return;
        }
        int duration = Math.max(1, script.getDurationTicks());
        int localTick = (int) (tick % duration);
        String key = location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
        UUID sessionId = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
        Map<String, Double> vars = ScriptExecutor.buildVars(localTick, duration, script.getVariables());
        for (ScriptStep step : script.getSteps()) {
            if (ScriptExecutor.matchesTick(step, localTick)) {
                ScriptExecutor.executeStep(context, sessionId, null, location, step, vars);
            }
        }
    }
}
