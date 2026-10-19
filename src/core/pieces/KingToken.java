package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IStepMovable;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class KingToken extends BasePiece implements IStepMovable {
	
	public KingToken(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KING_TOKEN);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
		res.capturableSquares.clear();
		return res;
	}

}
