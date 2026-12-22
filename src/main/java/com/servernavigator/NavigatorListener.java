package com.servernavigator;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

public class NavigatorListener implements Listener {

    private final ServerNavigatorPlugin plugin;

    public NavigatorListener(ServerNavigatorPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (plugin.getNavigatorConfig().isItemGiveOnJoin()) {
            plugin.getNavigatorManager().giveItem(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (plugin.getNavigatorConfig().isItemGiveOnRespawn()) {
            final Player player = event.getPlayer();
            runLaterForPlayer(player, () -> {
                if (player.isOnline()) {
                    plugin.getNavigatorManager().giveItem(player);
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null) return;

        if (plugin.getNavigatorManager().isNavigatorItem(item)) {
            Action action = event.getAction();
            if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
                event.setCancelled(true);
                Player player = event.getPlayer();
                if (player.hasPermission("servernavigator.use")) {
                    plugin.getNavigatorManager().openGUI(player);
                } else {
                    player.sendMessage(plugin.getNavigatorConfig().getMessageNoPermission());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        String title = event.getView().getTitle();
        if (title != null && title.equals(plugin.getNavigatorConfig().getGuiTitle())) {
            event.setCancelled(true);

            // Clicked inside top GUI
            if (event.getRawSlot() >= 0 && event.getRawSlot() < plugin.getNavigatorConfig().getGuiSize()) {
                plugin.getNavigatorManager().handleClick(player, event.getRawSlot());
            }
            return;
        }

        // Prevent moving the navigator item in inventory if configured
        if (plugin.getNavigatorConfig().isItemPreventMove()) {
            ItemStack clickedItem = event.getCurrentItem();
            ItemStack cursorItem = event.getCursor();

            if (plugin.getNavigatorManager().isNavigatorItem(clickedItem) ||
                plugin.getNavigatorManager().isNavigatorItem(cursorItem)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if (plugin.getNavigatorConfig().isItemPreventDrop()) {
            ItemStack item = event.getItemDrop().getItemStack();
            if (plugin.getNavigatorManager().isNavigatorItem(item)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Prevent compass from dropping upon death if item is given on join/respawn or prevent drop
        if (plugin.getNavigatorConfig().isItemPreventDrop()) {
            event.getDrops().removeIf(item -> plugin.getNavigatorManager().isNavigatorItem(item));
        }
    }

    private void runLaterForPlayer(Player player, Runnable task, long delayTicks) {
        try {
            Object entityScheduler = player.getClass().getMethod("getScheduler").invoke(player);
            java.util.function.Consumer<Object> consumer = scheduledTask -> task.run();
            entityScheduler.getClass()
                    .getMethod("runDelayed", org.bukkit.plugin.Plugin.class, java.util.function.Consumer.class, Runnable.class, long.class)
                    .invoke(entityScheduler, plugin, consumer, null, delayTicks);
        } catch (Throwable ignored) {
            plugin.getServer().getScheduler().runTaskLater(plugin, task, delayTicks);
        }
    }
}
