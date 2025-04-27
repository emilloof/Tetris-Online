package main;

import java.awt.Color;
import java.util.Collections;

public class Board {
	public static final int SELECT_SCREEN = 0, START_SCREEN = 1, GAME_SCREEN = 2, LEVELUP_SPEED = 4;
	public static final int DOWN_DROP = 20, START_SCREEN_TICKS = 1;
	public static final int PLAYER_NUMBER = 2;

	/**
	 * Based on Tetris for Game Boy
	 *
	 * @param lv
	 * @return
	 */
	private static int getFpr (int lv) {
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

	public int screen;

	public boolean active = true;
	public Game game = null;
	private boolean paused = false;
	private final Color[][] squares;
	private final int width, height;
	public Poly[] falliŋ = null, nextFalliŋ = null;
	public Controls listener;
	private int score = 0, timesRow = 0, timerTick = 0;
	public int level, lines;
	public int[] dropCooldowns;

	public Board (int width, int height, Game game) {
		screen = SELECT_SCREEN;
		this.game = game;
		this.width = width;
		this.height = height;
		falliŋ = new Poly[2];
		nextFalliŋ = new Poly[] {
				Poly.getPoly(0), Poly.getPoly(1)
		}; // No empty
		squares = new Color[width][height];
		for (int x = 0; x < width; x++)
			for (int y = 0; y < height; y++)
				squares[x][y] = Poly.EMPTY;
	}

	private void fullRow () {
		int lines = 0;
		rows: for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++)
				if (squares[x][y] == Poly.EMPTY) continue rows;
			for (int i = width * (y + 1) - 1; i > width; i--)
				squares[i % width][i / width] = squares[i % width][i / width - 1];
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

	public Color getColour (int x, int y) {
		return squares[x][y];
	}

	public int getHeight () { return height; }

	private int getPoints (int lines) {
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

	public int getWidþ () { return width; }

	public int hasCollision (int player) {
		if (falliŋ[player] != null) for (int x = 0; x < falliŋ[player].getShapeWidþ(); x++)
			for (int y = 0; y < falliŋ[player].getShapeWidþ(); y++)
				if (falliŋ[player].getShapeAt(x, y)) {
					if (!Game.isBetween(falliŋ[player].pos.x + x, 0, getWidþ() - 1) || !Game.isBetween(falliŋ[player].pos.y + y, 0, getHeight() - 1)
							|| getColour(falliŋ[player].pos.x + x, falliŋ[player].pos.y + y) != Poly.EMPTY)
						return -1;
					for (Poly element : falliŋ)
						if (element != null && element != falliŋ[player]
								&& element.getShapeAt(x + falliŋ[player].pos.x - element.pos.x, y + falliŋ[player].pos.y - element.pos.y))
							return 1;
				}
		return 0;
	}

	public void move (int player, int dir) {
		if (falliŋ[player] == null) return;
		falliŋ[player].pos.x += dir;
		if (hasCollision(player) != 0) falliŋ[player].pos.x -= dir;
		listener.boardChanged();
	}

	public void pause () {
		paused = !paused;
	}

	public void rotate (int player, int dir) {
		if (falliŋ[player] != null) {
			boolean right;
			if (dir == Controls.RIGHT) right = true;
			else right = false;
			falliŋ[player] = falliŋ[player].rotate(right);
			if (hasCollision(player) != 0) falliŋ[player] = falliŋ[player].rotate(!right);
		}
	}

	public void setLevel (int i) {
		if (screen == SELECT_SCREEN) {
			level = i;
			dropCooldowns = new int[] {
					level, level
			};
			screen = START_SCREEN;
		}
	}

	public void tick () {
		if (!paused) {
			timerTick++;
			for (int player = 0; player < PLAYER_NUMBER; player++) {
				if (timerTick % getFpr(dropCooldowns[player]) != 0) continue;
				screen = GAME_SCREEN;
				if (falliŋ[player] != null) {
					if (dropCooldowns[player] == DOWN_DROP) score++; // +1 point per tile you skip
					falliŋ[player].pos.y++;
					if (hasCollision(player) != 0) {
						falliŋ[player].pos.y--;
						for (int x = 0; x < falliŋ[player].getShapeWidþ(); x++)
							for (int y = 0; y < falliŋ[player].getShapeWidþ(); y++)
								if (falliŋ[player].getShapeAt(x, y)) squares[falliŋ[player].pos.x + x][falliŋ[player].pos.y + y] = falliŋ[player].getColour();
						falliŋ[player] = null;
						dropCooldowns[player] = level;
						fullRow();
						break;
					}
				} else {
					falliŋ[player] = nextFalliŋ[player];
					int coll = hasCollision(player);
					if (coll == 1) falliŋ[player] = null; // No game overs on falliŋ-collision
					else if (coll == -1) gameOver();
					else nextFalliŋ[player] = Poly.getPoly(player); // No empty
				}
			}
			if (lines >= (level + 1) * LEVELUP_SPEED) {
				for (int i = 0; i < PLAYER_NUMBER; i++)
					if (dropCooldowns[i] == level) dropCooldowns[i]++;
				level++;
			}
			listener.boardChanged();
		}
	}
}
