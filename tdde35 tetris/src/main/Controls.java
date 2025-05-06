package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

public class Controls extends JComponent {
	private class MoveAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private final int player;
		private final int move;

		private MoveAction (final int player, final int dir) {
			this.player = player;
			move = dir;
		}

		@Override
		public void actionPerformed (final ActionEvent e) {
			if (board.dropCooldowns == null) return;
			switch (move) {
				case LEFT:
				case RIGHT:
					board.move(player, move);
					break;
				case DOWN:
					board.dropCooldowns[player] = Board.DOWN_DROP;
					break;
				case NO_DOWN:
					board.dropCooldowns[player] = board.level;
					break;
				default:
					break;
			}
		}
	}

	private class RotateAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private final int player;
		private final int dir;

		private RotateAction (final int player, final int dir) {
			this.player = player;
			this.dir = dir;
		}

		@Override
		public void actionPerformed (final ActionEvent e) {
			board.rotate(player, dir);
		}
	}

	private class SystemAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private final String action;

		private SystemAction (final String action) {
			this.action = action;
		}

		@Override
		public void actionPerformed (final ActionEvent e) {
			if ("pause".equals(action)) board.pause();
			else board.setLevel(action.charAt(0) - '0');
		}
	}

	private static final long serialVersionUID = 1L;
	public static final int LEFT = -1, RIGHT = 1, DOWN = 20, NO_DOWN = -20;
	private final static int SQUARE_SIZE = 30;
	private final Board board;
//	private final ImageIcon startIcon = new ImageIcon(ClassLoader.getSystemResource("tetris.gif"));

	public Controls () {
		board = Board.board;
		board.listener = this;
		final InputMap in = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "1left");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "1right");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0, false), "1rleft");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, false), "1down");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, true), "1reldown");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, 0, false), "1rleft");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_X, 0, false), "1rright");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0, false), "1rleft");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0, false), "1rright");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD4, 0, false), "2left");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD6, 0, false), "2right");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD5, 0, false), "2down");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD5, 0, true), "2reldown");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0, false), "2down");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0, true), "2reldown");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD7, 0, false), "2rleft");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0, false), "2rleft");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD9, 0, false), "2rright");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "2down");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, true), "2reldown");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0, false), "pause");

		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, 0, false), "0");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_1, 0, false), "1");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_2, 0, false), "2");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_3, 0, false), "3");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_4, 0, false), "4");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_5, 0, false), "5");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_6, 0, false), "6");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_7, 0, false), "7");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_8, 0, false), "8");
		in.put(KeyStroke.getKeyStroke(KeyEvent.VK_9, 0, false), "9");

		final ActionMap act = getActionMap();
		act.put("1left", new MoveAction(0, LEFT));
		act.put("1right", new MoveAction(0, RIGHT));
		act.put("1down", new MoveAction(0, DOWN));
		act.put("1reldown", new MoveAction(0, NO_DOWN));
		act.put("1rleft", new RotateAction(0, LEFT));
		act.put("1rright", new RotateAction(0, RIGHT));
		act.put("2left", new MoveAction(1, LEFT));
		act.put("2right", new MoveAction(1, RIGHT));
		act.put("2down", new MoveAction(1, DOWN));
		act.put("2reldown", new MoveAction(1, NO_DOWN));
		act.put("2rleft", new RotateAction(1, LEFT));
		act.put("2rright", new RotateAction(1, RIGHT));
		act.put("pause", new SystemAction("pause"));
		act.put("0", new SystemAction("0"));
		act.put("1", new SystemAction("1"));
		act.put("2", new SystemAction("2"));
		act.put("3", new SystemAction("3"));
		act.put("4", new SystemAction("4"));
		act.put("5", new SystemAction("5"));
		act.put("6", new SystemAction("6"));
		act.put("7", new SystemAction("7"));
		act.put("8", new SystemAction("8"));
		act.put("9", new SystemAction("9"));
	}

	public void boardChanged () {
		repaint();
	}

	private void drawSquares (final Graphics2D g) {
		Game.drawSquares(board, g, SQUARE_SIZE);
	}

	@Override
	public Dimension getPreferredSize () { return new Dimension(600, 700); }

	@Override
	protected void paintComponent (final Graphics g) {
		super.paintComponent(g);
		final Graphics2D g2d = (Graphics2D) g;
		g2d.setColor(Color.BLACK);
		g2d.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 20));
		if (board.screen != Board.GAME_SCREEN) {
			g2d.drawString("PRESS NUMBER KEY TO SELECT LEVEL", 4 * SQUARE_SIZE, 4 * SQUARE_SIZE);
			for (int i = Game.highScores.size() - 1; i > -1; i--)
				g2d.drawString(Game.highScores.size() - i + ": " + Game.highScores.get(i), 4 * SQUARE_SIZE, 7 * SQUARE_SIZE + SQUARE_SIZE * (Game.highScores.size() - i));
		} else {
			final int nextToBoard = board.getWidþ() * SQUARE_SIZE;
			g2d.drawString(board.getScore() + "", nextToBoard, SQUARE_SIZE);
			g2d.drawString("Next:", nextToBoard, SQUARE_SIZE * 4);
			drawSquares(g2d);
			for (int player = 0; player < 1; player++) {
				g2d.setColor(board.nextFalliŋ.getColour());
				for (int x = 0; x < board.nextFalliŋ.getShapeWidþ(); x++)
					for (int y = 0; y < board.nextFalliŋ.getShapeWidþ(); y++)
						if (board.nextFalliŋ.getShapeAt(x, y))
							g.fillRect((x + board.getWidþ() + 1) * SQUARE_SIZE, (y + 5 + player * 5) * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
			}
			g2d.setColor(Color.BLACK);
			g2d.drawString("Lines: " + board.lines, nextToBoard, SQUARE_SIZE * (Board.PLAYER_NUMBER * 5 + 5));
			g2d.drawString("Level: " + board.level, nextToBoard, SQUARE_SIZE * (Board.PLAYER_NUMBER * 5 + 7));
			g2d.drawString("Level up in: " + ((board.level + 1) * Board.LEVELUP_SPEED - board.lines), nextToBoard, SQUARE_SIZE * (Board.PLAYER_NUMBER * 5 + 9));
		}
	}
}
