package main;
import java.awt.Color;

import netlib.NetLib;
import netlib.NetworkEntity;
import netlib.Node;

public class BoardEntity extends NetworkEntity {
	Color[][] squares;
	
	public BoardEntity(Color[][] squares) {
		super(0, 0);
		this.squares = squares;
	}
	
	@Override
	protected void onUpdated() {
		super.onUpdated();
		if (!NetLib.isSessionAuthority()) {
			
		}
		Board.board.entity = this;
		System.out.println("Update Board entity!");
		
		Board.board.squares = squares;
	}
	
	public void setSquares(Color[][] squares) {
		this.squares = squares;
		setDirty();
	}
}
