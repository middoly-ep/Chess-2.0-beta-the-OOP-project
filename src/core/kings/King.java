package core.kings;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.lists.PieceType;
import core.pieces.BasePiece;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public abstract class King extends BasePiece implements IStepMovable {
	
	public King(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
	}

}
