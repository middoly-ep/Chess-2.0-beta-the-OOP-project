package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public interface IStepMovable extends IMovable {
	
	default public MoveResult GetReachableSquares(BoardManager board, Position[] moves) {
		BasePiece self = (BasePiece)this;
		MoveResult res = new MoveResult();
		
		for (Position currentMove : moves) {
			
			Position nextSquare = new Position(self.GetPosition().x + currentMove.x, self.GetPosition().y + currentMove.y);
			if (!board.isValidSquare(nextSquare)) continue;
			
			BasePiece pieceOnNextSquare = board.GetPieceAtPosition(nextSquare);
			if (pieceOnNextSquare == null) {
				res.reachableSquares.add(nextSquare);
			}
			else if (pieceOnNextSquare.CanBeCapturedBy(self)) res.capturableSquares.add(nextSquare);
		}
		
		return res;
	}
}
