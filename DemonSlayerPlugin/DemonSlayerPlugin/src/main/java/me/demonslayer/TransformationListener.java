package me.demonslayer;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class TransformationListener implements Listener {

    private final DemonSlayerPlugin plugin;

    public TransformationListener(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (!isMuzanBlood(item)) return;

        Race currentRace = plugin.getRaceManager().getRace(player);

        // Only Slayers can transform into Demons
        if (currentRace != Race.SLAYER) {
            player.sendMessage("§c✗ Только Охотники могут стать Демонами!");
            event.setCancelled(true);
            return;
        }

        // Start transformation with dramatic effect
        startTransformation(player);
    }

    private boolean isMuzanBlood(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.POTION) return false;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        if (meta.getDisplayName() == null) return false;

        return meta.getDisplayName().contains("Кровь Муцана");
    }

    private void startTransformation(Player player) {
        player.sendMessage("§4§l... что-то тёмное течёт по твоим венам ...");

        // Dramatic transformation sequence over 3 seconds
        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count == 0) {
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 0.5f);
                    player.getWorld().spawnParticle(Particle.SMOKE_LARGE, player.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.01);
                } else if (count == 1) {
                    player.getWorld().spawnParticle(Particle.REDSTONE, player.getLocation().add(0, 1, 0), 30, 0.3, 0.5, 0.3, 0,
                            new Particle.DustOptions(org.bukkit.Color.RED, 2));
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_HURT, 1f, 0.5f);
                } else if (count == 2) {
                    // Final transformation
                    plugin.getRaceManager().setRace(player, Race.DEMON);

                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
                    player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, player.getLocation().add(0, 1, 0), 5, 0.3, 0.5, 0.3, 0.01);

                    // Broadcast to server
                    plugin.getServer().broadcastMessage("§4§l☠ " + player.getName() + " §r§4выпил кровь Муцана и стал §4§lДемоном§4!");

                    cancel();
                }
                count++;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
