 package com.linche0419.gomoku;

/**
 * 评分贪心 AI：
 * 对每个空位分别计算“进攻分”和“防守分”，选择总分最高的位置落子。
 */
public class GreedyAI {

	// 四个方向：横、竖、主对角线、副对角线
	private static final int[][] DIRECTIONS = {
			{0, 1},   // 水平 →
			{1, 0},   // 垂直 ↓
			{1, 1},   // 主对角线 ↘
			{1, -1}   // 副对角线 ↙
	};

	private final int aiPiece;    // AI 的棋子（2 = 白棋）
	private final int humanPiece; // 玩家的棋子（1 = 黑棋）

	public GreedyAI(int aiPiece) {
		this.aiPiece = aiPiece;
		this.humanPiece = (aiPiece == 1) ? 2 : 1;
	}

	/** 选择一个落子位置，返回 {row, col}；棋盘已满则返回 null */
	public int[] chooseMove(int[][] board) {
		int bestScore = Integer.MIN_VALUE;
		int[] best = null;

		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				// 只考虑空位
				if (board[row][col] != 0) {
					continue;
				}

				// 进攻分：假设 AI 在这里落子，能形成多大的连子
				int attack = evaluatePoint(board, row, col, aiPiece);
				// 防守分：假设玩家在这里落子，能形成多大的连子
				int defense = evaluatePoint(board, row, col, humanPiece);

				// 进攻稍微优先，避免 AI 只会被动防守
				int score = attack * 2 + defense;

				if (score > bestScore) {
					bestScore = score;
					best = new int[] { row, col };
				}
			}
		}
		return best;
	}

	/** 假设在 (row, col) 落下 piece，评估这个位置的价值 */
	private int evaluatePoint(int[][] board, int row, int col, int piece) {
		int total = 0;
		for (int[] dir : DIRECTIONS) {
			int count = 1; // 假设 (row, col) 已经放了 piece
			count += countDirection(board, row, col, dir[0], dir[1], piece);
			count += countDirection(board, row, col, -dir[0], -dir[1], piece);
			total += scoreOf(count);
		}
		return total;
	}

	/** 从 (row, col) 沿 (dRow, dCol) 方向统计连续同色棋子 */
	private int countDirection(int[][] board, int row, int col,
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

	/** 连子数量对应的分值 */
	private int scoreOf(int count) {
		if (count >= 5) {
			return 100000; // 五连，直接获胜
		}
		switch (count) {
			case 4:  return 10000; // 四连
			case 3:  return 1000;  // 三连
			case 2:  return 100;   // 两连
			default: return 1;     // 单子
		}
	}
}
