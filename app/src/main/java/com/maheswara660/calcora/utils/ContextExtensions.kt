package com.maheswara660.calcora.utils

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmapOrNull

fun Context.appIcon(): Bitmap? {
    return packageManager.getApplicationInfo(packageName, 0).loadIcon(packageManager)?.toBitmapOrNull()
}

fun Context.appVersion(): String {
    val packageInfo = packageManager.getPackageInfo(packageName, 0)
    return packageInfo.versionName?.substringBefore(" ") ?: "1.0.0"
}
