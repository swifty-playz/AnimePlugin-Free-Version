package org.example.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.Arrays;
import org.bukkit.persistence.PersistentDataType;
import org.example.Main;

public class CloneItem {

    public enum CloneType {
        SINGLE,
        MULTI
    }

    public static ItemStack create(CloneType type) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        item.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setLore(Arrays.asList(
                "§7Right-click to summon clones",
                "§7and have them follow you"
        ));
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES);

        PersistentDataContainer container = meta.getPersistentDataContainer();

        switch(type) {
            case SINGLE -> {
                meta.setDisplayName("§6Clone Technique (Single)");
                meta.setCustomModelData(2001);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "clone_technique_single");
                container.set(Main.ENERGY_COST, PersistentDataType.INTEGER, 10);
            }
            case MULTI -> {
                meta.setDisplayName("§6Clone Technique (Multi)");
                meta.setCustomModelData(2002);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "clone_technique_multi");
                container.set(Main.ENERGY_COST, PersistentDataType.INTEGER, 25);
            }
        }

        item.setItemMeta(meta);

        // Force stack size to 1
        item.setAmount(1);

        return item;
    }
}