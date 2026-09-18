package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IRaycastMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Bishop extends BasePiece implements IRaycastMovable {
	
	public Bishop(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.BISHOP);
	}
	
	protected Bishop(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IRaycastMovable.super.GetReachableSquares(board, MoveDictionary.BISHOP_DIRECTIONS);
	}

}
