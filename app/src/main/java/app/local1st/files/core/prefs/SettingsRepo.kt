
package app.local1st.files.core.prefs

import kotlinx.coroutines.flow.map

import android.content.Context
import androidx.room.Room
import app.local1st.files.core.fs.EntryKind
import app.local1st.files.core.fs.XEntry
import app.local1st.files.core.fs.priv.TransportPref
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class SortBy { NAME, SIZE, DATE, TYPE }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Minimal information needed to list a restored container without first listing its parent.
 * These are routing hints only: startup still validates every entry through fresh parent listings.
 */
data class SessionDirectory(
    val id: String,
    val name: String,
    val isDir: Boolean,
    val kind: EntryKind,
    val localPath: String?,
) {
    fun toEntry(): XEntry = XEntry(
        id = id,
        name = name,
        isDir = isDir,
        kind = kind,
        localPath = localPath,
    )

    companion object {
        fun fromEntry(entry: XEntry): SessionDirectory = SessionDirectory(
            id = entry.id,
            name = entry.name,
            isDir = entry.isDir,
            kind = entry.kind,
            localPath = entry.localPath,
        )
    }
}

/** One presentation-only row retained so the next process can draw before fresh filesystem IO. */
data class SessionRenderNode(
    val entry: XEntry,
    val key: String,
    val depth: Int,
    val expanded: Boolean,
    val guides: List<Boolean>,
    val isLastChild: Boolean,
)

/** A bounded window around the restored row; never trusted as current filesystem state. */
data class SessionRenderSnapshot(
    val nodes: List<SessionRenderNode>,
    val initialIndex: Int,
)

/** One pane's browsing position as persisted between launches. */
data class SessionPane(
    val expandedIds: Set<String>,
    val focusedId: String?,
    val directories: List<SessionDirectory> = emptyList(),
    val renderSnapshot: SessionRenderSnapshot? = null,
)

/** Where the user left off: both panes' positions plus which pane was active. */
data class SessionState(val panes: List<SessionPane>, val activePane: Int)

/**
 * A pinned top-level shortcut. [isDir] is stored so an unavailable favorite
 * (target deleted, volume unmounted) still renders as the right thing — a stat
 * failure can't tell a missing folder from a missing file.
 */
data class Favorite(val id: String, val isDir: Boolean)

/** Default for the Root-access switch: the home-screen row is visible; writes stay read-only. */
const val DEFAULT_ROOT_ENABLED = true

internal const val MAX_SESSION_RENDER_NODES = 32
private const val MAX_SESSION_DIRECTORIES = 128

class SettingsRepo(context: Context) {
    // [Jalur Class/Modul]: app.local1st.files.core.prefs.SettingsRepo
    // [Penjelasan]: Menggunakan kombinasi MMKV untuk primitives dan Room Database untuk list/array terstruktur
    private val mmkv: MMKV = MMKV.defaultMMKV()

