package com.linche0419.gomoku;

public class WinChecker {

	// 四个方向：横、竖、主对角线、副对角线
	private static final int[][] DIRECTIONS = {
			{0, 1},   // 水平 →
			{1, 0},   // 垂直 ↓
			{1, 1},   // 主对角线 ↘
			{1, -1}   // 副对角线 ↙
	};

	/** 判断在 (row, col) 落下 piece 后是否形成五连 */
	public static boolean checkWin(int[][] board, int row, int col, int piece) {
		for (int[] dir : DIRECTIONS) {
			int count = 1; // 当前这颗棋子
			count += countDirection(board, row, col, dir[0], dir[1], piece);
			count += countDirection(board, row, col, -dir[0], -dir[1], piece);
			if (count >= 5) {
				return true;
			}
		}
		return false;
	}

	/** 从 (row, col) 沿 (dRow, dCol) 方向统计连续同色棋子 */
	private static int countDirection(int[][] board, int row, int col,
			int dRow, int dCol, int piece) {
		int count = 0;
		int r = row + dRow;
		int c = col + dCol;
		while (r >= 0 && r < board.length
				&& c >= 0 && c < board[0].length
				&& board[r][c] == piece) {
			count++;
			r += dRow;
			c += dCol;
		}
		return count;
	}
}