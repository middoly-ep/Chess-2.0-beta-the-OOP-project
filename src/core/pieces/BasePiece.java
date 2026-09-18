package core.pieces;

import core.pieces_list.PieceType;
import core.utils.Position;

public abstract class BasePiece {
	protected int hp;
	protected Position position;
	protected boolean isWhite;
	protected PieceType pieceType;
	
	public BasePiece(int hp, Position position, boolean isWhite, PieceType pieceType) {
		this.hp = hp;
		this.position = position;
		this.isWhite = isWhite;
	}
	
	public boolean CanBeCapturedBy(BasePiece piece) {
		return this.isWhite ^ piece.isWhite;
	}
	
	public Position GetPosition() {
		return this.position;
	}
}
