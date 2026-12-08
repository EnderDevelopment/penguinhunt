package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

/**
 * Handles /penguin and /penguinvote. Spawn, list, info and clear are admin commands,
 * vote lets players vote for a penguin colony like the old mob vote.
 */
public final class PenguinCommand implements org.bukkit.command.CommandExecutor {

    private final Main plugin;
    private final PenguinManager manager;

    public PenguinCommand(Main plugin, PenguinManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (command.getName().equalsIgnoreCase("penguinvote")) {
            return handleVote(sender);
        }
        return handlePenguin(sender, args);
    }

    private boolean handlePenguin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("penguinmob.admin") && !(sender instanceof Player p && p.isOp())) {
            sender.sendMessage(Component.text("You do not have permission to manage penguins.").color(NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("/penguin <spawn|count|clear>").color(NamedTextColor.YELLOW));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "spawn" -> {
                Player target;
                if (args.length >= 2) {
                    target = Bukkit.getPlayerExact(args[1]);
                    if (target == null) {
                        sender.sendMessage(Component.text("Player not found: " + args[1]).color(NamedTextColor.RED));
                        return true;
                    }
                } else if (sender instanceof Player p) {
                    target = p;
                } else {
                    sender.sendMessage(Component.text("Console must give a player name.").color(NamedTextColor.RED));
                    return true;
                }
                manager.spawnPenguin(target.getLocation());
                sender.sendMessage(Component.text("Penguin spawned at " + target.getName() + ".").color(NamedTextColor.GREEN));
            }
            case "count" -> sender.sendMessage(Component.text("Penguins alive: " + manager.count()).color(NamedTextColor.AQUA));
            case "clear" -> {
                manager.clearAll();
                sender.sendMessage(Component.text("All penguins removed.").color(NamedTextColor.GREEN));
            }
            default -> sender.sendMessage(Component.text("/penguin <spawn|count|clear>").color(NamedTextColor.YELLOW));
        }
        return true;
    }

    private boolean handleVote(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can vote.").color(NamedTextColor.RED));
            return true;
        }
        boolean added = manager.castVote(player.getUniqueId(), player.getName());
        if (added) {
            player.sendMessage(Component.text("You voted for penguins!").color(NamedTextColor.AQUA)
                    .append(Component.text(" Votes: " + manager.votes()).color(NamedTextColor.GRAY)));
        } else {
            player.sendMessage(Component.text("You already voted.").color(NamedTextColor.YELLOW));
        }
        int needed = plugin.getConfig().getInt("vote-threshold", 10);
        if (manager.votes() >= needed) {
            int spawned = manager.spawnColony(player.getLocation(), 5);
            manager.resetVotes();
            Bukkit.broadcast(Component.text("Penguin vote passed! " + spawned + " penguins waddle in near " + player.getName() + "!").color(NamedTextColor.GOLD));
        }
        return true;
    }
}
