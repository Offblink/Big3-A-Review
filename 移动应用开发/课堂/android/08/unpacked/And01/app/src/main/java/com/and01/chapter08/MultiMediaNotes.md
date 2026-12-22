# 教学知识点：多媒体播放（MusicPlayerActivity）

---

## 一、Android 多媒体能力概览

```
Android 多媒体
├── 音频播放      → MediaPlayer / ExoPlayer
├── 视频播放      → MediaPlayer + SurfaceView / TextureView
├── 录音          → MediaRecorder / AudioRecord
├── 摄像头拍照     → Camera / CameraX
├── 图片选择      → Intent(ACTION_PICK) / PhotoPicker
└── 铃声/通知音    → RingtoneManager
```

本项目聚焦：**音频播放**（MusicPlayerActivity）

---

## 二、MediaPlayer —— Android 音频播放器

### 2.1 MediaPlayer 状态机

MediaPlayer 内部有严格的状态转换规则，在**错误的状态下调用方法会抛异常**。

```
                  ┌────────────┐
                  │  IDLE      │  ← new MediaPlayer() 或 reset()
                  └─────┬──────┘
                        │ setDataSource()
                        ▼
                  ┌────────────┐
                  │  INITIALIZED│
                  └─────┬──────┘
                        │ prepare() 或 prepareAsync()
                        ▼
                  ┌────────────┐
           ┌─────▶│ PREPARED   │◀────┐
           │      └─────┬──────┘     │
           │            │ start()    │
           │            ▼            │
           │      ┌────────────┐     │
           │      │  STARTED   │─────┤ pause()
           │      └─────┬──────┘     │
           │            │            │
           │            │ seekTo()   │
           │            ▼            │
           │      ┌────────────┐     │
           │      │  PAUSED    │─────┘
           │      └─────┬──────┘
           │            │ complete/stop()
           │            ▼
           │      ┌────────────┐
           │      │ PLAYBACK   │
           │      │ COMPLETED  │
           │      └─────┬──────┘
           │            │ stop()
           │            ▼
           │      ┌────────────┐
           │      │  STOPPED   │
           │      └─────┬──────┘
           │            │ prepare()
           │            ▼
           └────────────┘
                  ┌────────────┐
                  │  END       │  ← release() 后
                  └────────────┘
```

### 2.2 生命周期方法速查

| 方法 | 作用 | 必须在什么状态调用 |
|---|---|---|
| `new MediaPlayer()` | 创建实例 | 无 |
| `setDataSource()` | 设置音频源 | IDLE |
| `prepare()` | 同步准备（阻塞） | INITIALIZED |
| `prepareAsync()` | 异步准备 | INITIALIZED |
| `start()` | 开始播放 | PREPARED / PAUSED / PLAYBACK_COMPLETED |
| `pause()` | 暂停 | STARTED |
| `stop()` | 停止 | STARTED / PAUSED / PLAYBACK_COMPLETED |
| `seekTo(position)` | 跳转到指定位置 | STARTED / PAUSED |
| `getDuration()` | 获取总时长 | PREPARED |
| `getCurrentPosition()` | 获取当前位置 | STARTED / PAUSED |
| `isPlaying()` | 是否正在播放 | 任意 |
| `reset()` | 重置到 IDLE | 任意（不包括 END） |
| `release()` | 释放资源 | 任意（包括 END） |

---

## 三、MusicPlayerActivity 完整流程

### 3.1 初始化流程

```
MusicPlayerActivity.onCreate()
      │
      ▼
// 方式 1：从 raw 资源加载
mediaPlayer = MediaPlayer.create(this, R.raw.sample_music);
// 内部自动完成：setDataSource() + prepare()

// 方式 2：手动初始化流程
mediaPlayer = new MediaPlayer();
mediaPlayer.setDataSource("https://example.com/music.mp3");
mediaPlayer.prepareAsync();   // 网络音频用异步
mediaPlayer.setOnPreparedListener(mp -> mp.start());

// 设置回调
mediaPlayer.setOnCompletionListener(mp -> {
    // 播放完成
});
mediaPlayer.setOnErrorListener((mp, what, extra) -> {
    // 出错了
    return true;
});
```

### 3.2 播放/暂停切换

```java
// MusicPlayerActivity.java:60-68
btnPlayPause.setOnClickListener(v -> {
    if (mediaPlayer.isPlaying()) {
        mediaPlayer.pause();
        btnPlayPause.setText("▶ 播放");
    } else {
        mediaPlayer.start();
        btnPlayPause.setText("⏸ 暂停");
    }
});
```

### 3.3 进度条更新

```java
// MusicPlayerActivity.java:95-107
// 启动定时器更新进度条
handler = new Handler(Looper.getMainLooper());
updateRunnable = new Runnable() {
    @Override
    public void run() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            int current = mediaPlayer.getCurrentPosition();
            int total = mediaPlayer.getDuration();
            seekBar.setMax(total);
            seekBar.setProgress(current);
        }
        handler.postDelayed(this, 500);  // 每 500ms 更新一次
    }
};
handler.post(updateRunnable);
```

### 3.4 拖动进度条跳转

```java
// MusicPlayerActivity.java:79-86
seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
    @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser && mediaPlayer != null) {
            mediaPlayer.seekTo(progress);
        }
    }
    // onStartTrackingTouch / onStopTrackingTouch ...
});
```

