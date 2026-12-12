package com.mert.robostudio.remote

import android.content.Context
import android.content.Intent
import android.net.Uri

object RemoteStudio {
    fun connect(context: Context, address: String): Result<Unit> {
        val value = address.trim()
        if (value.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a remote desktop URL."))
        }

        val uri = runCatching { Uri.parse(value) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid URL."))

        if (uri.scheme != "https" && uri.scheme != "http") {
            return Result.failure(
                IllegalArgumentException("Use an HTTP or HTTPS remote desktop URL.")
            )
        }

        return runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
