package core.pieces;

import java.util.List;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.utils.Position;

public class EmpoweredPawn extends Pawn implements IActivatable {
	
	public EmpoweredPawn(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.EMPOWERED_PAWN);
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		List<Position> res = board.GetAllyPositions(this.isWhite);
		res.remove(this.position);
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		board.NotifySwap(this.position, position);
		board.SwapPiece(this.position, position);
		return true;
	}

	@Override
	public int GetActivationLeft() {
		return -1;
	}
}
