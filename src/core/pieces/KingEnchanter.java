package core.pieces;

import core.engine.BoardManager;
import core.interfaces.IActivatable;
import core.lists.PieceType;
import core.utils.Position;

public class KingEnchanter extends BasePiece implements IActivatable {
	
	public KingEnchanter(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KING_ENCHANTER);
	}

	@Override
	public void OnActivate(BoardManager board, Position position) {
		BasePiece king = board.GetKing(this.isWhite);
		if (king != null) {
			king.Heal(1);
		}
		board.RemovePiece(this.position);
	}

}
