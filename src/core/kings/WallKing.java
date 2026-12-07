package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.pieces.Wall;
import core.utils.Position;

public class WallKing extends King implements IActivatable {
	private int activationLeft;
	
	public WallKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.WALL_KING);
		activationLeft = 15;
	}
	
	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (this.activationLeft <= 0) return new ArrayList<>();
		
		return board.GetBlankSquares();
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		board.PlacePiece(position, new Wall(position, this.isWhite));
		board.NotifySummon(position);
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
		((WallKing)clone).activationLeft = this.activationLeft;
		return clone;
	}
}
