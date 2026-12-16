package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.OkasoAnimation;
import com.zaryxstudios.okaso.common.task.TaskHandle;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import com.zaryxstudios.okaso.scripting.model.AnimationScript;
import com.zaryxstudios.okaso.scripting.model.ScriptStep;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ScriptedOpeningAnimation implements OkasoAnimation<Void> {

    private final OkasoScriptContext context;
    private final AnimationScript script;

    public ScriptedOpeningAnimation(OkasoScriptContext context, AnimationScript script) {
        this.context = context;
        this.script = script;
    }

    public AnimationScript getScript() {
        return script;
    }

    @Override
    public void play(Player player, Location location, Void payload, Runnable onComplete) {
        TaskScheduler scheduler = context.getTaskScheduler();
        if (scheduler == null || script == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        UUID sessionId = UUID.randomUUID();
        AtomicInteger tickCounter = new AtomicInteger(0);
        int duration = Math.max(1, script.getDurationTicks());
        long interval = Math.max(1L, script.getTickIntervalMs());
        final TaskHandle[] handleRef = new TaskHandle[1];
        handleRef[0] = scheduler.runTimer(() -> {
            int tick = tickCounter.getAndIncrement();
            if (tick >= duration || (player != null && !player.isOnline())) {
                if (handleRef[0] != null) {
                    handleRef[0].cancel();
                }
                if (context.getModel3DManager() != null) {
                    context.getModel3DManager().despawnSession(sessionId);
                }
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }
            Map<String, Double> vars = ScriptExecutor.buildVars(tick, duration, script.getVariables());
            for (ScriptStep step : script.getSteps()) {
                if (ScriptExecutor.matchesTick(step, tick)) {
                    ScriptExecutor.executeStep(context, sessionId, player, location, step, vars);
                }
            }
        }, 0L, interval, TimeUnit.MILLISECONDS);
    }
}
