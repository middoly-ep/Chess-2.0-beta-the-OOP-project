package core.kings;

import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IActivatable;
import core.lists.PieceType;
import core.pieces.Pawn;
import core.utils.Position;

public class PawnKing extends King implements IActivatable {
	private int activationLeft;
	
	public PawnKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.PAWN_KING);
		activationLeft = 10;
	}
	
	private boolean summonableRow(int row) {
		return (this.isWhite && row < 7) || (!this.isWhite && row > 0);
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		List<Position> res = board.GetBlankSquares();
		res.removeIf(pos -> !summonableRow(pos.x));
		return res;
	}

	@Override
	public void OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return;
		
		if (summonableRow(position.x)) {
			board.PlacePiece(position, new Pawn(position, this.isWhite));
			activationLeft--;
		}
	}

}
