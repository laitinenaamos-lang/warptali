package com.example.warptalisman;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

final class WarpListener
implements Listener {
    private static final int OFF_HAND_SLOT = 40;
    private final Talisman talisman;
    private final WarpManager warps;

    WarpListener(Talisman talisman, WarpManager warpManager) {
        this.talisman = talisman;
        this.warps = warpManager;
    }

    private static void error(Player player, String string) {
        player.sendMessage((Component)Component.text((String)string, (TextColor)NamedTextColor.RED));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        Action action = playerInteractEvent.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        EquipmentSlot equipmentSlot = playerInteractEvent.getHand();
        if (equipmentSlot == null) {
            return;
        }
        ItemStack itemStack = playerInteractEvent.getItem();
        if (!this.talisman.is(itemStack)) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        Player player = playerInteractEvent.getPlayer();
        if (this.warps.isWarping(player)) {
            WarpListener.error(player, "You are already warping!");
            return;
        }
        if (this.talisman.inCombat(player)) {
            WarpListener.error(player, "You can't use the Warp Talisman while in combat!");
            return;
        }
        int n = equipmentSlot == EquipmentSlot.OFF_HAND ? 40 : player.getInventory().getHeldItemSlot();
        player.openInventory(new WarpMenu(n, itemStack, this.talisman).getInventory());
    }

    @EventHandler
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        Location location;
        Inventory inventory = inventoryClickEvent.getInventory();
        InventoryHolder inventoryHolder = inventory.getHolder(false);
        if (!(inventoryHolder instanceof WarpMenu)) {
            return;
        }
        WarpMenu warpMenu = (WarpMenu)inventoryHolder;
        inventoryClickEvent.setCancelled(true);
        int n = inventoryClickEvent.getRawSlot();
        if (n < 0 || n >= WarpMenu.SIZE) {
            return;
        }
        Destination destination = Destination.bySlot(n);
        if (destination == null || !destination.active) {
            return;
        }
        HumanEntity humanEntity = inventoryClickEvent.getWhoClicked();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        if (this.warps.isWarping(player)) {
            WarpListener.error(player, "You are already warping!");
            return;
        }
        if (this.talisman.inCombat(player)) {
            player.closeInventory();
            WarpListener.error(player, "You can't use the Warp Talisman while in combat!");
            return;
        }
        ItemStack itemStack = player.getInventory().getItem(warpMenu.talismanSlot);
        if (!this.talisman.is(itemStack)) {
            player.closeInventory();
            return;
        }
        if (this.talisman.remaining(itemStack) < destination.cost) {
            WarpListener.error(player, "Not enough durability for " + destination.label + ".");
            return;
        }
        if (destination == Destination.DEATH_POINT) {
            location = player.getLastDeathLocation();
            if (location == null || location.getWorld() == null) {
                WarpListener.error(player, "You have no death point to warp to.");
                return;
            }
        } else {
            location = player.getRespawnLocation();
            if (location == null || location.getWorld() == null) {
                WarpListener.error(player, "You have no bed to warp to.");
                return;
            }
        }
        player.closeInventory();
        this.talisman.drain(player, warpMenu.talismanSlot, destination.cost);
        this.warps.start(player, location);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent.getInventory().getHolder(false) instanceof WarpMenu) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onDamage(EntityDamageEvent entityDamageEvent) {
        Entity entity = entityDamageEvent.getEntity();
        if (entity instanceof Player) {
            Player player = (Player)entity;
            if (entityDamageEvent.getFinalDamage() > 0.0) {
                this.warps.interrupt(player);
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent playerDeathEvent) {
        this.warps.cancel(playerDeathEvent.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        this.warps.cancel(playerQuitEvent.getPlayer());
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        Player player = playerMoveEvent.getPlayer();
        if (!this.warps.isWarping(player)) {
            return;
        }
        Location location = playerMoveEvent.getFrom();
        Location location2 = playerMoveEvent.getTo();
        if (location2 == null || location.getWorld() != location2.getWorld()) {
            return;
        }
        Location location3 = this.warps.limitMove(location, location2);
        if (location3 != null) {
            playerMoveEvent.setTo(location3);
        }
    }
}

