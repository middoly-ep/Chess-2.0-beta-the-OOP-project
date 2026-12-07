package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.utils.Position;

public class ShockwaveKing extends King implements IActivatable {
	private int activationLeft;
	
	public ShockwaveKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.SHOCKWAVE_KING);
		activationLeft = 5;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (this.activationLeft <= 0) return new ArrayList<>();
		
		List<Position> res = new ArrayList<>();
		res.add(this.position);
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		
		boolean pushedColor = !this.isWhite;
		board.NotifyShockwave(pushedColor ? 1 : -1);
		board.PushPiece(pushedColor);
		activationLeft--;
		
		return true;
	}

	@Override
	public int GetActivationLeft() {
		return this.activationLeft;
	}
	
	@Override
	public BasePiece Clone() {
		BasePiece clone = super.Clone();
		((ShockwaveKing)clone).activationLeft = this.activationLeft;
		return clone;
	}
}