### 3.5 资源释放 —— onDestroy

```java
// MusicPlayerActivity.java:115-125
@Override
protected void onDestroy() {
    super.onDestroy();

    if (handler != null && updateRunnable != null) {
        handler.removeCallbacks(updateRunnable);   // 停止定时器
    }

    if (mediaPlayer != null) {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }
        mediaPlayer.release();   // 释放硬件资源（必须！）
        mediaPlayer = null;
    }
}
```

### 为什么必须 release()？

MediaPlayer 会占用系统**硬件解码器**等有限资源。不 release 会导致：
- 系统资源泄漏
- 再次创建 MediaPlayer 失败
- 播放其他音频出现问题

---

## 四、音频来源对比

| 来源 | 代码 | 是否需要 prepare |
|---|---|---|
| **raw 资源**（res/raw/） | `MediaPlayer.create(this, R.raw.xxx)` | 自动完成 |
| **本地文件路径** | `mp.setDataSource("/sdcard/music.mp3")` | 需要 |
| **网络 URL** | `mp.setDataSource("https://...")` | 需要 prepareAsync |
| **Content URI** | `mp.setDataSource(context, contentUri)` | 需要 |

---

## 五、核心回调接口

| 回调 | 触发时机 | 典型用途 |
|---|---|---|
| `setOnPreparedListener` | prepare 完成 | 开始播放（异步时必须） |
| `setOnCompletionListener` | 播放到结尾 | 自动播放下一首 |
| `setOnErrorListener` | 播放出错 | 提示用户、释放资源 |
| `setOnSeekCompleteListener` | seekTo 完成 | 恢复显示 loading |
| `setOnInfoListener` | 状态信息（缓冲等） | 显示 loading |

### 示例：异步准备 + 错误处理

```java
MediaPlayer mp = new MediaPlayer();
mp.setOnPreparedListener(m -> m.start());   // 准备好自动开始
mp.setOnCompletionListener(m -> playNext()); // 播完播下一首
mp.setOnErrorListener((m, what, extra) -> {
    Toast.makeText(this, "播放出错", Toast.LENGTH_SHORT).show();
    m.release();
    return true;   // 返回 true 表示已处理，不再触发 onCompletion
});
mp.setDataSource(url);
mp.prepareAsync();   // 异步准备，不会阻塞主线程
```

---

## 六、完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│                  MusicPlayerActivity 完整流程                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  Activity 创建                                                          │
│       │                                                                 │
│       ▼                                                                 │
│  MediaPlayer.create(raw)  ← 自动完成 setDataSource + prepare          │
│       │                                                                 │
│       ▼                                                                 │
│  Handler 启动定时任务 → 每 500ms 更新 SeekBar 进度                     │
│       │                                                                 │
│       │  用户点击 ▶ 播放                                                │
│       ▼                                                                 │
│  mediaPlayer.start()                                                    │
│       │                                                                 │
│       ├─ Handler 定时：getCurrentPosition → seekBar.setProgress()      │
│       │                                                                 │
│       │  用户拖动 SeekBar                                               │
│       ▼                                                                 │
│  mediaPlayer.seekTo(progress)                                           │
│       │                                                                 │
│       │  用户点击 ⏸ 暂停                                                │
│       ▼                                                                 │
│  mediaPlayer.pause()                                                    │
│       │                                                                 │
│       │  用户点击 ▶ 继续                                                │
│       ▼                                                                 │
│  mediaPlayer.start()                                                    │
│       │                                                                 │
│       │  播放到结尾                                                     │
│       ▼                                                                 │
│  onCompletion 触发 → 可选自动重播                                       │
│       │                                                                 │
│  Activity 销毁                                                          │
│       │                                                                 │
│       ▼                                                                 │
│  handler.removeCallbacks(updateRunnable)                                │
│  mediaPlayer.stop()                                                     │
│  mediaPlayer.release()                                                  │
│  mediaPlayer = null                                                     │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 七、音频焦点

当有电话来或其他 App 要播放音频时，需要主动让出音频焦点。

```java
// 请求焦点
AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
int result = am.requestAudioFocus(
    focusChangeListener,
    AudioManager.STREAM_MUSIC,     // 音乐流
    AudioManager.AUDIOFOCUS_GAIN);  // 请求长期焦点

if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
    // 获得焦点，可以播放了
}
```

---

## 八、核心要点速查表

| 要点 | 说明 |
|---|---|
| MediaPlayer 状态机 | 错误状态调方法会崩，先看文档 |
| raw 资源用 create() | 自动 prepare，最省心 |
| 网络音频用 prepareAsync() | 不能在主线程阻塞 |
| release() 必须调 | 释放硬件解码器 |
| Handler 定时更新进度 | 每 300~500ms 刷新一次 |
| SeekBar seekTo 跳转 | 拖动时手动 setProgress |
| isPlaying 判断状态 | 判断是播放还是暂停 |
| onCompletion 播完回调 | 自动下一首逻辑写这里 |
| 记得处理错误 | setOnErrorListener 防止直接崩 |
| 音频焦点（进阶） | 优雅处理电话、通知打断 |

---

## 九、chapter08 所有文件一览

| 文件 | 主题 |
|---|---|
| MusicPlayerActivity.java | MediaPlayer 音频播放 + SeekBar + Handler |
| MultiMediaNotes.md | 本文档 |