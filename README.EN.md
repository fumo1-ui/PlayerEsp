# Player ESP 1.7.0

[Русский](README.RU.md) | **[English](README.EN.md)**

Client mod for Minecraft Java 26.4.1. Requires Fabric Loader 0.20.1 or later and Java 25 or later. This build does not target Minecraft 26.3.

## Language

Join a world and press **Insert**. Click **Язык: Русский** at the bottom right to switch to English. Click **Language: English** to switch back. The mod saves your choice as language=en or language=ru in playeresp.properties. Block names follow the Minecraft language. You can always search by block ID.

## Quick start

The mod is installed in the Fabulously Optimized instance. Restart Minecraft after replacing the JAR. Click a setting to cycle through its options.

| Key | Action |
| --- | --- |
| Insert in a world | Open the main menu |
| Insert in the regular inventory | Open the ghost block catalog |
| F6 in a world | Toggle Freecam |
| WASD, Space, Shift | Move, ascend and descend with default controls |
| Right / left mouse button in placement mode | Place a ghost / return it to your supply |
| G in placement mode | Restore normal mouse controls |
| Esc | Return to the previous menu or close the main menu |

## Players and lighting

Use **Box** to select 2D Box, 3D Box or Off. Adjust the player outline, color, line thickness, name tag, tag background, range and health separately. **Range → All** covers players known to your client.

| HP source | Display |
| --- | --- |
| Auto | Checks the health label below the name, then the player list, then client entity data |
| Player | Health recorded for the entity on your client |
| Scoreboard | Health label or player list. Shows ? HP if unavailable |
| Both | Entity and scoreboard readings side by side |

If health drops to 1.0 after one hit, select **Both** to compare readings. Servers may hide exact health. A label of 17 hearts displayed as 17.0 HP still has integer precision.

**Fullbright** lights up dark areas without editing options.txt. Shader packs can affect the result.

## Block ESP and mining

Open **Insert → Blocks → Ore ESP**. Enable highlighting and search by name or ID. Select diamond_ore and deepslate_diamond_ore separately. Click a selected block again to deselect it. Adding a block enables highlighting.

Cycle **Radius** through 8, 12, 16 and ∞. Unlimited mode gradually scans loaded chunks and groups distant matches by block type and chunk. Check the counter at the top left. If no markers appear, check **Selected** and try a block you can see nearby.

Open **Insert → Blocks → Auto Mine**. Select targets in the separate mining list and enable mining. Aim at a selected block to mine at normal tool speed. The mod does not navigate or aim automatically. Changing worlds or entering Freecam disables Auto Mine.

## Ghost blocks

1. Press Insert in the regular inventory or open **Insert → Blocks → Ghosts**.
2. Search by name or ID. Scroll over the grid or use the page arrows.
3. Pick an icon. Enter a positive integer or choose 1, 16, 64 or 1024. Click **Add**. Repeating this adds to your supply.
4. Click **Place** and aim at a block face. Right-click to place, left-click to remove and press G to exit.

Ghosts are local visual objects. They cannot support your character, do not change the server world and disappear when you change worlds. They appear in empty inventory slots. If your inventory is full, open **Added**. Hover over an icon for the exact count.

**Remove** deletes the selected supply. Confirm **Reset** to clear both your supply and placed ghosts. Blocks without a visible model cannot be placed.

## Flight and Freecam

Open **Insert → Flight / Freecam**. Set camera and flight speeds independently from ×0.25 to ×5.

- **Freecam** moves the camera through walls. Your character stays in the world and can take damage. Press F6 to return.
- **Fly** toggles flight for your character. Click it again to stop.

The camera changes where you aim. Interaction range still depends on your character’s position. Servers can reject flight, attacks, block placement or opening containers.

## Installation and settings

To install in another 26.4.1 instance, close Minecraft and open the instance’s Minecraft folder in PrismLauncher. Put PlayerESP-26.4.1.jar in mods. Keep only one version of Player ESP. Check logs/latest.log for playeresp 1.7.0 after startup.

| File in the Minecraft folder | Settings |
| --- | --- |
| config/playeresp.properties | Language, player display, HP and Fullbright |
| config/playeresp-blocks.properties | Block lists, highlighting and radius. radius=0 means ∞ |

To reset settings, close the game and rename the relevant file by appending .bak. To restore it, close the game and put the original file back.

## Build from source

Open the src folder in PowerShell and run

~~~powershell
.\build.ps1
~~~

The script uses Java from PrismLauncher/java/java-runtime-epsilon/bin and libraries from PrismLauncher/libraries under AppData/Roaming. It writes PlayerESP-26.4.1.jar to src. It does not install the result automatically.

---

[Русский](README.RU.md) | **[English](README.EN.md)**
