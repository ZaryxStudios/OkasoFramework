package com.zaryxstudios.okaso.bukkit;

import com.zaryxstudios.okaso.animation.AnimationPlayer;
import com.zaryxstudios.okaso.animation.AnimationSessionListener;
import com.zaryxstudios.okaso.animation.AnimationSessionManager;
import com.zaryxstudios.okaso.animation.DefaultOkasoAnimationRegistry;
import com.zaryxstudios.okaso.animation.OkasoAnimationRegistry;
import com.zaryxstudios.okaso.animation.builtin.FireworkShowAnimation;
import com.zaryxstudios.okaso.animation.builtin.HelixRiseAnimation;
import com.zaryxstudios.okaso.animation.builtin.Model3DOrbitAnimation;
import com.zaryxstudios.okaso.animation.builtin.Model3DPhoenixAnimation;
import com.zaryxstudios.okaso.animation.decoration.DecorationManager;
import com.zaryxstudios.okaso.animation.decoration.HaloRingDecoration;
import com.zaryxstudios.okaso.animation.decoration.HelixAuraDecoration;
import com.zaryxstudios.okaso.animation.model3d.Model3DManager;
import com.zaryxstudios.okaso.command.CommandRegistryImpl;
import com.zaryxstudios.okaso.scripting.OkasoScriptContext;
import com.zaryxstudios.okaso.scripting.OkasoScriptManager;
import org.bukkit.ChatColor;
import com.zaryxstudios.okaso.common.OkasoAPI;
import com.zaryxstudios.okaso.common.config.OkasoConfigurationProvider;
import com.zaryxstudios.okaso.common.entity.EntityService;
import com.zaryxstudios.okaso.common.entity.NPCManager;
import com.zaryxstudios.okaso.common.entity.NPCMovementController;
import com.zaryxstudios.okaso.common.entity.NPCSerializer;
import com.zaryxstudios.okaso.common.event.EventBus;
import com.zaryxstudios.okaso.common.hologram.HologramManager;
import com.zaryxstudios.okaso.common.i18n.TranslationManager;
import com.zaryxstudios.okaso.common.item.ItemBuilder;
import com.zaryxstudios.okaso.common.metrics.MetricsRegistry;
import com.zaryxstudios.okaso.common.network.NetworkManager;
import com.zaryxstudios.okaso.common.packet.PacketInterceptor;
import com.zaryxstudios.okaso.common.particle.ParticleManager;
import com.zaryxstudios.okaso.common.permission.PermissionManager;
import org.bukkit.Material;
import com.zaryxstudios.okaso.common.placeholder.PlaceholderRegistry;
import com.zaryxstudios.okaso.common.plugin.OkasoPlugin;
import com.zaryxstudios.okaso.common.scoreboard.OkasoScoreboardManager;
import com.zaryxstudios.okaso.common.security.OkasoSecurityManager;
import com.zaryxstudios.okaso.common.service.ServiceRegistry;
import com.zaryxstudios.okaso.common.storage.StorageManager;
import com.zaryxstudios.okaso.common.tablist.TabListManager;
import com.zaryxstudios.okaso.common.task.TaskScheduler;
import com.zaryxstudios.okaso.common.updater.UpdateChecker;
import com.zaryxstudios.okaso.common.webhook.WebhookClient;
import com.zaryxstudios.okaso.common.world.WorldManager;
import com.zaryxstudios.okaso.common.world.OkasoStructureManager;
import com.zaryxstudios.okaso.common.module.ModuleManager;
import com.zaryxstudios.okaso.config.DefaultConfigurationProvider;
import com.zaryxstudios.okaso.entity.BukkitNPCInteractionListener;
import com.zaryxstudios.okaso.entity.BukkitNPCManager;
import com.zaryxstudios.okaso.entity.BukkitNPCMovementController;
import com.zaryxstudios.okaso.entity.BukkitNPCSerializer;
import com.zaryxstudios.okaso.entity.OkasoBukkitEntityService;
import com.zaryxstudios.okaso.event.AnnotationEventRegistry;
import com.zaryxstudios.okaso.hologram.OkasoBukkitHologramManager;
import com.zaryxstudios.okaso.i18n.SimpleTranslationManager;
import com.zaryxstudios.okaso.item.OkasoBukkitItemBuilder;
import com.zaryxstudios.okaso.metrics.SimpleMetricsRegistry;
import com.zaryxstudios.okaso.module.DefaultModuleManager;
import com.zaryxstudios.okaso.network.OkasoBukkitNetworkManager;
import com.zaryxstudios.okaso.packet.ReflectionPacketInterceptor;
import com.zaryxstudios.okaso.particle.OkasoBukkitParticleManager;
import com.zaryxstudios.okaso.permission.OkasoBukkitPermissionManager;
import com.zaryxstudios.okaso.placeholder.SimplePlaceholderRegistry;
import com.zaryxstudios.okaso.scoreboard.OkasoBukkitScoreboardManager;
import com.zaryxstudios.okaso.security.DefaultSecurityManager;
import com.zaryxstudios.okaso.storage.OkasoStorageBootstrap;
import com.zaryxstudios.okaso.tablist.OkasoBukkitTabListManager;
import com.zaryxstudios.okaso.task.OkasoBukkitTaskScheduler;
import com.zaryxstudios.okaso.updater.OkasoUpdateChecker;
import com.zaryxstudios.okaso.webhook.OkasoWebhookClient;
import com.zaryxstudios.okaso.world.OkasoBukkitWorldManager;
import com.zaryxstudios.okaso.world.structure.OkasoBukkitStructureManager;
import com.zaryxstudios.okaso.bukkit.event.OkasoBukkitEventBusAdapter;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.logging.Logger;

