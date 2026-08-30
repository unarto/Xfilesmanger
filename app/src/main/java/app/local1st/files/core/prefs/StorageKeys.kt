package app.local1st.files.core.prefs

object StorageKeys {
    // Database configuration
    const val DB_NAME = "xfiles_settings.db"
    const val TABLE_FAVORITES = "favorites"
    const val TABLE_SESSION_DIRECTORIES = "session_directories"
    const val TABLE_SESSION_RENDER_NODES = "session_render_nodes"

    // MMKV Preference Keys
    const val SHOW_HIDDEN = "show_hidden"
    const val SORT_BY = "sort_by"
    const val SORT_DESCENDING = "sort_descending"
    const val DIRS_FIRST = "dirs_first"
    const val COLLAPSE_SIBLING_FOLDERS = "collapse_sibling_folders"
    const val THEME_MODE = "theme_mode"
    const val DYNAMIC_COLOR = "dynamic_color"
    const val TEXT_WRAP = "text_wrap"
    const val ROOT_ENABLED = "root_enabled"
    const val ROOT_READ_ONLY = "root_read_only"
    const val PRIVILEGED_TRANSPORT = "privileged_transport"
    const val SAF_VOLUME_TREES = "saf_volume_trees"
    const val SESSION_ACTIVE_PANE = "session_active_pane"
    const val EMPTY_JSON_OBJECT = "{}"

    // Dynamic Keys per pane
    fun sessionExpanded(paneIndex: Int) = "session_expanded_$paneIndex"
    fun sessionFocused(paneIndex: Int) = "session_focused_$paneIndex"
    fun sessionRenderAt(paneIndex: Int) = "session_render_at_$paneIndex"
}
