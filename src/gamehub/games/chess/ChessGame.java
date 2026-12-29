package gamehub.games.chess;

import java.awt.Window;

import gamehub.Game;

/**
 * Registers chess with the Game Hub. Launching it opens a {@link ChessGUI}.
 */
public class ChessGame implements Game {

	@Override
	public String getName() {
		return "Chess";
	}

	@Override
	public String getDescription() {
		return "Standard chess for two players.";
	}

	@Override
	public Window launch() {
		return new ChessGUI();
	}
}
