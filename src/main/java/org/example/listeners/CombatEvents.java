package org.example.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.example.Main;
import org.example.items.SpiritOrbItem;

import java.util.UUID;

public class CombatEvents implements Listener {

    private final Main plugin;

    public CombatEvents(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPunch(EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();

        // Example: only apply if they are Limit Breaker
        String character = plugin.playerAnimeCharacter.getOrDefault(player.getUniqueId(), "None");

        if (!character.equals("Limit Breaker")) return;

        player.getWorld().spawnParticle(
                //Particle.FLAME,
                plugin.randomAnimeParticle(),
                event.getEntity().getLocation().add(0, 1, 0),
                40,
                0.2, 0.2, 0.2,
                0
        );

    }

    @EventHandler
    public void onMobKill(EntityDeathEvent event) {

        Player killer = event.getEntity().getKiller();

        if (killer == null) return; // mob wasn't killed by a player

        UUID id = killer.getUniqueId();

        int kills = plugin.mobKills.getOrDefault(id, 0);

        plugin.mobKills.put(id, kills + 1);

        // Update the sidebar kill count
        plugin.setSidebar(killer);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) return;
        if (!item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();

        if (!meta.hasDisplayName()) return;

        PersistentDataContainer container = meta.getPersistentDataContainer();

        String itemID = container.get(Main.ITEM_ID, PersistentDataType.STRING);
        if (itemID == null) return;

        int energyCost = container.getOrDefault(Main.ENERGY_COST, PersistentDataType.INTEGER, 0);
        int energyAddition = container.getOrDefault(Main.ENERGY_INC, PersistentDataType.INTEGER, 0);

        int energy = plugin.energy.getOrDefault(player.getUniqueId(), 100);

        switch (itemID) {

            case "clone_technique_single" -> {
                // Check if the player has enough energy
                if (!energyCheck(energy, energyCost, player)) {
                    return;
                }

                // Remove energy
                energyRemoval(energy, energyCost, player);

                // Use ability
                spawnClone(player);
            }

            case "clone_technique_multi" -> {
                // Check if the player has enough energy
                if (!energyCheck(energy, energyCost, player)) {
                    return;
                }

                // Remove energy
                energyRemoval(energy, energyCost, player);

                // Use ability
                spawnClone(player);
                spawnClone(player);
                spawnClone(player);
            }

            case "spirit_orb" -> {
                // Check if the player has enough energy
                if (!energyCheck(energy, energyCost, player)) {
                    return;
                }

                // Remove energy
                energyRemoval(energy, energyCost, player);

                // Use ability
                launchSpiritOrb(player, "normal");
            }

            case "giant_spirit_orb" -> {
                // Check if the player has enough energy
                if (!energyCheck(energy, energyCost, player)) {
                    return;
                }

                // Remove energy
                energyRemoval(energy, energyCost, player);

                // Use ability
                launchSpiritOrb(player, "giant");
            }

            case "meditator_noob", "meditator_normal", "meditator_advanced", "meditator_pro" -> {
                // Check if the player has enough energy
                if (!checkIfEnergyFull(energy, player)) {
                    return;
                }

                // Add energy
                energyAdd(energy, energyAddition, player);

                // Reset and apply buffs
                player.removePotionEffect(PotionEffectType.BLINDNESS);
                player.removePotionEffect(PotionEffectType.SLOW);

                player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.BLINDNESS, 60, 0, true, false, true));
                player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.SLOW, 60, 0, true, false, true));
            }
        }

        // Updates sidebar
        plugin.setSidebar(player);
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;

        Player player = event.getEntity().getKiller();

        plugin.addXP(player, 10);

        // Updates sidebar
        plugin.setSidebar(player);
    }

    // Helper functions
    public void spawnClone(Player player) {

        Location loc = player.getLocation().add(1, 0, 0);

        ArmorStand clone = (ArmorStand) player.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);

        clone.setInvisible(true);
        clone.setInvulnerable(true);
        clone.setGravity(false);

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);

        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(player);
        head.setItemMeta(meta);

        clone.getEquipment().setHelmet(head);

        // ---- CLONE MOVEMENT ----
        new BukkitRunnable() {

            @Override
            public void run() {

                if (clone.isDead()) {
                    cancel();
                    return;
                }

                Location playerLoc = player.getLocation();

                //clone.teleport(
                        //playerLoc.add(Math.random() - 0.5, 0, Math.random() - 0.5)
                //);
                double x = (Math.random() - 0.5) * 2;
                double z = (Math.random() - 0.5) * 2;

                clone.teleport(player.getLocation().add(x, 0, z));

            }

        }.runTaskTimer(plugin, 0, 10);


        // ---- CLONE REMOVAL ----
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            clone.remove();
        }, 200); // 10 seconds

    }

    public void launchSpiritOrb(Player player, String form) {

        // 1. Particle swirl in front
        Location loc = player.getEyeLocation();
        for (int i = 0; i < 360; i += 10) {
            double rad = Math.toRadians(i);
            double x = Math.cos(rad) * 0.5;
            double z = Math.sin(rad) * 0.5;
            loc.add(x, 0, z);
            player.getWorld().spawnParticle(Particle.CRIT_MAGIC, loc, 1);
            loc.subtract(x, 0, z);
        }

        if (form.equals("normal")) {
            // 2. Launch player forward
            Vector dir = player.getLocation().getDirection().multiply(1.5);
            player.setVelocity(dir);

            // 3. Damage nearby entities
            for (Entity e : player.getNearbyEntities(2, 2, 2)) {
                if (e instanceof LivingEntity && e != player) {
                    ((LivingEntity) e).damage(4, player); // 2 hearts
                    e.setVelocity(dir);
                }
            }
        }
        else if (form.equals("giant")) {
            // 2. Launch player forward
            Vector dir = player.getLocation().getDirection().multiply(3);
            player.setVelocity(dir);

            // 3. Damage nearby entities
            for (Entity e : player.getNearbyEntities(3, 3, 3)) {
                if (e instanceof LivingEntity && e != player) {
                    ((LivingEntity) e).damage(8, player); // 4 hearts
                    e.setVelocity(dir);
                }
            }
        }
    }

    public boolean energyCheck(int playerEnergy, int energyCost, Player player) {
        if (energyCost > playerEnergy) {
            player.sendMessage(plugin.getMessage("no-energy"));
            return false;
        }

        return true;
    }

    public void energyRemoval(int playerEnergy, int energyCost, Player player) {
        playerEnergy = playerEnergy - energyCost;
        plugin.energy.put(player.getUniqueId(), playerEnergy);
    }

    public boolean checkIfEnergyFull(int playerEnergy, Player player) {
        //if (playerEnergy == (plugin.level.getOrDefault(player.getUniqueId(), 1) * 100) || playerEnergy == plugin.getConfig().getInt("max")) {
            //player.sendMessage(plugin.getMessage("energy-full"));
            //return false;
        //}
        int max = plugin.getMaxEnergy(player);
        int current = plugin.energy.getOrDefault(player.getUniqueId(), max);

        if (current >= max) {
            plugin.energy.put(player.getUniqueId(), max);
            player.sendMessage(plugin.getMessage("energy-full"));
            return false;
        }

        return true;
    }

    public void energyAdd(int playerEnergy, int energyAddition, Player player) {

        int max = plugin.getMaxEnergy(player);
        int current = plugin.energy.getOrDefault(player.getUniqueId(), 0);

        current += energyAddition;

        if (current > max) {
            current = max;
        }

        plugin.energy.put(player.getUniqueId(), current);
    }

}
