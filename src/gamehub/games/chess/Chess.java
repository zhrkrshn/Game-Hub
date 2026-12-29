package gamehub.games.chess;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Capture a game of chess. This includes a ChessBoard, whose turn it is (WHITE
 * or BLACK) and the positions seen so far. It knows how to make a legal move,
 * and when and how the game ends: checkmate, stalemate, threefold repetition,
 * the fifty-move rule or insufficient material.
 */
public class Chess {
	public enum Status {
		IN_PROGRESS, CHECKMATE, STALEMATE, REPETITION, FIFTY_MOVES, INSUFFICIENT_MATERIAL
	}

	private ChessBoard board;
	private char whosTurn;
	private Status status = Status.IN_PROGRESS;
	private List<Move> legalMoves;
	private Map<String, Integer> positions = new HashMap<>();

	public Chess() {
		this(new ChessBoard(), ChessBoard.WHITE);
	}

	/**
	 * Start a game from the given position with side to move.
	 */
	public Chess(ChessBoard board, char side) {
		this.board = board;
		this.whosTurn = side;
		positions.put(board.positionKey(side), 1);
		update(1);
	}

	/**
	 * @return WHITE or BLACK depending on who moves next, EMPTY once the game is
	 *         over
	 */
	public char getWhosTurn() {
		return isGameOver() ? ChessBoard.EMPTY : whosTurn;
	}

	/**
	 * @return the legal moves for the side to move; empty once the game is over
	 */
	public List<Move> getLegalMoves() {
		return isGameOver() ? List.of() : List.copyOf(legalMoves);
	}

	/**
	 * Attempt to make move for the side to move. A side effect of this method is
	 * modification of whos turn and the game status.
	 * 
	 * @return whether the move was legal and was made
	 */
	public boolean move(Move move) {
		if (isGameOver() || !legalMoves.contains(move)) {
			return false;
		}
		board.apply(move);
		whosTurn = ChessBoard.otherSide(whosTurn);
		update(positions.merge(board.positionKey(whosTurn), 1, Integer::sum));
		return true;
	}

	private void update(int repetitions) {
		legalMoves = board.legalMoves(whosTurn);
		if (legalMoves.isEmpty()) {
			status = board.inCheck(whosTurn) ? Status.CHECKMATE : Status.STALEMATE;
		} else if (repetitions >= 3) {
			status = Status.REPETITION;
		} else if (board.getHalfmoveClock() >= 100) {
			status = Status.FIFTY_MOVES;
		} else if (board.insufficientMaterial()) {
			status = Status.INSUFFICIENT_MATERIAL;
		}
	}

	/**
	 * @return a copy of this game, independent of the original
	 */
	public Chess copy() {
		return new Chess(this);
	}

	private Chess(Chess other) {
		board = other.board.copy();
		whosTurn = other.whosTurn;
		status = other.status;
		legalMoves = other.legalMoves;
		positions = new HashMap<>(other.positions);
	}

	/**
	 * @return a copy of the current position
	 */
	public ChessBoard copyBoard() {
		return board.copy();
	}

	public Status getStatus() {
		return status;
	}

	public boolean isGameOver() {
		return status != Status.IN_PROGRESS;
	}

	/**
	 * @return whether the side to move is in check
	 */
	public boolean isInCheck() {
		return board.inCheck(whosTurn);
	}

	/**
	 * @return WHITE or BLACK if that side checkmated the other; EMPTY for a draw
	 *         or a game in progress
	 */
	public char getWinner() {
		return status == Status.CHECKMATE ? ChessBoard.otherSide(whosTurn) : ChessBoard.EMPTY;
	}

	/**
	 * Used by the GUI to draw the board.
	 */
	public char getPiece(int row, int col) {
		return board.get(row, col);
	}

	/**
	 * @return {row, col} of the king of the side to move
	 */
	public int[] getKingOfSideToMove() {
		return board.findKing(whosTurn);
	}

	public String getBoardString() {
		return board.toString();
	}

	/**
	 * Run this to play a completely random game.
	 */
	public static void main(String[] args) {
		Random rand = new Random();
		Chess chess = new Chess();
		System.out.println(chess.getBoardString());
		while (!chess.isGameOver()) {
			List<Move> moves = chess.getLegalMoves();
			Move m = moves.get(rand.nextInt(moves.size()));
			chess.move(m);
			System.out.println("makes move " + m);
			System.out.println(chess.getBoardString());
		}
		System.out.println(chess.getStatus() + ", winner: " + chess.getWinner());
	}
}
