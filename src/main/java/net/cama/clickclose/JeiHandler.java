package net.cama.clickclose;

import com.mojang.logging.LogUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.runtime.IBookmarkOverlay;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IScreenHelper;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@JeiPlugin
public class JeiHandler implements IModPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static IJeiRuntime runtime;
    // JEI's own controls on its two overlays, found once per runtime (null until first asked)
    private static Controls controls;

    private static final Set<String> LOGGED_FAILURES = ConcurrentHashMap.newKeySet();

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(ClickClose.MODID, "jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        controls = null;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        controls = null;
    }

    private static void logOnce(String what, Throwable t) {
        if (LOGGED_FAILURES.add(what)) {
            LOGGER.debug("ClickClose JEI compat: {} failed", what, t);
        }
    }

    /**
     * Whether the point is on something of JEI's that a click belongs to: an ingredient of the item list, of the
     * bookmarks or of their lookup history, one of JEI's buttons (config, bookmarks, history), the search field, a
     * page bar (both arrows and the page number between them) or a scroll bar. Blank space inside JEI's columns is
     * not: a click there closes the screen as anywhere else outside it. JEI 15.75 and later keep every click inside
     * their overlays' boxes, blank space included, so there the whole box is JEI's (the boxes shrink to their rows, and
     * the blank space of a column below them still closes).
     */
    public static boolean isOverJeiControl(double mouseX, double mouseY) {
        IJeiRuntime rt = runtime;
        if (rt == null) return false;

        IIngredientListOverlay list = null;
        boolean listDisplayed = false;
        try {
            list = rt.getIngredientListOverlay();
            listDisplayed = list.isListDisplayed();
            if (list.getIngredientUnderMouse().isPresent()) {
                return true;
            }
        } catch (Exception e) {
            logOnce("ingredient list", e);
        }

        IBookmarkOverlay bookmarks = null;
        try {
            bookmarks = rt.getBookmarkOverlay();
            if (bookmarks.getIngredientUnderMouse().isPresent()) {
                return true;
            }
        } catch (Exception e) {
            logOnce("bookmarks", e);
        }

        Controls c = controls;
        if (c == null || c.listOverlay != list || c.bookmarkOverlay != bookmarks) {
            c = Controls.of(list, bookmarks);
            controls = c;
        }
        try {
            return c.isOver(mouseX, mouseY, listDisplayed);
        } catch (Exception e) {
            logOnce("JEI's controls", e);
            return false;
        }
    }

    /**
     * Whether the point is in an area a mod declares to JEI as part of this container screen outside its main
     * rectangle (JEI's container handlers, {@code getGuiExtraAreas}): Curios' slot panel, Refined Storage's side
     * buttons, Create's side panels, the potion effects beside the inventory, an open recipe book. JEI keeps its
     * own overlays clear of them; a click there is the screen's, not a click outside it. Global handlers (JEI's
     * area round the toasts, a mod hiding JEI on its screens) are left out, and so is any area covering half the
     * screen or more.
     */
    public static boolean isOverScreenExtraArea(Screen screen, double mouseX, double mouseY) {
        IJeiRuntime rt = runtime;
        if (rt == null || !(screen instanceof AbstractContainerScreen<?> containerScreen)) return false;
        Stream<Rect2i> areas;
        try {
            areas = ExtraAreas.containerAreas(rt.getScreenHelper(), containerScreen);
        } catch (Exception e) {
            logOnce("container extra areas", e);
            return false;
        }
        long half = (long) screen.width * screen.height / 2;
        return areas.anyMatch(r -> (long) r.getWidth() * r.getHeight() < half
                && mouseX >= r.getX() && mouseX < r.getX() + r.getWidth()
                && mouseY >= r.getY() && mouseY < r.getY() + r.getHeight());
    }

    public static boolean isRecipesGui(Object screen) {
        return screen.getClass().getName().endsWith("RecipesGui");
    }

    public static int[] getScreenBounds(Screen screen) {
        if (runtime == null) return null;
        try {
            IScreenHelper screenHelper = runtime.getScreenHelper();
            if (screenHelper != null) {
                Optional<IGuiProperties> guiPropertiesOpt = screenHelper.getGuiProperties(screen);
                if (guiPropertiesOpt.isPresent()) {
                    IGuiProperties guiProperties = guiPropertiesOpt.get();
                    return new int[]{
                        guiProperties.getGuiLeft(),
                        guiProperties.getGuiTop(),
                        guiProperties.getGuiXSize(),
                        guiProperties.getGuiYSize()
                    };
                }
            }
        } catch (Exception e) {
            logOnce("getGuiProperties", e);
            if (isRecipesGui(screen)) {
                return getRecipesGuiBoundsReflection(screen);
            }
        }
        return null;
    }

    private static int[] getRecipesGuiBoundsReflection(Object screen) {
        try {
            Class<?> clazz = screen.getClass();
            int guiLeft = getIntField(clazz, screen, "guiLeft");
            int guiTop = getIntField(clazz, screen, "guiTop");
            int xSize = getIntField(clazz, screen, "xSize");
            int ySize = getIntField(clazz, screen, "ySize");
            return new int[]{guiLeft, guiTop, xSize, ySize};
        } catch (Exception e) {
             try {
                int guiLeft = (int) screen.getClass().getMethod("getGuiLeft").invoke(screen);
                int guiTop = (int) screen.getClass().getMethod("getGuiTop").invoke(screen);
                int xSize = (int) screen.getClass().getMethod("getXSize").invoke(screen);
                int ySize = (int) screen.getClass().getMethod("getYSize").invoke(screen);
                return new int[]{guiLeft, guiTop, xSize, ySize};
            } catch (Exception ex) {
                logOnce("RecipesGui bounds reflection", ex);
                return null;
            }
        }
    }

    private static int getIntField(Class<?> clazz, Object instance, String name) throws Exception {
        java.lang.reflect.Field f = findField(clazz, name);
        return f.getInt(instance);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // look further up
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object fieldValue(Object owner, String name) throws Exception {
        return owner == null ? null : findField(owner.getClass(), name).get(owner);
    }

    /**
     * JEI's controls, read from its overlays' fields (JEI 15's {@code IngredientListOverlay} and
     * {@code BookmarkOverlay}; the API has no call for them). The fields are final, so they are read once per
     * runtime; only their positions and visibility are asked each time. When JEI's internals differ, nothing is
     * found and only the API's ingredient answers count.
     */
    private static final class Controls {
        final Object listOverlay;
        final Object bookmarkOverlay;
        // shown whenever JEI is: the config button, the bookmark and history buttons
        final List<AbstractWidget> alwaysWidgets = new ArrayList<>();
        // shown only with the item list: the search field
        final List<AbstractWidget> listWidgets = new ArrayList<>();
        final List<Grid> listGrids = new ArrayList<>();
        final List<Grid> bookmarkGrids = new ArrayList<>();
        Method bookmarksDisplayed;
        // JEI 15.75 and later: the overlay's whole box, which keeps every click inside it (null on older builds)
        Method listBox;
        Method bookmarkBox;

        private Controls(Object listOverlay, Object bookmarkOverlay) {
            this.listOverlay = listOverlay;
            this.bookmarkOverlay = bookmarkOverlay;
        }

        static Controls of(Object listOverlay, Object bookmarkOverlay) {
            Controls c = new Controls(listOverlay, bookmarkOverlay);
            try {
                if (listOverlay != null) {
                    c.addToggleButton(c.alwaysWidgets, fieldValue(listOverlay, "configButton"));
                    Object search = fieldValue(listOverlay, "searchField");
                    if (search instanceof AbstractWidget widget) c.listWidgets.add(widget);
                    Grid grid = Grid.of(fieldValue(listOverlay, "contents"));
                    if (grid != null) c.listGrids.add(grid);
                    c.listBox = boxOf(listOverlay);
                }
            } catch (Exception e) {
                logOnce("JEI's item list controls", e);
            }
            try {
                if (bookmarkOverlay != null) {
                    c.addToggleButton(c.alwaysWidgets, fieldValue(bookmarkOverlay, "bookmarkButton"));
                    c.addToggleButton(c.alwaysWidgets, fieldValue(bookmarkOverlay, "historyButton"));
                    Grid grid = Grid.of(fieldValue(bookmarkOverlay, "contents"));
                    if (grid != null) c.bookmarkGrids.add(grid);
                    c.bookmarksDisplayed = bookmarkOverlay.getClass().getMethod("isListDisplayed");
                    c.bookmarkBox = boxOf(bookmarkOverlay);
                }
            } catch (Exception e) {
                logOnce("JEI's bookmark controls", e);
            }
            return c;
        }

        /**
         * The overlay's {@code containsMouse}: JEI 15.75 and later answer with it for the overlay's whole box (its
         * buttons, the search field, the grid with its page bar, blank cells included) and keep every click inside it.
         * Older builds have none and let a click on blank space through.
         */
        private static Method boxOf(Object overlay) {
            try {
                return overlay.getClass().getMethod("containsMouse", double.class, double.class);
            } catch (NoSuchMethodException e) {
                return null;
            }
        }

        private void addToggleButton(List<AbstractWidget> into, Object toggleButton) throws Exception {
            if (toggleButton == null) return;
            Object button = fieldValue(toggleButton, "button");
            if (button instanceof AbstractWidget widget) into.add(widget);
        }

        boolean isOver(double x, double y, boolean listDisplayed) throws Exception {
            if (listBox != null && (boolean) listBox.invoke(listOverlay, x, y)) return true;
            if (bookmarkBox != null && (boolean) bookmarkBox.invoke(bookmarkOverlay, x, y)) return true;
            for (AbstractWidget w : alwaysWidgets) {
                if (over(w, x, y)) return true;
            }
            if (listDisplayed) {
                for (AbstractWidget w : listWidgets) {
                    // JEI's search field answers isMouseOver from its own area
                    if (w.visible && w.isMouseOver(x, y)) return true;
                }
                for (Grid g : listGrids) {
                    if (g.isOver(x, y)) return true;
                }
            }
            if (bookmarksDisplayed != null && (boolean) bookmarksDisplayed.invoke(bookmarkOverlay)) {
                for (Grid g : bookmarkGrids) {
                    if (g.isOver(x, y)) return true;
                }
            }
            return false;
        }

        /** A widget's own rectangle while it is shown, active or greyed out (a greyed page arrow is still JEI's). */
        static boolean over(AbstractWidget w, double x, double y) {
            return w.visible && x >= w.getX() && y >= w.getY() && x < w.getX() + w.getWidth() && y < w.getY() + w.getHeight();
        }
    }

    /** One of JEI's ingredient grids: its page bar (while JEI draws it) and its scroll bar. */
    private static final class Grid {
        final Object navigation;
        final Method navigationVisible;
        final AbstractWidget back;
        final AbstractWidget next;
        final Object scrollbar;
        Field scrollbarArea;
        Method areaEmpty;
        Method areaContains;

        private Grid(Object navigation, Method navigationVisible, AbstractWidget back, AbstractWidget next, Object scrollbar) {
            this.navigation = navigation;
            this.navigationVisible = navigationVisible;
            this.back = back;
            this.next = next;
            this.scrollbar = scrollbar;
        }

        static Grid of(Object gridWithNavigation) throws Exception {
            if (gridWithNavigation == null) return null;
            Object navigation = fieldValue(gridWithNavigation, "navigation");
            Method visible = null;
            AbstractWidget back = null, next = null;
            if (navigation != null) {
                visible = navigation.getClass().getDeclaredMethod("isVisible");
                visible.setAccessible(true);
                back = widgetOf(fieldValue(navigation, "backButton"));
                next = widgetOf(fieldValue(navigation, "nextButton"));
            }
            Object scrollbar = null;
            try {
                Object gridScrollbar = fieldValue(gridWithNavigation, "scrollbar");
                scrollbar = fieldValue(gridScrollbar, "scrollbar");
            } catch (NoSuchFieldException e) {
                // older JEI 15 builds page only
            }
            return new Grid(navigation, visible, back, next, scrollbar);
        }

        /**
         * A page arrow's widget: the arrow itself (JEI 15.56 and earlier: {@code GuiIconButton}) or the widget it holds in
         * its {@code button} field (JEI 15.75: {@code IconButton}, which is no widget); null when neither.
         */
        private static AbstractWidget widgetOf(Object arrow) throws Exception {
            if (arrow instanceof AbstractWidget w) return w;
            if (arrow == null) return null;
            try {
                return fieldValue(arrow, "button") instanceof AbstractWidget w ? w : null;
            } catch (NoSuchFieldException e) {
                return null;
            }
        }

        boolean isOver(double x, double y) throws Exception {
            if (back != null && next != null && navigationVisible != null && (boolean) navigationVisible.invoke(navigation)) {
                // the whole bar: the back arrow, the page number and the next arrow
                int left = Math.min(back.getX(), next.getX());
                int right = Math.max(back.getX() + back.getWidth(), next.getX() + next.getWidth());
                int top = Math.min(back.getY(), next.getY());
                int bottom = Math.max(back.getY() + back.getHeight(), next.getY() + next.getHeight());
                if (x >= left && x < right && y >= top && y < bottom) return true;
            }
            if (scrollbar != null) {
                if (scrollbarArea == null) scrollbarArea = findField(scrollbar.getClass(), "area");
                Object area = scrollbarArea.get(scrollbar);
                if (area == null) return false;
                if (areaEmpty == null) {
                    areaEmpty = area.getClass().getMethod("isEmpty");
                    areaContains = area.getClass().getMethod("contains", double.class, double.class);
                }
                return !(boolean) areaEmpty.invoke(area) && (boolean) areaContains.invoke(area, x, y);
            }
            return false;
        }
    }

    /** The extra areas of a container screen from JEI's container handlers only (no global handlers). */
    private static final class ExtraAreas {
        private static Class<?> helperClass;
        private static Field handlersField;
        private static Method extraAreas;
        private static boolean apiOnly;

        @SuppressWarnings("unchecked")
        static Stream<Rect2i> containerAreas(IScreenHelper helper, AbstractContainerScreen<?> screen) throws Exception {
            if (!apiOnly) {
                try {
                    if (helperClass != helper.getClass()) {
                        handlersField = findField(helper.getClass(), "guiContainerHandlers");
                        Object handlers = handlersField.get(helper);
                        extraAreas = handlers.getClass().getMethod("getGuiExtraAreas", AbstractContainerScreen.class);
                        helperClass = helper.getClass();
                    }
                    return (Stream<Rect2i>) extraAreas.invoke(handlersField.get(helper), screen);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // JEI's internals differ: fall back to the API, which adds the global handlers' areas
                    logOnce("JEI's container handlers", e);
                    apiOnly = true;
                }
            }
            return helper.getGuiExclusionAreas(screen);
        }
    }
}
