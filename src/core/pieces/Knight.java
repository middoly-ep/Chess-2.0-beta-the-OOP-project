package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IStepMovable;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Knight extends BasePiece implements IStepMovable {
	
	public Knight(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}
	
	public Knight(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KNIGHT);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.KNIGHT_SQUARES);
	}

}
