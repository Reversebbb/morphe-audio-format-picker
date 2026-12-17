/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.VideoFormat.FormatInterface;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class AudioFormatPickerPatch {

    private AudioFormatPickerPatch() {
    }

    /**
     * Injection point.
     * <p>
     * Called with the adaptive formats of every video, before the player picks the audio format
     * to play. When a specific audio itag is selected in the settings, every other audio format is
     * removed, so the player has no choice but the selected one. Video formats are never touched.
     *
     * @param videoId         The video id, or a placeholder when the formats are not for a video.
     * @param adaptiveFormats The adaptive formats of the player response.
     * @return The formats to use.
     */
    public static List<FormatInterface> selectAudioFormat(String videoId, List<FormatInterface> adaptiveFormats) {
        try {
            final String value = Settings.AUDIO_FORMAT_ITAG.get();

            if (adaptiveFormats.isEmpty() || value == null || value.isEmpty() || "auto".equals(value)) {
                return adaptiveFormats;
            }

            final int itag = Integer.parseInt(value);

            boolean available = false;
            for (FormatInterface format : adaptiveFormats) {
                if (isAudio(format) && format.patch_getItag() == itag) {
                    available = true;
                    break;
                }
            }

            if (!available) {
                // Keep the app working when the selected format is not offered for this video.
                Logger.printDebug(() -> "Audio itag " + itag + " is not available, video: " + videoId);
                return adaptiveFormats;
            }

            List<FormatInterface> filteredFormats = new ArrayList<>(adaptiveFormats.size());
            for (FormatInterface format : adaptiveFormats) {
                if (!isAudio(format) || format.patch_getItag() == itag) {
                    filteredFormats.add(format);
                }
            }

            Logger.printDebug(() -> "Kept only audio itag " + itag + ", video: " + videoId);
            return filteredFormats;
        } catch (Exception ex) {
            Logger.printException(() -> "selectAudioFormat failure", ex);
            return adaptiveFormats;
        }
    }

    private static boolean isAudio(FormatInterface format) {
        final String mimeType = format.patch_getMimeType();
        return mimeType != null && mimeType.startsWith("audio/");
    }
}
