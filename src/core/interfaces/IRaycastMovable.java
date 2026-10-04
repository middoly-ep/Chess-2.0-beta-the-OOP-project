package core.interfaces;

import core.engine.BoardManager;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public interface IRaycastMovable extends IMovable {
	default public MoveResult GetReachableSquares(BoardManager board, Position[] directions) {
		BasePiece self = (BasePiece)this;
		MoveResult res = new MoveResult();
		
		for (Position currentDirection : directions) {
			Position nextSquare = new Position(self.GetPosition().x + currentDirection.x, self.GetPosition().y + currentDirection.y);
			
			while (board.isValidSquare(nextSquare)) {
				BasePiece pieceOnNextSquare = board.GetPieceAtPosition(nextSquare);
				
				if (pieceOnNextSquare == null) {
					res.reachableSquares.add(new Position(nextSquare.x, nextSquare.y));
				}
				else {
					if (pieceOnNextSquare.CanBeCapturedBy(self)) {
						res.capturableSquares.add(new Position(nextSquare.x, nextSquare.y));
					}
					break;
				}
				
				nextSquare.x += currentDirection.x;
				nextSquare.y += currentDirection.y;
				
			}
		}
		
		return res;
	}
}
