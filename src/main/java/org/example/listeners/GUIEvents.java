package org.example.listeners;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.example.Main;

import java.util.UUID;

public class GUIEvents implements Listener {

    private final Main plugin;

    public GUIEvents(Main plugin) {
        this.plugin = plugin;
    }

    // --- Limit Breaker Selection GUI ---
    @EventHandler
    public void CharacterSelected(InventoryClickEvent event) {

        // Check if the inventory is your selector
        if (!event.getView().getTitle().equals("Anime Character Selector")) return;

        event.setCancelled(true); // prevent taking the item

        ItemStack current = event.getCurrentItem();
        if (current == null || !current.hasItemMeta()) return;

        Player player = (Player) event.getWhoClicked();

        UUID id = player.getUniqueId();

        // Check if already character
        String character = plugin.playerAnimeCharacter.getOrDefault(id, "None");
        if (!character.equals("None")) {
            player.sendMessage("You are already " + plugin.playerAnimeCharacter.get(id));

            player.closeInventory();
            return;
        }

        // Check item display name
        if (current.getItemMeta().getDisplayName().equals("§bLimit Breaker")) {
            player.sendMessage("You chose Limit Breaker!");
            plugin.playerAnimeCharacter.put(id, "Limit Breaker");
        }
        if (current.getItemMeta().getDisplayName().equals("§6Flow Adept")) {
            player.sendMessage("You chose Flow Adept!");
            plugin.playerAnimeCharacter.put(id, "Flow Adept");

            // Reset and apply buffs
            player.removePotionEffect(org.bukkit.potion.PotionEffectType.SPEED);
            player.removePotionEffect(org.bukkit.potion.PotionEffectType.JUMP);

            player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                    org.bukkit.potion.PotionEffectType.SPEED, Integer.MAX_VALUE, 0, true, false, true));
            player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                    org.bukkit.potion.PotionEffectType.JUMP, Integer.MAX_VALUE, 0, true, false, true));
        }

        player.closeInventory();
    }
}