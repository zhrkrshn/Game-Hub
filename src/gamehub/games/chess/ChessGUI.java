package gamehub.games.chess;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;

/**
 * A Swing GUI for chess. Run main to play.
 *
 * Each side can be a Human, Greedy or Evaluator player. Humans click a piece to
 * select it; its legal moves are marked. Click a marked square to move there.
 */
public class ChessGUI extends JFrame {

	private static final String HUMAN = "Human";
	private static final String GREEDY = "Greedy";
	private static final String EVALUATOR = "Evaluator";
	private static final String[] PLAYER_TYPES = { HUMAN, GREEDY, EVALUATOR };
	private static final int COMPUTER_DELAY_MS = 450; // pause so you can watch computer moves

	private static final Color BACKGROUND = new Color(0x2B2B2B);
	private static final Color LIGHT = new Color(0xEEDDBB);
	private static final Color DARK = new Color(0xB58863);
	private static final Color LABEL = new Color(0xD8D8D8);
	private static final Color SELECTED = new Color(20, 120, 220, 110);
	private static final Color LAST_MOVE = new Color(240, 210, 40, 110);
	private static final Color CHECK = new Color(230, 40, 30, 150);
	private static final Color HINT = new Color(0, 0, 0, 60);
	private static final String GLYPHS = "KQRBNP";
	private static final String[] PROMOTION_NAMES = { "Queen", "Rook", "Bishop", "Knight" };

	private Chess chess = new Chess();
	private Move lastMove = null;
	private int selectedRow = -1, selectedCol = -1;
	private int generation = 0; // bumped to discard a computer move that is no longer wanted

	private final JComboBox<String> whiteChoice = new JComboBox<>(PLAYER_TYPES);
	private final JComboBox<String> blackChoice = new JComboBox<>(PLAYER_TYPES);
	private final Timer computerTimer;
	private final JCheckBox flipBox = new JCheckBox("Flip board");
	private final JLabel status = new JLabel(" ");
	private final BoardPanel boardPanel = new BoardPanel();

	public ChessGUI() {
		super("Chess");
		blackChoice.setSelectedItem(EVALUATOR);

		computerTimer = new Timer(COMPUTER_DELAY_MS, e -> startComputerMove());
		computerTimer.setRepeats(false);

		JButton newGameButton = new JButton("New game");
		newGameButton.addActionListener(e -> newGame());
		flipBox.addActionListener(e -> boardPanel.repaint());
		whiteChoice.addActionListener(e -> playersChanged());
		blackChoice.addActionListener(e -> playersChanged());

		JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
		controls.add(new JLabel("White:"));
		controls.add(whiteChoice);
		controls.add(new JLabel("Black:"));
		controls.add(blackChoice);
		controls.add(newGameButton);
		controls.add(flipBox);

		status.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
		status.setFont(status.getFont().deriveFont(Font.BOLD, 14f));

		setLayout(new BorderLayout());
		add(controls, BorderLayout.NORTH);
		add(boardPanel, BorderLayout.CENTER);
		add(status, BorderLayout.SOUTH);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		pack();
		setMinimumSize(new Dimension(480, 520));
		setLocationRelativeTo(null);
		refresh();
		scheduleNextTurn();
	}

	private void newGame() {
		chess = new Chess();
		lastMove = null;
		selectedRow = selectedCol = -1;
		refresh();
		scheduleNextTurn();
	}

	private void playersChanged() {
		selectedRow = selectedCol = -1;
		refresh();
		scheduleNextTurn();
	}

	/** Start the computer's timer if it is a computer's turn; otherwise wait for a click. */
	private void scheduleNextTurn() {
		computerTimer.stop();
		generation++;
		if (!chess.isGameOver() && !isHumanTurn()) {
			computerTimer.start();
		}
	}

