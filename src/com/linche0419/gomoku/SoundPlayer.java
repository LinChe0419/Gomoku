package com.linche0419.gomoku;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.File;

/**
 * 简易音效播放工具。
 * 注意：Java 标准库原生只支持 WAV / AIFF / AU，不支持 MP3。
 */
public class SoundPlayer {

	/** 播放指定路径的 WAV 音效；文件不存在或格式不对时只打印提示，不影响游戏 */
	public static void play(String path) {
		File file = new File(path);
		if (!file.exists()) {
			return; // 没有音效文件就安静跳过
		}

		// 放到单独线程播放，避免加载音效时卡住界面
		new Thread(() -> {
			try {
				AudioInputStream audio = AudioSystem.getAudioInputStream(file);
				Clip clip = AudioSystem.getClip();
				clip.open(audio);
				// 播放结束后自动释放资源
				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						clip.close();
					}
				});
				clip.start();
			} catch (Exception e) {
				System.err.println("音效播放失败: " + path + " -> " + e.getMessage());
			}
		}).start();
	}
}
