package app.fbcolorfix.patches.facebook.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal const val DAV1D_SETTING_CLASS = "Lexoplayer2/av1/src/Dav1dMediaCodecAdapterSetting;"

/**
 * Constructor of the settings that Facebook passes to its bundled software AV1 decoder.
 *
 * The native code (`Dav1dCanvasRenderer2`) reads these fields by name over JNI, so neither the
 * class nor the field can be renamed by obfuscation.
 */
internal object Dav1dSettingConstructorFingerprint : Fingerprint(
    definingClass = DAV1D_SETTING_CLASS,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = DAV1D_SETTING_CLASS,
            name = "skipSetDataSpaceForSDR",
            type = "Z",
        ),
    ),
)
