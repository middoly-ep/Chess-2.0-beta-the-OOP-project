package core.kings;

import java.util.List;

import core.engine.BoardManager;
import core.engine.Factory;
import core.engine.PiecePoolManager;
import core.interfaces.IActivatable;
import core.lists.PieceType;
import core.pieces.BasePiece;
import core.pieces.Pawn;
import core.utils.Position;

public class SummonerKing extends King implements IActivatable {
	
	private int activationsLeft;
	public SummonerKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.SUMMONER_KING);
		activationsLeft = 5;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		return board.GetBlankSquares();
	}

	@Override
	public void OnActivate(BoardManager board, Position position) {
		if (activationsLeft <= 0) return;
		
		PieceType chosenType = PiecePoolManager.pool.RollPiece(this.isWhite);
		BasePiece chosenPiece = Factory.MakePiece(chosenType, position, this.isWhite);
		board.PlacePiece(position, chosenPiece);
		
		if (chosenPiece instanceof Pawn) {
			((Pawn) chosenPiece).CheckPromotion(board);
		}
		activationsLeft--;
	}

}
