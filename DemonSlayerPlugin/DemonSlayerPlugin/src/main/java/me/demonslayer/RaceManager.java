package me.demonslayer;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RaceManager {

    private final DemonSlayerPlugin plugin;
    private final Map<UUID, Race> playerRaces = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public RaceManager(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
        loadData();
    }

    public Race getRace(Player player) {
        return playerRaces.getOrDefault(player.getUniqueId(), Race.SLAYER);
    }

    public void setRace(Player player, Race race) {
        playerRaces.put(player.getUniqueId(), race);
        saveAllData();

        // Apply race effects
        applyRaceEffects(player, race);
    }

    public boolean isDemon(Player player) {
        return getRace(player) == Race.DEMON;
    }

    public boolean isSlayer(Player player) {
        return getRace(player) == Race.SLAYER;
    }

    public boolean isHashira(Player player) {
        return getRace(player) == Race.HASHIRA;
    }

    private void applyRaceEffects(Player player, Race race) {
        // Remove all potion effects first
        player.getActivePotionEffects().forEach(e -> player.removePotionEffect(e.getType()));

        switch (race) {
            case DEMON:
                // Max health boost for demons
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(40.0);
                player.setHealth(40.0);
                player.sendMessage("§c§l⚠ Ты стал Демоном!");
                player.sendMessage("§7► Регенерация HP активна");
                player.sendMessage("§7► Солнечный свет опасен для тебя!");
                break;

            case HASHIRA:
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(30.0);
                player.setHealth(30.0);
                player.sendMessage("§6§l⚔ Ты стал Хаширой!");
                player.sendMessage("§7► Твои способности достигли максимума!");
                break;

            case SLAYER:
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(20.0);
                player.setHealth(20.0);
                player.sendMessage("§e§l⚔ Ты стал Охотником!");
                break;
        }
    }

    private void loadData() {
        dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать файл данных игроков!");
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        // Load all saved races
        if (dataConfig.getConfigurationSection("races") != null) {
            for (String uuidStr : dataConfig.getConfigurationSection("races").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    String raceName = dataConfig.getString("races." + uuidStr);
                    Race race = Race.valueOf(raceName);
                    playerRaces.put(uuid, race);
                } catch (Exception e) {
                    plugin.getLogger().warning("Не удалось загрузить данные игрока: " + uuidStr);
                }
            }
        }
    }

    public void saveAllData() {
        for (Map.Entry<UUID, Race> entry : playerRaces.entrySet()) {
            dataConfig.set("races." + entry.getKey().toString(), entry.getValue().name());
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить данные игроков!");
        }
    }
}
