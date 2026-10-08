package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IShootable;
import core.interfaces.IStepMovable;
import core.lists.PieceType;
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
		
		Position direction = new Position(this.isWhite ? -1 : 1, 0);
		Position nextPosition = new Position(this.position.x + direction.x, this.position.y + direction.y);
		while (board.isValidSquare(nextPosition)) {
			if (board.GetPieceAtPosition(nextPosition) != null) {
				if (board.GetPieceAtPosition(nextPosition).GetColor() != this.isWhite) { 
					res.capturableSquares.add(new Position(nextPosition.x, nextPosition.y));
				}
				
				break;
			}
			
			nextPosition.x += direction.x;
			nextPosition.y += direction.y;
		}
		
		return res;
	}
	
	@Override
	public BasePiece OnCapture(BasePiece target) {
		return null;
	}

}
