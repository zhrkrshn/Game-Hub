package gamehub.games.chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * PlayerGreedy makes the move that leaves it the most material afterwards,
 * taking a checkmate if it has one. Ties are broken at random.
 */
public class PlayerGreedy {

	private Chess chess;
	private char side;
	private Random rand = new Random();

	public PlayerGreedy(Chess chess, char side) {
		this.chess = chess;
		this.side = side;
	}

	public Move getMove() {
		List<Move> best = new ArrayList<>();
		int bestScore = Integer.MIN_VALUE;
		for (Move m : chess.getLegalMoves()) {
			Chess next = chess.copy();
			next.move(m);
			int score;
			if (next.getStatus() == Chess.Status.CHECKMATE) {
				score = Integer.MAX_VALUE;
			} else {
				int material = Evaluation.material(next.copyBoard());
				score = side == ChessBoard.WHITE ? material : -material;
			}
			if (score > bestScore) {
				bestScore = score;
				best.clear();
			}
			if (score == bestScore) {
				best.add(m);
			}
		}
		return best.isEmpty() ? null : best.get(rand.nextInt(best.size()));
	}
}
