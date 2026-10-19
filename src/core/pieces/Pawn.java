package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IMovable;
import core.utils.MoveResult;
import core.utils.Position;

public class Pawn extends BasePiece implements IMovable {
	
	public Pawn(int hp, Position position, boolean isWhite, PieceType pieceType) {
		super(hp, position, isWhite, pieceType);
	}
	
	public Pawn(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.PAWN);
	}
	
	private boolean isAbleToDoubleStep() {
		return (!this.isWhite && this.position.x < 2) || (this.isWhite && this.position.x >= 6);
	}
	
	@Override
	public MoveResult GetReachableSquares(BoardManager board) {
		MoveResult res = new MoveResult();
		int direction = -1;
		if (!isWhite) direction = 1; 
		
		Position forward1Step = new Position(this.position.x + direction, this.position.y);
		Position[] attacks = {
				new Position(this.position.x + direction, this.position.y -1),
				new Position(this.position.x + direction, this.position.y + 1)
		};
		
		if (board.isValidSquare(forward1Step) && board.GetPieceAtPosition(forward1Step) == null) {
			res.reachableSquares.add(forward1Step);
			
			if (isAbleToDoubleStep()) {
				Position forward2Step = new Position(this.position.x + 2*direction, this.position.y);
				
				if (board.isValidSquare(forward2Step) && board.GetPieceAtPosition(forward2Step) == null) {
					res.reachableSquares.add(forward2Step);
				}
			}
		}
		
		for (Position attackSquare : attacks) {
			if (board.isValidSquare(attackSquare) && board.GetPieceAtPosition(attackSquare) != null && board.GetPieceAtPosition(attackSquare).CanBeCapturedBy(this)) {
				res.capturableSquares.add(attackSquare);
			}
		}

		return res;
	}
	
	public void CheckPromotion(BoardManager board) {
		int promotionRank;
		if (!isWhite) promotionRank = 7;
		else promotionRank = 0;
		
		if (this.position.x == promotionRank) {
			Queen newQueen = new Queen(this.position, this.isWhite);
			board.PlacePiece(this.position, newQueen);
		}
		
	}
	@Override
	public void OnMoveEnd(BoardManager board) {
		this.CheckPromotion(board);
	}
}
