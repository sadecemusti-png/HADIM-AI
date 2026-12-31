
package com.hadim.panel;

import android.os.Bundle;

import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media.MediaBrowserServiceCompat;

import java.util.ArrayList;
import java.util.List;

public class HadimMediaService extends MediaBrowserServiceCompat {

    public static MediaSessionCompat mediaSession;

    private static final String ROOT_ID = "hadim_root";
    private static final String TRACK_ID = "hadim_track";

    @Override
    public void onCreate() {
        super.onCreate();

        mediaSession = new MediaSessionCompat(this, "HÂDİM");

        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public void onPlay() {
                sendCommandToWeb("play");
            }

            @Override
            public void onPause() {
                sendCommandToWeb("pause");
            }

            @Override
            public void onSkipToNext() {
                sendCommandToWeb("next");
            }

            @Override
            public void onSkipToPrevious() {
                sendCommandToWeb("prev");
            }

            @Override
            public void onStop() {
                sendCommandToWeb("pause");
            }
        });

        setSessionToken(mediaSession.getSessionToken());

        applyMetadata("Herkes Kendi Derdinde", "Ezhel", false);
    }

    private void applyMetadata(String title, String artist, boolean playing) {
        if (mediaSession == null) return;

        MediaMetadataCompat metadata = new MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, TRACK_ID)
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist)
            .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, 232000)
            .build();

        mediaSession.setMetadata(metadata);

        PlaybackStateCompat state = new PlaybackStateCompat.Builder()
            .setState(
                playing ? PlaybackStateCompat.STATE_PLAYING
                        : PlaybackStateCompat.STATE_PAUSED,
                PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN,
                1.0f
            )
            .setActions(
                PlaybackStateCompat.ACTION_PLAY
                | PlaybackStateCompat.ACTION_PAUSE
                | PlaybackStateCompat.ACTION_SKIP_TO_NEXT
                | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                | PlaybackStateCompat.ACTION_PLAY_PAUSE
            )
            .build();

        mediaSession.setPlaybackState(state);
    }

    private void sendCommandToWeb(String action) {
        MainActivity act = MainActivity.instance;

        if (act != null && act.webView != null) {
            act.runOnUiThread(() ->
                act.webView.evaluateJavascript(
                    "window.handleCarCommand && window.handleCarCommand('" + action + "');",
                    null
                )
            );
        }
    }

    @Nullable
    @Override
    public BrowserRoot onGetRoot(
        @NonNull String clientPackageName,
        int clientUid,
        @Nullable Bundle rootHints
    ) {
        return new BrowserRoot(ROOT_ID, null);
    }

    @Override
    public void onLoadChildren(
        @NonNull String parentId,
        @NonNull Result<List<MediaBrowserCompat.MediaItem>> result
    ) {
        List<MediaBrowserCompat.MediaItem> items = new ArrayList<>();

        if (ROOT_ID.equals(parentId)) {
            MediaDescriptionCompat desc = new MediaDescriptionCompat.Builder()
                .setMediaId(TRACK_ID)
                .setTitle("HÂDİM Radyo")
                .setSubtitle("Şimdi çalan")
                .build();

            items.add(new MediaBrowserCompat.MediaItem(
                desc,
                MediaBrowserCompat.MediaItem.FLAG_PLAYABLE
            ));
        }

        result.sendResult(items);
    }

    @Override
    public void onDestroy() {
        if (mediaSession != null) {
            mediaSession.release();
            mediaSession = null;
        }

        super.onDestroy();
    }
}