public class OkasoBukkitPlugin extends JavaPlugin implements OkasoPlugin {

    private OkasoAPI api;
    private EventBus eventBus;
    private CommandRegistryImpl commandRegistry;
    private AnnotationEventRegistry annotationEventRegistry;
    private StorageManager storageManager;

    @Override
    public void onEnable() {
        api = OkasoAPI.init(this);

        registerServices();

        registerEventListeners();

        onOkasoEnable();

        getLogger().info("Okaso Bukkit adapter enabled.");
    }

    @Override
    public void onDisable() {
        onOkasoDisable();

        if (api != null) {
            HologramManager holograms = api.getServiceRegistry().get(HologramManager.class);
            if (holograms != null) {
                holograms.removeAll();
            }
            DecorationManager decorations = api.getServiceRegistry().get(DecorationManager.class);
            if (decorations != null) {
                decorations.stop();
            }
            Model3DManager model3d = api.getServiceRegistry().get(Model3DManager.class);
            if (model3d != null) {
                model3d.stop();
            }
            if (storageManager != null) {
                storageManager.close();
            }
            eventBus.shutdown();
            api.getServiceRegistry().clear();
        }

        getLogger().info("Okaso Bukkit adapter disabled.");
    }

    private void registerServices() {
        ServiceRegistry reg = api.getServiceRegistry();

        reg.register(TaskScheduler.class, new OkasoBukkitTaskScheduler(this));

        eventBus = new EventBus();
        reg.register(EventBus.class, eventBus);

        reg.register(OkasoConfigurationProvider.class, new DefaultConfigurationProvider());

        reg.register(EntityService.class, new OkasoBukkitEntityService());

        reg.register(WorldManager.class, new OkasoBukkitWorldManager());

        reg.register(OkasoStructureManager.class, new OkasoBukkitStructureManager(this));

        reg.register(ItemBuilder.class, new OkasoBukkitItemBuilder(Material.STONE, 1));

        reg.register(PermissionManager.class, new OkasoBukkitPermissionManager(this));

        reg.register(PlaceholderRegistry.class, new SimplePlaceholderRegistry());

        OkasoBukkitScoreboardManager scoreboardManager = new OkasoBukkitScoreboardManager();
        getServer().getPluginManager().registerEvents(scoreboardManager, this);
        reg.register(OkasoScoreboardManager.class, scoreboardManager);

        reg.register(TabListManager.class, new OkasoBukkitTabListManager());

        reg.register(HologramManager.class, new OkasoBukkitHologramManager());

        reg.register(ParticleManager.class, new OkasoBukkitParticleManager());

        TaskScheduler scheduler = reg.get(TaskScheduler.class);
        ParticleManager particleManager = reg.get(ParticleManager.class);
        HologramManager hologramManager = reg.get(HologramManager.class);

        Model3DManager model3DManager = new Model3DManager();
        model3DManager.start(scheduler);
        reg.register(Model3DManager.class, model3DManager);

        DecorationManager decorationManager = new DecorationManager();
        decorationManager.registerEffect("HALO_RING", new HaloRingDecoration());
        decorationManager.registerEffect("HELIX_AURA", new HelixAuraDecoration());
        decorationManager.start(scheduler, 50L);
        reg.register(DecorationManager.class, decorationManager);

        OkasoAnimationRegistry animationRegistry = new DefaultOkasoAnimationRegistry();
        animationRegistry.register("MODEL_3D", new Model3DOrbitAnimation(scheduler, model3DManager));
        animationRegistry.register("MODEL_3D_PHOENIX", new Model3DPhoenixAnimation(scheduler, model3DManager));
        animationRegistry.register("HELIX_RISE", new HelixRiseAnimation(scheduler));
        animationRegistry.register("FIREWORK_SHOW", new FireworkShowAnimation(scheduler));
        reg.register(OkasoAnimationRegistry.class, animationRegistry);

        AnimationSessionManager sessionManager = new AnimationSessionManager();
        reg.register(AnimationSessionManager.class, sessionManager);
        reg.register(AnimationPlayer.class, new AnimationPlayer(animationRegistry, sessionManager));
        getServer().getPluginManager().registerEvents(new AnimationSessionListener(sessionManager, model3DManager), this);

        OkasoScriptContext scriptContext = new OkasoScriptContext() {
            @Override
            public TaskScheduler getTaskScheduler() {
                return scheduler;
            }

            @Override
            public ParticleManager getParticleManager() {
                return particleManager;
            }

            @Override
            public HologramManager getHologramManager() {
                return hologramManager;
            }

            @Override
            public Model3DManager getModel3DManager() {
                return model3DManager;
            }

            @Override
            public String colorize(String text) {
                return text == null ? "" : ChatColor.translateAlternateColorCodes('&', text);
            }
        };
        reg.register(OkasoScriptContext.class, scriptContext);
        reg.register(OkasoScriptManager.class, new OkasoScriptManager(scriptContext));

        reg.register(MetricsRegistry.class, new SimpleMetricsRegistry());

        reg.register(TranslationManager.class, new SimpleTranslationManager());

        reg.register(WebhookClient.class, new OkasoWebhookClient());

        reg.register(NetworkManager.class, new OkasoBukkitNetworkManager(this));

        reg.register(PacketInterceptor.class, new ReflectionPacketInterceptor());

        reg.register(OkasoSecurityManager.class, new DefaultSecurityManager(30_000L, 20));

        String currentVersion = getDescription().getVersion();
        String updateUrl = "https://raw.githubusercontent.com/ZaryxStudios/OkasoFramework/refs/heads/main/version.txt";
        reg.register(UpdateChecker.class, new OkasoUpdateChecker(currentVersion, updateUrl));

        File dataFolder = getDataFolder();
        if (!dataFolder.exists()) dataFolder.mkdirs();
        storageManager = OkasoStorageBootstrap.bootstrap(
            dataFolder, reg.get(OkasoConfigurationProvider.class), getOkasoLogger());

        commandRegistry = new CommandRegistryImpl();

        annotationEventRegistry = new AnnotationEventRegistry(eventBus);

        reg.register(ModuleManager.class, new DefaultModuleManager());

        BukkitNPCManager npcManager = new BukkitNPCManager();
        reg.register(NPCManager.class, npcManager);
        reg.register(NPCMovementController.class, new BukkitNPCMovementController(reg.get(TaskScheduler.class)));
        reg.register(NPCSerializer.class, new BukkitNPCSerializer(new File(dataFolder, "npcs.json")));
    }

    private void registerEventListeners() {
        OkasoBukkitEventBusAdapter adapter = new OkasoBukkitEventBusAdapter(eventBus, this);
        adapter.register();
    }

    @Override
    public String getVersion() {
        return super.getDescription().getVersion();
    }

    @Override
    public void onOkasoEnable() {
    }

    @Override
    public void onOkasoDisable() {
    }

    @Override
    public Logger getOkasoLogger() {
        return getLogger();
    }
}
