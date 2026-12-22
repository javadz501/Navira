package kenzo.app.navira.ui.settings.sections

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kenzo.app.navira.R
import kenzo.app.navira.offline.StorageLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.storage.FileSource
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable
internal fun NaviraBackupSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.navira.backup"),
    ) { uri ->
        if (uri != null && !busy) {
            busy = true
            status = context.getString(R.string.settings_backup_working)
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { NaviraBackup.export(context, uri) } }
                status = result.fold(
                    { context.getString(R.string.settings_backup_export_done) },
                    { context.getString(R.string.settings_backup_failed, it.message ?: it.javaClass.simpleName) },
                )
                busy = false
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !busy) {
            busy = true
            status = context.getString(R.string.settings_backup_working)
            scope.launch {
                val result = runCatching { withContext(Dispatchers.IO) { NaviraBackup.import(context, uri) } }
                status = result.fold(
                    { context.getString(R.string.settings_backup_import_done) },
                    { context.getString(R.string.settings_backup_failed, it.message ?: it.javaClass.simpleName) },
                )
                busy = false
            }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.settings_backup_hint))
        Spacer(Modifier.height(10.dp))
        FilledTonalButton(
            onClick = { exportLauncher.launch("Navira-Backup.navira") },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) CircularProgressIndicator() else Text(stringResource(R.string.settings_backup_export))
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("*/*")) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.settings_backup_import)) }
        status?.let { Spacer(Modifier.height(8.dp)); Text(it) }
    }
}

private object NaviraBackup {
    private const val FORMAT = "navira-backup"
    private const val SCHEMA = 1
    private const val MANIFEST = "manifest.json"
    private const val MAX_ENTRIES = 250_000
    private const val MAX_TOTAL_BYTES = 50L * 1024 * 1024 * 1024
    private val preferenceFiles = listOf(
        "vela_settings", "vela_onboarding", "vela_notices", "vela_units", "vela_shortcuts",
        "vela_saved", "vela_saved_routes", "vela_lists", "vela_recents", "vela_recent_places",
    )

