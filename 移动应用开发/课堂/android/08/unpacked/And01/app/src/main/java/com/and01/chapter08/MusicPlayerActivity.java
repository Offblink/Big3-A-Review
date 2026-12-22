package com.and01.chapter08;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import java.io.IOException;

/**
 * 第八章案例：MediaPlayer音乐播放器
 *
 * 功能说明：
 * 1. 使用MediaPlayer播放网络音频
 * 2. SeekBar显示和控制进度
 * 3. 播放/暂停/停止控制
 *
 * 知识点：
 * - MediaPlayer 状态机
 * - prepareAsync异步准备
 * - onPreparedListener
 * - SeekBar联动
 * - Handler定时更新进度
 */
public class MusicPlayerActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private Button btnPlay, btnPause, btnStop;
    private SeekBar seekBar;
    private TextView tvStatus;
    private Handler handler = new Handler();
    private boolean isPlaying = false;

    private final Runnable updateSeekBar = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                seekBar.setProgress(mediaPlayer.getCurrentPosition());
                handler.postDelayed(this, 500);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_player);

        btnPlay = findViewById(R.id.btn_play);
        btnPause = findViewById(R.id.btn_pause);
        btnStop = findViewById(R.id.btn_stop);
        seekBar = findViewById(R.id.seek_bar);
        tvStatus = findViewById(R.id.tv_music_status);

        // 初始化MediaPlayer
        mediaPlayer = new MediaPlayer();

        btnPlay.setOnClickListener(v -> playMusic());
        btnPause.setOnClickListener(v -> pauseMusic());
        btnStop.setOnClickListener(v -> stopMusic());

        // SeekBar拖动
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void playMusic() {
        try {
            // 使用网络音频资源（实际使用时替换为有效URL）
            String url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3";

            mediaPlayer.reset();
            mediaPlayer.setDataSource(url);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                isPlaying = true;
                seekBar.setMax(mp.getDuration());
                handler.post(updateSeekBar);
                tvStatus.setText("▶️ 播放中...");
            });

            tvStatus.setText("⏳ 缓冲中...");
        } catch (IOException e) {
            tvStatus.setText("❌ 播放失败：" + e.getMessage());
        }
    }

    private void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
            tvStatus.setText("⏸️ 已暂停");
            btnPause.setText("继续");
        } else if (mediaPlayer != null && !isPlaying) {
            mediaPlayer.start();
            isPlaying = true;
            tvStatus.setText("▶️ 播放中...");
            handler.post(updateSeekBar);
            btnPause.setText("暂停");
        }
    }

    private void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            isPlaying = false;
            seekBar.setProgress(0);
            tvStatus.setText("⏹️ 已停止");
            handler.removeCallbacks(updateSeekBar);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateSeekBar);
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
