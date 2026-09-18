package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IRaycastMovable;
import core.pieces_list.PieceType;
import core.utils.MoveResult;
import core.utils.Position;

public class Bishop extends BasePiece implements IRaycastMovable {
	
	private static final Position[] DIRECTIONS = {
			new Position(-1, -1),	new Position(-1, 1),
			new Position(1, -1),	new Position(1, 1)
	};
	
	public Bishop(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.BISHOP);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IRaycastMovable.super.GetReachableSquares(board, DIRECTIONS);
	}

}
