package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.utils.MoveDictionary;
import core.utils.Position;

public class MediumKing extends King implements IActivatable {
	private int activationLeft;
	
	public MediumKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.MEDIUM_KING);
		activationLeft = 3;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (activationLeft <= 0 || board.GetLastCapturedPiece(this.isWhite) == null) return new ArrayList<>();
		
		List<Position> res = new ArrayList<>();
		for (Position pos : MoveDictionary.EIGHT_DIRECTIONS) {
			Position newPos = new Position(this.GetPosition().x + pos.x, this.GetPosition().y + pos.y);
			if (board.isValidSquare(newPos) && (board.GetPieceAtPosition(newPos) == null)) {
				res.add(newPos);
			}
		}
		
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		
		BasePiece piece = board.GetLastCapturedPiece(this.isWhite);
		piece.Heal(1);
		board.PlacePiece(position, piece);
		board.NotifySummon(position);
		board.ClearLastCapturedPiece(this.isWhite);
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
		((MediumKing)clone).activationLeft = this.activationLeft;
		return clone;
	}
}
