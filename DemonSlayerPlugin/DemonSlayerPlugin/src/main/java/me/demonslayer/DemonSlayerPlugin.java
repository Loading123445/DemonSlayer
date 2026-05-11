package me.demonslayer;

import org.bukkit.plugin.java.JavaPlugin;

public class DemonSlayerPlugin extends JavaPlugin {

    private static DemonSlayerPlugin instance;
    private RaceManager raceManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.raceManager = new RaceManager(this);

        getServer().getPluginManager().registerEvents(new DemonListener(this), this);
        getServer().getPluginManager().registerEvents(new TransformationListener(this), this);

        getCommand("race").setExecutor(new RaceCommand(this));

        getLogger().info("§a[DemonSlayer] Плагин успешно загружен!");
        getLogger().info("§a[DemonSlayer] Режим Demon Slayer активирован!");
    }

    @Override
    public void onDisable() {
        if (raceManager != null) {
            raceManager.saveAllData();
        }
        getLogger().info("§c[DemonSlayer] Плагин отключён.");
    }

    public static DemonSlayerPlugin getInstance() {
        return instance;
    }

    public RaceManager getRaceManager() {
        return raceManager;
    }
}
