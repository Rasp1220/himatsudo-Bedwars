package com.hcbedwars.command;

import com.hcbedwars.HCBedWars;
import com.hcbedwars.generator.GeneratorType;
import com.hcbedwars.shop.ShopCategory;
import com.hcbedwars.team.BedWarsTeam;
import com.hcbedwars.team.TeamColor;
import com.hcbedwars.util.Messages;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Bed;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HCBWCommand implements CommandExecutor, TabCompleter {

    private final HCBedWars plugin;

    public HCBWCommand(HCBedWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("shop")) {
            return handleShop(sender, args);
        }

        if (sub.equals("upgrade")) {
            return handleUpgrade(sender);
        }

        if (sub.equals("jointeamarea")) {
            return handleJoinTeamArea(sender);
        }

        if (!sender.hasPermission("hcbedwars.admin")) {
            sender.sendMessage(Messages.color("&cYou don't have permission to use this command."));
            return true;
        }

        return switch (sub) {
            case "teams" -> handleTeams(sender, args);
            case "setbed" -> handleSetBed(sender, args);
            case "teamarea" -> handleTeamArea(sender, args);
            case "gen" -> handleGen(sender, args);
            case "start" -> handleStart(sender, args);
            case "stop" -> handleStop(sender);
            case "setspawn" -> handleSetSpawn(sender, args);
            case "help" -> { sendHelp(sender); yield true; }
            default -> { sendHelp(sender); yield true; }
        };
    }

    private boolean handleShop(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (!plugin.getGameManager().isRunning()) {
            Messages.send(player, "not-in-game");
            return true;
        }
        ShopCategory cat = args.length > 1 ? ShopCategory.valueOf(args[1].toUpperCase()) : ShopCategory.BLOCKS;
        plugin.getShopManager().openShop(player, cat);
        return true;
    }

    private boolean handleUpgrade(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (!plugin.getGameManager().isRunning()) {
            Messages.send(player, "not-in-game");
            return true;
        }
        plugin.getTeamUpgradeManager().openUpgradeShop(player);
        return true;
    }

    private boolean handleJoinTeamArea(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (plugin.getGameManager().isRunning()) {
            player.sendMessage(Messages.color("&cGame is already running!"));
            return true;
        }

        BedWarsTeam existing = plugin.getTeamManager().getTeamOf(player);
        if (existing != null) {
            Messages.send(player, "already-in-team");
            return true;
        }

        BedWarsTeam area = plugin.getTeamManager().findAreaTeam(player.getLocation());
        if (area == null) {
            Messages.send(player, "not-in-area");
            return true;
        }

        boolean joined = plugin.getTeamManager().assignToTeam(player, area.getColor());
        if (joined) {
            Messages.send(player, "joined-team", "team", area.getColor().getDisplayName());
            plugin.getScoreboardManager().update(player);
        } else {
            Messages.send(player, "already-in-team");
        }
        return true;
    }

    private boolean handleTeams(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Messages.color("&cUsage: /hcbw teams <2|3|4>"));
            return true;
        }
        try {
            int count = Integer.parseInt(args[1]);
            if (count != 2 && count != 3 && count != 4) {
                sender.sendMessage(Messages.color("&cTeam count must be 2, 3, or 4."));
                return true;
            }
            plugin.getTeamManager().setTeamCount(count);
            Messages.send((Player) sender, "team-count-set", "count", count);
        } catch (NumberFormatException e) {
            sender.sendMessage(Messages.color("&cInvalid number."));
        }
        return true;
    }

    private boolean handleSetBed(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Messages.color("&cUsage: /hcbw setbed <team>"));
            return true;
        }
        TeamColor color = TeamColor.fromString(args[1]);
        if (color == null) {
            sender.sendMessage(Messages.color("&cInvalid team color."));
            return true;
        }

        Block target = player.getTargetBlockExact(5);
        if (target == null || !(target.getBlockData() instanceof Bed)) {
            sender.sendMessage(Messages.color("&cLook at a bed block and run this command."));
            return true;
        }

        plugin.getBedManager().registerBed(color, target.getLocation());
        Messages.send(player, "bed-registered", "team", color.getDisplayName());
        return true;
    }

    private boolean handleTeamArea(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Messages.color("&cUsage: /hcbw teamarea <create|pos1|pos2> [team]"));
            return true;
        }

        String action = args[1].toLowerCase();
        if (action.equals("pos1") || action.equals("pos2")) {
            if (args.length < 3) {
                sender.sendMessage(Messages.color("&cUsage: /hcbw teamarea " + action + " <team>"));
                return true;
            }
            TeamColor color = TeamColor.fromString(args[2]);
            if (color == null) {
                sender.sendMessage(Messages.color("&cInvalid team color."));
                return true;
            }
            if (action.equals("pos1")) {
                plugin.getTeamManager().setAreaPos1(color, player.getLocation());
                sender.sendMessage(Messages.color("&aPos1 set for " + color.getDisplayName() + " team area."));
            } else {
                plugin.getTeamManager().setAreaPos2(color, player.getLocation());
                sender.sendMessage(Messages.color("&aPos2 set for " + color.getDisplayName() + " team area."));
            }
            return true;
        }

        if (action.equals("create")) {
            sender.sendMessage(Messages.color("&aUse /hcbw teamarea pos1 <team> and /hcbw teamarea pos2 <team> to define a team area."));
            return true;
        }

        sender.sendMessage(Messages.color("&cUnknown teamarea subcommand."));
        return true;
    }

    private boolean handleGen(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Messages.color("&cUsage: /hcbw gen <create|upgrade|delete|setteam|list> [args]"));
            return true;
        }
        String action = args[1].toLowerCase();
        switch (action) {
            case "create" -> {
                if (args.length < 3) {
                    sender.sendMessage(Messages.color("&cUsage: /hcbw gen create <iron|gold|diamond|emerald|team> [teamName]"));
                    return true;
                }
                GeneratorType type = GeneratorType.fromString(args[2]);
                if (type == null) {
                    sender.sendMessage(Messages.color("&cInvalid type. Use: iron, gold, diamond, emerald, team"));
                    return true;
                }
                String teamName = args.length >= 4 ? args[3] : null;
                plugin.getGeneratorManager().createGenerator(type, player.getLocation(), teamName);
                String label = type.getDisplayName() + (teamName != null ? " [" + teamName + "]" : "");
                sender.sendMessage(Messages.color("&aCreated " + label + " generator."));
            }
            case "upgrade" -> {
                boolean success = plugin.getGeneratorManager().upgradeGenerator(player.getLocation());
                if (success) {
                    sender.sendMessage(Messages.color("&aGenerator upgraded!"));
                } else {
                    sender.sendMessage(Messages.color("&cNo generator found nearby, or already max tier."));
                }
            }
            case "delete" -> {
                boolean deleted = plugin.getGeneratorManager().deleteNearest(player.getLocation());
                if (deleted) {
                    sender.sendMessage(Messages.color("&aGenerator deleted."));
                } else {
                    sender.sendMessage(Messages.color("&cNo generator found nearby."));
                }
            }
            case "setteam" -> {
                if (args.length < 3) {
                    sender.sendMessage(Messages.color("&cUsage: /hcbw gen setteam <teamName|clear>"));
                    return true;
                }
                String name = args[2].equalsIgnoreCase("clear") ? null : args[2];
                boolean set = plugin.getGeneratorManager().setTeamName(player.getLocation(), name);
                if (set) {
                    sender.sendMessage(Messages.color("&aTeam " + (name == null ? "cleared" : "set to &e" + name) + "."));
                } else {
                    sender.sendMessage(Messages.color("&cNo generator found nearby."));
                }
            }
            case "list" -> {
                var gens = plugin.getGeneratorManager().getGenerators();
                if (gens.isEmpty()) {
                    sender.sendMessage(Messages.color("&7No generators registered."));
                    return true;
                }
                sender.sendMessage(Messages.color("&8--- &6Generators &8---"));
                int i = 1;
                for (var gen : gens) {
                    Location loc = gen.getLocation();
                    String locStr = String.format("%.0f,%.0f,%.0f", loc.getX(), loc.getY(), loc.getZ());
                    sender.sendMessage(Messages.color(String.format(
                            "&e%d. &f%s &7Tier%d &8[%s]",
                            i++, gen.getDisplayLabel(), gen.getTier(), locStr)));
                }
            }
            default -> sender.sendMessage(Messages.color("&cUnknown gen subcommand."));
        }
        return true;
    }

    private boolean handleStart(CommandSender sender, String[] args) {
        if (args.length > 1 && args[1].equalsIgnoreCase("force")) {
            plugin.getGameManager().forceStart();
            sender.sendMessage(Messages.color("&aForce-starting the game!"));
        } else {
            boolean started = plugin.getGameManager().startGame();
            if (!started) {
                sender.sendMessage(Messages.color("&cCannot start: not enough players or game already running."));
            }
        }
        return true;
    }

    private boolean handleStop(CommandSender sender) {
        plugin.getGameManager().forceStop();
        sender.sendMessage(Messages.color("&aGame stopped."));
        return true;
    }

    private boolean handleSetSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(Messages.color("&cUsage: /hcbw setspawn <team>"));
            return true;
        }
        TeamColor color = TeamColor.fromString(args[1]);
        if (color == null) {
            sender.sendMessage(Messages.color("&cInvalid team color."));
            return true;
        }
        BedWarsTeam team = plugin.getTeamManager().getTeam(color);
        if (team == null) {
            sender.sendMessage(Messages.color("&cThat team is not active."));
            return true;
        }
        team.setSpawnLocation(player.getLocation());
        sender.sendMessage(Messages.color("&aSpawn for " + color.getDisplayName() + " team set."));
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Messages.color("&8--- &6HCBedWars Commands &8---"));
        sender.sendMessage(Messages.color("&e/hcbw shop &7- Open the shop"));
        sender.sendMessage(Messages.color("&e/hcbw upgrade &7- Open team upgrades"));
        sender.sendMessage(Messages.color("&e/hcbw jointeamarea &7- Join team by standing in area"));
        if (sender.hasPermission("hcbedwars.admin")) {
            sender.sendMessage(Messages.color("&e/hcbw teams <2|3|4> &7- Set team count"));
            sender.sendMessage(Messages.color("&e/hcbw setbed <team> &7- Register looked-at bed"));
            sender.sendMessage(Messages.color("&e/hcbw teamarea pos1 <team> &7- Set pos1 of team area"));
            sender.sendMessage(Messages.color("&e/hcbw teamarea pos2 <team> &7- Set pos2 of team area"));
            sender.sendMessage(Messages.color("&e/hcbw gen create <type> &7- Create generator"));
            sender.sendMessage(Messages.color("&e/hcbw gen upgrade &7- Upgrade nearest generator"));
            sender.sendMessage(Messages.color("&e/hcbw setspawn <team> &7- Set team spawn point"));
            sender.sendMessage(Messages.color("&e/hcbw start [force] &7- Start the game"));
            sender.sendMessage(Messages.color("&e/hcbw stop &7- Stop the game"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList("shop", "upgrade", "jointeamarea"));
            if (sender.hasPermission("hcbedwars.admin")) {
                subs.addAll(Arrays.asList("teams", "setbed", "teamarea", "gen", "start", "stop", "setspawn", "help"));
            }
            String partial = args[0].toLowerCase();
            subs.stream().filter(s -> s.startsWith(partial)).forEach(completions::add);
        } else if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "teams" -> completions.addAll(Arrays.asList("2", "3", "4"));
                case "setbed", "setspawn" -> addTeamColors(completions, args[1]);
                case "teamarea" -> completions.addAll(Arrays.asList("create", "pos1", "pos2"));
                case "gen" -> completions.addAll(Arrays.asList("create", "upgrade"));
                case "start" -> completions.add("force");
            }
        } else if (args.length == 3) {
            switch (args[0].toLowerCase()) {
                case "teamarea" -> addTeamColors(completions, args[2]);
                case "gen" -> {
                    if (args[1].equalsIgnoreCase("create")) {
                        for (GeneratorType t : GeneratorType.values()) {
                            if (t.name().toLowerCase().startsWith(args[2].toLowerCase())) {
                                completions.add(t.name().toLowerCase());
                            }
                        }
                    }
                }
            }
        }
        return completions;
    }

    private void addTeamColors(List<String> list, String partial) {
        for (TeamColor color : TeamColor.values()) {
            if (color.name().toLowerCase().startsWith(partial.toLowerCase())) {
                list.add(color.name().toLowerCase());
            }
        }
    }
}
