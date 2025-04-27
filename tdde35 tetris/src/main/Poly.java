package main;

import static main.Game.isBetween;

import java.awt.Color;
import java.awt.Point;
import java.util.Random;

public class Poly {
	public static final Color EMPTY = new Color(0x7f7f7f), I = new Color(0x00ffff), O = new Color(0xffff00), T = new Color(0x800080), S = new Color(0x00ff00),
			Z = new Color(0xff0000), J = new Color(0x0000ff), L = new Color(0xff7f00);
	public static final Color[] TYPES = {
			EMPTY, I, O, T, S, Z, J, L
	};
	private final static Random RND = new Random();

	public static int getNumberOfTypes () { return TYPES.length; }

	public static Poly getPoly (int player) {
		int n = RND.nextInt(TYPES.length - 1) + 1;
		int x = (1 + 2 * player) * Game.WIDÞ / 4;
		switch (TYPES[n].getRGB()) {
			case 0xff00ffff:
				return new Poly(I, new boolean[][] {
						{
								false, false, false, false
						}, {
								true, true, true, true
						}, {
								false, false, false, false
						}, {
								false, false, false, false
						}
				}, new Point(x, 0));
			case 0xffffff00:
				return new Poly(O, new boolean[][] {
						{
								true, true
						}, {
								true, true
						},
				}, new Point(x, 0));
			case 0xff800080:
				return new Poly(T, new boolean[][] {
						{
								false, true, false
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, new Point(x, 0));
			case 0xff00ff00:
				return new Poly(S, new boolean[][] {
						{
								false, true, true
						}, {
								true, true, false
						}, {
								false, false, false
						}
				}, new Point(x, 0));
			case 0xffff0000:
				return new Poly(Z, new boolean[][] {
						{
								true, true, false
						}, {
								false, true, true
						}, {
								false, false, false
						}
				}, new Point(x, 0));
			case 0xff0000ff:
				return new Poly(J, new boolean[][] {
						{
								true, false, false
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, new Point(x, 0));
			case 0xffff7f00:
				return new Poly(L, new boolean[][] {
						{
								false, false, true
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, new Point(x, 0));
			default:
				return new Poly(EMPTY, new boolean[][] {
						{
								false
						}
				}, new Point(x, 0));
		}
	}

	private final Color type;
	public Point pos;
	private final boolean[][] shape;

	public Poly (Color type, boolean[][] shape, Point pos) {
		this.type = type;
		this.shape = shape;
		this.pos = pos;
	}

	public Color getColour () { return type; }

	public boolean getShapeAt (int x, int y) {
		if (!isBetween(x, 0, shape.length - 1) || !isBetween(y, 0, shape.length - 1)) return false;
		return shape[x][y];
	}

	public int getShapeWidþ () { return shape.length; }

	public Poly rotate (boolean right) {
		Poly newPoly = new Poly(type, new boolean[shape.length][shape[0].length], pos);

		for (int r = 0; r < shape.length; r++)
			for (int c = 0; c < shape[0].length; c++)
				if (right) newPoly.shape[c][shape.length - 1 - r] = shape[r][c];
				else newPoly.shape[r][c] = shape[c][shape.length - 1 - r];
		return newPoly;
	}

}
