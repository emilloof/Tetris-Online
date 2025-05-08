package main;

import static main.Game.isBetween;

import java.awt.Color;
import java.net.spi.InetAddressResolver.LookupPolicy;
import java.util.Random;

import com.sun.jdi.connect.Connector.IntegerArgument;

import netlib.EntityUpdateMessage;
import netlib.EntityUpdateType;
import netlib.NetLib;
import netlib.NetworkEntity;

public class Poly extends NetworkEntity {
	private static final long serialVersionUID = 1L;
	public static final Color EMPTY = new Color(0x7f7f7f), I = new Color(0x00ffff), O = new Color(0xffff00), T = new Color(0x800080), S = new Color(0x00ff00),
			Z = new Color(0xff0000), J = new Color(0x0000ff), L = new Color(0xff7f00);
	public static final Color[] TYPES = {
			EMPTY, I, O, T, S, Z, J, L
	};
	private final static Random RND = new Random();

	public static int getNumberOfTypes () { return TYPES.length; }

	public static Poly getPoly () {
		int n = RND.nextInt(TYPES.length - 1) + 1;
		int x = (1 + 2 * netlib.Node.getPlayerNr()) * Game.WIDÞ / 4;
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
				}, x, 0);
			case 0xffffff00:
				return new Poly(O, new boolean[][] {
						{
								true, true
						}, {
								true, true
						},
				}, x, 0);
			case 0xff800080:
				return new Poly(T, new boolean[][] {
						{
								false, true, false
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, x, 0);
			case 0xff00ff00:
				return new Poly(S, new boolean[][] {
						{
								false, true, true
						}, {
								true, true, false
						}, {
								false, false, false
						}
				}, x, 0);
			case 0xffff0000:
				return new Poly(Z, new boolean[][] {
						{
								true, true, false
						}, {
								false, true, true
						}, {
								false, false, false
						}
				}, x, 0);
			case 0xff0000ff:
				return new Poly(J, new boolean[][] {
						{
								true, false, false
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, x, 0);
			case 0xffff7f00:
				return new Poly(L, new boolean[][] {
						{
								false, false, true
						}, {
								true, true, true
						}, {
								false, false, false
						}
				}, x, 0);
			default:
				return new Poly(EMPTY, new boolean[][] {
						{
								false
						}
				}, x, 0);
		}
	}

	private final Color type;
	public boolean landed;
	private boolean[][] shape;

	public Poly (Color type, boolean[][] shape, int x, int y) {
		super(x, y);
		this.type = type;
		this.shape = shape;
	}

	public Color getColour () { return type; }

	public boolean getShapeAt (int x, int y) {
		if (!isBetween(x, 0, shape.length - 1) || !isBetween(y, 0, shape.length - 1)) return false;
		return shape[x][y];
	}

	public int getShapeWidþ () { return shape.length; }

	@Override
	protected void onUpdated () {
		super.onUpdated();
		Board.board.falliŋ[NetLib.nodeRing.isPrimaryEntity(uid) ? 0 : 1] = this;
	}

	public void rotate (boolean right) {
		boolean[][] temp = new boolean[shape.length][shape[0].length];

		for (int r = 0; r < shape.length; r++)
			for (int c = 0; c < shape[0].length; c++)
				if (right) temp[c][shape.length - 1 - r] = shape[r][c];
				else temp[r][c] = shape[c][shape.length - 1 - r];
		shape = temp;
	}

	@Override
	public boolean update () {
		if (landed) return true;
		return super.update();
	}
}

enum UpdateType {
	POLY_MOVE
}

class PolyMoveEvent extends EntityUpdateMessage {
	private static final long serialVersionUID = 1L;
	public int x, y;

	public PolyMoveEvent(long entity_uid) {
		super(entity_uid, UpdateType.POLY_MOVE.ordinal());
	}
	
}