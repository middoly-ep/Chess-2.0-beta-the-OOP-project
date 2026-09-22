package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IShootable;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Cannon extends BasePiece implements IStepMovable, IShootable {
	
	public Cannon(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.CANNON);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.LEFT_RIGHT);
		res.capturableSquares.clear();
		return res;
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		return null;
	}

}
