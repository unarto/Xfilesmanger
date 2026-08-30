sed -i 's/mmkv.decodeString(StorageKeys.SORT_BY) ?: ""/mmkv.decodeString(StorageKeys.SORT_BY) ?: SortBy.NAME.name/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt
sed -i 's/mmkv.decodeString(StorageKeys.THEME_MODE) ?: ""/mmkv.decodeString(StorageKeys.THEME_MODE) ?: ThemeMode.SYSTEM.name/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt
sed -i 's/mmkv.decodeString(StorageKeys.PRIVILEGED_TRANSPORT) ?: "auto"/mmkv.decodeString(StorageKeys.PRIVILEGED_TRANSPORT) ?: TransportPref.AUTO.storedValue/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

sed -i 's/const val SESSION_ACTIVE_PANE = "session_active_pane"/const val SESSION_ACTIVE_PANE = "session_active_pane"\n    const val EMPTY_JSON_OBJECT = "{}"/g' app/src/main/java/app/local1st/files/core/prefs/StorageKeys.kt
sed -i 's/?: "{}"/?: StorageKeys.EMPTY_JSON_OBJECT/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt
