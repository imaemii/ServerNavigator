package com.servernavigator;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class NavigatorCommand implements CommandExecutor, TabCompleter {

    private final ServerNavigatorPlugin plugin;

    public NavigatorCommand(ServerNavigatorPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        NavigatorConfig cfg = plugin.getNavigatorConfig();

        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(cfg.getMessageOnlyPlayer());
                return true;
            }
            Player player = (Player) sender;
            if (!player.hasPermission("servernavigator.use")) {
                player.sendMessage(cfg.getMessageNoPermission());
                return true;
            }
            plugin.getNavigatorManager().openGUI(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        if (sub.equals("reload")) {
            if (!sender.hasPermission("servernavigator.admin")) {
                sender.sendMessage(cfg.getMessageNoPermission());
                return true;
            }
            cfg.load();
            sender.sendMessage(cfg.getMessageReloaded());
            return true;
        }

        if (sub.equals("open")) {
            if (args.length >= 2) {
                if (!sender.hasPermission("servernavigator.admin")) {
                    sender.sendMessage(cfg.getMessageNoPermission());
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null || !target.isOnline()) {
                    sender.sendMessage(cfg.getPrefix() + "§cPlayer not found: " + args[1]);
                    return true;
                }
                plugin.getNavigatorManager().openGUI(target);
                sender.sendMessage(cfg.getPrefix() + "§aOpened menu for §e" + target.getName());
                return true;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage(cfg.getMessageOnlyPlayer());
                return true;
            }
            Player player = (Player) sender;
            if (!player.hasPermission("servernavigator.use")) {
                player.sendMessage(cfg.getMessageNoPermission());
                return true;
            }
            plugin.getNavigatorManager().openGUI(player);
            return true;
        }

        if (sub.equals("give")) {
            if (!sender.hasPermission("servernavigator.admin")) {
                sender.sendMessage(cfg.getMessageNoPermission());
                return true;
            }
            Player target = null;
            if (args.length >= 2) {
                target = Bukkit.getPlayer(args[1]);
            } else if (sender instanceof Player) {
                target = (Player) sender;
            }

            if (target == null || !target.isOnline()) {
                sender.sendMessage(cfg.getPrefix() + "§cPlayer not found.");
                return true;
            }

            plugin.getNavigatorManager().giveItem(target);
            target.sendMessage(cfg.getMessageGivenItem());
            if (sender != target) {
                sender.sendMessage(cfg.getPrefix() + "§aGave navigator item to §e" + target.getName());
            }
            return true;
        }

        sender.sendMessage(cfg.getMessageUsage());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            List<String> options = Arrays.asList("open", "reload", "give");
            for (String opt : options) {
                if (opt.startsWith(args[0].toLowerCase())) {
                    if (opt.equals("reload") || opt.equals("give")) {
                        if (sender.hasPermission("servernavigator.admin")) completions.add(opt);
                    } else {
                        completions.add(opt);
                    }
                }
            }
            return completions;
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("open") || args[0].equalsIgnoreCase("give"))) {
            if (sender.hasPermission("servernavigator.admin")) {
                List<String> players = new ArrayList<>();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        players.add(p.getName());
                    }
                }
                return players;
            }
        }
        return Collections.emptyList();
    }
}
