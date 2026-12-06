package com.linche0419.gomoku;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BoardPanel extends JPanel {

	public static final int BOARD_SIZE = 15;   // 15 路棋盘
	public static final int CELL_SIZE = 40;    // 每格 40 像素
	public static final int MARGIN = 30;       // 棋盘四周留白

	// 棋盘状态：0 = 空，1 = 黑棋，2 = 白棋
	private final int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
	private final List<int[]> moveHistory = new ArrayList<>(); // 落子历史（悔棋用）
	private final GreedyAI ai = new GreedyAI(2); // AI 执白棋

	private int currentPlayer = 1;    // 人机模式：1 = 玩家黑棋
	private boolean gameOver = false; // 游戏是否结束
	private boolean pvpMode = false;  // false = 人机对战，true = 双人对战
	private Consumer<String> statusListener; // 状态栏回调

	public BoardPanel() {
		int size = (BOARD_SIZE - 1) * CELL_SIZE + MARGIN * 2;
		setPreferredSize(new Dimension(size, size));
		setBackground(new Color(230, 180, 110)); // 木色背景

		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				placePiece(e.getX(), e.getY());
			}
		});
	}

	/** 设置状态栏回调（由 Main 传入 JLabel 的 setText 方法） */
	public void setStatusListener(Consumer<String> listener) {
		this.statusListener = listener;
		updateStatus(currentTurnText());
	}

	/** 切换对战模式并重新开始：true = 双人对战，false = 人机对战 */
	public void setPvpMode(boolean pvp) {
		this.pvpMode = pvp;
		reset();
	}

	/** 更新底部状态栏 */
	private void updateStatus(String text) {
		if (statusListener != null) {
			statusListener.accept(text);
		}
	}

	/** 当前回合的提示文字 */
	private String currentTurnText() {
		if (pvpMode) {
			return (currentPlayer == 1) ? "轮到黑棋" : "轮到白棋";
		}
		return "轮到你了（黑棋）";
	}

	/** 重新开始：清空棋盘和历史 */
	public void reset() {
		for (int row = 0; row < BOARD_SIZE; row++) {
			for (int col = 0; col < BOARD_SIZE; col++) {
				board[row][col] = 0;
			}
		}
		moveHistory.clear();
		currentPlayer = 1;
		gameOver = false;
		updateStatus(currentTurnText());
		repaint();
	}

	/** 悔棋 */
	public void undo() {
		if (moveHistory.isEmpty()) {
			return;
		}

		if (pvpMode) {
			// 双人模式：只撤销上一步，并轮到被撤销棋子的那一方
			int[] move = moveHistory.remove(moveHistory.size() - 1);
			int piece = board[move[0]][move[1]];
			board[move[0]][move[1]] = 0;
			currentPlayer = piece;
		} else {
			// 人机模式：撤销玩家和 AI 各一步
			int steps = Math.min(2, moveHistory.size());
			for (int i = 0; i < steps; i++) {
				int[] move = moveHistory.remove(moveHistory.size() - 1);
				board[move[0]][move[1]] = 0;
			}
			currentPlayer = 1;
		}

		gameOver = false;
		updateStatus(currentTurnText());
		repaint();
	}

	/** 玩家点击落子 */
	private void placePiece(int mouseX, int mouseY) {
		if (gameOver) {
			return;
		}
		// 人机模式只允许玩家（黑棋）落子；双人模式双方都能落子
		if (!pvpMode && currentPlayer != 1) {
			return;
		}

		// 判断点击是否在棋盘范围内
		int start = MARGIN - CELL_SIZE / 2;
		int end = MARGIN + (BOARD_SIZE - 1) * CELL_SIZE + CELL_SIZE / 2;
		if (mouseX < start || mouseX > end || mouseY < start || mouseY > end) {
			return;
		}

		// 把鼠标像素坐标换算成最近的交叉点（行列）
		int col = Math.round((mouseX - MARGIN) / (float) CELL_SIZE);
		int row = Math.round((mouseY - MARGIN) / (float) CELL_SIZE);

		// 该位置已经有棋子，不能重复落子
		if (board[row][col] != 0) {
			return;
		}

		// 当前落子方
		int piece = currentPlayer;
		board[row][col] = piece;
		moveHistory.add(new int[] { row, col });

		// 音效：双人模式双方都播放；人机模式只播放玩家的落子
		if (pvpMode || piece == 1) {
			SoundPlayer.play("res/sounds/place.wav");
		}

		// 判断是否五连获胜
		if (WinChecker.checkWin(board, row, col, piece)) {
			gameOver = true;
			repaint();
			String winner = (piece == 1) ? "黑棋" : "白棋";
			updateStatus(winner + "获胜！");
			SoundPlayer.play(piece == 1
					? "res/sounds/black_win.wav"
					: "res/sounds/white_win.wav");
			JOptionPane.showMessageDialog(this, winner + "获胜！");
			return;
		}

		// 判断是否平局
		if (isBoardFull()) {
			gameOver = true;
			repaint();
			updateStatus("平局！");
			JOptionPane.showMessageDialog(this, "平局！");
			return;
		}

		if (pvpMode) {
			// 双人模式：换另一方继续
			currentPlayer = (currentPlayer == 1) ? 2 : 1;
			updateStatus(currentTurnText());
			repaint();
		} else {
			// 人机模式：轮到 AI（延迟 800ms）
			currentPlayer = 2;
			updateStatus("AI 思考中…");
			repaint();

			Timer timer = new Timer(800, e -> aiMove());
			timer.setRepeats(false);
			timer.start();
		}
	}

	/** AI 落子（仅人机模式使用） */
	private void aiMove() {
		// 如果游戏已结束，或期间玩家悔棋/重开了，就取消这次 AI 落子
		if (gameOver || currentPlayer != 2) {
			return;
		}

		int[] move = ai.chooseMove(board);
		if (move == null) {
			gameOver = true;
			repaint();
			updateStatus("平局！");
			JOptionPane.showMessageDialog(this, "平局！");
			return;
		}

		// AI 落白棋
		board[move[0]][move[1]] = 2;
		moveHistory.add(new int[] { move[0], move[1] });

		// 判断 AI 是否获胜
		if (WinChecker.checkWin(board, move[0], move[1], 2)) {
			gameOver = true;
			repaint();
			updateStatus("白棋（AI）获胜！");
			SoundPlayer.play("res/sounds/white_win.wav");
			JOptionPane.showMessageDialog(this, "白棋（AI）获胜！");
			return;
		}

		if (isBoardFull()) {
			gameOver = true;
			repaint();
			updateStatus("平局！");
			JOptionPane.showMessageDialog(this, "平局！");
			return;
		}

		// 轮回到玩家
		currentPlayer = 1;
		updateStatus("轮到你了（黑棋）");
		repaint();
	}

	/** 棋盘是否已经下满 */
	private boolean isBoardFull() {
		for (int[] row : board) {
			for (int cell : row) {
				if (cell == 0) {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);

		// 1. 画棋盘线
		g2.setColor(Color.BLACK);
		int end = MARGIN + (BOARD_SIZE - 1) * CELL_SIZE;
		for (int i = 0; i < BOARD_SIZE; i++) {
			int pos = MARGIN + i * CELL_SIZE;
			g2.drawLine(MARGIN, pos, end, pos); // 横线
			g2.drawLine(pos, MARGIN, pos, end); // 竖线
		}

		// 2. 画星位
		int[] stars = {3, 7, 11};
		for (int row : stars) {
			for (int col : stars) {
				int x = MARGIN + col * CELL_SIZE;
				int y = MARGIN + row * CELL_SIZE;
				g2.fillOval(x - 4, y - 4, 8, 8);
			}
		}

		// 3. 画棋子（径向渐变，立体质感）
		int radius = (int) (CELL_SIZE * 0.4); // 棋子半径 = 16
		for (int row = 0; row < BOARD_SIZE; row++) {
			for (int col = 0; col < BOARD_SIZE; col++) {
				int piece = board[row][col];
				if (piece == 0) {
					continue;
				}
				int x = MARGIN + col * CELL_SIZE;
				int y = MARGIN + row * CELL_SIZE;

				// 高光点位于棋子左上方，营造受光效果
				Point2D center = new Point2D.Float(
						x - radius * 0.35f, y - radius * 0.35f);

				if (piece == 1) {
					// 黑棋：深灰高光 → 纯黑边缘
					g2.setPaint(new RadialGradientPaint(
							center, radius * 1.3f,
							new float[] { 0f, 1f },
							new Color[] { new Color(120, 120, 120), new Color(10, 10, 10) }));
					g2.fillOval(x - radius, y - radius, radius * 2, radius * 2);
				} else {
					// 白棋：白色高光 → 浅灰边缘
					g2.setPaint(new RadialGradientPaint(
							center, radius * 1.3f,
							new float[] { 0f, 1f },
							new Color[] { Color.WHITE, new Color(190, 190, 190) }));
					g2.fillOval(x - radius, y - radius, radius * 2, radius * 2);
					g2.setColor(new Color(130, 130, 130));
					g2.drawOval(x - radius, y - radius, radius * 2, radius * 2);
				}
			}
		}
	}
}
