package gamehub.games.chess;

/**
 * Static evaluation of a chess position: material plus piece-square tables
 * (from Tomasz Michniewski's Simplified Evaluation Function). Scores are in
 * centipawns from WHITE's point of view.
 */
public class Evaluation {

	// Tables are written from WHITE's side, row 0 = rank 8.
	private static final int[][] PAWN = {
			{ 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 50, 50, 50, 50, 50, 50, 50, 50 },
			{ 10, 10, 20, 30, 30, 20, 10, 10 },
			{ 5, 5, 10, 25, 25, 10, 5, 5 },
			{ 0, 0, 0, 20, 20, 0, 0, 0 },
			{ 5, -5, -10, 0, 0, -10, -5, 5 },
			{ 5, 10, 10, -20, -20, 10, 10, 5 },
			{ 0, 0, 0, 0, 0, 0, 0, 0 } };
	private static final int[][] KNIGHT = {
			{ -50, -40, -30, -30, -30, -30, -40, -50 },
			{ -40, -20, 0, 0, 0, 0, -20, -40 },
			{ -30, 0, 10, 15, 15, 10, 0, -30 },
			{ -30, 5, 15, 20, 20, 15, 5, -30 },
			{ -30, 0, 15, 20, 20, 15, 0, -30 },
			{ -30, 5, 10, 15, 15, 10, 5, -30 },
			{ -40, -20, 0, 5, 5, 0, -20, -40 },
			{ -50, -40, -30, -30, -30, -30, -40, -50 } };
	private static final int[][] BISHOP = {
			{ -20, -10, -10, -10, -10, -10, -10, -20 },
			{ -10, 0, 0, 0, 0, 0, 0, -10 },
			{ -10, 0, 5, 10, 10, 5, 0, -10 },
			{ -10, 5, 5, 10, 10, 5, 5, -10 },
			{ -10, 0, 10, 10, 10, 10, 0, -10 },
			{ -10, 10, 10, 10, 10, 10, 10, -10 },
			{ -10, 5, 0, 0, 0, 0, 5, -10 },
			{ -20, -10, -10, -10, -10, -10, -10, -20 } };
	private static final int[][] ROOK = {
			{ 0, 0, 0, 0, 0, 0, 0, 0 },
			{ 5, 10, 10, 10, 10, 10, 10, 5 },
			{ -5, 0, 0, 0, 0, 0, 0, -5 },
			{ -5, 0, 0, 0, 0, 0, 0, -5 },
			{ -5, 0, 0, 0, 0, 0, 0, -5 },
			{ -5, 0, 0, 0, 0, 0, 0, -5 },
			{ -5, 0, 0, 0, 0, 0, 0, -5 },
			{ 0, 0, 0, 5, 5, 0, 0, 0 } };
	private static final int[][] QUEEN = {
			{ -20, -10, -10, -5, -5, -10, -10, -20 },
			{ -10, 0, 0, 0, 0, 0, 0, -10 },
			{ -10, 0, 5, 5, 5, 5, 0, -10 },
			{ -5, 0, 5, 5, 5, 5, 0, -5 },
			{ 0, 0, 5, 5, 5, 5, 0, -5 },
			{ -10, 5, 5, 5, 5, 5, 0, -10 },
			{ -10, 0, 5, 0, 0, 0, 0, -10 },
			{ -20, -10, -10, -5, -5, -10, -10, -20 } };
	private static final int[][] KING = {
			{ -30, -40, -40, -50, -50, -40, -40, -30 },
			{ -30, -40, -40, -50, -50, -40, -40, -30 },
			{ -30, -40, -40, -50, -50, -40, -40, -30 },
			{ -30, -40, -40, -50, -50, -40, -40, -30 },
			{ -20, -30, -30, -40, -40, -30, -30, -20 },
			{ -10, -20, -20, -20, -20, -20, -20, -10 },
			{ 20, 20, 0, 0, 0, 0, 20, 20 },
			{ 20, 30, 10, 0, 0, 10, 30, 20 } };
	private static final int[][] KING_ENDGAME = {
			{ -50, -40, -30, -20, -20, -30, -40, -50 },
			{ -30, -20, -10, 0, 0, -10, -20, -30 },
			{ -30, -10, 20, 30, 30, 20, -10, -30 },
			{ -30, -10, 30, 40, 40, 30, -10, -30 },
			{ -30, -10, 30, 40, 40, 30, -10, -30 },
			{ -30, -10, 20, 30, 30, 20, -10, -30 },
			{ -30, -30, 0, 0, 0, 0, -30, -30 },
			{ -50, -30, -30, -30, -30, -30, -30, -50 } };

	/**
	 * @return the value of piece in centipawns, ignoring its side
	 */
	public static int value(char piece) {
		switch (Character.toUpperCase(piece)) {
		case 'P':
			return 100;
		case 'N':
			return 320;
		case 'B':
			return 330;
		case 'R':
			return 500;
		case 'Q':
			return 900;
		default:
			return 0;
		}
	}

	/**
	 * @return WHITE's material minus BLACK's, in centipawns
	 */
	public static int material(ChessBoard board) {
		int score = 0;
		for (int row = 0; row < ChessBoard.DIMENSION; row++) {
			for (int col = 0; col < ChessBoard.DIMENSION; col++) {
				char piece = board.get(row, col);
				score += ChessBoard.sideOf(piece) == ChessBoard.WHITE ? value(piece) : -value(piece);
			}
		}
		return score;
	}

	/**
	 * @return the heuristic score of board, positive when WHITE is better
	 */
	public static int evaluate(ChessBoard board) {
		boolean endgame = isEndgame(board);
		int score = 0;
		for (int row = 0; row < ChessBoard.DIMENSION; row++) {
			for (int col = 0; col < ChessBoard.DIMENSION; col++) {
				char piece = board.get(row, col);
				if (piece == ChessBoard.EMPTY) {
					continue;
				}
				boolean white = ChessBoard.sideOf(piece) == ChessBoard.WHITE;
				int r = white ? row : ChessBoard.DIMENSION - 1 - row;
				int s = value(piece) + table(piece, endgame)[r][col];
				score += white ? s : -s;
			}
		}
		return score;
	}

	private static int[][] table(char piece, boolean endgame) {
		switch (Character.toUpperCase(piece)) {
		case 'P':
			return PAWN;
		case 'N':
			return KNIGHT;
		case 'B':
			return BISHOP;
		case 'R':
			return ROOK;
		case 'Q':
			return QUEEN;
		default:
			return endgame ? KING_ENDGAME : KING;
		}
	}

	/**
	 * The endgame starts once there are no queens, or each side with a queen has
	 * at most one minor piece besides it.
	 */
	private static boolean isEndgame(ChessBoard board) {
		int[] queens = new int[2], others = new int[2];
		for (int row = 0; row < ChessBoard.DIMENSION; row++) {
			for (int col = 0; col < ChessBoard.DIMENSION; col++) {
				char piece = board.get(row, col);
				int side = ChessBoard.sideOf(piece) == ChessBoard.WHITE ? 0 : 1;
				char type = Character.toUpperCase(piece);
				if (type == 'Q') {
					queens[side]++;
				} else if (type == 'R') {
					others[side] += 2;
				} else if (type == 'N' || type == 'B') {
					others[side]++;
				}
			}
		}
		for (int side = 0; side < 2; side++) {
			if (queens[side] > 0 && (queens[side] > 1 || others[side] > 1)) {
				return false;
			}
		}
		return true;
	}
}
