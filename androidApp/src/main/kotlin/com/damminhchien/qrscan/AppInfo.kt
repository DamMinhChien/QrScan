package com.damminhchien.qrscan

import android.content.Context

/** Thông tin nhận diện app và các đường dẫn công khai của dự án. */
internal object AppInfo {
    const val GITHUB_REPO = "DamMinhChien/QrScan"
    const val SOURCE_URL = "https://github.com/$GITHUB_REPO"
    const val WEBSITE_URL = "https://damminhchien.github.io/QrScan/"
    const val PRIVACY_URL = "${WEBSITE_URL}privacy.html"
    const val USER_AGENT = "QrScan-Android"

    fun version(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
}
