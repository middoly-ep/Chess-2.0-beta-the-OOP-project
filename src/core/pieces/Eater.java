package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Eater extends BasePiece implements IStepMovable {
	
	public Eater(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EATER);
	}

	@Override
	public BasePiece OnCapture(BasePiece target) {
		this.hp += 1;
		return this;
	}
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		return IStepMovable.super.GetReachableSquares(board, MoveDictionary.EIGHT_DIRECTIONS);
	}

}
