package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IDefuser;
import core.interfaces.IStepMovable;
import core.pieces_list.PieceType;
import core.utils.MoveDictionary;
import core.utils.MoveResult;
import core.utils.Position;

public class Defuser extends BasePiece implements IStepMovable, IDefuser {
	
	public Defuser(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.DEFUSER);
	}

	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = IStepMovable.super.GetReachableSquares(board, MoveDictionary.STAR_SQUARES);
		for (var pos : res.capturableSquares) {
			if (!(board.GetPieceAtPosition(pos) instanceof Bomb)) res.capturableSquares.remove(pos);
		}
		return res;
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		return false;
	}

}
