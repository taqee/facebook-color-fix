# Facebook Color Fix

Patch for use with [Morphe](https://morphe.software) that fixes Facebook videos and reels that look
gray and faded on some devices.

> [!NOTE]
> Experimental. Tested so far on one Samsung phone (Android 17) with Facebook 589.0.0.103.55 only.

## Is this your problem?

- Reels look washed out in the Facebook app, but fine in a browser.
- The colors become correct for a moment when a notification or the volume panel is shown.
- Screen recordings look fine.
- *Developer options > Disable HW overlays* fixes it.

## Cause

Facebook decodes some AV1 videos with a bundled software decoder (dav1d) and draws them as YV12
buffers. The renderer knows that normal videos are BT.709 limited range (`0x10c10000`), but when the
server flag `dav1d_skip_set_data_space_for_sdr` is on, it leaves the color space unset (`0x0`).

Android treats an unset color space as full range sRGB. When the display hardware composes the video,
black becomes gray and white is dimmed. GPU composition hides the problem, which is why a
notification "fixes" it.

## Fix

The patch always stores `false` in `Dav1dMediaCodecAdapterSetting.skipSetDataSpaceForSDR`, so the
renderer declares the correct color space. Videos keep using the display hardware, so there is no need
to disable HW overlays.

Measured with `adb shell dumpsys SurfaceFlinger` on the same phone:

| | Before | After |
|---|---|---|
| Video color space | `0x08810000` (BT.709, **full** range) | `0x10810000` (BT.709, **limited** range) |
| Composition | `DEVICE` | `DEVICE` |

## How to use

1. Add this repository as a patch source in Morphe Manager:
   [add to Morphe](https://morphe.software/add-source?github=taqee/facebook-color-fix).
2. Select Facebook and the file described below, then enable **Fix washed out videos**.
3. Uninstall the original Facebook app and install the patched one. This is needed because the
   patched app has a different signature. You will have to log in again, and drafts are lost.

If Facebook came preinstalled as a system app, the patched app may not install over it.

## Also in Hushfacebook

[Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) has added its own version of this fix, a switch
called **Fix pale AV1 videos** that is on by default. It is planned for the release after 0.29.0. Once you use
a release that includes it, you do not need this patch as well.

## Which Facebook file to use

Facebook is published in two forms. Only the one with `classes2.dex` and higher can be patched.
Files with `assets/secondary-program-dex-jars/store-0.dex.spo` keep their code in a compressed format,
and the patch stops with an error that says so.

For 589.0.0.103.55 on APKMirror, the arm64-v8a bundle with version code `707827143` (Android 11+)
works, and `707827135` (Android 9.0+) does not. The size is a good hint: about 220 MB against 88 MB.

## Patches lists

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/taqee/facebook-color-fix/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package | 
|---|---|---|---|---|
| 1 | [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 1 | `589.0.0.103.55` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
<!-- PATCHES_END -->

## Building

`./gradlew buildAndroid` creates `patches/build/libs/patches-*.mpp`.

## License

[GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for additional terms.
Not affiliated with Meta or the Morphe project.
