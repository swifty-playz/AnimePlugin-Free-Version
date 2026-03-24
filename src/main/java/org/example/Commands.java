package org.example;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;
import org.example.items.MeditatorItem;
import org.example.items.RamenItem;
import org.example.items.CloneItem;
import org.example.items.SpiritOrbItem;

import java.util.UUID;

public class Commands implements CommandExecutor {

    private final Main plugin;

    // Constructor gives this class access to Main's helpers and data
    public Commands(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("animeplugin")) {

            Player player = plugin.getPlayer(sender);
            if (player == null) return true;

            UUID id = player.getUniqueId();

            if (args.length == 0) {
                player.sendMessage("§cUsage: /animeplugin <give | help | items | reload | choose | limit_break | character_clear | level_up | restart>");
                return true;
            }

            if (args[0].equalsIgnoreCase("give")) {

                if (args.length < 2) {
                    player.sendMessage("§cUsage: /animeplugin give <item>");
                    return true;
                }

                String itemName = args[1].toLowerCase();

                ItemStack item = getItem(itemName);

                if (item == null) {
                    player.sendMessage("§cInvalid item!");
                    return true;
                }

                player.getInventory().addItem(item);
                player.sendMessage("§aGiven: " + itemName);
                return true;
            }

            if (args[0].equalsIgnoreCase("help")) {

                player.sendMessage("§6=== AnimePlugin Help ===");
                player.sendMessage("§e/animeplugin help §7- Shows this text");
                player.sendMessage("§e/animeplugin give <item> §7- Get a custom item");
                player.sendMessage("§e/animeplugin items §7- View all items");
                player.sendMessage("§e/animeplugin reload §7- Reload config");
                player.sendMessage("§e/animeplugin choose §7- Opens a menu to choose a character");
                player.sendMessage("§e/animeplugin limit_break §7- Breaks a limit (up to 8 for insane boosts!)");
                player.sendMessage("§e/animeplugin character_clear §7- Clears player character");
                player.sendMessage("§e/animeplugin level_up §7- Auto levels up player once");
                player.sendMessage("§e/animeplugin restart §7- Resets the players stats");

                return true;
            }

            if (args[0].equalsIgnoreCase("items")) {

                player.sendMessage("§6=== Available Items ===");

                player.sendMessage(" §7- single_clone");
                player.sendMessage(" §7- multi_clone");

                player.sendMessage(" §7- noob_meditation");
                player.sendMessage(" §7- normal_meditation");
                player.sendMessage(" §7- advanced_meditation");
                player.sendMessage(" §7- pro_meditation");

                player.sendMessage(" §7- pork_ramen");
                player.sendMessage(" §7- beef_ramen");
                player.sendMessage(" §7- miso_ramen");

                player.sendMessage(" §7- normal_spirit_orb");
                player.sendMessage(" §7- giant_spirit_orb");

                return true;
            }

            if (args[0].equalsIgnoreCase("reload")) {
                plugin.reloadConfig();
                player.sendMessage(plugin.getMessage("reloaded"));
                return true;
            }

            if (args[0].equalsIgnoreCase("choose")) {
                Inventory gui = Bukkit.createInventory(null, 27, "Anime Character Selector");

                gui.setItem(12, createCharacter(Material.DIAMOND, "§bLimit Breaker"));
                gui.setItem(14, createCharacter(Material.BLAZE_ROD, "§6Flow Adept"));

                player.openInventory(gui);
                return true;
            }

            if (args[0].equalsIgnoreCase("limit_break")) {
                // Check character
                String character = plugin.playerAnimeCharacter.getOrDefault(id, "None");
                if (!character.equals("Limit Breaker")) {
                    player.sendMessage("You are not a Limit Breaker.");
                    return true;
                }

                int current = plugin.playerLimitLevel.getOrDefault(id, 0);

                if (current >= 8) {
                    player.sendMessage("You already broke the final limit.");
                    return true;
                }

                int next = current + 1;
                plugin.playerLimitLevel.put(id, next);
                player.sendMessage("You broke Limit " + next + "!");

                // Reset and apply buffs
                int limit = plugin.playerLimitLevel.getOrDefault(id, 1);
                player.removePotionEffect(org.bukkit.potion.PotionEffectType.SPEED);
                player.removePotionEffect(org.bukkit.potion.PotionEffectType.JUMP);

                player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.SPEED, Integer.MAX_VALUE, limit/2, true, false, true));
                player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                        org.bukkit.potion.PotionEffectType.JUMP, Integer.MAX_VALUE, limit/2, true, false, true));

                // Damage
                var damage = player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE);
                damage.setBaseValue(1.0);
                damage.setBaseValue(damage.getBaseValue() * limit * 5);

                // Health
                var health = player.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH);
                health.setBaseValue(20);
                health.setBaseValue(health.getBaseValue() + limit * 4);
                player.setHealth(health.getBaseValue());

                return true;
            }

            if (args[0].equalsIgnoreCase("character_clear")) {

                // Check character
                String character = plugin.playerAnimeCharacter.getOrDefault(id, "None");
                if (character.equals("None")) {
                    player.sendMessage("You are not a character already.");
                    return true;
                }

                plugin.playerAnimeCharacter.put(id, "None");
                plugin.playerLimitLevel.remove(id);
                //plugin.playerAnimeCharacter.remove(id);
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

                player.sendMessage("You are no longer a character.");

                return true;
            }

            if (args[0].equalsIgnoreCase("level_up")) {

                int currentLevel = plugin.level.getOrDefault(id, 1);
                plugin.level.put(id, currentLevel + 1);

                player.sendMessage("§aLevel Up! Now level " + (currentLevel + 1));

                plugin.setSidebar(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("restart")) {
                plugin.playerAnimeCharacter.put(id, "None");
                plugin.playerLimitLevel.remove(id);
                plugin.energy.put(id, 100);
                plugin.xp.put(id, 0);
                plugin.mobKills.put(id, 0);
                plugin.level.put(id, 1);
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

                player.sendMessage("You have restarted your journey.");

                plugin.setSidebar(player);

                return true;
            }
        }

        return false;
    }

    public ItemStack getItem(String name) {

        return switch (name) {

            case "single_clone" ->
                    CloneItem.create(CloneItem.CloneType.SINGLE);

            case "multi_clone" ->
                    CloneItem.create(CloneItem.CloneType.MULTI);

            case "noob_meditation" ->
                    MeditatorItem.create(plugin, MeditatorItem.MeditatorType.NOOB);

            case "normal_meditation" ->
                    MeditatorItem.create(plugin, MeditatorItem.MeditatorType.NORMAL);

            case "advanced_meditation" ->
                    MeditatorItem.create(plugin, MeditatorItem.MeditatorType.ADVANCED);

            case "pro_meditation" ->
                    MeditatorItem.create(plugin, MeditatorItem.MeditatorType.PRO);

            case "pork_ramen" ->
                    RamenItem.create(RamenItem.RamenType.PORK);

            case "beef_ramen" ->
                    RamenItem.create(RamenItem.RamenType.BEEF);

            case "miso_ramen" ->
                    RamenItem.create(RamenItem.RamenType.MISO);

            case "normal_spirit_orb" ->
                    SpiritOrbItem.create(SpiritOrbItem.SpiritOrbType.NORMAL);

            case "giant_spirit_orb" ->
                    SpiritOrbItem.create(SpiritOrbItem.SpiritOrbType.GIANT);

            default -> null;
        };
    }

    private ItemStack createCharacter(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }
}