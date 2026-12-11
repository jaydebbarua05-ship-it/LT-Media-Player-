
package com.lt.mediaplayer;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {

    private ExoPlayer player;
    private PlayerView playerView;
    private TextView statusText;
    private TextView titleText;

    private final int BG = Color.rgb(12, 18, 32);
    private final int PANEL = Color.rgb(24, 34, 54);
    private final int CYAN = Color.rgb(0, 210, 230);
    private final int WHITE = Color.WHITE;

    private static final int PICK_MEDIA = 101;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createPlayer();
        createInterface();
        handleIntent(getIntent());
    }

    private void createPlayer() {
        player = new ExoPlayer.Builder(this).build();
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (statusText != null) {
                    statusText.setText(
                        isPlaying ? "NOW PLAYING" : "PLAYER READY"
                    );
                }
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                if (statusText == null) return;

                if (state == Player.STATE_BUFFERING) {
                    statusText.setText("LOADING MEDIA...");
                } else if (state == Player.STATE_ENDED) {
                    statusText.setText("PLAYBACK COMPLETED");
                }
            }
        });
    }

    private void createInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(18), dp(16), dp(12));

        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.VERTICAL);
        root.addView(header);

        TextView appName = new TextView(this);
        appName.setText("LT MEDIA PLAYER");
        appName.setTextColor(CYAN);
        appName.setTextSize(23);
        appName.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        header.addView(appName);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR MUSIC. YOUR VIDEOS.");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(11);
        subtitle.setPadding(0, dp(5), 0, dp(12));
        header.addView(subtitle);

        View line = new View(this);
        line.setBackgroundColor(PANEL);
        root.addView(line, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        ));

        titleText = new TextView(this);
        titleText.setText("No media selected");
        titleText.setTextColor(WHITE);
        titleText.setTextSize(16);
        titleText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleText.setPadding(0, dp(15), 0, dp(5));
        root.addView(titleText);

        statusText = new TextView(this);
        statusText.setText("PLAYER READY");
        statusText.setTextColor(CYAN);
        statusText.setTextSize(11);
        statusText.setPadding(0, 0, 0, dp(12));
        root.addView(statusText);

        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(true);
        playerView.setControllerAutoShow(true);
        playerView.setShowBuffering(
            PlayerView.SHOW_BUFFERING_WHEN_PLAYING
        );
        playerView.setBackgroundColor(Color.BLACK);

        LinearLayout.LayoutParams videoParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            );
        videoParams.setMargins(0, dp(5), 0, dp(14));
        root.addView(playerView, videoParams);

        Button openButton = makeButton("＋  OPEN MEDIA FILE", CYAN, BG);
        root.addView(openButton);
        openButton.setOnClickListener(v -> openMediaPicker());

        Button playButton = makeButton("PLAY / PAUSE", PANEL, WHITE);
        LinearLayout.LayoutParams playParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
            );
        playParams.setMargins(0, dp(9), 0, 0);
        root.addView(playButton, playParams);

        playButton.setOnClickListener(v -> {
            if (player == null) return;

            if (player.isPlaying()) {
                player.pause();
            } else if (player.getMediaItemCount() > 0) {
                player.play();
            } else {
                openMediaPicker();
            }
        });

        TextView footer = new TextView(this);
        footer.setText("LT MEDIA PLAYER  •  AUDIO & VIDEO");
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(14), 0, dp(3));
        root.addView(footer);
    }

    private Button makeButton(String text, int background, int foreground) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(foreground);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(dp(12));
        button.setBackground(shape);

        return button;
    }

    private void openMediaPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
            "video/*",
            "audio/*"
        });
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, PICK_MEDIA);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_MEDIA &&
            resultCode == RESULT_OK &&
            data != null &&
            data.getData() != null) {

            Uri uri = data.getData();

            try {
                getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception ignored) {
            }

            playMedia(uri);
        }
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;

        Uri uri = null;
        String action = intent.getAction();

        if (Intent.ACTION_VIEW.equals(action)) {
            uri = intent.getData();
        } else if (Intent.ACTION_SEND.equals(action)) {
            uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        }

        if (uri != null) {
            playMedia(uri);
        }
    }

    private void playMedia(Uri uri) {
        try {
            MediaItem item = MediaItem.fromUri(uri);

            player.setMediaItem(item);
            player.prepare();
            player.play();

            titleText.setText("Media is ready");
            statusText.setText("NOW PLAYING");

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Cannot open this media file",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private int dp(int value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (playerView != null) {
            playerView.setPlayer(null);
        }

        if (player != null) {
            player.release();
            player = null;
        }

        super.onDestroy();
    }
}
