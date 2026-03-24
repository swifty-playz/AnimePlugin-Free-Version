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

public class SpiritOrbItem {

    public enum SpiritOrbType {
        NORMAL,
        GIANT
    }

    public static ItemStack create(SpiritOrbType type) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        item.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setLore(Arrays.asList(
                "§7Right-click to dash forward",
                "§7and deal damage to enemies"
        ));
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES);

        PersistentDataContainer container = meta.getPersistentDataContainer();

        switch(type) {
            case NORMAL -> {
                meta.setDisplayName("§6Spirit Orb");
                meta.setCustomModelData(3001);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "spirit_orb");
                container.set(Main.ENERGY_COST, PersistentDataType.INTEGER, 15);
            }
            case GIANT -> {
                meta.setDisplayName("§6Giant Spirit Orb");
                meta.setCustomModelData(3002);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "giant_spirit_orb");
                container.set(Main.ENERGY_COST, PersistentDataType.INTEGER, 30);
            }
        }

        item.setItemMeta(meta);

        // Force stack size to 1
        item.setAmount(1);

        return item;
    }
}