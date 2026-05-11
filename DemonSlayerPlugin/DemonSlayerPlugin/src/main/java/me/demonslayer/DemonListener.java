package me.demonslayer;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DemonListener implements Listener {

    private final DemonSlayerPlugin plugin;

    public DemonListener(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
        startSunDamageTask();
        startRegenTask();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Race race = plugin.getRaceManager().getRace(player);

        // Show race on join
        player.sendMessage("§8§m-----------------------------");
        player.sendMessage("§6§l  DEMON SLAYER");
        player.sendMessage("§7  Твоя раса: " + race.getColoredName());
        player.sendMessage("§8§m-----------------------------");

        // Reapply max health based on race
        switch (race) {
            case DEMON:
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(40.0);
                break;
            case HASHIRA:
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(30.0);
                break;
            default:
                player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(20.0);
                break;
        }
    }

    // ☀️ Sun damage for demons - runs every 20 ticks (1 second)
    private void startSunDamageTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    if (!plugin.getRaceManager().isDemon(player)) continue;

                    World world = player.getWorld();

                    // Check if it's daytime (time between 0 and 12000 = day)
                    long time = world.getTime();
                    boolean isDay = time >= 0 && time <= 12000;

                    if (!isDay) continue;

                    // Check if player is exposed to sky (not underground/indoor)
                    boolean exposedToSun = player.getLocation().getBlock().getLightFromSky() >= 12;

                    if (exposedToSun) {
                        // Apply fire effect (gradual damage like fire)
                        player.addPotionEffect(new PotionEffect(
                                PotionEffectType.WITHER,
                                40,  // 2 seconds duration
                                0,   // Level 1
                                false,
                                true
                        ));

                        // Visual fire effect
                        player.setFireTicks(40);

                        // Warning message (only every 5 seconds to avoid spam)
                        if (time % 100 == 0) {
                            player.sendMessage("§c☀ Солнечный свет причиняет тебе вред! Найди тень!");
                        }
                    } else {
                        // Remove fire if in shade
                        player.setFireTicks(0);
                        player.removePotionEffect(PotionEffectType.WITHER);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // 💚 Health regeneration for demons - runs every 60 ticks (3 seconds)
    private void startRegenTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    if (!plugin.getRaceManager().isDemon(player)) continue;

                    double maxHealth = player.getAttribute(
                            org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
                    double currentHealth = player.getHealth();

                    // Only regen if not at max health
                    if (currentHealth < maxHealth) {
                        double newHealth = Math.min(currentHealth + 1.0, maxHealth);
                        player.setHealth(newHealth);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 60L);
    }
}
