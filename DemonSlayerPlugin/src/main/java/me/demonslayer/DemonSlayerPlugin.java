package me.demonslayer;

import org.bukkit.plugin.java.JavaPlugin;

public class DemonSlayerPlugin extends JavaPlugin {

    private static DemonSlayerPlugin instance;
    private RaceManager raceManager;
    private BreathStyleManager breathStyleManager;
    private BreathStyleMenu breathStyleMenu;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.raceManager = new RaceManager(this);
        this.breathStyleManager = new BreathStyleManager(this);
        this.breathStyleMenu = new BreathStyleMenu(this);

        getServer().getPluginManager().registerEvents(new DemonListener(this), this);
        getServer().getPluginManager().registerEvents(new TransformationListener(this), this);
        getServer().getPluginManager().registerEvents(new BreathAbilityListener(this), this);
        getServer().getPluginManager().registerEvents(breathStyleMenu, this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);

        getCommand("race").setExecutor(new RaceCommand(this));
        getCommand("breath").setExecutor(new BreathCommand(this));

        getLogger().info("§a[DemonSlayer] Плагин успешно загружен!");
        getLogger().info("§a[DemonSlayer] Режим Demon Slayer активирован!");
    }

    @Override
    public void onDisable() {
        if (raceManager != null) raceManager.saveAllData();
        if (breathStyleManager != null) breathStyleManager.saveAllData();
        getLogger().info("§c[DemonSlayer] Плагин отключён.");
    }

    public static DemonSlayerPlugin getInstance() { return instance; }
    public RaceManager getRaceManager() { return raceManager; }
    public BreathStyleManager getBreathStyleManager() { return breathStyleManager; }
    public BreathStyleMenu getBreathStyleMenu() { return breathStyleMenu; }
}
