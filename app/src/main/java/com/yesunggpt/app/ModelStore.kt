package com.yesunggpt.app

import android.content.Context
import java.io.File

object ModelStore {
    fun path(context: Context): String? {
        val saved = context.getSharedPreferences("yesung_gpt", Context.MODE_PRIVATE)
            .getString("model_path", null) ?: return null
        return saved.takeIf { File(it).isFile && File(it).length() > 100_000_000L }
    }
}