    // [Jalur Class/Modul]: app.local1st.files.core.prefs.SettingsRepo
    // [Penjelasan]: Inisialisasi Room Database dengan fallbackToDestructiveMigration untuk mencegah crash IllegalStateException jika skema berubah tanpa migrasi
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        StorageKeys.DB_NAME
    ).fallbackToDestructiveMigration().build()
    private val dao = db.settingsDao()

    private val _showHidden = MutableStateFlow(mmkv.decodeBool(StorageKeys.SHOW_HIDDEN, false))
    val showHidden: Flow<Boolean> get() = _showHidden

    private val _sortBy = MutableStateFlow(runCatching { SortBy.valueOf(mmkv.decodeString(StorageKeys.SORT_BY) ?: SortBy.NAME.name) }.getOrDefault(SortBy.NAME))
    val sortBy: Flow<SortBy> get() = _sortBy

    private val _sortDescending = MutableStateFlow(mmkv.decodeBool(StorageKeys.SORT_DESCENDING, false))
    val sortDescending: Flow<Boolean> get() = _sortDescending

    private val _dirsFirst = MutableStateFlow(mmkv.decodeBool(StorageKeys.DIRS_FIRST, true))
    val dirsFirst: Flow<Boolean> get() = _dirsFirst

    /** Accordion-style tree navigation is the default; an explicit saved choice still wins. */
    private val _collapseSiblingFolders = MutableStateFlow(mmkv.decodeBool(StorageKeys.COLLAPSE_SIBLING_FOLDERS, true))
    val collapseSiblingFolders: Flow<Boolean> get() = _collapseSiblingFolders

    private val _themeMode = MutableStateFlow(runCatching { ThemeMode.valueOf(mmkv.decodeString(StorageKeys.THEME_MODE) ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM))
    val themeMode: Flow<ThemeMode> get() = _themeMode

    private val _dynamicColor = MutableStateFlow(mmkv.decodeBool(StorageKeys.DYNAMIC_COLOR, true))
    val dynamicColor: Flow<Boolean> get() = _dynamicColor

    /**
     * Whether the text viewer breaks long lines to the window. Off by default: wrapping is what
     * destroys the shape of indented text, and XML, JSON and source are most of what gets opened.
     */
    private val _textWrap = MutableStateFlow(mmkv.decodeBool(StorageKeys.TEXT_WRAP, false))
    val textWrap: Flow<Boolean> get() = _textWrap

    /** Root row is on the home screen by default; Read-only still blocks privileged writes. */
    private val _rootEnabled = MutableStateFlow(mmkv.decodeBool(StorageKeys.ROOT_ENABLED, DEFAULT_ROOT_ENABLED))
    val rootEnabled: Flow<Boolean> get() = _rootEnabled

    /** Read-only root mode is the safe default: block writes that need root. */
    private val _rootReadOnly = MutableStateFlow(mmkv.decodeBool(StorageKeys.ROOT_READ_ONLY, true))
    val rootReadOnly: Flow<Boolean> get() = _rootReadOnly

    private val _privilegedTransport = MutableStateFlow(TransportPref.fromStoredValue(mmkv.decodeString(StorageKeys.PRIVILEGED_TRANSPORT) ?: TransportPref.AUTO.storedValue))
    val privilegedTransport: Flow<TransportPref> get() = _privilegedTransport

    /** Persisted SAF tree URI per secondary-volume id (API 26-29 only). */
    private val _safVolumeTrees = MutableStateFlow(loadSafVolumeTrees())
    val safVolumeTrees: Flow<Map<String, String>> get() = _safVolumeTrees

    private fun loadSafVolumeTrees(): Map<String, String> {
        val json = mmkv.decodeString(StorageKeys.SAF_VOLUME_TREES) ?: return emptyMap()
        return runCatching {
            val objectValue = JSONObject(json)
            buildMap {
                val keys = objectValue.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, objectValue.getString(key))
                }
            }
        }.getOrDefault(emptyMap())
    }

    /** Entries pinned as top-level favorites, in display order. */
    
    val favorites: Flow<List<Favorite>> = dao.getFavoritesFlow().map { list -> list.map { Favorite(id = it.id, isDir = it.isDir) } }

    suspend fun setFavorites(favorites: List<Favorite>) {
        dao.clearFavorites()
        dao.insertFavorites(favorites.mapIndexed { index, fav ->
            FavoriteEntity(id = fav.id, isDir = fav.isDir, displayOrder = index)
        })
    }

    suspend fun setSafVolumeTree(volumeId: String, treeUri: String?) {
        val trees = runCatching {
            JSONObject(mmkv.decodeString(StorageKeys.SAF_VOLUME_TREES) ?: StorageKeys.EMPTY_JSON_OBJECT)
        }.getOrElse { JSONObject() }
        if (treeUri == null) trees.remove(volumeId) else trees.put(volumeId, treeUri)
        if (trees.length() == 0) {
            mmkv.removeValueForKey(StorageKeys.SAF_VOLUME_TREES)
        } else {
            mmkv.encode(StorageKeys.SAF_VOLUME_TREES, trees.toString())
        }
        _safVolumeTrees.value = loadSafVolumeTrees()
    }

    /** One-shot read of the persisted session (last browsing position). */
    suspend fun loadSession(): SessionState {
        return SessionState(
            panes = List(2) { i ->
                val directories = dao.getSessionDirectories(i).map { entity ->
                    SessionDirectory(
                        id = entity.id,
                        name = entity.name,
                        isDir = entity.isDir,
                        kind = entity.kind,
                        localPath = entity.localPath
                    )
                }

                val renderNodes = dao.getSessionRenderNodes(i).map { it.toRenderNode() }
                val initialIndex = mmkv.decodeInt(StorageKeys.sessionRenderAt(i), 0)
                val renderSnapshot = if (renderNodes.isNotEmpty()) {
                    SessionRenderSnapshot(nodes = renderNodes, initialIndex = initialIndex)
                } else null

                SessionPane(
                    expandedIds = mmkv.decodeStringSet(StorageKeys.sessionExpanded(i)) ?: emptySet(),
                    focusedId = mmkv.decodeString(StorageKeys.sessionFocused(i)),
                    directories = directories,
                    renderSnapshot = renderSnapshot,
                )
            },
            activePane = mmkv.decodeInt(StorageKeys.SESSION_ACTIVE_PANE, 0),
        )
    }

    suspend fun saveSession(state: SessionState) {
        state.panes.take(2).forEachIndexed { i, pane ->
            mmkv.encode(StorageKeys.sessionExpanded(i), pane.expandedIds)
            val focused = pane.focusedId
            if (focused != null) {
                mmkv.encode(StorageKeys.sessionFocused(i), focused)
            } else {
                mmkv.removeValueForKey(StorageKeys.sessionFocused(i))
            }

            dao.clearSessionDirectories(i)
            if (pane.directories.isNotEmpty()) {
                val dirEntities = pane.directories.take(MAX_SESSION_DIRECTORIES).mapIndexed { idx, dir ->
                    SessionDirectoryEntity(
                        paneId = i,
                        id = dir.id,
                        name = dir.name,
                        isDir = dir.isDir,
                        kind = dir.kind,
                        localPath = dir.localPath,
                        displayOrder = idx
                    )
                }
                dao.insertSessionDirectories(dirEntities)
            }

            dao.clearSessionRenderNodes(i)
            val renderSnapshot = pane.renderSnapshot
            if (renderSnapshot == null || renderSnapshot.nodes.isEmpty()) {
                mmkv.removeValueForKey(StorageKeys.sessionRenderAt(i))
            } else {
                mmkv.encode(StorageKeys.sessionRenderAt(i), renderSnapshot.initialIndex)
                val nodeEntities = renderSnapshot.nodes.take(MAX_SESSION_RENDER_NODES).mapIndexed { idx, node ->
                    SessionRenderNodeEntity.fromRenderNode(paneId = i, order = idx, node = node)
                }
                dao.insertSessionRenderNodes(nodeEntities)
            }
        }
        mmkv.encode(StorageKeys.SESSION_ACTIVE_PANE, state.activePane)
    }

    suspend fun setShowHidden(value: Boolean) {
        mmkv.encode(StorageKeys.SHOW_HIDDEN, value)
        _showHidden.value = value
    }

    suspend fun setSortBy(value: SortBy) {
        mmkv.encode(StorageKeys.SORT_BY, value.name)
        _sortBy.value = value
    }

    suspend fun setSortDescending(value: Boolean) {
        mmkv.encode(StorageKeys.SORT_DESCENDING, value)
        _sortDescending.value = value
    }

    suspend fun setDirsFirst(value: Boolean) {
        mmkv.encode(StorageKeys.DIRS_FIRST, value)
        _dirsFirst.value = value
    }

    suspend fun setCollapseSiblingFolders(value: Boolean) {
        mmkv.encode(StorageKeys.COLLAPSE_SIBLING_FOLDERS, value)
        _collapseSiblingFolders.value = value
    }

    suspend fun setThemeMode(value: ThemeMode) {
        mmkv.encode(StorageKeys.THEME_MODE, value.name)
        _themeMode.value = value
    }

    suspend fun setDynamicColor(value: Boolean) {
        mmkv.encode(StorageKeys.DYNAMIC_COLOR, value)
        _dynamicColor.value = value
    }

    suspend fun setTextWrap(value: Boolean) {
        mmkv.encode(StorageKeys.TEXT_WRAP, value)
        _textWrap.value = value
    }

    suspend fun setRootEnabled(value: Boolean) {
        mmkv.encode(StorageKeys.ROOT_ENABLED, value)
        _rootEnabled.value = value
    }

    suspend fun setRootReadOnly(value: Boolean) {
        mmkv.encode(StorageKeys.ROOT_READ_ONLY, value)
        _rootReadOnly.value = value
    }

    suspend fun setPrivilegedTransport(value: TransportPref) {
        mmkv.encode(StorageKeys.PRIVILEGED_TRANSPORT, value.storedValue)
        _privilegedTransport.value = value
    }
}
