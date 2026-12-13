package com.zaryxstudios.okaso.scripting;

import com.zaryxstudios.okaso.animation.model3d.Model3DManager;
import com.zaryxstudios.okaso.common.hologram.HologramManager;
import com.zaryxstudios.okaso.common.particle.ParticleManager;
import com.zaryxstudios.okaso.common.task.TaskScheduler;

public interface OkasoScriptContext {
    TaskScheduler getTaskScheduler();

    ParticleManager getParticleManager();

    HologramManager getHologramManager();

    Model3DManager getModel3DManager();

    String colorize(String text);
}
