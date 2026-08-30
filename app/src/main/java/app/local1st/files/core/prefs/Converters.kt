package app.local1st.files.core.prefs

import androidx.room.TypeConverter
import app.local1st.files.core.fs.EntryKind

class Converters {
    @TypeConverter
    fun fromEntryKind(kind: EntryKind): String = kind.name

    @TypeConverter
    fun toEntryKind(name: String): EntryKind = runCatching { EntryKind.valueOf(name) }.getOrDefault(EntryKind.FILE)

    @TypeConverter
    fun fromBooleanList(list: List<Boolean>): String = list.joinToString("") { if (it) "1" else "0" }

    @TypeConverter
    fun toBooleanList(value: String): List<Boolean> = value.map { it == '1' }
}
