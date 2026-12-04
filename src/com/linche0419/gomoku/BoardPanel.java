package com.linche0419.gomoku;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class BoardPanel extends JPanel {

	public static final int BOARD_SIZE = 15;   // 15 路棋盘
	public static final int CELL_SIZE = 40;    // 每格 40 像素
	public static final int MARGIN = 30;       // 棋盘四周留白

	public BoardPanel() {
		int size = (BOARD_SIZE - 1) * CELL_SIZE + MARGIN * 2;
		setPreferredSize(new Dimension(size, size));
		setBackground(new Color(230, 180, 110)); // 木色背景
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON); // 抗锯齿

		// 1. 画 15×15 棋盘线
		g2.setColor(Color.BLACK);
		int end = MARGIN + (BOARD_SIZE - 1) * CELL_SIZE;
		for (int i = 0; i < BOARD_SIZE; i++) {
			int pos = MARGIN + i * CELL_SIZE;
			g2.drawLine(MARGIN, pos, end, pos); // 横线
			g2.drawLine(pos, MARGIN, pos, end); // 竖线
		}

		// 2. 画 9 个星位（天元 + 四角星）
		int[] stars = {3, 7, 11};
		for (int row : stars) {
			for (int col : stars) {
				int x = MARGIN + col * CELL_SIZE;
				int y = MARGIN + row * CELL_SIZE;
				g2.fillOval(x - 4, y - 4, 8, 8);
			}
		}
	}
}