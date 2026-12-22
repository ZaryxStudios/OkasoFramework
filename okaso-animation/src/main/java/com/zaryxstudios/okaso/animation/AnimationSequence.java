package com.zaryxstudios.okaso.animation;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AnimationSequence<T> implements OkasoAnimation<T> {

    private final List<OkasoAnimation<T>> steps;

    public AnimationSequence(List<OkasoAnimation<T>> steps) {
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
    }

    @SafeVarargs
    public AnimationSequence(OkasoAnimation<T>... steps) {
        this.steps = steps != null ? new ArrayList<>(Arrays.asList(steps)) : new ArrayList<>();
    }

    @Override
    public void play(Player player, Location location, T payload, Runnable onComplete) {
        playStep(0, player, location, payload, onComplete);
    }

    private void playStep(int index, Player player, Location location, T payload, Runnable onComplete) {
        if (index >= steps.size()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        OkasoAnimation<T> current = steps.get(index);
        if (current == null) {
            playStep(index + 1, player, location, payload, onComplete);
            return;
        }
        current.play(player, location, payload, () -> playStep(index + 1, player, location, payload, onComplete));
    }
}
