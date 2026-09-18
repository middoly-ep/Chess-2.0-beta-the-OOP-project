package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IRaycastMovable;
import core.pieces_list.PieceType;
import core.utils.MoveResult;
import core.utils.Position;

public class Rook extends BasePiece implements IRaycastMovable{
	
	private static final Position[] DIRECTIONS = {
		    new Position(1, 0), new Position(0, 1), 
		    new Position(-1, 0), new Position(0, -1)
	};
	
	public Rook(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.ROOK);
	}
	
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IRaycastMovable.super.GetReachableSquares(board, DIRECTIONS);
	};

}
