sed -i 's/FROM favorites/FROM " + StorageKeys.TABLE_FAVORITES + "/g' app/src/main/java/app/local1st/files/core/prefs/db.kt
sed -i 's/FROM session_directories/FROM " + StorageKeys.TABLE_SESSION_DIRECTORIES + "/g' app/src/main/java/app/local1st/files/core/prefs/db.kt
sed -i 's/FROM session_render_nodes/FROM " + StorageKeys.TABLE_SESSION_RENDER_NODES + "/g' app/src/main/java/app/local1st/files/core/prefs/db.kt
