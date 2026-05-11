package me.demonslayer;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RaceCommand implements CommandExecutor {

    private final DemonSlayerPlugin plugin;

    public RaceCommand(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // /race info - check your own race
        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cЭта команда только для игроков.");
                return true;
            }
            Player player = (Player) sender;
            Race race = plugin.getRaceManager().getRace(player);
            player.sendMessage("§8§m-----------------------------");
            player.sendMessage("§6§l  DEMON SLAYER - Информация");
            player.sendMessage("§7  Твоя раса: " + race.getColoredName());
            player.sendMessage(getRaceDescription(race));
            player.sendMessage("§8§m-----------------------------");
            return true;
        }

        // /race set <player> <race> - admin command
        if (args[0].equalsIgnoreCase("set") && sender.hasPermission("demonslayer.admin")) {
            if (args.length < 3) {
                sender.sendMessage("§cИспользование: /race set <игрок> <SLAYER|DEMON|HASHIRA>");
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден!");
                return true;
            }

            try {
                Race race = Race.valueOf(args[2].toUpperCase());
                plugin.getRaceManager().setRace(target, race);
                sender.sendMessage("§aРаса игрока §f" + target.getName() + " §aизменена на " + race.getColoredName());
            } catch (IllegalArgumentException e) {
                sender.sendMessage("§cНеверная раса! Используй: SLAYER, DEMON, HASHIRA");
            }
            return true;
        }

        // /race reset <player> - admin command to reset to slayer
        if (args[0].equalsIgnoreCase("reset") && sender.hasPermission("demonslayer.admin")) {
            if (args.length < 2) {
                sender.sendMessage("§cИспользование: /race reset <игрок>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден!");
                return true;
            }
            plugin.getRaceManager().setRace(target, Race.SLAYER);
            sender.sendMessage("§aРаса игрока §f" + target.getName() + " §aсброшена до Охотника.");
            return true;
        }

        // Help message
        sender.sendMessage("§8§m-----------------------------");
        sender.sendMessage("§6§l  DEMON SLAYER - Команды");
        sender.sendMessage("§e/race §7- Посмотреть свою расу");
        sender.sendMessage("§e/race info §7- Информация о расе");
        if (sender.hasPermission("demonslayer.admin")) {
            sender.sendMessage("§c/race set <игрок> <раса> §7- Установить расу");
            sender.sendMessage("§c/race reset <игрок> §7- Сбросить расу");
        }
        sender.sendMessage("§8§m-----------------------------");
        return true;
    }

    private String getRaceDescription(Race race) {
        switch (race) {
            case DEMON:
                return "§7  ► §cРегенерация HP §7| §cУязвим к солнцу\n§7  ► §c40 HP максимум";
            case HASHIRA:
                return "§7  ► §6Максимальные способности\n§7  ► §630 HP | Мастер Breath Style";
            default:
                return "§7  ► §eСтандартные характеристики\n§7  ► §e20 HP | Можно стать Демоном";
        }
    }
}
