cat << 'INNER_EOF' >> app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

    fun setShowHidden(value: Boolean) {
        mmkv.encode(StorageKeys.SHOW_HIDDEN, value)
        _showHidden.value = value
    }

    fun setSortBy(value: SortBy) {
        mmkv.encode(StorageKeys.SORT_BY, value.name)
        _sortBy.value = value
    }

    fun setSortDescending(value: Boolean) {
        mmkv.encode(StorageKeys.SORT_DESCENDING, value)
        _sortDescending.value = value
    }

    fun setDirsFirst(value: Boolean) {
        mmkv.encode(StorageKeys.DIRS_FIRST, value)
        _dirsFirst.value = value
    }

    fun setCollapseSiblingFolders(value: Boolean) {
        mmkv.encode(StorageKeys.COLLAPSE_SIBLING_FOLDERS, value)
        _collapseSiblingFolders.value = value
    }

    fun setThemeMode(value: ThemeMode) {
        mmkv.encode(StorageKeys.THEME_MODE, value.name)
        _themeMode.value = value
    }

    fun setDynamicColor(value: Boolean) {
        mmkv.encode(StorageKeys.DYNAMIC_COLOR, value)
        _dynamicColor.value = value
    }

    fun setTextWrap(value: Boolean) {
        mmkv.encode(StorageKeys.TEXT_WRAP, value)
        _textWrap.value = value
    }

    fun setRootEnabled(value: Boolean) {
        mmkv.encode(StorageKeys.ROOT_ENABLED, value)
        _rootEnabled.value = value
    }

    fun setRootReadOnly(value: Boolean) {
        mmkv.encode(StorageKeys.ROOT_READ_ONLY, value)
        _rootReadOnly.value = value
    }

    fun setPrivilegedTransport(value: TransportPref) {
        mmkv.encode(StorageKeys.PRIVILEGED_TRANSPORT, value.toStoredValue())
        _privilegedTransport.value = value
    }
INNER_EOF
