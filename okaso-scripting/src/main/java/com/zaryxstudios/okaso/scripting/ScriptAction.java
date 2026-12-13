package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.scripting.model.ScriptStep;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

@FunctionalInterface
public interface ScriptAction {
    void execute(OkasoScriptContext context, UUID sessionId, Player player, Location center, ScriptStep step, Map<String, Double> vars);
}
