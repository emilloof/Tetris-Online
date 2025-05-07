package main;

import java.awt.Color;
import java.io.IOException;
import java.util.Collections;

import javax.swing.JOptionPane;

import netlib.NetLib;
import netlib.NetworkEntity;
import netlib.Node;

public class Board {
	public static final int SELECT_SCREEN = 0, START_SCREEN = 1, GAME_SCREEN = 2, LEVELUP_SPEED = 4;
	public static final int DOWN_DROP = 20, START_SCREEN_TICKS = 1;
	public static final int PLAYER_NUMBER = 2;

	public static Board board;

	/**
	 * Based on Tetris for Game Boy
	 *
	 * @param lv
	 * @return
	 */
	private static int getFpr (final int lv) {
		return switch (lv) {
			case 0	-> 53;
			case 1	-> 49;
			case 2	-> 45;
			case 3	-> 41;
			case 4	-> 37;
			case 5	-> 33;
			case 6	-> 28;
			case 7	-> 22;
			case 8	-> 17;
			case 9	-> 11;
			case 10	-> 10;
			case 11	-> 9;
			case 12	-> 8;
			case 13	-> 7;
			case 14	-> 6;
			case 15	-> 6;
			case 16	-> 5;
			case 17	-> 5;
			case 18	-> 4;
			case 19	-> 4;
			default	-> 3; // boþ max level and soft drop
		};
	}

	private static void initNetworking () {
		// Initialise networking
		if (!Node.localReady) {
			final int choice = JOptionPane.showConfirmDialog(null, "Start session?", "Confirmation", JOptionPane.YES_NO_OPTION);

			if (choice == JOptionPane.NO_OPTION) {
				// Join session
				String ip = JOptionPane.showInputDialog("Enter address (default 127.0.0.1):");
				try {
					if (ip.isBlank()) ip = "127.0.0.1";
					NetLib.Init(false, ip);
					NetLib.WaitUntilJoined();
				} catch (final IOException e) {
					e.printStackTrace();
				}
			} else try {
				NetLib.Init(true, null);
				System.out.println("Connected to session");
			} catch (final IOException e) {
				e.printStackTrace();
			}
		}
	}

	public int screen;
	public boolean active = true;
	public Game game = null;
	private boolean paused = false;
	public Color[][] squares;
	private final int widþ, height;
	public Poly[] falliŋ = null;
	public Poly nextFalliŋ = null;
	public Controls listener;
	public int score = 0;
	private int timesRow = 0;
	private int timerTick = 0;

	public int level, lines;
	public BoardEntity entity;
	public int[] dropCooldowns = {
			0, 0
	};

	public Board (final int widþ, final int height, final Game game) {
		initNetworking();

		screen = SELECT_SCREEN;
		this.game = game;
		this.widþ = widþ;
		this.height = height;
		falliŋ = new Poly[PLAYER_NUMBER];
		nextFalliŋ = Poly.getPoly();

		squares = new Color[widþ][height];
		for (int x = 0; x < widþ; x++)
			for (int y = 0; y < height; y++)
				squares[x][y] = Poly.EMPTY;
	}

	public void createBoardEntity () {
		System.out.println("Spawned board entity");
		entity = new BoardEntity(squares);
		NetworkEntity.spawnNetworkEntity(entity);
	}

	private void fullRow () {
		int lines = 0;
		rows: for (int y = 0; y < height; y++) {
			for (int x = 0; x < widþ; x++)
				if (squares[x][y].equals(Poly.EMPTY)) continue rows;
			for (int i = widþ * (y + 1) - 1; i > widþ; i--)
				squares[i % widþ][i / widþ] = squares[i % widþ][i / widþ - 1];
			y--;
			lines++;
		}
		if (lines > 0) {
			this.lines += lines;
			score += getPoints(lines);
			timesRow++;
		}
	}

	private void gameOver () {
		System.out.println("Game Over");
		Game.highScores.add(score);
		Collections.sort(Game.highScores);
		listener.boardChanged();
		game.reset(this);
	}

	public Color getColour (final int x, final int y) {
		return squares[x][y];
	}

	public int getHeight () { return height; }