	/** Find the computer's move in the background so the window stays responsive. */
	private void startComputerMove() {
		if (chess.isGameOver() || isHumanTurn()) {
			return;
		}
		int started = generation;
		Chess game = chess.copy();
		char side = game.getWhosTurn();
		String type = typeOf(side);
		refresh();
		new SwingWorker<Move, Void>() {
			@Override
			protected Move doInBackground() {
				return EVALUATOR.equals(type) ? new PlayerEvaluator(game, side).getMove()
						: new PlayerGreedy(game, side).getMove();
			}

			@Override
			protected void done() {
				if (started != generation) {
					return;
				}
				try {
					Move move = get();
					if (chess.move(move)) {
						lastMove = move;
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(ChessGUI.this, "Computer move failed: " + ex, "Chess",
							JOptionPane.ERROR_MESSAGE);
				}
				refresh();
				scheduleNextTurn();
			}
		}.execute();
	}

	private String typeOf(char side) {
		JComboBox<String> box = side == ChessBoard.WHITE ? whiteChoice : blackChoice;
		return (String) box.getSelectedItem();
	}

	private boolean isHumanTurn() {
		char turn = chess.getWhosTurn();
		return turn != ChessBoard.EMPTY && HUMAN.equals(typeOf(turn));
	}

	private void squareClicked(int row, int col) {
		if (chess.isGameOver() || !isHumanTurn()) {
			return;
		}
		List<Move> moves = movesTo(row, col);
		if (!moves.isEmpty()) {
			Move move = moves.size() == 1 ? moves.get(0) : choosePromotion(moves);
			selectedRow = selectedCol = -1;
			if (move != null && chess.move(move)) {
				lastMove = move;
				refresh();
				scheduleNextTurn();
				return;
			}
		} else if (ChessBoard.sideOf(chess.getPiece(row, col)) == chess.getWhosTurn()
				&& !(row == selectedRow && col == selectedCol)) {
			selectedRow = row;
			selectedCol = col;
		} else {
			selectedRow = selectedCol = -1;
		}
		refresh();
	}

	/**
	 * @return the legal moves from the selected square to (row, col); more than
	 *         one only for a promotion
	 */
	private List<Move> movesTo(int row, int col) {
		List<Move> moves = new ArrayList<>();
		for (Move m : chess.getLegalMoves()) {
			if (m.getFromRow() == selectedRow && m.getFromCol() == selectedCol && m.getToRow() == row
					&& m.getToCol() == col) {
				moves.add(m);
			}
		}
		return moves;
	}

	private Move choosePromotion(List<Move> moves) {
		int choice = JOptionPane.showOptionDialog(this, "Promote to:", "Promotion", JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE, null, PROMOTION_NAMES, PROMOTION_NAMES[0]);
		if (choice < 0) {
			return null;
		}
		char promotion = "QRBN".charAt(choice);
		return moves.stream().filter(m -> m.getPromotion() == promotion).findFirst().orElse(null);
	}

	private static String name(char side) {
		return side == ChessBoard.WHITE ? "White" : "Black";
	}

	private void refresh() {
		String text;
		switch (chess.getStatus()) {
		case CHECKMATE:
			text = "Checkmate! " + name(chess.getWinner()) + " wins.";
			break;
		case STALEMATE:
			text = "Draw by stalemate.";
			break;
		case REPETITION:
			text = "Draw by threefold repetition.";
			break;
		case FIFTY_MOVES:
			text = "Draw by the fifty-move rule.";
			break;
		case INSUFFICIENT_MATERIAL:
			text = "Draw by insufficient material.";
			break;
		default:
			char turn = chess.getWhosTurn();
			String check = chess.isInCheck() ? " (check)" : "";
			text = isHumanTurn() ? name(turn) + " to move" + check + "."
					: name(turn) + " (" + typeOf(turn) + ")" + check + " is thinking…";
		}
		status.setText(text);
		boardPanel.repaint();
	}

	/** Draw piece filling a square of the given size at (x, y). */
	private static void drawPiece(Graphics2D g, char piece, int x, int y, int size) {
		// The solid glyphs (U+265A..U+265F) are drawn for both sides, filled in the side's colour.
		char glyph = (char) (0x265A + GLYPHS.indexOf(Character.toUpperCase(piece)));
		Font font = PieceFont.FONT.deriveFont(size * 0.78f);
		GlyphVector gv = font.createGlyphVector(g.getFontRenderContext(), new char[] { glyph });
		Rectangle2D bounds = gv.getVisualBounds();
		double dx = x + (size - bounds.getWidth()) / 2 - bounds.getX();
		double dy = y + (size - bounds.getHeight()) / 2 - bounds.getY();
		Shape shape = AffineTransform.getTranslateInstance(dx, dy).createTransformedShape(gv.getOutline());

		boolean white = ChessBoard.sideOf(piece) == ChessBoard.WHITE;
		g.setColor(white ? new Color(0xFAFAF5) : new Color(0x1E1E1E));
		g.fill(shape);
		g.setColor(white ? new Color(0x222222) : new Color(0x9A9A9A));
		g.setStroke(new BasicStroke(Math.max(1f, size / 48f)));
		g.draw(shape);
	}

	/** A font that has the chess piece glyphs, loaded on first use. */
	private static class PieceFont {
		static final Font FONT = find();

		private static Font find() {
			List<String> installed = Arrays.asList(
					GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
			for (String name : new String[] { "Segoe UI Symbol", "Apple Symbols", "DejaVu Sans", "Noto Sans Symbols2",
					"FreeSerif" }) {
				Font f = new Font(name, Font.PLAIN, 12);
				if (installed.contains(name) && f.canDisplay('\u265A')) {
					return f;
				}
			}
			return new Font(Font.SERIF, Font.PLAIN, 12);
		}
	}

	private class BoardPanel extends JPanel {
		private static final int MARGIN = 26;
		private static final int DIM = ChessBoard.DIMENSION;

		BoardPanel() {
			int preferred = MARGIN * 2 + 66 * DIM;
			setPreferredSize(new Dimension(preferred, preferred));
			setBackground(BACKGROUND);
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {
					int c = cell();
					int col = Math.floorDiv(e.getX() - originX(), c);
					int row = Math.floorDiv(e.getY() - originY(), c);
					if (row >= 0 && row < DIM && col >= 0 && col < DIM) {
						squareClicked(boardRow(row), boardCol(col));
					}
				}
			});
		}

		private boolean flipped() {
			return flipBox.isSelected();
		}

		/** Convert between screen and board rows/columns; the same both ways. */
		private int boardRow(int screenRow) {
			return flipped() ? DIM - 1 - screenRow : screenRow;
		}

		private int boardCol(int screenCol) {
			return flipped() ? DIM - 1 - screenCol : screenCol;
		}

		private int cell() {
			return Math.max(10, (Math.min(getWidth(), getHeight()) - 2 * MARGIN) / DIM);
		}

		private int originX() {
			return (getWidth() - cell() * DIM) / 2;
		}

		private int originY() {
			return (getHeight() - cell() * DIM) / 2;
		}

		private void fillSquare(Graphics2D g, int row, int col, Color color) {
			int c = cell();
			g.setColor(color);
			g.fillRect(originX() + boardCol(col) * c, originY() + boardRow(row) * c, c, c);
		}

		@Override
		protected void paintComponent(Graphics g0) {
			super.paintComponent(g0);
			Graphics2D g = (Graphics2D) g0.create();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			int c = cell(), ox = originX(), oy = originY();

			for (int row = 0; row < DIM; row++) {
				for (int col = 0; col < DIM; col++) {
					fillSquare(g, row, col, (row + col) % 2 == 0 ? LIGHT : DARK);
				}
			}
			if (lastMove != null) {
				fillSquare(g, lastMove.getFromRow(), lastMove.getFromCol(), LAST_MOVE);
				fillSquare(g, lastMove.getToRow(), lastMove.getToCol(), LAST_MOVE);
			}
			if (selectedRow >= 0) {
				fillSquare(g, selectedRow, selectedCol, SELECTED);
			}
			if (chess.isInCheck() || chess.getStatus() == Chess.Status.CHECKMATE) {
				int[] king = chess.getKingOfSideToMove();
				fillSquare(g, king[0], king[1], CHECK);
			}

			// file letters and rank numbers
			g.setColor(LABEL);
			g.setFont(getFont().deriveFont(Font.BOLD, 12f));
			FontMetrics fm = g.getFontMetrics();
			for (int i = 0; i < DIM; i++) {
				String file = String.valueOf((char) ('a' + boardCol(i)));
				String rank = String.valueOf(DIM - boardRow(i));
				g.drawString(file, ox + i * c + c / 2 - fm.stringWidth(file) / 2, oy + DIM * c + 16);
				g.drawString(rank, ox - 10 - fm.stringWidth(rank), oy + i * c + c / 2 + fm.getAscent() / 2 - 1);
			}

			for (int row = 0; row < DIM; row++) {
				for (int col = 0; col < DIM; col++) {
					char piece = chess.getPiece(row, col);
					if (piece != ChessBoard.EMPTY) {
						drawPiece(g, piece, ox + boardCol(col) * c, oy + boardRow(row) * c, c);
					}
				}
			}

			// legal move hints: a dot on empty squares, a ring on captures
			for (Move m : chess.getLegalMoves()) {
				if (m.getFromRow() != selectedRow || m.getFromCol() != selectedCol) {
					continue;
				}
				int x = ox + boardCol(m.getToCol()) * c, y = oy + boardRow(m.getToRow()) * c;
				g.setColor(HINT);
				if (chess.getPiece(m.getToRow(), m.getToCol()) == ChessBoard.EMPTY) {
					int d = Math.max(6, c / 4);
					g.fillOval(x + (c - d) / 2, y + (c - d) / 2, d, d);
				} else {
					g.setStroke(new BasicStroke(Math.max(3f, c / 14f)));
					int pad = c / 14;
					g.drawOval(x + pad, y + pad, c - 2 * pad, c - 2 * pad);
				}
			}
			g.dispose();
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {
				// fall back to the default look and feel
			}
			new ChessGUI().setVisible(true);
		});
	}
}
