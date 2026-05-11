package me.demonslayer;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class JoinListener implements Listener {

    private final DemonSlayerPlugin plugin;

    public JoinListener(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Открываем меню выбора стиля если у игрока его нет
        if (!plugin.getBreathStyleManager().hasStyle(player)) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.sendMessage("§8§m-----------------------------");
                    player.sendMessage("§6§l  DEMON SLAYER - Добро пожаловать!");
                    player.sendMessage("§7  Выбери свой Стиль Дыхания!");
                    player.sendMessage("§8§m-----------------------------");
                    plugin.getBreathStyleMenu().openMenu(player);
                }
            }.runTaskLater(plugin, 40L); // 2 секунды задержки
        }
    }
}
