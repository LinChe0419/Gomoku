package com.linche0419.gomoku;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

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

		// 菜单栏
		JMenuBar menuBar = new JMenuBar();
		JMenu gameMenu = new JMenu("游戏 ▼");
		gameMenu.setFont(new Font("微软雅黑", Font.BOLD, 14));
		gameMenu.setOpaque(true);
		gameMenu.setBackground(new Color(245, 245, 245));
		gameMenu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(100, 100, 100), 1),
				BorderFactory.createEmptyBorder(3, 10, 3, 10)));

		JMenuItem restartItem = new JMenuItem("重新开始");
		restartItem.addActionListener(e -> boardPanel.reset());

		JMenuItem undoItem = new JMenuItem("悔棋");
		undoItem.addActionListener(e -> boardPanel.undo());

		JMenuItem exitItem = new JMenuItem("退出");
		exitItem.addActionListener(e -> System.exit(0));

		gameMenu.add(restartItem);
		gameMenu.add(undoItem);
		gameMenu.addSeparator();
		gameMenu.add(exitItem);
		menuBar.add(gameMenu);
		frame.setJMenuBar(menuBar);

		frame.add(boardPanel, BorderLayout.CENTER);
		frame.add(statusLabel, BorderLayout.SOUTH);

		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

}
