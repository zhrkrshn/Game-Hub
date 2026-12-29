# Game Hub
A small service for launching different games from one place. Pick a game in
the launcher and it opens in its own window. Closing a game leaves the launcher
running.

Games available:
- **Othello**: play against another human, a Greedy bot or a Random bot, with a GUI.

## Running
Requires Java 11 or newer. From the repository root:

```bash
javac -d out $(find src -name '*.java')
```

```bash
java -cp out gamehub.GameHub
```

The original terminal controllers still work, e.g.
`java -cp out gamehub.games.othello.OthelloControllerHumanVSGreedy`.

## Project layout
```
src/gamehub/
  Game.java           the interface every game implements
  GameRegistry.java   the list of games the launcher shows
  GameHub.java        the launcher window (main entry point)
  games/othello/      the Othello game and its OthelloGame adapter
```

## Adding a game
1. Put the game's code in its own package under `src/gamehub/games/`.
2. Implement `gamehub.Game`: a name, a one-line description, and `launch()`,
   which returns the game's window.
3. Add an instance to the list in `GameRegistry`.

## Othello
The rules of Othello can be found [here](https://www.worldothello.org/about/about-othello/othello-rules/official-rules/english).

## Thanks
### Othello
I would like to thank H. Wang and B. Hardie for their contributions to the implementation of Othello.
