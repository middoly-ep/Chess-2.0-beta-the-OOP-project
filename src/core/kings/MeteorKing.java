package core.kings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import core.engine.BoardManager;
import core.enums.PieceType;
import core.interfaces.IActivatable;
import core.pieces.BasePiece;
import core.utils.Position;

public class MeteorKing extends King implements IActivatable {
	private int sacrificesLeft;
	private Random randomizer = new Random();
	private BasePiece target;
	private List<Position> sacrifices = new ArrayList<>();
	
	public MeteorKing(Position position, boolean isWhite) {
		super(1, position, isWhite, PieceType.METEOR_KING);
	}

	@Override
	public List<Position> GetValidActivationSquares(BoardManager board) {
		if (board.GetAllyPositions(this.isWhite).size() < 4) return new ArrayList<>();
		//Con it nhat 3 piece + 1 King moi kich hoat duoc
		
		List<Position> res;
		
		if (sacrificesLeft > 0) {
			res = board.GetAllyPositions(this.isWhite);
			res.removeIf(pos -> (board.GetPieceAtPosition(pos) instanceof King || sacrifices.contains(pos)));
			return res;
		}
		
		res = board.GetAllyPositions(!this.isWhite);
		res.removeIf(pos -> board.GetPieceAtPosition(pos) instanceof King);
		return res;
	}

	@Override
	public boolean OnActivate(BoardManager board, Position position) {
		if (sacrificesLeft == 0) {
			target = board.GetPieceAtPosition(position);
			sacrificesLeft = randomizer.nextInt(3) + 1;
			return false;
		}
		
		sacrifices.add(position);
		sacrificesLeft--;
		
		if (sacrificesLeft == 0) {
			for (Position sacrificePos : sacrifices) {
				board.NotifySacrifice(sacrificePos);
				board.RemovePiece(sacrificePos);
			}
			board.NotifyNuke(target.GetPosition(), 3);
			board.AttackPiece(target.GetPosition(), this, true);
			sacrifices.clear();
			return true;
		}
		
		return false;
		
	}

	@Override
	public int GetActivationLeft() {
		return -1;
	}

}
