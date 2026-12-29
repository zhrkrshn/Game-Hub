package gamehub;

import java.util.List;

import gamehub.games.chess.ChessGame;
import gamehub.games.othello.OthelloGame;

/**
 * The games the Game Hub offers, in the order the launcher lists them.
 */
public final class GameRegistry {

	private static final List<Game> GAMES = List.of(
			new OthelloGame(),
			new ChessGame());

	private GameRegistry() {
	}

	/** @return every available game, unmodifiable */
	public static List<Game> all() {
		return GAMES;
	}
}
