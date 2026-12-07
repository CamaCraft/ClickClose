# Changelog

## 1.0.5

### Fixed
- With JEI 15.75, the item list's and the bookmarks' page arrows count as JEI's again: the cursor no longer shows that a click there would close the menu (the click itself never did, JEI takes it). JEI 15.75 keeps each page arrow's button inside an outer object, which Click Close! did not look into.
- With JEI 15.75, the cursor no longer shows that a click on blank space inside JEI's bookmark or item list box (the empty end of the last row) would close the menu: JEI 15.75 keeps every click inside its boxes, so the click does nothing there. The boxes shrink to their rows, and a click on the empty part of the column below them still closes the menu. With JEI 15.56 nothing changes.

## 1.0.4

### Added
- Simple Voice Chat's menus close with a click outside them: the voice chat screen, its settings, the group screens, the volume list, the microphone and speaker lists and the password screen. They are not containers, so Click Close! did not know where their window was and left them open. Its buttons, sliders, search field and list rows keep their clicks; a click beside a list's rows is a click on the background. Only in a world: the settings opened from the mod list are left to Esc. Simple Voice Chat's first-start screens fill the screen and are left alone. Add `de.maxhenkel.voicechat.gui.VoiceChatScreenBase` to `ignoredScreens` to keep all of them open.

## 1.0.3

### Fixed
- With JEI, a click on blank space in the bookmark column on the left, or along the bottom of the screen, now closes the menu like any other click outside it. Before, the whole height of the bookmark column counted as JEI's, and so did a 30-pixel strip along the whole bottom of the screen while JEI's list was shown, so clicks there did nothing.
- Clicks on JEI's own controls stay with JEI: a bookmark or an item of the list, the page arrows and the page number between them, the search field, the config, bookmark and history buttons and the scroll bar never close the menu. Before, a click on the item list's page arrows closed it.
- Closing JEI's recipe screen by clicking outside it, when it was opened from a chest or another container, now also closes that container on the server. Before, the chest stayed open for everyone else.

### Changed
- A click goes to every other mod first: Click Close! looks at it last, and not at all when another mod has taken it (JEI takes the clicks on its controls this way).
- With JEI, the areas a mod declares to JEI as part of its screen beside the main window (Curios' slot panel, Refined Storage's side buttons, Create's side panels, the potion effects beside the inventory, an open recipe book) count as part of the menu: a click there doesn't close it.

## 1.0.2

### Fixed
- Closing a menu by clicking outside now properly notifies the server. This fixes chests appearing stuck open to other players, villagers staying locked in a trade, and occasional ghost items when closing crafting or enchanting menus.
- The mod no longer crashes on Forge versions older than 47.3.10. All Forge 47.x versions for 1.20.1 are now supported.
- Clicking on the recipe book (crafting table, inventory, furnace, smoker, blast furnace) is now detected accurately instead of using a rough estimate, so menus no longer close when clicking on or near the book.
- The cursor no longer stays hidden if the "hide default cursor" option is turned off while a menu is open.
- A JEI error no longer permanently blocks closing menus near the bottom of the screen.
- Screens added to the ignore list now also cover screens based on them from other mods.

### Changed
- The "Close Menu" tooltip can now be translated through resource packs.
- JEI is now listed as an optional dependency so load order is guaranteed.
- Minor performance improvements while a menu is open.
- Removed leftover template files and log spam from the mod's initial setup.
- Corrected the bundled license file to MIT, matching the mod's actual license.

## 1.0.1
- Improved JEI compatibility.

## 1.0.0
- Initial release with basic JEI and Curios compatibility.
