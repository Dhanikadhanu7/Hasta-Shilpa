package com.example.hastashilpa.ui.util

import android.content.Context
import com.example.hastashilpa.R

object DrawableResolver {
    fun drawableResId(context: Context, drawableName: String): Int {
        val id = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
        return id.takeIf { it != 0 } ?: R.drawable.design_artisan_placeholder
    }
}
