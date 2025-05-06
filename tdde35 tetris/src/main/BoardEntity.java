package main;

import java.awt.Color;

import netlib.NetworkEntity;

public class BoardEntity extends NetworkEntity {
	private static final long serialVersionUID = 1L;
	private Color[][] squares;
	private int level, lines, score;
	boolean gameStarted = false;
	int[] dropCooldowns;

	public BoardEntity (final Color[][] squares) {
		super(0, 0);
		this.squares = squares;
	}

	@Override
	protected void onUpdated () {
		super.onUpdated();
//		if (!NetLib.isSessionAuthority()) {
//
//		}
		Board.board.entity = this;
		System.out.println("Update Board entity!");

		Board.board.squares = squares;
		if (Board.board.level != level) {
			for (int i = 0; i < Board.PLAYER_NUMBER; i++) {
				Board.board.dropCooldowns[i] = level;
			}
			Board.board.level = level;
		}
		Board.board.lines = lines;
		Board.board.score = score;
	}

	public void setLevel (final int level) {
		gameStarted = true;
		this.level = level;
		dropCooldowns = new int[] {
				level, level
		};
		setDirty();
	}

	public void setLines (final int lines) {
		this.lines = lines;
		setDirty();
	}

	public void setScore (final int score) {
		this.score = score;
		setDirty();
	}

	public void setSquares (final Color[][] squares) {
		this.squares = squares;
		setDirty();
	}
}
