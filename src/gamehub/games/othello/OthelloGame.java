package gamehub.games.othello;

import java.awt.Window;

import gamehub.Game;

/**
 * Registers Othello with the Game Hub. Launching it opens the existing
 * {@link OthelloGUI}.
 */
public class OthelloGame implements Game {

	@Override
	public String getName() {
		return "Othello";
	}

	@Override
	public String getDescription() {
		return "Play against a human, a Random bot or a Greedy bot.";
	}

	@Override
	public Window launch() {
		return new OthelloGUI();
	}
}
