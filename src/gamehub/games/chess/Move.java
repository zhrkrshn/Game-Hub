package gamehub.games.chess;

/**
 * A move from (fromRow, fromCol) to (toRow, toCol). Row 0 is rank 8. For pawn
 * promotions, promotion is 'Q', 'R', 'B' or 'N'; otherwise ChessBoard.EMPTY.
 */
public class Move {
	private final int fromRow, fromCol, toRow, toCol;
	private final char promotion;

	public Move(int fromRow, int fromCol, int toRow, int toCol) {
		this(fromRow, fromCol, toRow, toCol, ChessBoard.EMPTY);
	}

	public Move(int fromRow, int fromCol, int toRow, int toCol, char promotion) {
		this.fromRow = fromRow;
		this.fromCol = fromCol;
		this.toRow = toRow;
		this.toCol = toCol;
		this.promotion = promotion;
	}

	public int getFromRow() {
		return fromRow;
	}

	public int getFromCol() {
		return fromCol;
	}

	public int getToRow() {
		return toRow;
	}

	public int getToCol() {
		return toCol;
	}

	public char getPromotion() {
		return promotion;
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Move)) {
			return false;
		}
		Move m = (Move) o;
		return fromRow == m.fromRow && fromCol == m.fromCol && toRow == m.toRow && toCol == m.toCol
				&& promotion == m.promotion;
	}

	@Override
	public int hashCode() {
		return (((fromRow * 8 + fromCol) * 8 + toRow) * 8 + toCol) * 128 + promotion;
	}

	/**
	 * @return the move in coordinate notation, e.g. e2e4 or e7e8q
	 */
	public String toString() {
		String s = square(fromRow, fromCol) + square(toRow, toCol);
		return promotion == ChessBoard.EMPTY ? s : s + Character.toLowerCase(promotion);
	}

	public static String square(int row, int col) {
		return "" + (char) ('a' + col) + (8 - row);
	}
}
