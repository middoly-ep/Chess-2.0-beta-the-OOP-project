package core.pieces;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.enums.PieceType;
import core.interfaces.IStepMovable;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Defuser extends BasePiece implements IStepMovable {
	
	public Defuser(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.DEFUSER);
		this.activeBuffs.add(BuffType.DEFUSE);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.STAR_SQUARES);
		res.capturableSquares.removeIf(pos -> !(board.GetPieceAtPosition(pos) instanceof Bomb));
		return res;
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		return false;
	}
	
	@Override
	public boolean TakeDamage(int damage, BasePiece attacker, BoardManager board) {
		return false;
	}
}
