package main;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import netlib.NetLib;

public class Game {
	public static final int WIDÞ = 10, HEIGHT = 18;

	public static final List<Integer> highScores = new ArrayList<>();

	public static void drawSquares (final Board board, final Graphics2D object, final int squareSize) {
		for (int y = 0; y < board.getHeight(); y++)
			for (int x = 0; x < board.getWidþ(); x++) {
				Color a = board.getColour(x, y);
				for (int player = 0; player < Board.PLAYER_NUMBER; player++)
					if (board.falliŋ != null && board.falliŋ[player] != null) if (isBetween(x - board.falliŋ[player].x, 0, board.falliŋ[player].getShapeWidþ() - 1)
							&& isBetween(y - board.falliŋ[player].y, 0, board.falliŋ[player].getShapeWidþ() - 1)
							&& board.falliŋ[player].getShapeAt(x - board.falliŋ[player].x, y - board.falliŋ[player].y))
						a = board.falliŋ[player].getColour();
				object.setColor(a);
				object.fillRect(x * squareSize, y * squareSize, squareSize, squareSize);
			}
	}

	public static void drawSquaresWithoutSize (final Board board, final Graphics2D object) {
		drawSquares(board, object, 0);
	}

	public static boolean isBetween (final int value, final int min, final int max) {
		return value >= min && value <= max;
	}

	public static void main (final String[] args) throws IOException {
		final Game game = new Game();
		game.start();
		new Thread( () -> {
			try {
				final InputStream audioSrc = Game.class.getResourceAsStream("/tetris.wav");
				final AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioSrc);
				final Clip clip = AudioSystem.getClip();
				clip.open(audioStream);
				clip.loop(Clip.LOOP_CONTINUOUSLY); // Loop indefinitely
				clip.start();
			} catch (final Exception e) {
				e.printStackTrace();
			}
		}).start();
	}

	public void reset (final Board board) {
		board.active = false;
		start();
	}

	public void start () {
		if (Board.board == null) {
			Board.board = new Board(WIDÞ, HEIGHT, this);
			if (NetLib.isSessionAuthority()) // Create board
				Board.board.createBoardEntity();
		}
		new View(this);
	}
}
