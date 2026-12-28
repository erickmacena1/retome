package com.erickmacena.retome.domain.pastime

import java.util.UUID

@JvmInline
value class PastimeId(
    val valor: String,
) {
    companion object {
        fun novo(): PastimeId = PastimeId(UUID.randomUUID().toString())
    }
}

data class LinkedFile(
    val uri: String,
    val fileName: String,
    val mimeType: String?,
)

data class Pastime(
    val id: PastimeId,
    val targetPackage: String,
    val appLabel: String,
    val customName: String? = null,
    val linkedFile: LinkedFile? = null,
)
