Download From Modrinth: https://modrinth.com/plugin/servernavigator

# 🧭 ServerNavigator

**ServerNavigator** is a lightweight, highly customizable and compatible Minecraft plugin that gives players a compass-based GUI menu to switch servers or minigames using `/navigator` or right-clicking the selector item.

---

## 📦 Features

- ✅ **Automatic Hotbar Item** — Gives players the navigation item (Compass by default) on join and respawn.
- 🔒 **Inventory Protection** — Prevents dropping or moving the selector item inside the inventory.
- 🖥️ **Customizable Chest GUI** — Configurable title, size (9–54 slots), background filler panes, and custom items.
- ⚡ **Multiple Action Types** — Supports `[PLAYER_COMMAND]`, `[CONSOLE_COMMAND]`, `[MESSAGE]`, `[BROADCAST]`, `[SOUND]`, `[CLOSE]`, and `[BUNGEE]` transfers.
- 🔐 **Per-Item Permissions** — Restrict individual menu items by permission and optionally hide them from players without access.
- ⏱️ **Click Cooldown** — Configurable GUI click cooldown (`click-cooldown-ms`) to prevent spam.
- 💬 **Customizable Messages & Sounds** — Colors (`&`), multiline lores, enchantment glow, and click/open sounds via `config.yml`.
- 🧩 **Highly Compatible** — Works with Bukkit, Spigot, Paper, Folia, and more.

---

## 🔧 Commands

| Command | Description |
|---|---|
| `/navigator` | Open the server/minigame selector GUI. |
| `/navigator reload` | Reload `config.yml` in real time. |
| `/navigator open [player]` | Open the GUI for yourself or another player. |
| `/navigator give [player]` | Give the navigator item to yourself or another player. |

*Aliases:* `/servernavigator`, `/servers`, `/selector`, `/games`

---

## 🛡️ Permissions

| Permission | Description | Default |
|---|---|---|
| `servernavigator.use` | Allows using the navigator item and opening the GUI. | `true` |
| `servernavigator.admin` | Allows reloading the config, giving items, and opening the GUI for others. | `op` |

---

## ⚙️ Configuration

```yaml
# Hotbar Navigation Item Settings
item:
  give-on-join: true
  give-on-respawn: true
  slot: 4 # 0-8 for hotbar (4 = slot 5 / middle), or -1 for first free slot
  material: "COMPASS"
  data: 0
  name: "&b&lGame Selector &7(Right Click)"
  lore:
    - "&7Right-click to open"
    - "&7the server & minigame menu!"
  prevent-drop: true
  prevent-move: false
  glow: true
  open-sound:
    enabled: true
    name: "CHEST_OPEN"
    volume: 0.8
    pitch: 1.2

# Inventory GUI Settings
gui:
  title: "&8» &b&lSelect a Game &8«"
  size: 36 # Must be multiple of 9 (9, 18, 27, 36, 45, 54)
  click-cooldown-ms: 300
  filler:
    enabled: true
    material: "STAINED_GLASS_PANE"
    data: 7 # 7 = Gray glass pane
    name: "&7 "

  items:
    bedwars:
      slot: 10
      material: "BED"
      data: 14
      amount: 1
      name: "&c&lBedWars"
      lore:
        - "&7Protect your bed and eliminate"
        - "&7all opponents on islands!"
        - ""
        - "&e▸ Click to connect to BedWars!"
      glow: true
      actions:
        - "[PLAYER_COMMAND] server bedwars"
      sound: "ORB_PICKUP"
      close-on-click: true
```

---

## 🛠️ Building

```bash
mvn clean package
```

The compiled jar is located at `target/ServerNavigator-1.0.0.jar`.
