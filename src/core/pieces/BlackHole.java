package core.pieces;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IFusable;
import core.kings.King;
import core.utils.MoveDictionary;
import core.utils.Position;

public class BlackHole extends BasePiece implements IFusable {
	
	public BlackHole(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.BLACK_HOLE);
	}

	@Override
	public void OnFusion(BasePiece consumer, BoardManager board) {
		board.NotifyBlackHole(this.position);
		int cnt = 0;
		BasePiece defeatedKing = null;
		
		for (Position pos : MoveDictionary.EIGHT_DIRECTIONS) {
			Position nextPos = new Position(this.position.x + pos.x, this.position.y + pos.y);
			if (!board.isValidSquare(nextPos)) continue;
			BasePiece piece = board.GetPieceAtPosition(nextPos);
			if (piece != null && piece.GetColor() == this.isWhite) {
				cnt++;
				board.RemovePiece(nextPos);
				if (piece instanceof King) {
					defeatedKing = piece;
				}
			}
		}
		
		if (defeatedKing != null) {
			board.HandleKingDefeat(defeatedKing);
		}
		consumer.Heal(cnt);
	}
	
	@Override
	public boolean CanBeCapturedBy(BasePiece piece) {
		return true;
	}

}
