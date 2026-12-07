package core.engine;

import java.util.ArrayList;
import java.util.List;

import core.interfaces.IGameOverListener;
import core.pieces.BasePiece;
import core.pieces.KingToken;
import core.utils.Position;

public final class KingManager {
	private final BoardManager board;
	private BasePiece pendingDeadKing;
	private final List<IGameOverListener> gameOverListeners = new ArrayList<>();

	public KingManager(BoardManager board) {
		this.board = board;
	}

	public void AddGameOverListener(IGameOverListener listener) {
		gameOverListeners.add(listener);
	}

	public void TriggerGameOver(boolean color) {
		for (IGameOverListener listener : gameOverListeners) {
			listener.OnGameOver(color);
		}
	}

	public void HandleKingDefeat(BasePiece king) {
		this.pendingDeadKing = king;
		List<Position> tokenPositions = this.GetTokenPositions();
		if (tokenPositions.isEmpty()) {
			this.pendingDeadKing = null;
			this.TriggerGameOver(!king.GetColor());
		}
	}

	public boolean IsKingPendingDeath() {
		return this.pendingDeadKing != null;
	}

	public List<Position> GetTokenPositions() {
		if (pendingDeadKing == null) return new ArrayList<>();
		boolean color = pendingDeadKing.GetColor();
		List<Position> positions = new ArrayList<>();

		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {
				BasePiece piece = board.GetPieceAtPosition(new Position(x, y));
				if (piece instanceof KingToken && piece.GetColor() == color) {
					positions.add(new Position(x, y));
				}
			}
		}

		return positions;
	}

	public void RebornKing(Position position) {
		if (pendingDeadKing != null
				&& board.GetPieceAtPosition(position) instanceof KingToken) {
			board.NotifyConsumable(position);
			pendingDeadKing.SetPosition(position);
			pendingDeadKing.Heal(1);
			board.PlacePiece(position, pendingDeadKing);
			pendingDeadKing = null;
		}
	}
}
