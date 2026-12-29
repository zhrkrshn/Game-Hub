package gamehub;

import java.awt.Window;

/**
 * A game that the Game Hub can launch.
 *
 * To add a new game, implement this interface and register the implementation
 * in {@link GameRegistry}.
 */
public interface Game {

	/** @return the name shown in the launcher, e.g. "Othello" */
	String getName();

	/** @return a one-line description shown in the launcher */
	String getDescription();

	/**
	 * Open a new, independent session of this game. Called on the Swing event
	 * dispatch thread.
	 *
	 * @return the window the game runs in. Closing it must end only this game
	 *         session, not the launcher.
	 */
	Window launch();
}
