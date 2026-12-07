package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.interfaces.IShootable;
import core.pieces.BasePiece;
import core.utils.Position;

public class ArcherKing extends King implements IActivatable, IShootable {
	
	private int activationLeft;
	private List<Position> attackDirections = new ArrayList<>();
	public ArcherKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.ARCHER_KING);
		activationLeft = 5;
		
		int forward;
		if (isWhite) forward = -1; else forward = 1;
		for (int i = -1; i <= 1; i++) {
			attackDirections.add(new Position(forward, i));
		}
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
		
		for (Position direction : attackDirections) {
			Position nextPosition = new Position(this.position.x + direction.x, this.position.y + direction.y);
			Position lastValidPosition = null;
			boolean shotEffectPlayed = false;
			while (board.isValidSquare(nextPosition)) {
				lastValidPosition = new Position(nextPosition.x, nextPosition.y);
				BasePiece target = board.GetPieceAtPosition(nextPosition);
				if (target != null && target.GetColor() != this.isWhite) {
					board.NotifyShot(this.position, nextPosition);
					shotEffectPlayed = true;
					if (!(target instanceof King)) {
						board.AttackPiece(nextPosition, this, true);
					}
					break;
				}
				nextPosition.x += direction.x;
				nextPosition.y += direction.y;
			}
			if (!shotEffectPlayed) {
				if (lastValidPosition == null) {
					lastValidPosition = nextPosition;
				}
				board.NotifyShot(this.position, lastValidPosition);
			}
		}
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
		((ArcherKing)clone).activationLeft = this.activationLeft;
		return clone;
	}

}
