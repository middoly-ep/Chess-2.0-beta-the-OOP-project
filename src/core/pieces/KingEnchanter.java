package core.pieces;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.utils.Position;

public class KingEnchanter extends BasePiece implements IActivatable {
	
	public KingEnchanter(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.KING_ENCHANTER);
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board){
		List<Position> res = new ArrayList<>();
		Position pos = board.GetKing(this.isWhite).GetPosition();
		if (pos != null) res.add(pos);
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		BasePiece king = board.GetKing(this.isWhite);
		if (king != null) {
			king.Heal(1);
		}
		board.NotifyConsumable(this.position);
		board.RemovePiece(this.position);
		return true;
	}

	@Override
	public int GetActivationLeft() {
		return -1;
	}

}
