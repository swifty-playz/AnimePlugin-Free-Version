package org.example.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import org.example.Main;

import java.util.Arrays;

public class MeditatorItem {

    public enum MeditatorType {
        NOOB,
        NORMAL,
        ADVANCED,
        PRO
    }

    public static ItemStack create(JavaPlugin plugin, MeditatorType type) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        item.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setLore(Arrays.asList(
                "§7Hold right click to meditate,",
                "§7increasing your energy over time"
        ));
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES);

        PersistentDataContainer container = meta.getPersistentDataContainer();

        switch(type) {
            case NOOB -> {
                meta.setDisplayName("§6Meditation (Noob)");
                meta.setCustomModelData(4001);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "meditator_noob");
                int value1 = plugin.getConfig().getInt("items.meditator.noob");
                container.set(Main.ENERGY_INC, PersistentDataType.INTEGER, value1);
            }
            case NORMAL -> {
                meta.setDisplayName("§6Meditation (Normal)");
                meta.setCustomModelData(4002);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "meditator_normal");
                int value2 = plugin.getConfig().getInt("items.meditator.normal");
                container.set(Main.ENERGY_INC, PersistentDataType.INTEGER, value2);
            }
            case ADVANCED -> {
                meta.setDisplayName("§6Meditation (Advanced)");
                meta.setCustomModelData(4003);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "meditator_advanced");
                int value3 = plugin.getConfig().getInt("items.meditator.advanced");
                container.set(Main.ENERGY_INC, PersistentDataType.INTEGER, value3);
            }
            case PRO -> {
                meta.setDisplayName("§6Meditation (Pro)");
                meta.setCustomModelData(4004);

                container.set(Main.ITEM_ID, PersistentDataType.STRING, "meditator_pro");
                int value4 = plugin.getConfig().getInt("items.meditator.pro");
                container.set(Main.ENERGY_INC, PersistentDataType.INTEGER, value4);
            }
        }

        item.setItemMeta(meta);

        // Force stack size to 1
        item.setAmount(1);

        return item;
    }
}