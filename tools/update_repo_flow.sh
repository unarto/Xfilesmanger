sed -i 's/private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())//g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

sed -i 's/val favorites: Flow<List<Favorite>> get() = _favorites/val favorites: Flow<List<Favorite>> = dao.getFavoritesFlow().map { list -> list.map { Favorite(id = it.id, isDir = it.isDir) } }/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

sed -i '/init {/,/}/d' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

sed -i 's/_favorites.value = favorites/dao.clearFavorites()\n        dao.insertFavorites(favorites.mapIndexed { index, fav ->\n            FavoriteEntity(id = fav.id, isDir = fav.isDir, displayOrder = index)\n        })/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

