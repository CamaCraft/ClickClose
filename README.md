# Click Close!

A client-side mod for Forge 1.20.1: click anywhere outside a container's window and it closes. No reaching for `Esc` or `E` after every chest, crafting table or menu.

**Requires:** Minecraft 1.20.1, any Forge 47. Client side only: a server needs nothing and it joins any server. **Optional:** JEI.

## Install

The jar in the client's `mods`. The config is `config/clickclose-client.toml`.

## Features

### Click to close
A click on the background closes the screen and tells the server, so a chest doesn't stay open for other players and a villager isn't left in a trade. It does not close when you click the container's own window, the recipe book or its tabs, the creative tabs, or any button or widget another mod added; a click goes to every other mod first, and one another mod takes (JEI's) never closes the menu. Holding an item never closes, so items can still be dropped by clicking outside the inventory.

### JEI
A bookmark or an item of JEI's list, its page arrows and number, its search field, its buttons and its scroll bar stay JEI's; the panels a mod declares to JEI as part of its screen (Curios' slots, side buttons, the potion effects beside the inventory) count as the screen. Blank space inside JEI's columns closes the menu like any other blank space. JEI 15.75 and later keep every click inside their boxes, which shrink to their rows: the blank end of a row inside a box is JEI's there, and the blank part of the column below it closes the menu. Closing JEI's recipe screen by a click outside, when it was opened from a container, closes that container on the server too.

### Simple Voice Chat
Its menus (the voice chat screen, settings, groups, volumes, the microphone and speaker lists, the password screen) close with a click outside their window too, in a world; its buttons, sliders, search field and list rows keep their clicks. `de.maxhenkel.voicechat.gui.VoiceChatScreenBase` in `ignoredScreens` keeps them all open.

### Indicator and sound
`visualMode` says how you are told that a click will close: `CURSOR_X` (default: a red X at the cursor, its texture `assets/clickclose/textures/gui/close_icon.png` for resource packs; `hideDefaultCursor`, `cursorScale`), `TOOLTIP` ("Close Menu", translatable), `DIM_GUI` (the container dimmed, `dimmingOpacity`) or `NONE`. `closeSound` is the sound played on closing (the button click; empty for none, or any registered sound event).

### Screens left alone
`ignoredScreens` lists screens the mod never closes: the title, options and multiplayer screens by default. An entry is a screen's full class name and covers screens built on it. Add a container whose own area is only part of what it shows (Ad Astra's planet screen counts only its left panel).

## Configuration

`config/clickclose-client.toml`:

| Key | Default | What it does |
| --- | --- | --- |
| `visualMode` | `CURSOR_X` | `CURSOR_X`, `TOOLTIP`, `DIM_GUI` or `NONE`. |
| `hideDefaultCursor` | `true` | Hide the system cursor while the X shows. |
| `cursorScale` | `0.5` | The size of the X. |
| `dimmingOpacity` | `0.35` | How dark `DIM_GUI` makes the container. |
| `closeSound` | `minecraft:ui.button.click` | The sound on closing; empty for none. |
| `ignoredScreens` | the menu screens | Screens never closed by a click outside (class names). |

## Building

`./gradlew build` (Java 17, Forge 1.20.1); the jar lands in `build/libs`. The version history is `CHANGELOG.md`; `AUDIT.md` holds the code audit.

## Licence

GPL-3.0 (`LICENSE.txt`).
