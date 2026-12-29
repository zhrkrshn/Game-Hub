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
		return "Play against a human, a Greedy bot or an Evaluator bot.";
	}

	@Override
	public Window launch() {
		return new ChessGUI();
	}
}
