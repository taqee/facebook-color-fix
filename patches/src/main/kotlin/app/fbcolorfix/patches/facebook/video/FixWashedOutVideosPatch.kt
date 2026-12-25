package app.fbcolorfix.patches.facebook.video

import app.fbcolorfix.patches.facebook.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * Videos decoded by the bundled dav1d decoder are drawn to the screen as YV12 buffers. For normal
 * (SDR) videos the native renderer selects BT.709 limited range, but when the server flag
 * `dav1d_skip_set_data_space_for_sdr` is on it leaves the color space of the buffer unset.
 *
 * Android then assumes full range sRGB, so on devices where the display hardware composes the video
 * black is shown as gray and white is dimmed. The colors are correct only while something forces GPU
 * composition, such as a notification or the volume panel.
 *
 * Always storing `false` in the setting makes the renderer declare the correct color space.
 */
@Suppress("unused")
val fixWashedOutVideosPatch = patch(
    name = "Fix washed out videos",
    description = "Fixes videos and reels that look gray and faded on some devices " +
        "until a notification or the volume panel is shown.",
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        classDefByOrNull(DAV1D_SETTING_CLASS) ?: throw PatchException(
            "The video player code was not found. This Facebook file likely stores its code " +
                "compressed (assets/secondary-program-dex-jars/store-0.dex.spo), which cannot be " +
                "patched. Use a variant of the same version that has classes2.dex and higher.",
        )

        Dav1dSettingConstructorFingerprint.method.apply {
            val index = Dav1dSettingConstructorFingerprint.instructionMatches.first().index
            val register = getInstruction<TwoRegisterInstruction>(index).registerA

            // Overwrite the value right before it is stored.
            addInstruction(index, "const/4 v$register, 0x0")
        }
    }
}
