package com.linche0419.gomoku;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Main {

	public static void main(String[] args) {
		JFrame frame = new JFrame("五子棋 - Gomoku");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(false);
		frame.setLayout(new BorderLayout());

		BoardPanel boardPanel = new BoardPanel();

		// 底部状态栏：显示当前轮到谁
		JLabel statusLabel = new JLabel("轮到你了（黑棋）", SwingConstants.CENTER);
		statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
		statusLabel.setBorder(new EmptyBorder(8, 0, 8, 0));
		boardPanel.setStatusListener(statusLabel::setText);

		// 彩蛋：双人模式下双击底部状态栏，进入奶龙模式
		statusLabel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					boardPanel.enterNailongMode();
				}
			}
		});

		JMenuBar menuBar = new JMenuBar();

		// ---------- 游戏菜单 ----------
		JMenu gameMenu = createMenu("游戏 ▼");

		JMenuItem restartItem = new JMenuItem("重新开始");
		restartItem.addActionListener(e -> boardPanel.reset());

		JMenuItem undoItem = new JMenuItem("悔棋");
		undoItem.addActionListener(e -> boardPanel.undo());

		JMenuItem exitItem = new JMenuItem("退出");
		
		exitItem.addActionListener(e -> System.exit(0));
		JMenuItem aboutItem = new JMenuItem("关于");
		aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
				frame,
				"五子棋 Gomoku\n"
				+ "作者：LinChe0419\n"
				+ "2026 学年度第二学期 Java 程序设计期末项目",
				"关于",
				JOptionPane.INFORMATION_MESSAGE));
		gameMenu.add(restartItem);
		gameMenu.add(undoItem);
		gameMenu.addSeparator();
		gameMenu.add(aboutItem);
		gameMenu.addSeparator();
		gameMenu.add(exitItem);

		// ---------- 模式菜单 ----------
		JMenu modeMenu = createMenu("模式 ▼");

		JRadioButtonMenuItem pveItem = new JRadioButtonMenuItem("人机对战", true);
		JRadioButtonMenuItem pvpItem = new JRadioButtonMenuItem("双人对战");

		ButtonGroup modeGroup = new ButtonGroup();
		modeGroup.add(pveItem);
		modeGroup.add(pvpItem);

		pveItem.addActionListener(e -> boardPanel.setPvpMode(false));
		pvpItem.addActionListener(e -> boardPanel.setPvpMode(true));

		modeMenu.add(pveItem);
		modeMenu.add(pvpItem);

		menuBar.add(gameMenu);
		menuBar.add(modeMenu);
		frame.setJMenuBar(menuBar);

		frame.add(boardPanel, BorderLayout.CENTER);
		frame.add(statusLabel, BorderLayout.SOUTH);

		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	/** 创建统一样式的菜单按钮（带边框，更醒目） */
	private static JMenu createMenu(String text) {
		JMenu menu = new JMenu(text);
		menu.setFont(new Font("微软雅黑", Font.BOLD, 14));
		menu.setOpaque(true);
		menu.setBackground(new Color(245, 245, 245));
		menu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(100, 100, 100), 1),
				BorderFactory.createEmptyBorder(3, 10, 3, 10)));
		return menu;
	}

}