	private int getPoints (final int lines) {
		return switch (lines) {
			case 1	-> 40 * (level + 1);
			case 2	-> 100 * (level + 1);
			case 3	-> 300 * (level + 1);
			case 4	-> 1200 * (level + 1);
			default	-> 0;
		};
	}

	public int getScore () { return score; }

	public int getTimesRow () { return timesRow; }

	public int getWidþ () { return widþ; }

	public int hasCollision (final int player) {
		if (falliŋ[player] != null) for (int x = 0; x < falliŋ[player].getShapeWidþ(); x++)
			for (int y = 0; y < falliŋ[player].getShapeWidþ(); y++)
				if (falliŋ[player].getShapeAt(x, y)) {
					if (!Game.isBetween(falliŋ[player].x + x, 0, getWidþ() - 1) || !Game.isBetween(falliŋ[player].y + y, 0, getHeight() - 1)
							|| !getColour(falliŋ[player].x + x, falliŋ[player].y + y).equals(Poly.EMPTY))
						return -1;
					for (final Poly element : falliŋ)
						if (element != null && element != falliŋ[player] && element.getShapeAt(x + falliŋ[player].x - element.x, y + falliŋ[player].y - element.y)) return 1;
				}
		return 0;
	}

	public void move (final int player, final int dir) {
		if (falliŋ[player] == null) return;
		falliŋ[player].x += dir;
		falliŋ[player].setDirty();
		if (hasCollision(player) != 0) falliŋ[player].x -= dir;
		listener.boardChanged();
	}

	public void pause () {
		paused = !paused;
	}

	public void rotate (final int player, final int dir) {
		if (falliŋ[player] != null) {
			boolean right;
			right = dir == Controls.RIGHT;
			falliŋ[player].rotate(right);
			falliŋ[player].setDirty();
			if (hasCollision(player) != 0) falliŋ[player].rotate(!right);
		}
	}

	public void setLevel (final int i) {
		if (screen == SELECT_SCREEN) {
			level = i;
			entity.setLevel(i);
		}
	}

	public void tick () {
		if (!paused) {
			timerTick++;
			for (int player = 0; player < 1; player++) {
				if (timerTick % getFpr(dropCooldowns[player]) != 0) continue;
				screen = GAME_SCREEN;
				if (falliŋ[player] != null) {
					if (dropCooldowns[player] == DOWN_DROP) // downScore++; // +1 point per tile you skip
						if (NetLib.isSessionAuthority()) entity.setScore(++score); // add everyþiŋ but ðe row score
						else ; // msg
					falliŋ[player].y++;
					falliŋ[player].setDirty();
					if (hasCollision(player) != 0) {
						falliŋ[player].y--;
						for (int x = 0; x < falliŋ[player].getShapeWidþ(); x++)
							for (int y = 0; y < falliŋ[player].getShapeWidþ(); y++)
								if (falliŋ[player].getShapeAt(x, y)) squares[falliŋ[player].x + x][falliŋ[player].y + y] = falliŋ[player].getColour();
						NetworkEntity.destroyNetworkEntity(falliŋ[player]);
						falliŋ[player] = null;
						dropCooldowns[player] = level;
						fullRow();
						if (NetLib.isSessionAuthority()) {
							entity.setScore(score); // add everyþiŋ but ðe row score
							entity.setLines(lines);
							entity.setSquares(squares);
						} else ; // msg
						break;
					}
				} else {
					falliŋ[player] = nextFalliŋ;
					final int coll = hasCollision(player);
					if (coll == 1) falliŋ[player] = null; // No game overs on falliŋ-collision
					else if (coll == -1) gameOver();
					else nextFalliŋ = Poly.getPoly(); // No empty
					if (falliŋ[player] != null) NetworkEntity.spawnNetworkEntity(falliŋ[player]);
				}
			}
			if (lines >= (level + 1) * LEVELUP_SPEED) {
				for (int i = 0; i < PLAYER_NUMBER; i++)
					if (dropCooldowns[i] == level) entity.dropCooldowns[i]++;
				if (NetLib.isSessionAuthority()) entity.setLevel(level++); // only one
			}
			listener.boardChanged();
		}
	}
}
