package com.zaryxstudios.okaso.scripting.model;

import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Data
public class AnimationScript {

    public enum Mode {
        OPENING,
        DECORATION
    }

    private String id;
    private Mode mode = Mode.OPENING;
    private int durationTicks = 40;
    private long tickIntervalMs = 50L;
    private Map<String, Double> variables = Collections.emptyMap();
    private List<ScriptStep> steps = Collections.emptyList();
}
