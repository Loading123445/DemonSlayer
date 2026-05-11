package me.demonslayer;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class BreathStyleMenu implements Listener {

    private final DemonSlayerPlugin plugin;
    private static final String MENU_TITLE = "§6§l✦ Выбери Стиль Дыхания ✦";

    public BreathStyleMenu(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, MENU_TITLE);

        // 🆓 Бесплатные стили
        inv.setItem(10, createStyleItem(Material.WATER_BUCKET, BreathStyle.WATER));
        inv.setItem(11, createStyleItem(Material.BLAZE_POWDER, BreathStyle.FLAME));
        inv.setItem(12, createStyleItem(Material.GOLD_INGOT, BreathStyle.THUNDER));
        inv.setItem(13, createStyleItem(Material.FEATHER, BreathStyle.WIND));
        inv.setItem(14, createStyleItem(Material.STONE, BreathStyle.STONE));
        inv.setItem(15, createStyleItem(Material.SPIDER_EYE, BreathStyle.INSECT));
        inv.setItem(16, createStyleItem(Material.SLIME_BALL, BreathStyle.SERPENT));
        inv.setItem(22, createStyleItem(Material.PINK_TULIP, BreathStyle.FLOWER));

        // 💎 Донат стили
        inv.setItem(30, createDonationStyleItem(Material.NETHER_STAR, BreathStyle.SUN, player));
        inv.setItem(32, createDonationStyleItem(Material.END_CRYSTAL, BreathStyle.MOON, player));

        // Декорация
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        for (int i = 0; i < 54; i++) {
            if (inv.getItem(i) == null) inv.setItem(i, glass);
        }

        player.openInventory(inv);
    }

    private ItemStack createStyleItem(Material material, BreathStyle style) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(style.getColoredName() + " §l✦ Стиль " + style.getDisplayName());
        List<String> lore = Arrays.asList(style.getDescription());
        lore = new java.util.ArrayList<>(lore);
        lore.add("");
        lore.add("§aНажми чтобы выбрать!");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createDonationStyleItem(Material material, BreathStyle style, Player player) {
        boolean hasPermission = player.hasPermission("demonslayer.style." + style.name().toLowerCase());
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (hasPermission) {
            meta.setDisplayName(style.getColoredName() + " §l✦ Стиль " + style.getDisplayName());
            List<String> lore = new java.util.ArrayList<>(Arrays.asList(style.getDescription()));
            lore.add("");
            lore.add("§aНажми чтобы выбрать!");
            meta.setLore(lore);
        } else {
            meta.setDisplayName("§7§l🔒 " + style.getDisplayName() + " §7(Донат)");
            meta.setLore(Arrays.asList(
                    "§7Этот стиль доступен только",
                    "§7после покупки на сайте!",
                    "",
                    "§e➜ Купить на сайте сервера"
            ));
        }
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(MENU_TITLE)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.BLACK_STAINED_GLASS_PANE) return;

        BreathStyleManager bsm = plugin.getBreathStyleManager();

        for (BreathStyle style : BreathStyle.values()) {
            if (clicked.hasItemMeta() && clicked.getItemMeta().getDisplayName().contains(style.getDisplayName())) {
                if (style.isDonation() && !player.hasPermission("demonslayer.style." + style.name().toLowerCase())) {
                    player.sendMessage("§c✗ Этот стиль доступен только после покупки на сайте!");
                    player.closeInventory();
                    return;
                }
                bsm.setStyle(player, style);
                player.closeInventory();
                return;
            }
        }
    }
}
