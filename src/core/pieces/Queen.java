package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IRaycastMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Queen extends BasePiece implements IRaycastMovable {

	public Queen(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.QUEEN);
	}
	
	protected Queen(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IRaycastMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
	}

}
