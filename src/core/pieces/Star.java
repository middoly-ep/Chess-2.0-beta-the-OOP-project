package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Star extends BasePiece implements IStepMovable {
	
	public Star(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.STAR);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.STAR_SQUARES);
	}

}