    suspend fun export(context: Context, destination: Uri) {
        packMapDatabase(context)
        val work = File(context.cacheDir, "navira-backup-work").apply { deleteRecursively(); mkdirs() }
        val archive = File(context.cacheDir, "navira-export.navira")
        try {
            val sources = mutableListOf<Pair<String, File>>()
            val offlineRoot = withContext(Dispatchers.Main) { StorageLocation.root(context) }
            StorageLocation.FOLDERS.forEach { collectFiles(File(offlineRoot, it), "offline/$it", sources) }
            collectFiles(kenzo.app.navira.core.voice.NaviraPiper.rootDir(context), "voices/piper", sources)

            val prefsDir = File(work, "prefs").apply { mkdirs() }
            preferenceFiles.forEach { name ->
                val file = File(prefsDir, "$name.json")
                file.writeText(encodePreferences(context, name), Charsets.UTF_8)
                sources += "prefs/$name.json" to file
            }

            val cacheDirectory = File(FileSource.getResourcesCachePath(context))
            val db = File(cacheDirectory, "mbgl-offline.db")
            if (db.isFile) {
                sources += "maplibre/offline.db" to db
                File(db.path + "-wal").takeIf { it.isFile }?.let { sources += "maplibre/offline.db-wal" to it }
                File(db.path + "-shm").takeIf { it.isFile }?.let { sources += "maplibre/offline.db-shm" to it }
                File(db.path + "-journal").takeIf { it.isFile }?.let { sources += "maplibre/offline.db-journal" to it }
            }

            val records = JSONArray()
            sources.forEach { (path, file) ->
                records.put(JSONObject().put("path", path).put("size", file.length()).put("sha256", sha256(file)))
            }
            val manifest = JSONObject()
                .put("format", FORMAT)
                .put("schemaVersion", SCHEMA)
                .put("createdAt", java.time.Instant.now().toString())
                .put("entries", records)

            ZipOutputStream(FileOutputStream(archive).buffered(64 * 1024)).use { zip ->
                sources.forEach { (path, file) ->
                    zip.putNextEntry(ZipEntry(path))
                    FileInputStream(file).use { it.copyTo(zip, 64 * 1024) }
                    zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry(MANIFEST))
                zip.write(manifest.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            context.contentResolver.openOutputStream(destination, "w")?.use { out ->
                FileInputStream(archive).use { it.copyTo(out, 64 * 1024) }
            } ?: error("Cannot open the selected backup destination")
        } finally {
            archive.delete()
            work.deleteRecursively()
        }
    }

    suspend fun import(context: Context, source: Uri) {
        val work = File(context.cacheDir, "navira-restore-work").apply { deleteRecursively(); mkdirs() }
        val archive = File(work, "incoming.navira")
        val extracted = File(work, "contents").apply { mkdirs() }
        try {
            context.contentResolver.openInputStream(source)?.use { input ->
                FileOutputStream(archive).use { input.copyTo(it, 64 * 1024) }
            } ?: error("Cannot read the selected backup")
            validateAndExtract(archive, extracted)

            val offlineRoot = withContext(Dispatchers.Main) {
                val target = backupStorageTarget(extracted) ?: StorageLocation.mode.value
                StorageLocation.rootFor(context, target) ?: context.filesDir
            }
            StorageLocation.FOLDERS.forEach { copyTree(File(extracted, "offline/$it"), File(offlineRoot, it)) }
            copyTree(File(extracted, "voices/piper"), kenzo.app.navira.core.voice.NaviraPiper.rootDir(context))

            val mapDb = File(extracted, "maplibre/offline.db")
            if (mapDb.isFile) mergeMapDatabase(context, mapDb.absolutePath)
            restorePreferences(context, extracted)
            withContext(Dispatchers.Main) { StorageLocation.init(context) }
        } finally {
            work.deleteRecursively()
        }
    }

    private fun validateAndExtract(archive: File, destination: File) {
        ZipFile(archive).use { zip ->
            val manifestEntry = zip.getEntry(MANIFEST) ?: error("Backup manifest is missing")
            val manifest = zip.getInputStream(manifestEntry).bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
            require(manifest.optString("format") == FORMAT) { "This is not a Navira backup" }
            require(manifest.optInt("schemaVersion", -1) == SCHEMA) { "Unsupported Navira backup version" }
            val records = manifest.optJSONArray("entries") ?: error("Backup file list is missing")
            require(records.length() <= MAX_ENTRIES) { "Backup contains too many files" }
            val expected = linkedMapOf<String, Pair<Long, String>>()
            var total = 0L
            for (i in 0 until records.length()) {
                val item = records.getJSONObject(i)
                val path = item.getString("path")
                require(isAllowedPath(path) && !expected.containsKey(path)) { "Invalid or duplicate backup path" }
                val size = item.getLong("size")
                require(size >= 0) { "Invalid backup file size" }
                total += size
                require(total <= MAX_TOTAL_BYTES) { "Backup exceeds the supported size limit" }
                expected[path] = size to item.getString("sha256")
            }
            expected.forEach { (path, metadata) ->
                val entry = zip.getEntry(path) ?: error("Backup file is missing: $path")
                require(!entry.isDirectory)
                val output = safeOutputFile(destination, path)
                output.parentFile?.mkdirs()
                val digest = MessageDigest.getInstance("SHA-256")
                var written = 0L
                zip.getInputStream(entry).use { input ->
                    FileOutputStream(output).use { out ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            written += count
                            require(written <= metadata.first) { "Unexpected file size: $path" }
                            digest.update(buffer, 0, count)
                            out.write(buffer, 0, count)
                        }
                    }
                }
                require(written == metadata.first) { "Incomplete backup file: $path" }
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                require(actual.equals(metadata.second, ignoreCase = true)) { "Backup integrity check failed: $path" }
            }
        }
    }

    private fun isAllowedPath(path: String): Boolean {
        if (path.isBlank() || path.startsWith("/") || path.contains('\\') ||
            path.split('/').any { it == ".." || it.isBlank() }) return false
        return path.startsWith("offline/") || path.startsWith("voices/piper/") ||
            path.startsWith("prefs/") || path.startsWith("maplibre/")
    }

    private fun safeOutputFile(root: File, relative: String): File {
        val base = root.canonicalFile
        val target = File(root, relative).canonicalFile
        require(target.path.startsWith(base.path + File.separator)) { "Invalid backup path" }
        return target
    }

    private fun collectFiles(root: File, prefix: String, output: MutableList<Pair<String, File>>) {
        if (!root.isDirectory) return
        val canonicalRoot = root.canonicalFile
        root.walkTopDown().filter { it.isFile }.forEach { file ->
            require(file.canonicalPath.startsWith(canonicalRoot.path + File.separator)) { "Unexpected symbolic link in backup source" }
            output += "$prefix/" + file.relativeTo(root).invariantSeparatorsPath to file
        }
    }

    private fun copyTree(source: File, destination: File) {
        if (!source.exists()) return
        source.walkTopDown().filter { it.isFile }.forEach { file ->
            val target = File(destination, file.relativeTo(source).path)
            target.parentFile?.mkdirs()
            file.copyTo(target, overwrite = true)
            require(target.length() == file.length()) { "Could not restore " + file.name }
        }
    }

    private fun backupStorageTarget(root: File): String? {
        val settings = File(root, "prefs/vela_settings.json")
        if (!settings.isFile) return null
        val values = JSONObject(settings.readText(Charsets.UTF_8)).optJSONObject("preferences") ?: return null
        val item = values.optJSONObject("offline_storage") ?: return null
        if (item.optString("type") != "string") return null
        return if (item.optString("value") == StorageLocation.SD) StorageLocation.SD else StorageLocation.INTERNAL
    }

    private fun encodePreferences(context: Context, name: String): String {
        val values = JSONObject()
        context.getSharedPreferences(name, Context.MODE_PRIVATE).all.forEach { (key, value) ->
            val item = JSONObject()
            when (value) {
                is String -> item.put("type", "string").put("value", value)
                is Boolean -> item.put("type", "boolean").put("value", value)
                is Int -> item.put("type", "int").put("value", value)
                is Long -> item.put("type", "long").put("value", value)
                is Float -> item.put("type", "float").put("value", value.toDouble())
                is Set<*> -> item.put("type", "string_set").put("value", JSONArray(value.filterIsInstance<String>()))
                else -> return@forEach
            }
            values.put(key, item)
        }
        return JSONObject().put("preferences", values).toString()
    }

    private fun restorePreferences(context: Context, root: File) {
        preferenceFiles.forEach { name ->
            val file = File(root, "prefs/$name.json")
            if (!file.isFile) return@forEach
            val values = JSONObject(file.readText(Charsets.UTF_8)).optJSONObject("preferences")
                ?: error("Invalid settings data")
            val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
            val keys = values.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = values.getJSONObject(key)
                when (item.getString("type")) {
                    "string" -> editor.putString(key, item.getString("value"))
                    "boolean" -> editor.putBoolean(key, item.getBoolean("value"))
                    "int" -> editor.putInt(key, item.getInt("value"))
                    "long" -> editor.putLong(key, item.getLong("value"))
                    "float" -> editor.putFloat(key, item.getDouble("value").toFloat())
                    "string_set" -> {
                        val array = item.getJSONArray("value")
                        editor.putStringSet(key, buildSet { for (i in 0 until array.length()) add(array.getString(i)) })
                    }
                    else -> error("Unsupported preference value")
                }
            }
            check(editor.commit()) { "Could not restore settings: $name" }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private suspend fun packMapDatabase(context: Context) {
        val manager = withContext(Dispatchers.Main) { OfflineManager.getInstance(context) }
        suspendCancellableCoroutine<Unit> { c ->
            runCatching {
                manager.packDatabase(object : OfflineManager.FileSourceCallback {
                    override fun onSuccess() { if (c.isActive) c.resume(Unit) }
                    override fun onError(message: String) { if (c.isActive) c.resumeWithException(IllegalStateException(message)) }
                })
            }.onFailure { if (c.isActive) c.resumeWithException(it) }
        }
    }

    private suspend fun mergeMapDatabase(context: Context, path: String) {
        val manager = withContext(Dispatchers.Main) { OfflineManager.getInstance(context) }
        suspendCancellableCoroutine<Unit> { c ->
            runCatching {
                manager.mergeOfflineRegions(path, object : OfflineManager.MergeOfflineRegionsCallback {
                    override fun onMerge(regions: Array<OfflineRegion>?) { if (c.isActive) c.resume(Unit) }
                    override fun onError(error: String) { if (c.isActive) c.resumeWithException(IllegalStateException(error)) }
                })
            }.onFailure { if (c.isActive) c.resumeWithException(it) }
        }
    }
}
