sed -i 's/import kotlinx.coroutines.flow.map//g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt
sed -i 's/package app.local1st.files.core.prefs/package app.local1st.files.core.prefs\n\nimport kotlinx.coroutines.flow.map/g' app/src/main/java/app/local1st/files/core/prefs/SettingsRepo.kt

# The setters at the end are outside the class. We need to move them inside.
# The class ends right after `saveSession`! Wait, let's find where the class ends.
