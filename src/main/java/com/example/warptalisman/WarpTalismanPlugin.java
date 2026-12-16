package com.example.warptalisman;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class WarpTalismanPlugin
extends JavaPlugin {
    private Talisman talisman;
    private WarpManager warps;

    @Override
    public void onEnable() {
        this.talisman = new Talisman((Plugin)this);
        this.warps = new WarpManager((Plugin)this, this.talisman);
        this.getServer().getPluginManager().registerEvents((Listener)new WarpListener(this.talisman, this.warps), (Plugin)this);
    }

    @Override
    public void onDisable() {
        if (this.warps != null) {
            this.warps.cancelAll();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("givewarptali")) {
            return false;
        }
        if (!sender.hasPermission("warptalisman.give")) {
            sender.sendMessage(Component.text("You don't have permission to do that.", NamedTextColor.RED));
            return true;
        }

        Player target = null;
        if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0], NamedTextColor.RED));
                return true;
            }
        } else if (sender instanceof Player self) {
            target = self;
        }
        if (target == null) {
            sender.sendMessage(Component.text("Usage: /givewarptali <player>", NamedTextColor.RED));
            return true;
        }

        ItemStack item = this.talisman.create();
        for (ItemStack leftover : target.getInventory().addItem(item).values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), leftover);
        }
        return true;
    }
}
