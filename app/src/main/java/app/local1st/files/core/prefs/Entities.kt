package app.local1st.files.core.prefs

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.local1st.files.core.fs.EntryKind
import app.local1st.files.core.fs.XEntry

@Entity(tableName = StorageKeys.TABLE_FAVORITES)
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val isDir: Boolean,
    val displayOrder: Int
)

@Entity(tableName = StorageKeys.TABLE_SESSION_DIRECTORIES, primaryKeys = ["paneId", "id"])
data class SessionDirectoryEntity(
    val paneId: Int,
    val id: String,
    val name: String,
    val isDir: Boolean,
    val kind: EntryKind,
    val localPath: String?,
    val displayOrder: Int
)

@Entity(tableName = StorageKeys.TABLE_SESSION_RENDER_NODES, primaryKeys = ["paneId", "entryId"])
data class SessionRenderNodeEntity(
    val paneId: Int,
    val entryId: String,
    val name: String,
    val isDir: Boolean,
    val size: Long,
    val mtime: Long,
    val mime: String?,
    val hidden: Boolean,
    val canRead: Boolean,
    val canWrite: Boolean,
    val kind: EntryKind,
    val childCountHint: Int,
    val badge: String?,
    val localPath: String?,
    val progress: Float,
    val pinned: Boolean,
    val key: String,
    val depth: Int,
    val expanded: Boolean,
    val guides: List<Boolean>,
    val isLastChild: Boolean,
    val displayOrder: Int
) {
    fun toRenderNode(): SessionRenderNode {
        return SessionRenderNode(
            entry = XEntry(
                id = entryId,
                name = name,
                isDir = isDir,
                size = size,
                mtime = mtime,
                mime = mime,
                hidden = hidden,
                canRead = canRead,
                canWrite = canWrite,
                kind = kind,
                childCountHint = childCountHint,
                badge = badge,
                localPath = localPath,
                progress = progress,
                pinned = pinned
            ),
            key = key,
            depth = depth,
            expanded = expanded,
            guides = guides,
            isLastChild = isLastChild
        )
    }

    companion object {
        fun fromRenderNode(paneId: Int, order: Int, node: SessionRenderNode): SessionRenderNodeEntity {
            val entry = node.entry
            return SessionRenderNodeEntity(
                paneId = paneId,
                entryId = entry.id,
                name = entry.name,
                isDir = entry.isDir,
                size = entry.size,
                mtime = entry.mtime,
                mime = entry.mime,
                hidden = entry.hidden,
                canRead = entry.canRead,
                canWrite = entry.canWrite,
                kind = entry.kind,
                childCountHint = entry.childCountHint,
                badge = entry.badge,
                localPath = entry.localPath,
                progress = entry.progress,
                pinned = entry.pinned,
                key = node.key,
                depth = node.depth,
                expanded = node.expanded,
                guides = node.guides,
                isLastChild = node.isLastChild,
                displayOrder = order
            )
        }
    }
}
