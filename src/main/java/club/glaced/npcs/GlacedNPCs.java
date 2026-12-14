package club.glaced.npcs;

import club.glaced.npcs.action.ActionType;
import club.glaced.npcs.api.GlacedNPCsApi;
import club.glaced.npcs.command.CommandTree;
import club.glaced.npcs.command.HologramCommand;
import club.glaced.npcs.command.NpcCommand;
import club.glaced.npcs.config.Messages;
import club.glaced.npcs.config.Settings;
import club.glaced.npcs.hologram.HologramManager;
import club.glaced.npcs.menu.ChatPrompt;
import club.glaced.npcs.menu.MenuListener;
import club.glaced.npcs.npc.NpcManager;
import club.glaced.npcs.npc.NpcSelection;
import club.glaced.npcs.npc.NpcTicker;
import club.glaced.npcs.npc.interaction.NpcClickListener;
import club.glaced.npcs.npc.interaction.NpcInteractionHandler;
import club.glaced.npcs.npc.interaction.SessionListener;
import club.glaced.npcs.npc.owner.ChunkLoaderService;
import club.glaced.npcs.npc.owner.GeneratorItem;
import club.glaced.npcs.npc.owner.GeneratorListener;
import club.glaced.npcs.npc.owner.OwnershipService;
import club.glaced.npcs.npc.skin.SkinService;
import club.glaced.npcs.shop.ShopService;
import club.glaced.npcs.storage.HologramStorage;
import club.glaced.npcs.storage.NpcStorage;
import club.glaced.npcs.util.text.PlaceholderHook;
import club.glaced.npcs.view.ViewTracker;
import club.glaced.npcs.view.ViewerListener;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Starts and stops the plugin. Every feature lives in its own service; this class only wires them together.
 */
public final class GlacedNPCs extends JavaPlugin implements GlacedNPCsApi {

    private static GlacedNPCs instance;

    private Settings settings;
    private Messages messages;
    private NpcStorage npcStorage;
    private HologramStorage hologramStorage;
    private HologramManager holograms;
    private NpcManager npcs;
    private final NpcSelection selection = new NpcSelection();
    private ChunkLoaderService chunkLoader;
    private SkinService skins;
    private ShopService shops;
    private OwnershipService ownership;
    private ChatPrompt prompts;
    private NpcInteractionHandler interactions;
    private ViewTracker viewTracker;
    private NpcTicker ticker;
    private PacketListenerCommon clickListener;

    /**
     * The running instance, for {@link GlacedNPCsApi#get()}.
     */
    public static GlacedNPCsApi api() {
        if (instance == null) throw new IllegalStateException("GlacedNPCs is not enabled");
        return instance;
    }

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().checkForUpdates(false);
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        instance = this;
        PacketEvents.getAPI().init();
        saveDefaultConfig();
        settings = Settings.load(getConfig());
        messages = Messages.load(this, settings.language());
        PlaceholderHook.detect();

        npcStorage = new NpcStorage(getDataFolder(), getLogger());
        hologramStorage = new HologramStorage(getDataFolder(), getLogger());
        holograms = new HologramManager(hologramStorage, settings.holograms());
        chunkLoader = new ChunkLoaderService(this, settings.chunkLoader());
        npcs = new NpcManager(npcStorage, holograms, chunkLoader, settings.npcs());
        skins = new SkinService(this, settings.skins());
        shops = new ShopService(settings.shop());
        ownership = new OwnershipService(this, new GeneratorItem(this));
        prompts = new ChatPrompt(this);
        interactions = new NpcInteractionHandler(this);
        ticker = new NpcTicker(npcs);
        viewTracker = new ViewTracker();
        viewTracker.register(npcs::viewables);
        viewTracker.register(holograms::all);

        registerListeners(new MenuListener(), prompts, new ViewerListener(this, viewTracker),
                new GeneratorListener(this), new SessionListener(interactions));
        registerCommand("npc", new NpcCommand(this));
        registerCommand("hologram", new HologramCommand(this));
        getServer().getMessenger().registerOutgoingPluginChannel(this, ActionType.proxyChannel());
        clickListener = PacketEvents.getAPI().getEventManager()
                .registerListener(new NpcClickListener(this, npcs, interactions), PacketListenerPriority.NORMAL);

        getServer().getScheduler().runTask(this, this::startWorld);
    }

    @Override
    public void onDisable() {
        if (viewTracker == null) return;
        viewTracker.stop();
        ticker.stop();
        npcs.stop();
        holograms.stop();
        if (clickListener != null) PacketEvents.getAPI().getEventManager().unregisterListener(clickListener);
        npcs.hideAll();
        holograms.hideAll();
        npcs.saveNow();
        holograms.saveNow();
        chunkLoader.releaseAll();
        npcStorage.close();
        hologramStorage.close();
        PacketEvents.getAPI().terminate();
        instance = null;
    }

    /**
     * Reloads the config and the language. NPCs and holograms stay as they are.
     */
    public void reload() {
        reloadConfig();
        settings = Settings.load(getConfig());
        messages = Messages.load(this, settings.language());
        PlaceholderHook.detect();
        npcs.reload(settings.npcs());
        holograms.reload(this, settings.holograms());
        chunkLoader.reload(settings.chunkLoader());
        skins.reload(settings.skins());
        shops.reload(settings.shop());
        interactions.reload();
        viewTracker.start(this, settings.npcs().updateInterval());
    }

    private void startWorld() {
        holograms.load();
        npcs.load();
        if (!shops.hookEconomy() && settings.shop().enabled()) {
            getLogger().info("Vault or an economy plugin is missing: NPC shops are disabled.");
        }
        ownership.hookRegions().ifPresentOrElse(
                hook -> getLogger().info("Player NPCs are protected by " + hook + " regions."),
                () -> {
                    if (settings.playerNpcs().requireRegion()) {
                        getLogger().warning("player-npcs.require-region is on but WorldGuard is missing: players cannot place NPCs.");
                    }
                });
        viewTracker.start(this, settings.npcs().updateInterval());
        ticker.start(this);
        npcs.start(this);
        holograms.start(this);
        getLogger().info("Loaded " + npcs.all().size() + " NPCs and " + holograms.all().size() + " holograms.");
    }

    private void registerListeners(Listener... listeners) {
        for (Listener listener : listeners) getServer().getPluginManager().registerEvents(listener, this);
    }

    private void registerCommand(String name, CommandTree executor) {
        PluginCommand command = getCommand(name);
        if (command == null) throw new IllegalStateException("Command missing from plugin.yml: " + name);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    @Override
    public NpcManager npcs() {
        return npcs;
    }

    @Override
    public HologramManager holograms() {
        return holograms;
    }

    public NpcSelection selection() {
        return selection;
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public ChunkLoaderService chunkLoader() {
        return chunkLoader;
    }

    public SkinService skins() {
        return skins;
    }

    public ShopService shops() {
        return shops;
    }

    public OwnershipService ownership() {
        return ownership;
    }

    public ChatPrompt prompts() {
        return prompts;
    }
}
