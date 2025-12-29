package net.voxelpi.voxcloud.controller.util

import java.nio.file.Path
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.HexFormat
import kotlin.io.path.inputStream

fun Path.hash(algorithm: String): String {
    val digest = MessageDigest.getInstance(algorithm)

    inputStream().use { input ->
        DigestInputStream(input, digest).use { digestInputStream ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                if (digestInputStream.read(buffer) == -1) {
                    break
                }
            }
        }
    }

    val hash = digest.digest()
    return HexFormat.of().formatHex(hash)
}

fun Path.sha256(): String {
    return hash("SHA-256")
}
