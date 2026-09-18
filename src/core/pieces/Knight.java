package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveResult;
import core.utils.Position;

public class Knight extends BasePiece implements IStepMovable {
	
	private static final Position[] MOVES = {
									new Position(2, -1),	new Position(2, 1),	
			new Position(1, -2),													new Position(1, 2),
			new Position(-1, -2),													new Position(-1, 2),	
									new Position(-2, -1),	new Position(-2, 1)
	};
	
	public Knight(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KNIGHT);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MOVES);
	}

}
