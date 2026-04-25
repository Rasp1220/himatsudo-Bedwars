package com.hcbedwars;

import com.hcbedwars.base.BaseManager;
import com.hcbedwars.bed.BedManager;
import com.hcbedwars.command.HCBWCommand;
import com.hcbedwars.game.GameManager;
import com.hcbedwars.generator.GeneratorManager;
import com.hcbedwars.listener.BedBreakListener;
import com.hcbedwars.listener.PlayerConnectionListener;
import com.hcbedwars.listener.PlayerDeathListener;
import com.hcbedwars.listener.ShopListener;
import com.hcbedwars.listener.SpecialItemListener;
import com.hcbedwars.player.PlayerManager;
import com.hcbedwars.respawn.RespawnManager;
import com.hcbedwars.scoreboard.ScoreboardManager;
import com.hcbedwars.shop.ShopManager;
import com.hcbedwars.special.SpecialItemManager;
import com.hcbedwars.team.TeamManager;
import com.hcbedwars.upgrade.TeamUpgradeManager;
import com.hcbedwars.util.ItemBuilder;
import com.hcbedwars.util.Messages;
import org.bukkit.plugin.java.JavaPlugin;

public final class HCBedWars extends JavaPlugin {

    private PlayerManager playerManager;
    private TeamManager teamManager;
    private BedManager bedManager;
    private GeneratorManager generatorManager;
    private GameManager gameManager;
    private ScoreboardManager scoreboardManager;
    private ShopManager shopManager;
    private TeamUpgradeManager teamUpgradeManager;
    private RespawnManager respawnManager;
    private SpecialItemManager specialItemManager;
    private BaseManager baseManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        Messages.init(getConfig());
        ItemBuilder.init(this);

        initManagers();
        registerListeners();
        registerCommands();

        getLogger().info("HCBedWars enabled!");
    }

    @Override
    public void onDisable() {
        if (generatorManager != null) generatorManager.stopAll();
        if (respawnManager != null) respawnManager.cancelAll();
        if (baseManager != null) baseManager.stop();
        getLogger().info("HCBedWars disabled.");
    }

    private void initManagers() {
        playerManager = new PlayerManager();
        teamManager = new TeamManager(this);
        bedManager = new BedManager(this);
        generatorManager = new GeneratorManager(this);
        gameManager = new GameManager(this);
        scoreboardManager = new ScoreboardManager(this);
        shopManager = new ShopManager(this);
        teamUpgradeManager = new TeamUpgradeManager(this);
        respawnManager = new RespawnManager(this);
        specialItemManager = new SpecialItemManager(this);
        baseManager = new BaseManager(this);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new BedBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);
        getServer().getPluginManager().registerEvents(new SpecialItemListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
    }

    private void registerCommands() {
        HCBWCommand cmd = new HCBWCommand(this);
        var hcbwCommand = getCommand("hcbw");
        if (hcbwCommand != null) {
            hcbwCommand.setExecutor(cmd);
            hcbwCommand.setTabCompleter(cmd);
        }
    }

    public PlayerManager getPlayerManager() { return playerManager; }
    public TeamManager getTeamManager() { return teamManager; }
    public BedManager getBedManager() { return bedManager; }
    public GeneratorManager getGeneratorManager() { return generatorManager; }
    public GameManager getGameManager() { return gameManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public ShopManager getShopManager() { return shopManager; }
    public TeamUpgradeManager getTeamUpgradeManager() { return teamUpgradeManager; }
    public RespawnManager getRespawnManager() { return respawnManager; }
    public SpecialItemManager getSpecialItemManager() { return specialItemManager; }
    public BaseManager getBaseManager() { return baseManager; }
}
