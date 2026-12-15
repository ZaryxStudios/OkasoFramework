package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.OkasoAnimation;
import com.zaryxstudios.okaso.animation.OkasoAnimationRegistry;
import com.zaryxstudios.okaso.scripting.model.AnimationScript;
import com.zaryxstudios.okaso.scripting.model.ScriptStep;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CustomScriptAnimationBuilder {

    private final String id;
    private AnimationScript.Mode mode = AnimationScript.Mode.OPENING;
    private int durationTicks = 40;
    private long tickIntervalMs = 50L;
    private final Map<String, Double> variables = new HashMap<>();
    private final List<ScriptStep> steps = new ArrayList<>();

    private CustomScriptAnimationBuilder(String id) {
        this.id = id;
    }

    public static CustomScriptAnimationBuilder create(String id) {
        return new CustomScriptAnimationBuilder(id);
    }

    public CustomScriptAnimationBuilder mode(AnimationScript.Mode mode) {
        if (mode != null) {
            this.mode = mode;
        }
        return this;
    }

    public CustomScriptAnimationBuilder durationTicks(int durationTicks) {
        this.durationTicks = Math.max(1, durationTicks);
        return this;
    }

    public CustomScriptAnimationBuilder tickIntervalMs(long tickIntervalMs) {
        this.tickIntervalMs = Math.max(1L, tickIntervalMs);
        return this;
    }

    public CustomScriptAnimationBuilder variable(String name, double value) {
        if (name != null && !name.isEmpty()) {
            this.variables.put(name.toLowerCase(), value);
        }
        return this;
    }

    public CustomScriptAnimationBuilder step(ScriptStep step) {
        if (step != null) {
            this.steps.add(step);
        }
        return this;
    }

    public CustomScriptAnimationBuilder step(Consumer<ScriptStep> configurator) {
        if (configurator != null) {
            ScriptStep step = new ScriptStep();
            configurator.accept(step);
            this.steps.add(step);
        }
        return this;
    }

    public AnimationScript build() {
        AnimationScript script = new AnimationScript();
        script.setId(id);
        script.setMode(mode);
        script.setDurationTicks(durationTicks);
        script.setTickIntervalMs(tickIntervalMs);
        script.setVariables(new HashMap<>(variables));
        script.setSteps(new ArrayList<>(steps));
        return script;
    }

    public OkasoAnimation<Void> buildAnimation(OkasoScriptContext context) {
        return new ScriptedOpeningAnimation(context, build());
    }

    public void register(OkasoScriptContext context, OkasoAnimationRegistry registry) {
        if (registry != null && id != null) {
            registry.register(id, buildAnimation(context));
        }
    }
}
