package org.example.listeners;

import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.example.Main;

public class FoodEvents implements Listener {

    private final Main plugin;

    public FoodEvents(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEat(PlayerItemConsumeEvent event) {

        ItemStack item = event.getItem();
        ItemMeta meta = item.getItemMeta();

        //if(item.getType() != Material.MUSHROOM_STEW) return;
        //if(!item.getItemMeta().getDisplayName().equals("§6Pork Ramen")) return;

        PersistentDataContainer container = meta.getPersistentDataContainer();

        String itemID = container.get(Main.ITEM_ID, PersistentDataType.STRING);
        if (itemID == null) return;

        Player player = event.getPlayer();

        switch (itemID) {

            case "pork_ramen" -> {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.SPEED,
                        20 * 60,
                        1
                ));

                player.sendMessage("§eThe pork ramen energizes you!");
            }
            case "beef_ramen" -> {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.SPEED,
                        20 * 60,
                        2
                ));

                player.sendMessage("§eThe beef ramen energizes you!");
            }
            case "miso_ramen" -> {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.SPEED,
                        20 * 60,
                        3
                ));

                player.sendMessage("§eThe miso ramen energizes you!");
            }
        }
    }
}
