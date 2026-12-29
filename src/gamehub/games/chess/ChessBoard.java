package gamehub.games.chess;

import java.util.ArrayList;
import java.util.List;

/**
 * An 8x8 chess position. Pieces are KQRBNP for WHITE and kqrbnp for BLACK.
 * Row 0 is rank 8 and column 0 is file a. Besides the pieces, the board keeps
 * castling rights, the en passant square and the halfmove clock.
 */
public class ChessBoard {
	public static final int DIMENSION = 8;
	public static final char EMPTY = '.';
	public static final char WHITE = 'W', BLACK = 'B';

	private static final int[][] KNIGHT = { { -2, -1 }, { -2, 1 }, { -1, -2 }, { -1, 2 }, { 1, -2 }, { 1, 2 },
			{ 2, -1 }, { 2, 1 } };
	private static final int[][] KING = { { -1, -1 }, { -1, 0 }, { -1, 1 }, { 0, -1 }, { 0, 1 }, { 1, -1 }, { 1, 0 },
			{ 1, 1 } };
	private static final int[][] ROOK = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
	private static final int[][] BISHOP = { { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };
	private static final char[] PROMOTIONS = { 'Q', 'R', 'B', 'N' };

	private char[][] board = new char[DIMENSION][DIMENSION];
	private boolean whiteKingside, whiteQueenside, blackKingside, blackQueenside;
	private int epRow = -1, epCol = -1;
	private int halfmoveClock = 0;

	/**
	 * Create a board in the standard starting position.
	 */
	public ChessBoard() {
		String back = "RNBQKBNR";
		for (int col = 0; col < DIMENSION; col++) {
			board[0][col] = Character.toLowerCase(back.charAt(col));
			board[1][col] = 'p';
			for (int row = 2; row < 6; row++) {
				board[row][col] = EMPTY;
			}
			board[6][col] = 'P';
			board[7][col] = back.charAt(col);
		}
		whiteKingside = whiteQueenside = blackKingside = blackQueenside = true;
	}

	/**
	 * Create a board from the piece placement, side and castling fields of a FEN
	 * string, plus the optional en passant and halfmove fields.
	 */
	public static ChessBoard fromFen(String fen) {
		String[] f = fen.trim().split("\\s+");
		ChessBoard b = new ChessBoard();
		String[] rows = f[0].split("/");
		for (int row = 0; row < DIMENSION; row++) {
			int col = 0;
			for (char ch : rows[row].toCharArray()) {
				if (Character.isDigit(ch)) {
					for (int i = 0; i < ch - '0'; i++) {
						b.board[row][col++] = EMPTY;
					}
				} else {
					b.board[row][col++] = ch;
				}
			}
		}
		String castling = f.length > 2 ? f[2] : "-";
		b.whiteKingside = castling.contains("K");
		b.whiteQueenside = castling.contains("Q");
		b.blackKingside = castling.contains("k");
		b.blackQueenside = castling.contains("q");
		if (f.length > 3 && !f[3].equals("-")) {
			b.epCol = f[3].charAt(0) - 'a';
			b.epRow = 8 - (f[3].charAt(1) - '0');
		}
		if (f.length > 4) {
			b.halfmoveClock = Integer.parseInt(f[4]);
		}
		return b;
	}

	public static char otherSide(char side) {
		return side == WHITE ? BLACK : side == BLACK ? WHITE : EMPTY;
	}

	/**
	 * @return WHITE, BLACK or EMPTY depending on who owns piece
	 */
	public static char sideOf(char piece) {
		if (piece == EMPTY) {
			return EMPTY;
		}
		return Character.isUpperCase(piece) ? WHITE : BLACK;
	}

	public static boolean validCoordinate(int row, int col) {
		return 0 <= row && row < DIMENSION && 0 <= col && col < DIMENSION;
	}

	/**
	 * @return the piece at (row, col), EMPTY if there is none or the position is
	 *         invalid
	 */
	public char get(int row, int col) {
		return validCoordinate(row, col) ? board[row][col] : EMPTY;
	}

	public int getHalfmoveClock() {
		return halfmoveClock;
	}

	public ChessBoard copy() {
		ChessBoard b = new ChessBoard();
		for (int row = 0; row < DIMENSION; row++) {
			b.board[row] = board[row].clone();
		}
		b.whiteKingside = whiteKingside;
		b.whiteQueenside = whiteQueenside;
		b.blackKingside = blackKingside;
		b.blackQueenside = blackQueenside;
		b.epRow = epRow;
		b.epCol = epCol;
		b.halfmoveClock = halfmoveClock;
		return b;
	}

	/**
	 * @return every legal move for side in this position
	 */
	public List<Move> legalMoves(char side) {
		List<Move> moves = new ArrayList<>();
		for (int row = 0; row < DIMENSION; row++) {
			for (int col = 0; col < DIMENSION; col++) {
				if (sideOf(board[row][col]) == side) {
					addPseudoLegalMoves(row, col, moves);
				}
			}
		}
		moves.removeIf(m -> {
			ChessBoard b = copy();
			b.apply(m);
			return b.inCheck(side);
		});
		return moves;
	}

	private void addPseudoLegalMoves(int row, int col, List<Move> moves) {
		char piece = board[row][col];
		char side = sideOf(piece);
		switch (Character.toUpperCase(piece)) {
		case 'P':
			addPawnMoves(row, col, side, moves);
			break;
		case 'N':
			addSteps(row, col, side, KNIGHT, moves);
			break;
		case 'K':
			addSteps(row, col, side, KING, moves);
			addCastling(row, col, side, moves);
			break;
		case 'R':
			addSlides(row, col, side, ROOK, moves);
			break;
		case 'B':
			addSlides(row, col, side, BISHOP, moves);
			break;
		case 'Q':
			addSlides(row, col, side, ROOK, moves);
			addSlides(row, col, side, BISHOP, moves);
			break;
		}
	}

	private void addPawnMoves(int row, int col, char side, List<Move> moves) {
		int dir = side == WHITE ? -1 : 1;
		int startRow = side == WHITE ? 6 : 1;
		int r = row + dir;
		if (!validCoordinate(r, col)) {
			return;
		}
		if (board[r][col] == EMPTY) {
			addPawnMove(row, col, r, col, moves);
			if (row == startRow && board[r + dir][col] == EMPTY) {
				moves.add(new Move(row, col, r + dir, col));
			}
		}
		for (int c = col - 1; c <= col + 1; c += 2) {
			if (!validCoordinate(r, c)) {
				continue;
			}
			if (sideOf(board[r][c]) == otherSide(side) || (r == epRow && c == epCol)) {
				addPawnMove(row, col, r, c, moves);
			}
		}
	}

	private void addPawnMove(int row, int col, int toRow, int toCol, List<Move> moves) {
		if (toRow == 0 || toRow == DIMENSION - 1) {
			for (char p : PROMOTIONS) {
				moves.add(new Move(row, col, toRow, toCol, p));
			}
		} else {
			moves.add(new Move(row, col, toRow, toCol));
		}
	}

	private void addSteps(int row, int col, char side, int[][] steps, List<Move> moves) {
		for (int[] d : steps) {
			int r = row + d[0], c = col + d[1];
			if (validCoordinate(r, c) && sideOf(board[r][c]) != side) {
				moves.add(new Move(row, col, r, c));
			}
		}
	}

	private void addSlides(int row, int col, char side, int[][] dirs, List<Move> moves) {
		for (int[] d : dirs) {
			int r = row + d[0], c = col + d[1];
			while (validCoordinate(r, c)) {
				char owner = sideOf(board[r][c]);
				if (owner != side) {
					moves.add(new Move(row, col, r, c));
				}
				if (owner != EMPTY) {
					break;
				}
				r += d[0];
				c += d[1];
			}
		}
	}

	private void addCastling(int row, int col, char side, List<Move> moves) {
		int home = side == WHITE ? 7 : 0;
		if (row != home || col != 4 || inCheck(side)) {
			return;
		}
		char enemy = otherSide(side);
		boolean kingside = side == WHITE ? whiteKingside : blackKingside;
		boolean queenside = side == WHITE ? whiteQueenside : blackQueenside;
		if (kingside && board[home][5] == EMPTY && board[home][6] == EMPTY && !isAttacked(home, 5, enemy)) {
			moves.add(new Move(home, 4, home, 6));
		}
		if (queenside && board[home][3] == EMPTY && board[home][2] == EMPTY && board[home][1] == EMPTY
				&& !isAttacked(home, 3, enemy)) {
			moves.add(new Move(home, 4, home, 2));
		}
	}

	/**
	 * Make move, which must be legal, updating castling rights, the en passant
	 * square and the halfmove clock.
	 */
	public void apply(Move move) {
		int fr = move.getFromRow(), fc = move.getFromCol(), tr = move.getToRow(), tc = move.getToCol();
		char piece = board[fr][fc];
		char type = Character.toUpperCase(piece);
		boolean capture = board[tr][tc] != EMPTY;

		if (type == 'P' && tc != fc && board[tr][tc] == EMPTY) { // en passant
			board[fr][tc] = EMPTY;
			capture = true;
		}
		if (type == 'K' && Math.abs(tc - fc) == 2) { // castling: move the rook too
			int rookFrom = tc > fc ? 7 : 0, rookTo = tc > fc ? 5 : 3;
			board[fr][rookTo] = board[fr][rookFrom];
			board[fr][rookFrom] = EMPTY;
		}
		if (move.getPromotion() != EMPTY) {
			piece = sideOf(piece) == WHITE ? Character.toUpperCase(move.getPromotion())
					: Character.toLowerCase(move.getPromotion());
		}
		board[tr][tc] = piece;
		board[fr][fc] = EMPTY;

		epRow = epCol = -1;
		if (type == 'P' && Math.abs(tr - fr) == 2) {
			epRow = (fr + tr) / 2;
			epCol = fc;
		}
		updateCastlingRights(fr, fc);
		updateCastlingRights(tr, tc);
		halfmoveClock = (type == 'P' || capture) ? 0 : halfmoveClock + 1;
	}

	private void updateCastlingRights(int row, int col) {
		if (row == 7 && (col == 4 || col == 7)) {
			whiteKingside = false;
		}
		if (row == 7 && (col == 4 || col == 0)) {
			whiteQueenside = false;
		}
		if (row == 0 && (col == 4 || col == 7)) {
			blackKingside = false;
		}
		if (row == 0 && (col == 4 || col == 0)) {
			blackQueenside = false;
		}
	}

	/**
	 * @return whether any piece of side attacks (row, col)
	 */
	public boolean isAttacked(int row, int col, char side) {
		boolean white = side == WHITE;
		int pawnRow = white ? row + 1 : row - 1;
		if (get(pawnRow, col - 1) == (white ? 'P' : 'p') || get(pawnRow, col + 1) == (white ? 'P' : 'p')) {
			return true;
		}
		for (int[] d : KNIGHT) {
			if (get(row + d[0], col + d[1]) == (white ? 'N' : 'n')) {
				return true;
			}
		}
		for (int[] d : KING) {
			if (get(row + d[0], col + d[1]) == (white ? 'K' : 'k')) {
				return true;
			}
		}
		return slidingAttack(row, col, ROOK, white ? "RQ" : "rq") || slidingAttack(row, col, BISHOP, white ? "BQ" : "bq");
	}

	private boolean slidingAttack(int row, int col, int[][] dirs, String attackers) {
		for (int[] d : dirs) {
			int r = row + d[0], c = col + d[1];
			while (validCoordinate(r, c)) {
				if (board[r][c] != EMPTY) {
					if (attackers.indexOf(board[r][c]) >= 0) {
						return true;
					}
					break;
				}
				r += d[0];
				c += d[1];
			}
		}
		return false;
	}

	/**
	 * @return {row, col} of side's king, or null if it has none
	 */
	public int[] findKing(char side) {
		char king = side == WHITE ? 'K' : 'k';
		for (int row = 0; row < DIMENSION; row++) {
			for (int col = 0; col < DIMENSION; col++) {
				if (board[row][col] == king) {
					return new int[] { row, col };
				}
			}
		}
		return null;
	}

	public boolean inCheck(char side) {
		int[] k = findKing(side);
		return k != null && isAttacked(k[0], k[1], otherSide(side));
	}

	/**
	 * @return whether neither side has enough material to checkmate
	 */
	public boolean insufficientMaterial() {
		int minors = 0, lightBishops = 0, darkBishops = 0;
		for (int row = 0; row < DIMENSION; row++) {
			for (int col = 0; col < DIMENSION; col++) {
				char type = Character.toUpperCase(board[row][col]);
				if (type == 'P' || type == 'R' || type == 'Q') {
					return false;
				}
				if (type == 'N' || type == 'B') {
					minors++;
				}
				if (type == 'B') {
					if ((row + col) % 2 == 0) {
						lightBishops++;
					} else {
						darkBishops++;
					}
				}
			}
		}
		return minors <= 1 || lightBishops == minors || darkBishops == minors;
	}

	/**
	 * @return a key identifying the position for side to move, used to detect
	 *         repetition
	 */
	public String positionKey(char side) {
		StringBuilder s = new StringBuilder();
		for (char[] row : board) {
			s.append(row);
		}
		s.append(side).append(whiteKingside ? 'K' : '-').append(whiteQueenside ? 'Q' : '-')
				.append(blackKingside ? 'k' : '-').append(blackQueenside ? 'q' : '-');
		boolean epCapturable = epRow >= 0 && legalMoves(side).stream().anyMatch(m -> m.getToRow() == epRow
				&& m.getToCol() == epCol && Character.toUpperCase(board[m.getFromRow()][m.getFromCol()]) == 'P');
		if (epCapturable) {
			s.append(Move.square(epRow, epCol));
		}
		return s.toString();
	}

	/**
	 * @return a string representation of the board, with ranks and files
	 */
	public String toString() {
		StringBuilder s = new StringBuilder();
		for (int row = 0; row < DIMENSION; row++) {
			s.append(8 - row).append(' ');
			for (int col = 0; col < DIMENSION; col++) {
				s.append(board[row][col]).append(' ');
			}
			s.append('\n');
		}
		s.append("  a b c d e f g h\n");
		return s.toString();
	}
}
