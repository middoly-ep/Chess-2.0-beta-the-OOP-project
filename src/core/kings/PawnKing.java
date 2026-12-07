package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.pieces.Pawn;
import core.utils.Position;

public class PawnKing extends King implements IActivatable {
	private int activationLeft;
	
	public PawnKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.PAWN_KING);
		activationLeft = 10;
	}
	
	private boolean summonableRow(int row) {
		return (!this.isWhite && row < 7) || (this.isWhite && row > 0);
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (this.activationLeft <= 0) return new ArrayList<>();
		
		List<Position> res = board.GetBlankSquares();
		res.removeIf(pos -> !summonableRow(pos.x));
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		
		if (summonableRow(position.x)) {
			board.PlacePiece(position, new Pawn(position, this.isWhite));
			board.NotifySummon(position);
			activationLeft--;
		}
		
		return true;
	}

	@Override
	public int GetActivationLeft() {
		return this.activationLeft;
	}
	
	@Override
	public BasePiece Clone() {
		BasePiece clone = super.Clone();
		((PawnKing)clone).activationLeft = this.activationLeft;
		return clone;
	}
}
