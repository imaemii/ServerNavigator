package com.servernavigator;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.List;

public class ItemBuilder {

    private final ItemStack item;

    public ItemBuilder(Material material) {
        this.item = new ItemStack(material != null ? material : Material.AIR);
    }

    public ItemBuilder(Material material, int amount, short data) {
        this.item = new ItemStack(material != null ? material : Material.AIR, amount, data);
    }

    public ItemBuilder setName(String name) {
        if (name != null) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
                item.setItemMeta(meta);
            }
        }
        return this;
    }

    public ItemBuilder setLore(List<String> lore) {
        if (lore != null) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                List<String> coloredLore = new ArrayList<>();
                for (String line : lore) {
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
                }
                meta.setLore(coloredLore);
                item.setItemMeta(meta);
            }
        }
        return this;
    }

    public ItemBuilder setGlow(boolean glow) {
        if (glow) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                addItemFlag(meta, "HIDE_ENCHANTS");
                item.setItemMeta(meta);
            }
        }
        return this;
    }

    public ItemBuilder hideFlags() {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            addItemFlag(meta, "HIDE_ATTRIBUTES");
            item.setItemMeta(meta);
        }
        return this;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addItemFlag(ItemMeta meta, String flagName) {
        try {
            Class<?> itemFlagClass = Class.forName("org.bukkit.inventory.ItemFlag");
            Object flag = Enum.valueOf((Class<Enum>) itemFlagClass, flagName);
            Object array = java.lang.reflect.Array.newInstance(itemFlagClass, 1);
            java.lang.reflect.Array.set(array, 0, flag);
            Method addItemFlags = ItemMeta.class.getMethod("addItemFlags", array.getClass());
            addItemFlags.invoke(meta, array);
        } catch (Throwable ignored) {
            // ItemFlag is only available in Bukkit 1.8+; safely ignore on 1.4.6-1.7.10
        }
    }

    public ItemStack build() {
        return item;
    }
}
