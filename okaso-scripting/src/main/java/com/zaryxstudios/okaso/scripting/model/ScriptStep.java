package com.zaryxstudios.okaso.scripting.model;

import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
public class ScriptStep {
    private int tick = 0;
    private int every = 0;
    private int untilTick = 0;
    private String conditionExpr = null;
    private String action = "PARTICLE";
    private String particle = "END_ROD";
    private String shape = "POINT";
    private String radiusExpr = "1.0";
    private String heightExpr = "2.0";
    private int count = 8;
    private double speed = 0.02;
    private String offsetXExpr = "0";
    private String offsetYExpr = "0";
    private String offsetZExpr = "0";
    private String sound = null;
    private String volumeExpr = "1.0";
    private String pitchExpr = "1.0";
    private String title = null;
    private String subtitle = null;
    private String fireworkColor = "AQUA";
    private String fireworkType = "BALL";
    private String command = null;
    private String message = null;
    private String actionbar = null;
    private List<String> lines = Collections.emptyList();
    private int durationTicks = 20;
    private String potionType = null;
    private int amplifier = 0;
    private String material = null;
    private String modelId = null;
    private int customModelData = 0;
    private String tag = "default";
    private String scaleExpr = "1.0";
    private String yawExpr = "0";
    private String pitchModelExpr = "0";
    private String rollExpr = "0";
    private boolean small = false;
    private boolean glowing = false;
    private String varName = null;
    private String varValueExpr = "0";
    private String velocityXExpr = "0";
    private String velocityYExpr = "0";
    private String velocityZExpr = "0";
}
