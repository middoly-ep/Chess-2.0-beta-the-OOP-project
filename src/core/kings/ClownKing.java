package core.kings;

import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IActivatable;
import core.lists.PieceType;
import core.pieces.Clown;
import core.utils.Position;

public class ClownKing extends King implements IActivatable {
	private int activationLeft;
	
	public ClownKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.CLOWN_KING);
		activationLeft = 7;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		return board.GetBlankSquares();
	}

	@Override
	public void OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return;
		board.PlacePiece(position, new Clown(position, this.isWhite));
		activationLeft--;
	}

}
