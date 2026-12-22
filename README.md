# ToggleSprint

ToggleSprint is a client-side Forge mod for Minecraft 1.8.9 that adds toggle sprint, toggle sneak, heads-up display (HUD) elements, waypoints and enchantment tools.

## Features

### HUD elements

- **Position HUD**: block position, position within the chunk, C and E counters, facing direction (including +/- X/Z), rotation (optionally unwrapped "true" yaw or only while holding an axe, a hoe or a Hypixel SkyBlock farming tool), light levels and biome
- **Network HUD**: ping + TPS (each toggleable, optionally coloured from green to red)
- **Performance HUD**: FPS, RAM usage, CPU usage, GPU usage and GPU frame time
- **Date/Time HUD**: date, time (12/24 hour) and timezone
- **Motion HUD**: speed on each axis and horizontal speed in blocks per second (optionally blocks per tick), accurate when blocked or riding, off by default
- **Entity HUD**: loaded entity counts grouped into creatures, water creatures, ambient mobs, monsters and others, off by default
- **Projectile HUD**: carried arrows, snowballs, eggs and ender pearls, optionally per slot
- **Food HUD**: carried food counts, optionally per slot
- **Reach HUD**: name, distance and coordinates of the looked-at block or entity
- **Toggle Sprint HUD**: walking, sneaking or sprinting state (vanilla or toggled), plus optional internal debug values
- **Armour Info HUD**: durability, names or icons of armour and held item
- **Keystrokes HUD**: WASD, Space, mouse buttons and clicks per second
- **Enchant Info HUD**: held item's name, enchantments (with max level after any below max) and "Missing:" list of remaining non-blacklisted enchantments (conflicting enchantments grouped on one line, e.g. `Fortune III / Silk Touch`, default blacklist hides Blast Protection, Smite, Knockback and similar choices)
- **Status Effect HUD**: active status effects with icons, levels and remaining durations
- **Fishing HUD**: chance of catching fish, treasure or junk with the held rod while a bobber is out

### Tools

- **Waypoints**: per-world coloured waypoints with a distance-widening beacon beam, spinning gem + ground pulse when near, and fixed-size through-wall name/distance label (beyond 16 blocks only the looked-at waypoint shows its name), plus a built-in white World Centre waypoint at 0, 63, 0 listed first on Manage Waypoints where it can be hidden or shown but not edited or deleted
- **Enchant Info tooltips**: bold tooltip lines for enchantments at their maximum level

## Requirements

- Minecraft 1.8.9
- Java 8+
- Forge 11.15.1.2318+

## Commands/Keybinds

- `/togglesprint`, `Enter` (Open Config) - opens the config editor
- `/togglesprint gui`, `Numpad Plus` (Open Element Editor) - opens the HUD element editor
- `/waypoints`, `U` (Manage Waypoints) - opens the Manage Waypoints screen to add, edit, hide/show and delete waypoints
- `/waypoints add <name> [<x> <y> <z>]`, `/waypoints remove <name>`, `/waypoints list` - add, remove and list waypoints (quote names with spaces, up to 64 characters without formatting codes, quotes or control characters)
- `B` (Create Waypoint) - creates a waypoint where you stand, named "Waypoint 1", "Waypoint 2", and so on
- `/getenchants [<item>]` - lists non-blacklisted enchantments the held or given item can get, grouping conflicting enchantments
- `/getenchantinfo <enchantment>` - shows an enchantment's ID, maximum level, conflicts and applicable items (accepts ID such as `minecraft:fortune` or `fortune`, name, or partial name which lists every match, ignoring case)
- `/blacklistedenchants add <enchantment>`, `/blacklistedenchants remove <enchantment>`, `/blacklistedenchants query` - edits and shows the Enchant Info blacklist
- `/fullbright <amount>` - sets ambient light from -1 to 1 (0 turns it off)
- `Right Ctrl` (Toggle Sprint) - turns toggle sprint on or off
- `Right Shift` (Toggle Sneak) - turns toggle sneak on or off
- `Inventory Stats` (unbound) - lists every occupied inventory slot in chat with its item, count and item data (damage, enchantments, custom name and so on)

All keys are in the ToggleSprint category of the controls screen.

## Config

