package me.demonslayer;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Collection;

public class BreathAbilityListener implements Listener {

    private final DemonSlayerPlugin plugin;

    public BreathAbilityListener(DemonSlayerPlugin plugin) {
        this.plugin = plugin;
    }

    // Активация способности двойным приседанием (shift)
    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!event.isSneaking()) return;

        BreathStyleManager bsm = plugin.getBreathStyleManager();
        if (!bsm.hasStyle(player)) return;

        if (bsm.isOnCooldown(player)) {
            player.sendMessage("§c⏳ Перезарядка: §f" + bsm.getCooldownRemaining(player) + "с");
            return;
        }

        BreathStyle style = bsm.getStyle(player);
        activateAbility(player, style);
        bsm.setCooldown(player);
    }

    private void activateAbility(Player player, BreathStyle style) {
        switch (style) {
            case WATER: abilityWater(player); break;
            case FLAME: abilityFlame(player); break;
            case THUNDER: abilityThunder(player); break;
            case WIND: abilityWind(player); break;
            case STONE: abilityStone(player); break;
            case INSECT: abilityInsect(player); break;
            case SERPENT: abilitySerpent(player); break;
            case FLOWER: abilityFlower(player); break;
            case SUN: abilitySun(player); break;
            case MOON: abilityMoon(player); break;
        }
    }

    // 💧 ВОДА - Даш + замедление
    private void abilityWater(Player player) {
        player.sendMessage("§b💧 Стиль Воды: Первая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1f, 1f);
        player.getWorld().spawnParticle(Particle.WATER_SPLASH, player.getLocation(), 50, 0.5, 0.5, 0.5, 0.1);

        Vector dir = player.getLocation().getDirection().multiply(2.0);
        dir.setY(0.3);
        player.setVelocity(dir);

        for (Entity e : getNearbyEnemies(player, 3)) {
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 1));
            ((LivingEntity) e).damage(6.0, player);
        }
    }

    // 🔥 ОГОНЬ - AoE взрыв
    private void abilityFlame(Player player) {
        player.sendMessage("§c🔥 Стиль Огня: Девятая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1f, 0.5f);
        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0,1,0), 80, 1, 1, 1, 0.1);

        for (Entity e : getNearbyEnemies(player, 5)) {
            ((LivingEntity) e).damage(10.0, player);
            e.setFireTicks(100);
        }
        player.getWorld().createExplosion(player.getLocation(), 0f, false, false);
    }

    // ⚡ ГРОМ - Рывок к врагу
    private void abilityThunder(Player player) {
        player.sendMessage("§e⚡ Стиль Грома: Первая форма — Гром и молния!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 1.5f);
        player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 60, 0.5, 0.5, 0.5, 0.2);

        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 4));

        LivingEntity nearest = getNearestEnemy(player, 15);
        if (nearest != null) {
            player.teleport(nearest.getLocation().add(0, 0, 0));
            nearest.damage(12.0, player);
            player.getWorld().strikeLightningEffect(nearest.getLocation());
        } else {
            Vector dir = player.getLocation().getDirection().multiply(3.0);
            player.setVelocity(dir);
        }
    }

    // 🌪️ ВЕТЕР - Отброс всех
    private void abilityWind(Player player) {
        player.sendMessage("§a🌪️ Стиль Ветра: Третья форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.5f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation().add(0,1,0), 60, 1, 1, 1, 0.2);

        for (Entity e : getNearbyEnemies(player, 6)) {
            Vector knockback = e.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(2.5);
            knockback.setY(0.8);
            e.setVelocity(knockback);
            ((LivingEntity) e).damage(4.0, player);
        }
    }

    // 🪨 КАМЕНЬ - Броня + оглушение
    private void abilityStone(Player player) {
        player.sendMessage("§8🪨 Стиль Камня: Четвёртая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 1f, 0.5f);
        player.getWorld().spawnParticle(Particle.BLOCK_CRACK, player.getLocation(), 80, 0.5, 0.5, 0.5, 0.1,
                org.bukkit.Material.STONE.createBlockData());

        player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 60, 1));

        for (Entity e : getNearbyEnemies(player, 4)) {
            ((LivingEntity) e).damage(8.0, player);
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 80, 3));
        }
    }

    // 🦋 НАСЕКОМОЕ - Яд + скорость
    private void abilityInsect(Player player) {
        player.sendMessage("§d🦋 Стиль Насекомого: Вторая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BEE_STING, 1f, 1.5f);
        player.getWorld().spawnParticle(Particle.SPELL_WITCH, player.getLocation().add(0,1,0), 50, 0.5, 0.5, 0.5, 0.1);

        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 2));

        for (Entity e : getNearbyEnemies(player, 5)) {
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.POISON, 120, 2));
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 80, 1));
            ((LivingEntity) e).damage(4.0, player);
        }
    }

    // 🐍 ЗМЕЯ - Дезориентация
    private void abilitySerpent(Player player) {
        player.sendMessage("§2🐍 Стиль Змеи: Пятая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SPIDER_AMBIENT, 1f, 0.5f);
        player.getWorld().spawnParticle(Particle.SPELL_MOB, player.getLocation().add(0,1,0), 60, 0.5, 0.5, 0.5, 0.1);

        for (Entity e : getNearbyEnemies(player, 5)) {
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 100, 0));
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
            ((LivingEntity) e).damage(7.0, player);
        }
    }

    // 🌸 ЦВЕТОК - Лечение
    private void abilityFlower(Player player) {
        player.sendMessage("§d🌸 Стиль Цветка: Шестая форма!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.5f);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0,1,0), 20, 0.5, 0.5, 0.5, 0.1);
        player.getWorld().spawnParticle(Particle.VILLAGER_HAPPY, player.getLocation().add(0,1,0), 30, 0.5, 0.5, 0.5, 0.1);

        double maxHp = player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
        player.setHealth(Math.min(player.getHealth() + 8.0, maxHp));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 1));
    }

    // ☀️ СОЛНЦЕ - Донат (мощный)
    private void abilitySun(Player player) {
        player.sendMessage("§6☀️ §lСтиль Солнца: Танец огненного бога!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1.5f);
        player.getWorld().spawnParticle(Particle.REDSTONE, player.getLocation().add(0,1,0), 100, 1, 1, 1, 0,
                new Particle.DustOptions(Color.ORANGE, 3));
        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0,1,0), 80, 1, 1, 1, 0.1);

        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 60, 2));

        for (Entity e : getNearbyEnemies(player, 8)) {
            ((LivingEntity) e).damage(16.0, player);
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0));
            e.setFireTicks(120);
        }
    }

    // 🌙 ЛУНА - Донат (мощный)
    private void abilityMoon(Player player) {
        player.sendMessage("§5🌙 §lСтиль Луны: Луна рассекающая демонов!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 0.5f, 1.5f);
        player.getWorld().spawnParticle(Particle.REDSTONE, player.getLocation().add(0,1,0), 100, 1, 1, 1, 0,
                new Particle.DustOptions(Color.PURPLE, 3));

        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 60, 3));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 2));

        for (Entity e : getNearbyEnemies(player, 7)) {
            ((LivingEntity) e).damage(14.0, player);
            ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 1));
        }
    }

    // Утилиты
    private Collection<Entity> getNearbyEnemies(Player player, double radius) {
        return player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius,
                e -> e instanceof LivingEntity && !e.equals(player));
    }

    private LivingEntity getNearestEnemy(Player player, double radius) {
        LivingEntity nearest = null;
        double minDist = radius;
        for (Entity e : getNearbyEnemies(player, radius)) {
            double dist = e.getLocation().distance(player.getLocation());
            if (dist < minDist) {
                minDist = dist;
                nearest = (LivingEntity) e;
            }
        }
        return nearest;
    }
}
