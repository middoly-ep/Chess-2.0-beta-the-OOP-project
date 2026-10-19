package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IFusable;
import core.interfaces.IStepMovable;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Clown extends BasePiece implements IStepMovable{
	
	public Clown(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.CLOWN);
	}
	
	@Override
	public MoveResult GetReachableSquares(BoardManager board){
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		if (target instanceof IFusable && target.GetColor() == this.isWhite) {
			return this;
		}
		target.SetColor(this.isWhite);
		return target;
	}
}
