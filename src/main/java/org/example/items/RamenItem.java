package org.example.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.example.Main;

import java.util.Arrays;

public class RamenItem {

    public enum RamenType {
        PORK,
        BEEF,
        MISO
    }

    public static ItemStack create(RamenType type) {
        ItemStack item = new ItemStack(Material.MUSHROOM_STEW);
        item.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setLore(Arrays.asList(
                "§7Special ramen for some good nutrition!"
        ));
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES);

        PersistentDataContainer container = meta.getPersistentDataContainer();

        switch(type) {
            case PORK -> {
                meta.setDisplayName("§6Pork Ramen");
                meta.setCustomModelData(1001);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "pork_ramen");
            }
            case BEEF -> {
                meta.setDisplayName("§6Beef Ramen");
                meta.setCustomModelData(1002);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "beef_ramen");
            }
            case MISO -> {
                meta.setDisplayName("§6Miso Ramen");
                meta.setCustomModelData(1003);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "miso_ramen");
            }
        }

        item.setItemMeta(meta);
        return item;
    }
}