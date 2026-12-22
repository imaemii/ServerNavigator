package com.servernavigator;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class NavigatorConfig {

    private final ServerNavigatorPlugin plugin;

    // Item settings
    private boolean itemGiveOnJoin;
    private boolean itemGiveOnRespawn;
    private int itemSlot;
    private Material itemMaterial;
    private short itemData;
    private String itemName;
    private List<String> itemLore;
    private boolean itemPreventDrop;
    private boolean itemPreventMove;
    private boolean itemGlow;

    // Item open sound
    private boolean openSoundEnabled;
    private Sound openSound;
    private float openSoundVolume;
    private float openSoundPitch;

    // GUI settings
    private String guiTitle;
    private long clickCooldownMs;
    private int guiSize;

    // Filler settings
    private boolean fillerEnabled;
    private Material fillerMaterial;
    private short fillerData;
    private String fillerName;

    // GUI items
    public static class MenuItem {
        private final int slot;
        private final Material material;
        private final short data;
        private final int amount;
        private final String name;
        private final List<String> lore;
        private final boolean glow;
        private final List<String> actions;
        private final Sound sound;
        private final boolean closeOnClick;
        private final String permission;
        private final boolean hideIfNoPermission;

        public MenuItem(int slot, Material material, short data, int amount, String name,
                        List<String> lore, boolean glow, List<String> actions, Sound sound, boolean closeOnClick,
                        String permission, boolean hideIfNoPermission) {
            this.slot = slot;
            this.material = material;
            this.data = data;
            this.amount = amount;
            this.name = name;
            this.lore = lore;
            this.glow = glow;
            this.actions = actions;
            this.sound = sound;
            this.closeOnClick = closeOnClick;
            this.permission = permission;
            this.hideIfNoPermission = hideIfNoPermission;
        }

        public int getSlot() { return slot; }
        public Material getMaterial() { return material; }
        public short getData() { return data; }
        public int getAmount() { return amount; }
        public String getName() { return name; }
        public List<String> getLore() { return lore; }
        public boolean isGlow() { return glow; }
        public List<String> getActions() { return actions; }
        public Sound getSound() { return sound; }
        public boolean isCloseOnClick() { return closeOnClick; }
        public String getPermission() { return permission; }
        public boolean isHideIfNoPermission() { return hideIfNoPermission; }
    }

    private final Map<Integer, MenuItem> menuItems = new HashMap<>();

    // Messages
    private String prefix;
    private String messageReloaded;
    private String messageNoPermission;
    private String messageGivenItem;
    private String messageOnlyPlayer;
    private String messageUsage;

    public NavigatorConfig(ServerNavigatorPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        // Item settings
        itemGiveOnJoin = config.getBoolean("item.give-on-join", true);
        itemGiveOnRespawn = config.getBoolean("item.give-on-respawn", true);
        itemSlot = config.getInt("item.slot", 4);

        String matName = config.getString("item.material", "COMPASS");
        itemMaterial = parseMaterial(matName, Material.COMPASS);
        itemData = (short) config.getInt("item.data", 0);
        itemName = color(config.getString("item.name", "&b&lGame Selector &7(Right Click)"));
        itemLore = colorList(config.getStringList("item.lore"));
        itemPreventDrop = config.getBoolean("item.prevent-drop", true);
        itemPreventMove = config.getBoolean("item.prevent-move", false);
        itemGlow = config.getBoolean("item.glow", true);

        openSoundEnabled = config.getBoolean("item.open-sound.enabled", true);
        openSound = parseSound(config.getString("item.open-sound.name", "CHEST_OPEN"), parseSound("BLOCK_CHEST_OPEN", null));
        openSoundVolume = (float) config.getDouble("item.open-sound.volume", 0.8);
        openSoundPitch = (float) config.getDouble("item.open-sound.pitch", 1.2);

        // GUI settings
        guiTitle = color(config.getString("gui.title", "&8» &b&lSelect a Game &8«"));
        clickCooldownMs = Math.max(0L, config.getLong("gui.click-cooldown-ms", 300L));
        int rawSize = config.getInt("gui.size", 36);
        guiSize = (rawSize <= 0 || rawSize % 9 != 0 || rawSize > 54) ? 36 : rawSize;

        fillerEnabled = config.getBoolean("gui.filler.enabled", true);
        fillerMaterial = parseMaterial(config.getString("gui.filler.material", "STAINED_GLASS_PANE"), Material.GLASS);
        fillerData = (short) config.getInt("gui.filler.data", 7);
        fillerName = color(config.getString("gui.filler.name", "&7 "));

        // Menu items
        menuItems.clear();
        ConfigurationSection itemsSection = config.getConfigurationSection("gui.items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ConfigurationSection sec = itemsSection.getConfigurationSection(key);
                if (sec == null) continue;

                int slot = sec.getInt("slot", -1);
                if (slot < 0 || slot >= guiSize) {
                    plugin.getLogger().warning("Item '" + key + "' has invalid slot: " + slot + " (GUI size: " + guiSize + ")");
                    continue;
                }

                Material itemMat = parseMaterial(sec.getString("material", "STONE"), Material.STONE);
                short data = (short) sec.getInt("data", 0);
                int amount = Math.max(1, sec.getInt("amount", 1));
                String name = color(sec.getString("name", "&f" + key));
                List<String> lore = colorList(sec.getStringList("lore"));
                boolean glow = sec.getBoolean("glow", false);
                List<String> actions = sec.getStringList("actions");
                Sound sound = null;
                if (sec.contains("sound")) {
                    sound = parseSound(sec.getString("sound"), null);
                }
                boolean closeOnClick = sec.getBoolean("close-on-click", true);
                String permission = sec.getString("permission", "");
                boolean hideIfNoPermission = sec.getBoolean("hide-if-no-permission", false);

                menuItems.put(slot, new MenuItem(slot, itemMat, data, amount, name, lore, glow, actions, sound, closeOnClick, permission, hideIfNoPermission));
            }
        }

        // Messages
        prefix = color(config.getString("messages.prefix", "&8[&bNavigator&8] &r"));
        messageReloaded = color(prefix + config.getString("messages.reloaded", "&aConfiguration reloaded successfully!"));
        messageNoPermission = color(prefix + config.getString("messages.no-permission", "&cYou do not have permission to use this command."));
        messageGivenItem = color(prefix + config.getString("messages.given-item", "&aYou have received the &bGame Selector&a!"));
        messageOnlyPlayer = color(prefix + config.getString("messages.only-player", "&cThis command can only be executed by a player."));
        messageUsage = color(prefix + config.getString("messages.usage", "&eUsage: &f/navigator [reload|open]"));
    }

    public static String color(String msg) {
        return msg == null ? "" : ChatColor.translateAlternateColorCodes('&', msg);
    }

    public static List<String> colorList(List<String> list) {
        List<String> res = new ArrayList<>();
        if (list != null) {
            for (String s : list) {
                res.add(color(s));
            }
        }
        return res;
    }

    private Material parseMaterial(String name, Material fallback) {
        if (name == null || name.trim().isEmpty()) return fallback;
        String upper = name.trim().toUpperCase();
        Material mat = Material.matchMaterial(upper);
        if (mat != null) return mat;

        // Cross-version aliases (1.8-1.12 <-> 1.13+)
        String alias = null;
        if ("STAINED_GLASS_PANE".equals(upper)) alias = "GRAY_STAINED_GLASS_PANE";
        else if ("GRAY_STAINED_GLASS_PANE".equals(upper)) alias = "STAINED_GLASS_PANE";
        else if ("BED".equals(upper)) alias = "RED_BED";
        else if ("RED_BED".equals(upper)) alias = "BED";
        else if ("EYE_OF_ENDER".equals(upper)) alias = "ENDER_EYE";
        else if ("ENDER_EYE".equals(upper)) alias = "EYE_OF_ENDER";

        if (alias != null) {
            mat = Material.matchMaterial(alias);
            if (mat != null) return mat;
        }
        return fallback;
    }

    public Sound parseSound(String name, Sound fallback) {
        if (name == null || name.trim().isEmpty()) return fallback;
        String upper = name.trim().toUpperCase();
        try {
            return Sound.valueOf(upper);
        } catch (Exception e) {
            // Cross-version sound aliases (1.8 <-> 1.9+)
            String alias = null;
            if ("CHEST_OPEN".equals(upper)) alias = "BLOCK_CHEST_OPEN";
            else if ("BLOCK_CHEST_OPEN".equals(upper)) alias = "CHEST_OPEN";
            else if ("ORB_PICKUP".equals(upper)) alias = "ENTITY_EXPERIENCE_ORB_PICKUP";
            else if ("ENTITY_EXPERIENCE_ORB_PICKUP".equals(upper)) alias = "ORB_PICKUP";

            if (alias != null) {
                try {
                    return Sound.valueOf(alias);
                } catch (Exception ignored) {
                }
            }
            plugin.getLogger().warning("Invalid sound name in config: " + name);
            return fallback;
        }
    }

    // Getters
    public boolean isItemGiveOnJoin() { return itemGiveOnJoin; }
    public boolean isItemGiveOnRespawn() { return itemGiveOnRespawn; }
    public int getItemSlot() { return itemSlot; }
    public Material getItemMaterial() { return itemMaterial; }
    public short getItemData() { return itemData; }
    public String getItemName() { return itemName; }
    public List<String> getItemLore() { return itemLore; }
    public boolean isItemPreventDrop() { return itemPreventDrop; }
    public boolean isItemPreventMove() { return itemPreventMove; }
    public boolean isItemGlow() { return itemGlow; }

    public boolean isOpenSoundEnabled() { return openSoundEnabled; }
    public Sound getOpenSound() { return openSound; }
    public float getOpenSoundVolume() { return openSoundVolume; }
    public float getOpenSoundPitch() { return openSoundPitch; }

    public String getGuiTitle() { return guiTitle; }
    public long getClickCooldownMs() { return clickCooldownMs; }
    public int getGuiSize() { return guiSize; }

    public boolean isFillerEnabled() { return fillerEnabled; }
    public Material getFillerMaterial() { return fillerMaterial; }
    public short getFillerData() { return fillerData; }
    public String getFillerName() { return fillerName; }

    public Map<Integer, MenuItem> getMenuItems() { return menuItems; }

    public String getPrefix() { return prefix; }
    public String getMessageReloaded() { return messageReloaded; }
    public String getMessageNoPermission() { return messageNoPermission; }
    public String getMessageGivenItem() { return messageGivenItem; }
    public String getMessageOnlyPlayer() { return messageOnlyPlayer; }
    public String getMessageUsage() { return messageUsage; }
}
