package app.fbcolorfix.patches.facebook

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_FACEBOOK = Compatibility(
    name = "Facebook",
    packageName = "com.facebook.katana",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0866FF,
    targets = listOf(
        AppTarget(version = "589.0.0.103.55"),
        // The class and field names used are not obfuscated, so other versions are likely to work.
        AppTarget(version = null, isExperimental = true),
    ),
)
