package com.servernavigator;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NavigatorManager {

    private final ServerNavigatorPlugin plugin;
    private final Map<UUID, Long> clickCooldowns = new HashMap<>();

    public NavigatorManager(ServerNavigatorPlugin plugin) {
        this.plugin = plugin;
    }

    public ItemStack createNavigatorItem() {
        NavigatorConfig cfg = plugin.getNavigatorConfig();
        return new ItemBuilder(cfg.getItemMaterial(), 1, cfg.getItemData())
                .setName(cfg.getItemName())
                .setLore(cfg.getItemLore())
                .setGlow(cfg.isItemGlow())
                .hideFlags()
                .build();
    }

    public boolean isNavigatorItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        NavigatorConfig cfg = plugin.getNavigatorConfig();
        if (item.getType() != cfg.getItemMaterial()) return false;
        if (item.getDurability() != cfg.getItemData()) return false;

        ItemMeta meta = item.getItemMeta();
        if (!meta.hasDisplayName()) return false;

        return meta.getDisplayName().equals(cfg.getItemName());
    }

    public void giveItem(Player player) {
        NavigatorConfig cfg = plugin.getNavigatorConfig();
        int slot = cfg.getItemSlot();
        ItemStack navItem = createNavigatorItem();

        if (slot >= 0 && slot < 9) {
            ItemStack existing = player.getInventory().getItem(slot);
            if (isNavigatorItem(existing)) {
                return; // Already has it in that slot
            }
            player.getInventory().setItem(slot, navItem);
        } else {
            // Check if player already has it anywhere
            for (ItemStack item : player.getInventory().getContents()) {
                if (isNavigatorItem(item)) {
                    return;
                }
            }
            player.getInventory().addItem(navItem);
        }
    }

    public void openGUI(Player player) {
        NavigatorConfig cfg = plugin.getNavigatorConfig();
        Inventory inv = Bukkit.createInventory(null, cfg.getGuiSize(), cfg.getGuiTitle());

        // Filler panes
        if (cfg.isFillerEnabled()) {
            ItemStack filler = new ItemBuilder(cfg.getFillerMaterial(), 1, cfg.getFillerData())
                    .setName(cfg.getFillerName())
                    .build();
            for (int i = 0; i < cfg.getGuiSize(); i++) {
                inv.setItem(i, filler);
            }
        }

        // Custom Items
        for (Map.Entry<Integer, NavigatorConfig.MenuItem> entry : cfg.getMenuItems().entrySet()) {
            int slot = entry.getKey();
            NavigatorConfig.MenuItem menuItem = entry.getValue();

            String perm = menuItem.getPermission();
            if (menuItem.isHideIfNoPermission() && perm != null && !perm.isEmpty() && !player.hasPermission(perm)) {
                continue;
            }

            ItemStack item = new ItemBuilder(menuItem.getMaterial(), menuItem.getAmount(), menuItem.getData())
                    .setName(menuItem.getName())
                    .setLore(menuItem.getLore())
                    .setGlow(menuItem.isGlow())
                    .hideFlags()
                    .build();

            inv.setItem(slot, item);
        }

        player.openInventory(inv);

        // Sound on open
        if (cfg.isOpenSoundEnabled() && cfg.getOpenSound() != null) {
            player.playSound(player.getLocation(), cfg.getOpenSound(), cfg.getOpenSoundVolume(), cfg.getOpenSoundPitch());
        }
    }

    public void handleClick(Player player, int slot) {
        NavigatorConfig cfg = plugin.getNavigatorConfig();
        NavigatorConfig.MenuItem menuItem = cfg.getMenuItems().get(slot);
        if (menuItem == null) {
            return;
        }

        String perm = menuItem.getPermission();
        if (perm != null && !perm.isEmpty() && !player.hasPermission(perm)) {
            if (menuItem.isHideIfNoPermission()) {
                return;
            }
            player.sendMessage(cfg.getMessageNoPermission());
            return;
        }

        long cooldownMs = cfg.getClickCooldownMs();
        if (cooldownMs > 0) {
            long now = System.currentTimeMillis();
            Long lastClick = clickCooldowns.get(player.getUniqueId());
            if (lastClick != null && (now - lastClick) < cooldownMs) {
                return;
            }
            clickCooldowns.put(player.getUniqueId(), now);
        }

        if (menuItem.getSound() != null) {
            player.playSound(player.getLocation(), menuItem.getSound(), 1.0f, 1.0f);
        }

        if (menuItem.isCloseOnClick()) {
            player.closeInventory();
        }

        if (menuItem.getActions() != null) {
            for (String action : menuItem.getActions()) {
                executeAction(player, action);
            }
        }
    }

    private void executeAction(Player player, String actionStr) {
        if (actionStr == null || actionStr.trim().isEmpty()) return;

        String trimmed = actionStr.trim();

        if (trimmed.startsWith("[PLAYER_COMMAND]")) {
            String cmd = trimmed.substring("[PLAYER_COMMAND]".length()).trim();
            cmd = replacePlaceholders(cmd, player);
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            player.performCommand(cmd);
        } else if (trimmed.startsWith("[CONSOLE_COMMAND]")) {
            String cmd = trimmed.substring("[CONSOLE_COMMAND]".length()).trim();
            cmd = replacePlaceholders(cmd, player);
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        } else if (trimmed.startsWith("[MESSAGE]")) {
            String msg = trimmed.substring("[MESSAGE]".length()).trim();
            msg = replacePlaceholders(msg, player);
            player.sendMessage(NavigatorConfig.color(msg));
        } else if (trimmed.startsWith("[BUNGEE]")) {
            String serverName = trimmed.substring("[BUNGEE]".length()).trim();
            sendPlayerToBungeeServer(player, serverName);
        } else if (trimmed.equalsIgnoreCase("[CLOSE]")) {
            player.closeInventory();
        } else if (trimmed.startsWith("[SOUND]")) {
            String soundName = trimmed.substring("[SOUND]".length()).trim();
            Sound sound = plugin.getNavigatorConfig().parseSound(soundName, null);
            if (sound != null) {
                player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
            }
        } else if (trimmed.startsWith("[BROADCAST]")) {
            String msg = trimmed.substring("[BROADCAST]".length()).trim();
            msg = replacePlaceholders(msg, player);
            Bukkit.broadcastMessage(NavigatorConfig.color(msg));
        } else {
            // Default fallback: execute as player command
            String cmd = replacePlaceholders(trimmed, player);
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            player.performCommand(cmd);
        }
    }

    private String replacePlaceholders(String text, Player player) {
        return text.replace("{player}", player.getName())
                .replace("{world}", player.getWorld().getName());
    }

    public void sendPlayerToBungeeServer(Player player, String serverName) {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(b);
            out.writeUTF("Connect");
            out.writeUTF(serverName);
            player.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to send player to BungeeCord server " + serverName + ": " + e.getMessage());
        }
    }
}
