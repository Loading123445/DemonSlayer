package me.demonslayer;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BreathCommand implements CommandExecutor {

    private final DemonSlayerPlugin plugin;

    public BreathCommand(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // /breath - открыть меню (только если нет стиля)
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cТолько для игроков!");
                return true;
            }
            Player player = (Player) sender;
            BreathStyleManager bsm = plugin.getBreathStyleManager();

            if (bsm.hasStyle(player)) {
                BreathStyle style = bsm.getStyle(player);
                player.sendMessage("§8§m-----------------------------");
                player.sendMessage("§6§l  СТИЛЬ ДЫХАНИЯ");
                player.sendMessage("§7  Твой стиль: " + style.getColoredName());
                for (String line : style.getDescription()) player.sendMessage(line);
                player.sendMessage("§7  Активация: §eShift §7(присесть)");
                player.sendMessage("§7  Перезарядка: §e10 секунд");
                player.sendMessage("§8§m-----------------------------");
            } else {
                plugin.getBreathStyleMenu().openMenu(player);
            }
            return true;
        }

        // /breath set <player> <style> - admin
        if (args[0].equalsIgnoreCase("set") && sender.hasPermission("demonslayer.admin")) {
            if (args.length < 3) {
                sender.sendMessage("§cИспользование: /breath set <игрок> <стиль>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден!");
                return true;
            }
            try {
                BreathStyle style = BreathStyle.valueOf(args[2].toUpperCase());
                plugin.getBreathStyleManager().setStyle(target, style);
                sender.sendMessage("§aСтиль игрока §f" + target.getName() + " §aустановлен: " + style.getColoredName());
            } catch (IllegalArgumentException e) {
                sender.sendMessage("§cНеверный стиль! Доступные: WATER, FLAME, THUNDER, WIND, STONE, INSECT, SERPENT, FLOWER, SUN, MOON");
            }
            return true;
        }

        // /breath reset <player> - admin
        if (args[0].equalsIgnoreCase("reset") && sender.hasPermission("demonslayer.admin")) {
            if (args.length < 2) {
                sender.sendMessage("§cИспользование: /breath reset <игрок>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден!");
                return true;
            }
            plugin.getBreathStyleManager().saveAllData();
            sender.sendMessage("§aСтиль игрока §f" + target.getName() + " §aсброшен.");
            return true;
        }

        // /breath menu - открыть меню повторно (только admin)
        if (args[0].equalsIgnoreCase("menu") && sender.hasPermission("demonslayer.admin")) {
            if (!(sender instanceof Player)) return true;
            plugin.getBreathStyleMenu().openMenu((Player) sender);
            return true;
        }

        return true;
    }
}
