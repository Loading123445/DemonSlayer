package me.demonslayer;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BreathStyleManager {

    private final DemonSlayerPlugin plugin;
    private final Map<UUID, BreathStyle> playerStyles = new HashMap<>();
    private final Map<UUID, Long> abilityCooldowns = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public BreathStyleManager(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
        loadData();
    }

    public BreathStyle getStyle(Player player) {
        return playerStyles.get(player.getUniqueId());
    }

    public boolean hasStyle(Player player) {
        return playerStyles.containsKey(player.getUniqueId());
    }

    public void setStyle(Player player, BreathStyle style) {
        playerStyles.put(player.getUniqueId(), style);
        saveAllData();
        player.sendMessage("§8§m-----------------------------");
        player.sendMessage("§6§l  СТИЛЬ ДЫХАНИЯ ВЫБРАН!");
        player.sendMessage("§7  Стиль: " + style.getColoredName());
        for (String line : style.getDescription()) {
            player.sendMessage(line);
        }
        player.sendMessage("§7  Используй §e/breath §7для активации!");
        player.sendMessage("§8§m-----------------------------");
    }

    public boolean isOnCooldown(Player player) {
        UUID uuid = player.getUniqueId();
        if (!abilityCooldowns.containsKey(uuid)) return false;
        long lastUse = abilityCooldowns.get(uuid);
        return (System.currentTimeMillis() - lastUse) < 10000; // 10 second cooldown
    }

    public long getCooldownRemaining(Player player) {
        UUID uuid = player.getUniqueId();
        if (!abilityCooldowns.containsKey(uuid)) return 0;
        long lastUse = abilityCooldowns.get(uuid);
        long remaining = 10000 - (System.currentTimeMillis() - lastUse);
        return Math.max(0, remaining / 1000);
    }

    public void setCooldown(Player player) {
        abilityCooldowns.put(player.getUniqueId(), System.currentTimeMillis());
    }

    private void loadData() {
        dataFile = new File(plugin.getDataFolder(), "breathstyles.yml");
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try { dataFile.createNewFile(); } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать файл стилей!");
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        if (dataConfig.getConfigurationSection("styles") != null) {
            for (String uuidStr : dataConfig.getConfigurationSection("styles").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    String styleName = dataConfig.getString("styles." + uuidStr);
                    BreathStyle style = BreathStyle.valueOf(styleName);
                    playerStyles.put(uuid, style);
                } catch (Exception ignored) {}
            }
        }
    }

    public void saveAllData() {
        for (Map.Entry<UUID, BreathStyle> entry : playerStyles.entrySet()) {
            dataConfig.set("styles." + entry.getKey().toString(), entry.getValue().name());
        }
        try { dataConfig.save(dataFile); } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить стили!");
        }
    }
}