Settings are saved in `config/togglesprint/config.json`, and waypoints are saved per world (singleplayer save or server address) in `config/togglesprint/waypoints.json`. The config editor also opens from the Config button in Forge's Mods list.

In the element editor, drag an element with the mouse or nudge it with the arrow keys (Shift ×10, Ctrl ×5), and press Space to cycle its alignment. Save & Close keeps the changes, and Undo & Close or Escape reverts them.

Every HUD element shares Core Settings (Enabled, X Coordinate, Y Coordinate, Element Anchor) and Style Overrides (Override Text Colour, Text Colour, Override Text Shadows, Text Shadows, Override Backdrop Opacity, Backdrop Opacity, Override Padding, Padding, Override Max Width, Max Width).

<details><summary>Toggle Sprint/Sneak</summary>

- **Toggle Sprint - Is Enabled**: enables toggling sprint
- **Toggle Sprint - Default State**: default sprint state on startup
- **Toggle Sneak - Is Enabled**: enables toggling sneak
- **Toggle Sneak - Default State**: default sneak state on startup

</details>

<details><summary>Global GUI Settings</summary>

- **Text Colour**: colour of text without its own colour code
- **Text Shadows**: draws a shadow behind text
- **Backdrop Opacity**: opacity of the dark backdrop behind each element (0 = none)
- **Padding**: pixels between lines and around each element
- **Max Element Width**: wraps lines wider than this many pixels (0 = no limit)
- **Screen Margin**: closest the element editor lets an element get to the screen edge, in pixels

</details>

<details><summary>GUI Elements (Main)</summary>

- **Toggle Sprint HUD - Show Internal Values**: shows internal toggle setting and key state for debugging
- **Position HUD - Show Position**: shows X, Y and Z coordinates
- **Position HUD - Position Decimal Places**: decimal places for position
- **Position HUD - Show Chunk Position**: shows block position within the 16x16x16 chunk section
- **Position HUD - C Counter**: rendered vs loaded 16x16x16 chunk sections
- **Position HUD - E Counter**: rendered vs loaded entities
- **Position HUD - Show Direction**: shows facing direction
- **Position HUD - Show Rotation**: shows yaw and pitch after the direction
- **Position HUD - Show True Yaw**: also shows raw unwound yaw past ±180°
- **Position HUD - Rotation Only With Farming Tool**: shows rotation only while holding an axe, hoe or Hypixel SkyBlock farming tool
- **Position HUD - Rotation Decimal Places**: decimal places for rotation
- **Position HUD - Show Light**: shows sky and block light at your feet
- **Position HUD - Show Biome**: shows biome at your position
- **Motion HUD - Decimal Places**: decimal places for speed
- **Motion HUD - Show Axes**: shows speed along X, Y and Z
- **Motion HUD - Show Horizontal Speed**: shows horizontal speed
- **Motion HUD - Show Blocks Per Tick**: also shows speed in blocks per tick
- **Date/Time HUD - Show Date**: shows computer date
- **Date/Time HUD - Show Time**: shows computer time
- **Date/Time HUD - Twelve Hour Format**: AM/PM clock toggle
- **Date/Time HUD - Show Timezone**: shows computer timezone
- **Network HUD - Show Ping**: shows latency to the server
- **Network HUD - Update Ping Tick Interval**: ping sampling interval in ticks
- **Network HUD - Ping Intervals Tracked**: ping samples averaged over
- **Network HUD - Show TPS**: shows server ticks per second
- **Network HUD - Colour Values**: colours ping and TPS from dark green (good) to dark red (bad)
- **Network HUD - TPS Intervals Tracked**: server time reports averaged over for TPS
- **Network HUD - TPS Decimal Places**: decimal places for TPS
- **Entity HUD - Show Creatures**: shows non-hostile land mobs
- **Entity HUD - Show Water Creatures**: shows non-hostile water mobs
- **Entity HUD - Show Ambient**: shows ambient mobs
- **Entity HUD - Show Monsters**: shows hostile mobs
- **Entity HUD - Show Others**: shows non-categorised entities

</details>

<details><summary>(Inventory Trackers)</summary>

