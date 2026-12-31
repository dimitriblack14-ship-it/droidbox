package com.example.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.ApkInspectionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.zip.ZipInputStream

/**
 * Safely inspects APK/ZIP structure in read-only mode using Android's Storage Access Framework URI.
 * Never extracts executable code and never performs Dynamic Code Loading (DCL).
 */
object ApkInspector {

    suspend fun inspect(context: Context, uri: Uri): Result<ApkInspectionResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                var fileName = "pacote.apk"
                var fileSize = 0L

                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) fileSize = cursor.getLong(sizeIdx)
                        }
                    }

                var totalEntries = 0
                var hasManifest = false
                var hasResources = false
                var dexCount = 0
                var isSigned = false
                val abis = sortedSetOf<String>()
                val samples = mutableListOf<String>()

                val stream = resolver.openInputStream(uri)
                    ?: error("Não foi possível abrir o arquivo selecionado.")

                stream.use { input ->
                    ZipInputStream(input).use { zip ->
                        var entry = zip.nextEntry
                        while (entry != null && totalEntries < 5000) {
                            totalEntries++
                            val name = entry.name
                            if (samples.size < 18) samples.add(name)
                            when {
                                name == "AndroidManifest.xml" -> hasManifest = true
                                name == "resources.arsc" -> hasResources = true
                                name.endsWith(".dex") -> dexCount++
                                name.startsWith("META-INF/") &&
                                    (name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC") || name.endsWith(".SF")) -> {
                                    isSigned = true
                                }
                                name.startsWith("lib/") -> {
                                    val parts = name.split("/")
                                    if (parts.size >= 3 && parts[1].isNotBlank()) {
                                        abis.add(parts[1])
                                    }
                                }
                            }
                            zip.closeEntry()
                            entry = zip.nextEntry
                        }
                    }
                }

                ApkInspectionResult(
                    fileName = fileName,
                    fileSizeBytes = fileSize,
                    totalEntries = totalEntries,
                    hasManifest = hasManifest,
                    hasResourcesArsc = hasResources,
                    dexCount = dexCount,
                    nativeAbis = abis.toList(),
                    isSigned = isSigned,
                    sampleEntries = samples
                )
            }
        }
}
