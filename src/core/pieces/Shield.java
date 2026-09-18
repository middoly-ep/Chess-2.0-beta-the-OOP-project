package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Shield extends BasePiece implements IStepMovable {
	
	public Shield(Position position, boolean isWhite) {
		super(2, position, isWhite, PieceType.SHIELD);
	}
	
	protected Shield(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
	}

}