- **Armour Info HUD - Prefix Format**: icon or name prefix
- **Armour Info HUD - Show Durability Bar**: shows durability bar when Prefix Format is Icon
- **Armour Info HUD - Durability Format**: percentage, fraction or number
- **Armour Info HUD - Durability Decimal Places**: decimal places for durability
- **Armour Info HUD - Item Types**: ordered list of slots to display (Hand, Helmet, Chestplate, Leggings, Boots)
- **Projectile HUD - Show Arrows**: shows arrows
- **Projectile HUD - Show Snowballs**: shows snowballs
- **Projectile HUD - Show Eggs**: shows eggs
- **Projectile HUD - Show Ender Pearls**: shows ender pearls
- **Projectile HUD - Show Slot Counts**: shows per-slot counts when spanning more than one slot
- **Food HUD - Show Slot Counts**: shows per-slot counts when spanning more than one slot

</details>

<details><summary>BrainageHUD Parity</summary>

- **Fishing HUD**: Core Settings only
- **Performance HUD - Show FPS**: shows FPS
- **Performance HUD - Show RAM Usage**: shows RAM usage
- **Performance HUD - Show CPU Usage**: shows CPU usage
- **Performance HUD - Show GPU Usage**: share of frame time spent on GPU drawing
- **Performance HUD - Show GPU Frame Time**: GPU frame draw time in milliseconds
- **Reach HUD - Decimal Places**: decimal places for distance
- **Reach HUD - Show Name**: shows target name
- **Reach HUD - Show Coordinates**: shows target coordinates
- **Reach HUD - Update On Attack Click**: refreshes only when attack changes from released to pressed
- **Keystrokes HUD - Key Backdrop Opacity**: opacity behind keys
- **Keystrokes HUD - Show WASD**: shows WASD keys
- **Keystrokes HUD - Show Space**: shows Space key
- **Keystrokes HUD - Show Mouse Buttons**: shows mouse buttons
- **Keystrokes HUD - Clicks Per Second Format**: None, Left Click, Right Click or Both
- **Fullbright**: ambient light override (-1 to 1, 0 disables)
- **Waypoints - Show In World**: draws visible waypoints in the current dimension
- **Waypoints - Show World Centre**: built-in waypoint at 0, 63, 0 in every dimension
- **Waypoints - World Centre Colour**: colour of the World Centre waypoint
- **Waypoints - Show Beams**: vertical beacon beam through the world height
- **Waypoints - Show Markers**: floating spinning gem and ground pulse when near
- **Waypoints - Show Labels**: through-wall name and distance label
- **Waypoints - Always Show Names**: shows every waypoint's name instead of only nearby and looked-at ones
- **Waypoints - Label Scale Percent**: label scale in percent (50 to 200)
- **Enchant Info HUD - Show Item Name**: shows held item name
- **Enchant Info HUD - Show Enchantments**: shows enchantments on the item
- **Enchant Info HUD - Show Max Levels**: shows maximum level after enchantments below it
- **Enchant Info HUD - Show Missing Enchantments**: shows enchantments the item could still get
- **Enchant Info HUD - Show Missing Header**: shows a "Missing:" line above missing enchantments
- **Enchant Info - Highlight Max Level Enchants**: makes max-level enchantments bold in tooltips
- **Enchant Info - Blacklisted Enchantment IDs**: comma-separated enchantment IDs hidden from missing lists
- **Status Effect HUD - Show Durations**: shows remaining duration per effect
- **Status Effect HUD - Show Icons**: draws each effect's icon beside its name and duration

</details>

## For Minecraft 26.3

Sister mod for Minecraft 26.3 Fabric and NeoForge: [BrainageHUD](https://github.com/brainage04/BrainageHUD).

## Credits

Credits: hannibal002, Moulberry and nea89 ([MoulConfig](https://github.com/NotEnoughUpdates/MoulConfig) and the Kotlin standard library are bundled).

ToggleSprint's own code is MIT. MoulConfig is under the LGPL, version 3 or later: see [THIRD-PARTY.txt](THIRD-PARTY.txt) for the notices, licences and source of everything bundled in the jar.

## Documentation

- [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md)
- [Releases](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/RELEASE.md)
- [Modrinth publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/MODRINTH.md)
- [CurseForge publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/CURSEFORGE.md)
- [Development](docs/DEVELOPMENT.md) - Forge 1.8.9 build and real-client checks
- [Icon](docs/icon/README.md) - icon sources and provenance
