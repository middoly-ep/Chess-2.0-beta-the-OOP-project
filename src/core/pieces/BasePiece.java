package core.pieces;

import java.util.EnumSet;
import java.util.Set;

import core.engine.BoardManager;
import core.engine.Factory;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IFusable;
import core.utils.Position;

public abstract class BasePiece {
	protected int hp;
	protected Position position;
	protected boolean isWhite;
	protected PieceType pieceType;
	protected Set<BuffType> activeBuffs;
	
	public BasePiece(int hp, Position position, boolean isWhite, PieceType pieceType) {
		this.hp = hp;
		this.position = position;
		this.isWhite = isWhite;
		this.pieceType = pieceType;
		this.activeBuffs = EnumSet.noneOf(BuffType.class);
	}
	
	//GETTER & SETTER
	
	public BasePiece Clone() {

	    BasePiece clone = Factory.MakePiece(this.pieceType, new Position(this.position.x, this.position.y), this.isWhite);

	    clone.hp = this.hp;

	    if (this.activeBuffs != null) {
	        clone.activeBuffs = EnumSet.copyOf(this.activeBuffs);
	    }
	    
	    return clone;
	}
	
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

	public int GetHP() {
		return this.hp;
	}
	
	public void SetColor(boolean color) {
		this.isWhite = color;
	}
	
	public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
		this.hp -= damage;
		return this.hp <= 0;
	}
	
	public void Heal(int amount) {
		this.hp += amount;
	}
	
	public void AddBuff(BuffType buff) {
		this.activeBuffs.add(buff);
	}
	
	public void RemoveBuff(BuffType buff) {
		this.activeBuffs.remove(buff);
	}
	
	public boolean HasBuff(BuffType buff) {
		return this.activeBuffs.contains(buff);
	}
	
	public PieceType GetPieceType() {
		return this.pieceType;
	}
	
	public String GetSpriteName() {
	    return (this.isWhite ? "W_" : "B_") + this.pieceType.name() + ".png";
	}
	
	//OTHERS
	public void OnSpawn(BoardManager board) {
		
	}
	
	public BasePiece OnCapture(BasePiece target) {
		return this;
	}
	
	public void OnMoveEnd(BoardManager board) {
		
	}
	
	public void OnBeingCaptured(BoardManager board, BasePiece attacker) {
		if (this instanceof IFusable && this.isWhite == attacker.GetColor()) {
			((IFusable)this).OnFusion(attacker, board);
		}
	}
}
