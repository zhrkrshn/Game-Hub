package gamehub.games.chess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * PlayerEvaluator searches every line up to DEPTH moves ahead with minimax
 * (alpha-beta pruning) and scores the positions it reaches with Evaluation.
 */
public class PlayerEvaluator {
	public static final int DEPTH = 3;
	private static final int MATE = 1_000_000;

	private Chess chess;
	private char side;

	public PlayerEvaluator(Chess chess, char side) {
		this.chess = chess;
		this.side = side;
	}

	public Move getMove() {
		List<Move> moves = new ArrayList<>(chess.getLegalMoves());
		Collections.shuffle(moves); // vary play between equally good moves
		ChessBoard board = chess.copyBoard();
		order(board, moves);

		Move best = null;
		int alpha = -MATE - 1;
		for (Move m : moves) {
			Chess next = chess.copy();
			next.move(m);
			int score;
			if (next.getStatus() == Chess.Status.CHECKMATE) {
				score = MATE;
			} else if (next.isGameOver()) {
				score = 0; // a draw, including by repetition
			} else {
				score = -search(next.copyBoard(), ChessBoard.otherSide(side), DEPTH - 1, -MATE - 1, -alpha, 1);
			}
			if (score > alpha) {
				alpha = score;
				best = m;
			}
		}
		return best;
	}

	/**
	 * @return the score of board for side to move, searching depth more moves
	 */
	private int search(ChessBoard board, char toMove, int depth, int alpha, int beta, int ply) {
		if (depth == 0) {
			if (board.inCheck(toMove) && board.legalMoves(toMove).isEmpty()) {
				return -MATE + ply;
			}
			int score = Evaluation.evaluate(board);
			return toMove == ChessBoard.WHITE ? score : -score;
		}
		List<Move> moves = board.legalMoves(toMove);
		if (moves.isEmpty()) {
			return board.inCheck(toMove) ? -MATE + ply : 0; // prefer quicker mates
		}
		order(board, moves);
		for (Move m : moves) {
			ChessBoard next = board.copy();
			next.apply(m);
			int score = -search(next, ChessBoard.otherSide(toMove), depth - 1, -beta, -alpha, ply + 1);
			if (score >= beta) {
				return beta;
			}
			alpha = Math.max(alpha, score);
		}
		return alpha;
	}

	/**
	 * Try promotions and captures of valuable pieces by cheap ones first, which
	 * lets alpha-beta prune more.
	 */
	private static void order(ChessBoard board, List<Move> moves) {
		moves.sort(Comparator.comparingInt(m -> {
			char captured = board.get(m.getToRow(), m.getToCol());
			int key = Evaluation.value(m.getPromotion());
			if (captured != ChessBoard.EMPTY) {
				key += 10 * Evaluation.value(captured) - Evaluation.value(board.get(m.getFromRow(), m.getFromCol()));
			}
			return -key;
		}));
	}
}
