package net.cama.clickclose;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Other mods' screens that are not containers but keep their window's place in fields of their own, read by
 * reflection so Click Close! needs none of those mods. Simple Voice Chat's menus (the voice chat screen, its settings,
 * groups, the volume list, the microphone and speaker lists, the password and group-making screens) all build on
 * {@code VoiceChatScreenBase}, which keeps {@code guiLeft}, {@code guiTop}, {@code xSize} and {@code ySize}. They are
 * closed by a click outside only in a world: the settings opened from the mod list go back to it with Esc as before.
 * Simple Voice Chat's first-start screens (the onboarding) fill the screen and are left alone.
 */
final class ModScreens {
    private record Known(String base, String left, String top, String width, String height) {}

    private static final List<Known> KNOWN = List.of(
            new Known("de.maxhenkel.voicechat.gui.VoiceChatScreenBase", "guiLeft", "guiTop", "xSize", "ySize"));
    private static final Field[] NONE = new Field[0];
    /** Per screen class: the four fields, or {@link #NONE}. */
    private static final Map<Class<?>, Field[]> FIELDS = new ConcurrentHashMap<>();

    private ModScreens() {
    }

    /** The window of a known mod screen as {left, top, width, height}, or null. */
    static int[] bounds(Screen screen) {
        Field[] f = fields(screen.getClass());
        if (f == NONE || Minecraft.getInstance().level == null) return null;
        try {
            int width = f[2].getInt(screen), height = f[3].getInt(screen);
            if (width <= 0 || height <= 0) return null;
            return new int[] {f[0].getInt(screen), f[1].getInt(screen), width, height};
        } catch (IllegalAccessException | RuntimeException e) {
            return null;
        }
    }

    /** Whether this screen's window is known through its own fields. */
    static boolean isKnown(Screen screen) {
        return fields(screen.getClass()) != NONE;
    }

    /**
     * Whether a child under the mouse is really there: a list of such a screen spans the whole width of the screen,
     * but its rows are drawn only inside the window, so a click beside the rows is a click on the background.
     */
    static boolean holds(Screen screen, GuiEventListener child, double mouseX, double mouseY) {
        if (!child.isMouseOver(mouseX, mouseY)) return false;
        if (child instanceof AbstractSelectionList<?> list && isKnown(screen)) {
            int left = list.getRowLeft();
            return mouseX >= left && mouseX < left + list.getRowWidth();
        }
        return true;
    }

    private static Field[] fields(Class<?> type) {
        return FIELDS.computeIfAbsent(type, ModScreens::find);
    }

    private static Field[] find(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Known known : KNOWN) {
                if (!known.base().equals(c.getName())) continue;
                try {
                    Field[] f = {c.getDeclaredField(known.left()), c.getDeclaredField(known.top()),
                            c.getDeclaredField(known.width()), c.getDeclaredField(known.height())};
                    for (Field field : f) field.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException | RuntimeException e) {
                    return NONE;
                }
            }
        }
        return NONE;
    }
}
