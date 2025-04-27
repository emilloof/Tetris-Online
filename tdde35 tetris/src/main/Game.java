package main;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class Game {
	public static final int WIDÞ = 10, HEIGHT = 18;
	
	public static final List<Integer> highScores = new ArrayList<Integer>();

	public static void drawSquares (Board board, Graphics2D object, int squareSize) {
		for (int y = 0; y < board.getHeight(); y++)
			for (int x = 0; x < board.getWidþ(); x++) {
				Color a = board.getColour(x, y);
				for (int player = 0; player < Board.PLAYER_NUMBER; player++)
					if (board.falliŋ != null && board.falliŋ[player] != null) if (isBetween(x - board.falliŋ[player].pos.x, 0, board.falliŋ[player].getShapeWidþ() - 1)
							&& isBetween(y - board.falliŋ[player].pos.y, 0, board.falliŋ[player].getShapeWidþ() - 1)
							&& board.falliŋ[player].getShapeAt(x - board.falliŋ[player].pos.x, y - board.falliŋ[player].pos.y))
						a = board.falliŋ[player].getColour();
				object.setColor(a);
				object.fillRect(x * squareSize, y * squareSize, squareSize, squareSize);
			}
	}

	public static void drawSquaresWithoutSize (Board board, Graphics2D object) {
		drawSquares(board, object, 0);
	}

	public static boolean isBetween (int value, int min, int max) {
		return value >= min && value <= max;
	}

	public static void main (String[] args) {
		Game game = new Game();
		game.start();
	}

	public void reset (Board board) {
		board.active = false;
		start();
	}

	public void start () {
		Board board = new Board(WIDÞ, HEIGHT, this);
		new View(board, this);
	}
}
