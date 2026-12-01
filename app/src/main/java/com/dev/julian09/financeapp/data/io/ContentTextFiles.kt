package com.dev.julian09.financeapp.data.io

import android.content.Context
import androidx.core.net.toUri
import com.dev.julian09.financeapp.domain.port.TextFiles
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.FileNotFoundException
import javax.inject.Inject

/** UTF-8 text through the ContentResolver, to a URI from the Storage Access Framework (CreateDocument). */
class ContentTextFiles
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : TextFiles {
        override fun write(
            uri: String,
            text: String,
        ) {
            val output = context.contentResolver.openOutputStream(uri.toUri(), "wt") ?: throw FileNotFoundException(uri)
            output.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
        }
    }
