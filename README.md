# Click Close! 🖱️❌

**Click Close!** is a simple but powerful mod for Minecraft Forge 1.20.1. No more reaching for the `Esc` or `E` key every time you want to close a chest or crafting table!

**Requires:** Minecraft 1.20.1, any Forge 47. Client side only: servers don't need it, and it joins any server. **Optional:** JEI.

## ✨ Features

*   **Click to Close**: Simply click anywhere on the background (outside the GUI) to close containers, chests, and menus.
*   **Smart Detection**: The mod intelligently detects the size and position of your GUI. It won't close if you click on:
    *   The main container window.
    *   Recipe book tabs or the recipe book itself.
    *   Creative inventory tabs.
    *   Any other buttons or widgets added by other mods.
    *   With JEI: a bookmark or an item of JEI's list, JEI's page arrows and page number, its search field and its buttons, and the panels other mods declare to JEI as part of their screen (Curios' slot panel, side buttons, the potion effects beside the inventory). Blank space inside JEI's bookmark and item columns closes the menu like any other blank space.
*   **Other mods first**: a click goes to every other mod before Click Close! looks at it, and a click another mod takes for itself (JEI's, for one) never closes the menu.
*   **Conditional**: Prevents accidental closing if you are holding an item, so you can still drop items by clicking outside the inventory!

## ⚙️ Customization

**Click Close!** is fully configurable to suit your playstyle. Check the config file (`clickclose-client.toml`) for these options:

### - Ignore List
Define which screens should **NOT** be closed by this mod (`ignoredScreens`). By default, screens like the Main Menu, Options, and Multiplayer screens are ignored. Entries are a screen's full class name, and an entry also covers screens built on it:

```toml
ignoredScreens = ["net.minecraft.client.gui.screens.TitleScreen", "earth.terrarium.adastra.client.screens.PlanetsScreen"]
```

Add a screen here when it is a container whose own area is only part of what it shows (Ad Astra's planet screen counts only its left panel, so the map would otherwise close it).

### - Visual Indicators
Choose how you want to be notified that clicking will close the menu:
*   **`CURSOR_X`** (Default): Displays a custom icon (red 'X') at your cursor position.
    *   *Option to hide the default Minecraft cursor.*
    *   *Adjustable scale for the icon.*
    *   *Texture can be changed via Resource Packs!* (`assets/clickclose/textures/gui/close_icon.png`)
*   **`TOOLTIP`**: Shows a "Close Menu" tooltip.
*   **`DIM_GUI`**: Dims the container GUI slightly to indicate it's out of focus.
    *   *Adjustable dimming opacity.*
*   **`NONE`**: No visual indicator.

### - Sound
*   Play a sound when closing the menu (Default: standard button click).
*   Disable the sound or change it to any other registered sound event.
