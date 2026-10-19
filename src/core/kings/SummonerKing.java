package core.kings;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.engine.Factory;
import core.engine.PiecePoolManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.pieces.Pawn;
import core.utils.Position;

public class SummonerKing extends King implements IActivatable {
	
	private int activationLeft;
	public SummonerKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.SUMMONER_KING);
		activationLeft = 5;
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (this.activationLeft <= 0) return new ArrayList<>();
		
		return board.GetBlankSquares();
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (activationLeft <= 0) return true;
		
		PieceType chosenType = PiecePoolManager.pool.RollPiece(this.isWhite);
		BasePiece chosenPiece = Factory.MakePiece(chosenType, position, this.isWhite);
		board.PlacePiece(position, chosenPiece);
		
		if (chosenPiece instanceof Pawn) {
			((Pawn) chosenPiece).CheckPromotion(board);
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
		((SummonerKing)clone).activationLeft = this.activationLeft;
		return clone;
	}

}
