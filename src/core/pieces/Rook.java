package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IRaycastMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Rook extends BasePiece implements IRaycastMovable{
	
	protected Rook(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}
	
	public Rook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.ROOK);
	}
	
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IRaycastMovable.super.GetReachableSquares(board, MoveDictionary.ROOK_DIRECTIONS);
	};

}
