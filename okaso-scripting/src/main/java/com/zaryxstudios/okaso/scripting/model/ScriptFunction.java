package com.zaryxstudios.okaso.scripting.model;

@FunctionalInterface
public interface ScriptFunction {
    double apply(double[] args);
}
