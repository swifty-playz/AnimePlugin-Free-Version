package org.example.listeners;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.example.Main;

import java.util.UUID;

public class PlayerEvents implements Listener {

    private final Main plugin;

    public PlayerEvents(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoinSidebar(PlayerJoinEvent event) {

        Player player = event.getPlayer();

        plugin.setSidebar(player);

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        plugin.playerLimitLevel.remove(player);
        plugin.playerAnimeCharacter.remove(player);
        // Clear old potion effects
        player.removePotionEffect(PotionEffectType.SPEED);
        player.removePotionEffect(PotionEffectType.JUMP);
        // Reset punch damage
        AttributeInstance damage = player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        damage.setBaseValue(1.0); // reset
        // Reset health
        AttributeInstance health = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        health.setBaseValue(20); // reset to 10 hearts
        player.setHealth(health.getBaseValue());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        plugin.playerLimitLevel.remove(player);
        plugin.playerAnimeCharacter.remove(player);
        // Clear old potion effects
        player.removePotionEffect(PotionEffectType.SPEED);
        player.removePotionEffect(PotionEffectType.JUMP);
        // Reset punch damage
        AttributeInstance damage = player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        damage.setBaseValue(1.0); // reset
        // Reset health
        AttributeInstance health = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        health.setBaseValue(20); // reset to 10 hearts
        player.setHealth(health.getBaseValue());
    }

    //@EventHandler
    //public void onJoin(PlayerJoinEvent event) {
        //Player player = event.getPlayer();

        //UUID id = player.getUniqueId();

        //int startLevel = plugin.getConfig().getInt("level.start");

        //if (!plugin.level.containsKey(id)) {
            //plugin.level.put(id, startLevel);
        //}

        //int level = plugin.level.get(id);
        //plugin.energy.put(id, level * 100);

        //plugin.setSidebar(event.getPlayer());
    //}

    // Prevent crafting with custom items
    @EventHandler
    public void onCraft(PrepareItemCraftEvent event) {
        for (ItemStack i : event.getInventory().getMatrix()) {
            if (i != null && i.hasItemMeta() && i.getItemMeta().hasCustomModelData()) {
                event.getInventory().setResult(null); // cancel crafting
            }
        }
    }
}