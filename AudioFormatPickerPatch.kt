/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.video.audio

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.settings.preference.ArrayResource
import app.morphe.patches.shared.misc.settings.preference.ListPreference
import app.morphe.patches.shared.misc.videoformat.hookAdaptiveFormat
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.misc.settings.PreferenceScreen
import app.morphe.patches.youtube.misc.settings.settingsPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.video.format.videoFormatPatch

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/AudioFormatPickerPatch;"

/**
 * Adds a list preference that chooses which audio format (itag) of the player response is used.
 *
 * The adaptive formats are hooked by [videoFormatPatch], which must run first.
 */
val audioFormatPickerPatch = patch(
    name = "Audio format picker",
    description = "Adds an option to choose which audio format (itag) is used for playback."
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        // Supplies the hook on the adaptive formats of the streams.
        videoFormatPatch
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        PreferenceScreen.VIDEO_AUDIO.addPreferences(
            ListPreference(
                key = "morphe_audio_format_itag",
                entries = ArrayResource(
                    "morphe_audio_format_itag_entries",
                    listOf(
                        "Automatic (app default)",
                        "Opus 251 - 160 kbps",
                        "Opus 250 - 70 kbps",
                        "Opus 249 - 50 kbps",
                        "AAC 140 - 128 kbps"
                    )
                ),
                entryValues = ArrayResource(
                    "morphe_audio_format_itag_entry_values",
                    listOf("auto", "251", "250", "249", "140")
                )
            )
        )

        hookAdaptiveFormat("$EXTENSION_CLASS->selectAudioFormat")
    }
}
