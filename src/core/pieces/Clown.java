package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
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
		target.SetColor(this.isWhite);
		return target;
	}
}
