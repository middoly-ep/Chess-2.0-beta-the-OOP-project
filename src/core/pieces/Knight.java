package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Knight extends BasePiece implements IStepMovable {
	
	public Knight(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KNIGHT);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.KNIGHT_SQUARES);
	}

}
