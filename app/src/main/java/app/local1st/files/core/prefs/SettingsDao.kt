package app.local1st.files.core.prefs

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@JvmSuppressWildcards
@Dao
interface SettingsDao {
    @Query("SELECT * FROM " + StorageKeys.TABLE_FAVORITES + " ORDER BY displayOrder ASC")
    fun getFavoritesFlow(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorites(favorites: List<FavoriteEntity>): LongArray

    @Query("DELETE FROM " + StorageKeys.TABLE_FAVORITES + "")
    suspend fun clearFavorites(): Int

    @Query("SELECT * FROM " + StorageKeys.TABLE_SESSION_DIRECTORIES + " WHERE paneId = :paneId ORDER BY displayOrder ASC")
    suspend fun getSessionDirectories(paneId: Int): List<SessionDirectoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionDirectories(directories: List<SessionDirectoryEntity>): LongArray

    @Query("DELETE FROM " + StorageKeys.TABLE_SESSION_DIRECTORIES + " WHERE paneId = :paneId")
    suspend fun clearSessionDirectories(paneId: Int): Int

    @Query("SELECT * FROM " + StorageKeys.TABLE_SESSION_RENDER_NODES + " WHERE paneId = :paneId ORDER BY displayOrder ASC")
    suspend fun getSessionRenderNodes(paneId: Int): List<SessionRenderNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionRenderNodes(nodes: List<SessionRenderNodeEntity>): LongArray

    @Query("DELETE FROM " + StorageKeys.TABLE_SESSION_RENDER_NODES + " WHERE paneId = :paneId")
    suspend fun clearSessionRenderNodes(paneId: Int): Int
}
