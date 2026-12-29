package gamehub;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/**
 * The Game Hub launcher: lists every game in {@link GameRegistry} and opens the
 * one the user picks. Run main to start the service.
 */
public class GameHub extends JFrame {

	private final JList<Game> gameList = new JList<>(GameRegistry.all().toArray(new Game[0]));
	private final JButton playButton = new JButton("Play");

	public GameHub() {
		super("Game Hub");

		JLabel title = new JLabel("Choose a game");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

		gameList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		gameList.setCellRenderer(new GameCellRenderer());
		gameList.setSelectedIndex(0);
		gameList.addListSelectionListener(e -> playButton.setEnabled(gameList.getSelectedValue() != null));
		gameList.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					launchSelected();
				}
			}
		});

		playButton.addActionListener(e -> launchSelected());
		getRootPane().setDefaultButton(playButton);
		playButton.setEnabled(gameList.getSelectedValue() != null);

		JPanel buttons = new JPanel(new BorderLayout());
		buttons.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
		buttons.add(playButton, BorderLayout.EAST);

		JPanel content = new JPanel(new BorderLayout());
		content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		content.add(title, BorderLayout.NORTH);
		content.add(new JScrollPane(gameList), BorderLayout.CENTER);
		content.add(buttons, BorderLayout.SOUTH);
		setContentPane(content);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setPreferredSize(new Dimension(420, 320));
		pack();
		setLocationRelativeTo(null);
	}

	private void launchSelected() {
		Game game = gameList.getSelectedValue();
		if (game == null) {
			return;
		}
		try {
			Window window = game.launch();
			if (window instanceof JFrame) {
				// Closing a game must not shut down the hub.
				((JFrame) window).setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			}
			window.setLocationRelativeTo(this);
			window.setVisible(true);
		} catch (RuntimeException ex) {
			JOptionPane.showMessageDialog(this, "Could not start " + game.getName() + ":\n" + ex,
					"Game Hub", JOptionPane.ERROR_MESSAGE);
		}
	}

	/** Shows each game as its name in bold with its description underneath. */
	private static class GameCellRenderer extends DefaultListCellRenderer {
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
				boolean focused) {
			super.getListCellRendererComponent(list, "", index, selected, focused);
			Game game = (Game) value;

			JLabel name = new JLabel(game.getName());
			name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
			JLabel description = new JLabel(game.getDescription());

			JPanel cell = new JPanel();
			cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
			cell.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
			cell.setOpaque(true);
			cell.setBackground(getBackground());
			name.setForeground(getForeground());
			description.setForeground(getForeground());
			cell.add(name);
			cell.add(description);
			return cell;
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored) {
				// fall back to the default look and feel
			}
			new GameHub().setVisible(true);
		});
	}
}
