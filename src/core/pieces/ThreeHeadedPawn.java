package core.pieces;

import core.engine.BoardManager;
import core.pieces_list.PieceType;
import core.utils.Position;

public class ThreeHeadedPawn extends Pawn {
	public ThreeHeadedPawn(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.THREE_HEADED_PAWN);
	}
	
	@Override
	public void OnMoveEnd(BoardManager board) {
		//Sweep Attack
		int direction;
		if (this.isWhite) direction = 1;
		else direction = -1;
		
		Position[] AttackedSquares = {
			new Position(this.position.x + direction, this.position.y - 1),
			new Position(this.position.x + direction, this.position.y),
			new Position(this.position.x + direction, this.position.y + 1),
		};
		
		for (var pos : AttackedSquares) {
			board.AttackPiece(pos, this);
		}
		
		//check promotion
		int promotionRank;
		if (isWhite) promotionRank = 7;
		else promotionRank = 0;
		
		if (this.position.x == promotionRank) {
			Queen newQueen = new Queen(this.position, this.isWhite);
			board.PlacePiece(this.position, newQueen);
		}
	}
}
