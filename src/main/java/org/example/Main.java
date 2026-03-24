package org.example;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.DisplaySlot;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;

import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.Random;
import java.util.UUID;

import org.bukkit.event.entity.EntityDeathEvent;

import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.example.items.RamenItem;

import org.example.listeners.PlayerEvents;
import org.example.listeners.CombatEvents;
import org.example.listeners.FoodEvents;
import org.example.listeners.GUIEvents;

public class Main extends JavaPlugin implements Listener {

    // Key = Player, Value = Limit Level
    public final HashMap<UUID, Integer> playerLimitLevel = new HashMap<>();
    // Key = Player, Value = Anime Character
    public final HashMap<UUID, String> playerAnimeCharacter = new HashMap<>();
    // Key = Player, Value = Mobs Killed
    public final HashMap<UUID, Integer> mobKills = new HashMap<>();
    // Key = Player, Value = energy
    public final HashMap<UUID, Integer> energy = new HashMap<>();
    // Key = Player, Value = Level
    public final HashMap<UUID, Integer> level = new HashMap<>();
    // Key = Player, Value = Experience
    public final HashMap<UUID, Integer> xp = new HashMap<>();

    private final Random random = new Random();

    public static NamespacedKey ENERGY_COST;
    public static NamespacedKey ENERGY_INC;
    public static NamespacedKey ITEM_ID;

    private File dataFile;
    private FileConfiguration dataConfig;

    @Override
    public void onEnable() {
        getLogger().info("Plugin Enabled!");

        // Register command executor
        getCommand("animeplugin").setExecutor(new Commands(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerEvents(this), this);
        getServer().getPluginManager().registerEvents(new CombatEvents(this), this);
        getServer().getPluginManager().registerEvents(new FoodEvents(this), this);
        getServer().getPluginManager().registerEvents(new GUIEvents(this), this);
        getServer().getPluginManager().registerEvents(this, this);

        //getServer().getOnlinePlayers().forEach(player -> {
            //player.setResourcePack("https://yourserver.com/MyServerResourcePack.zip");
        //});

        ENERGY_COST = new NamespacedKey(this, "energy_cost");
        ENERGY_INC = new NamespacedKey(this, "ENERGY_INC");
        ITEM_ID = new NamespacedKey(this, "item_id");

        saveDefaultConfig(); // creates config.yml if it doesn't exist

        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            saveResource("data.yml", false);
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    @Override
    public void onDisable() {
        getLogger().info("Plugin Disabled!");
        saveData();
    }

    // Events

    // Helper functions
    public Player getPlayer(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command!");
            return null;
        }

        return (Player) sender;
    }

    public void setSidebar(Player player) {

        UUID id = player.getUniqueId();

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        Scoreboard board = manager.getNewScoreboard();

        Objective obj = board.registerNewObjective("serverSidebar", "dummy", "§6My Server");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        // Mob kills tracker
        int kills = mobKills.getOrDefault(id, 0);
        Score killsScore = obj.getScore("Mobs killed: " + kills);
        killsScore.setScore(2); // higher numbers appear lower on the sidebar

        // Energy tracker
        int playerLevel = level.getOrDefault(id, 1);
        int energyAmount = energy.getOrDefault(id, playerLevel * 100);
        Score energyScore = obj.getScore("Energy: " + energyAmount);
        energyScore.setScore(3);

        // Level tracker
        Score levelScore = obj.getScore("Level: " + playerLevel);
        levelScore.setScore(4);

        // Experience tracker
        int playerExperience = xp.getOrDefault(id, 0);
        Score experienceScore = obj.getScore("Experience: " + playerExperience);
        experienceScore.setScore(5);

        player.setScoreboard(board);

    }

    public Particle randomAnimeParticle() {
        // Generate a random integer between 0-2
        int randomNumber = random.nextInt(3);

        if (randomNumber == 0) {
            return Particle.END_ROD;
        } else if (randomNumber == 1) {
            return Particle.FLAME;
        } else {
            return Particle.ELECTRIC_SPARK;
        }
    }

    public String getMessage(String path) {
        String msg = getConfig().getString("messages." + path);
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    public int getMaxEnergy(Player player) {
        int playerLevel = level.getOrDefault(player.getUniqueId(), 1);

        int energy = playerLevel * 100;
        int cap = getConfig().getInt("energy.max");

        return Math.min(energy, cap);
    }

    public void addXP(Player player, int amount) {
        UUID uuid = player.getUniqueId();

        int currentXP = xp.getOrDefault(uuid, 0);
        int playerLevel = level.getOrDefault(uuid, 1);

        int xpNeeded = getConfig().getInt("level.xp-per-level");

        currentXP += amount;

        if (currentXP >= xpNeeded) {
            currentXP -= xpNeeded;
            playerLevel++;

            this.level.put(uuid, playerLevel);
            player.sendMessage("§aLevel Up! Now level " + playerLevel);
        }

        xp.put(uuid, currentXP);
    }

    public void saveData() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Other event handlers
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Bukkit.getLogger().info("Saving data...");

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        dataConfig.set(uuid + ".level", level.getOrDefault(uuid, 1));
        dataConfig.set(uuid + ".xp", xp.getOrDefault(uuid, 0));
        dataConfig.set(uuid + ".energy", energy.getOrDefault(uuid, 0));

        saveData();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        int level = dataConfig.getInt(uuid + ".level", getConfig().getInt("level.start"));
        int xp = dataConfig.getInt(uuid + ".xp", 0);
        int energy = dataConfig.getInt(uuid + ".energy", getMaxEnergy(player));

        energy = Math.min(energy, getMaxEnergy(player));

        this.level.put(uuid, level);
        this.xp.put(uuid, xp);
        this.energy.put(uuid, energy);

        setSidebar(player);
    }
}
