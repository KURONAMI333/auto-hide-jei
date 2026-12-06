package com.kuronami.autohidejei;

/**
 * Loader-agnostic settings state shared by the JEI mixins and each loader's config wiring.
 * The NeoForge cell syncs this from its ModConfigSpec; the Fabric cell syncs it from a JSON
 * file. Both loaders also drive {@link #toggleForcedShow()} from the toggle key.
 */
public final class ClientSettings {

    /**
     * How long a confirmed blank search stays trusted. JEI asks
     * {@code isListHiddenWhenNotSearching()} whenever the ingredient list's visibility is
     * checked (every tick while a screen is open), so a confirmed value older than this
     * means JEI has stopped asking and bookmarks should stay visible.
     */
    private static final long SEARCH_BLANK_FRESH_MS = 2000L;

    private static volatile boolean enabled = true;
    private static volatile boolean hideBookmarks = false;
    private static volatile boolean forcedShow = false;
    private static volatile boolean searchBlank = false;
    private static volatile long searchBlankSeenAtMillis = 0L;

    private ClientSettings() {
    }

    public static void apply(boolean enabledValue, boolean hideBookmarksValue) {
        enabled = enabledValue;
        hideBookmarks = hideBookmarksValue;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /** Flips the "show the list anyway" toggle and returns the new state. */
    public static boolean toggleForcedShow() {
        forcedShow = !forcedShow;
        return forcedShow;
    }

    /**
     * Records the current JEI search text. BookmarkOverlay has no search text of its own,
     * so the controller mixin republishes it here on every visibility check.
     */
    public static void markFilterText(String filterText) {
        searchBlank = filterText != null && filterText.isBlank();
        searchBlankSeenAtMillis = System.currentTimeMillis();
    }

    public static boolean shouldHideIngredientList(String filterText) {
        return enabled && !forcedShow && filterText != null && filterText.isBlank();
    }

    public static boolean shouldHideBookmarks() {
        if (!enabled || !hideBookmarks || forcedShow || !searchBlank) {
            return false;
        }
        return System.currentTimeMillis() - searchBlankSeenAtMillis <= SEARCH_BLANK_FRESH_MS;
    }
}
