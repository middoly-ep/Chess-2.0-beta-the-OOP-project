package core.pieces;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IActivatable;
import core.interfaces.IStepMovable;
import core.lists.BuffType;
import core.lists.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Bomb extends BasePiece implements IStepMovable, IActivatable {
	
	protected Position[] explodePattern = MoveDictionary.EIGHT_DIRECTIONS;
	
	public Bomb(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}
	
	public Bomb(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.BOMB);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
		res.capturableSquares.clear();
		return res;
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		List<Position> res = new ArrayList<>();
		res.add(this.position);
		return res;
	}
	@Override
	public void OnActivate(BoardManager board, Position position) {
		
		if (this.hp <= 0) board.RemovePiece(position);
		for (Position pos : this.explodePattern) {
			Position nextPosition = new Position(position.x + pos.x, position.y + pos.y);
			if (board.isValidSquare(nextPosition)) {
				board.AttackPiece(nextPosition, this, true);
			}
		}
		return;
	}
	
	@Override
	public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
		this.hp -= damage;
		if (!(attacker.HasBuff(BuffType.DEFUSE))) {
			this.OnActivate(board, this.position);
		}
		return this.hp <= 0;
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		return null;
	}

}
