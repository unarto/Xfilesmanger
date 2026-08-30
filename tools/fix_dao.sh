sed -i 's/suspend fun insertFavorites(favorites: List<FavoriteEntity>)/suspend fun insertFavorites(favorites: List<FavoriteEntity>)/g' app/src/main/java/app/local1st/files/core/prefs/db.kt
# Wait, let's just use sed to change implicit Unit to explicit Int for deletions and List<Long> for inserts? No, Room allows Unit. But if it fails on V, maybe just returning Int is easier.
