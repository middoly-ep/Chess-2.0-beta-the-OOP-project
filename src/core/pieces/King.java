package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveResult;
import core.utils.Position;

public abstract class King extends BasePiece implements IStepMovable {
	
	private static final Position[] MOVES = {
			new Position(-1, -1),	new Position(-1, 0),	new Position(-1, 1),
			new Position(0, -1),							new Position(0, 1),		
			new Position(1, -1),	new Position(1, 0),		new Position(1, 1)
	};
	
	public King(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MOVES);
	}

}
