package core.pieces;

import core.engine.BoardManager;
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
	
	//GETTER & SETTER
	
	public boolean CanBeCapturedBy(BasePiece piece) {
		return this.isWhite != piece.isWhite;
	}
	
	public Position GetPosition() {
		return this.position;
	}
	
	public void SetPosition(Position position) {
		this.position = position;
	}
	
	public boolean GetColor() {
		return this.isWhite;
	}
	
	public void SetColor(boolean color) {
		this.isWhite = color;
	}
	
	public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
		hp -= damage;
		return hp <= 0;
	}
	
	//OTHERS
	public BasePiece OnCapture(BasePiece target) {
		return this;
	}
	
	public void OnMoveEnd(BoardManager board) {
		
	}
	
	public void OnBeingCaptured(BoardManager board, BasePiece piece) {
		
	}
}
