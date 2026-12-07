package test;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IBoardEffectListener;
import core.kings.ShockwaveKing;
import core.pieces.Pawn;
import core.utils.Position;

public final class ShockwaveKingEffectTest {
	private ShockwaveKingEffectTest() {
	}

	public static void main(String[] args) {
		verifyWaveDirection(true, -1, 0);
		verifyWaveDirection(false, 1, 7);
		System.out.println("Shockwave King effect tests passed.");
	}

	private static void verifyWaveDirection(boolean kingColor, int expectedDirection,
			int expectedDestinationRow) {
		BoardManager board = new BoardManager();
		final List<Integer> waveDirections = new ArrayList<Integer>();
		board.SetEffectListener(new IBoardEffectListener() {
			@Override
			public void OnShot(Position origin, Position target) {
			}

			@Override
			public void OnExplosion(Position center, int radius) {
			}

			@Override
			public void OnSummon(Position position) {
			}

			@Override
			public void OnShockwave(int forwardDirection) {
				waveDirections.add(forwardDirection);
			}
		});

		Position kingPosition = new Position(4, 3);
		ShockwaveKing king = new ShockwaveKing(kingPosition, kingColor);
		Position pushedPiecePosition = new Position(kingColor ? 2 : 5, 1);
		Pawn pushedPiece = new Pawn(pushedPiecePosition, !kingColor);
		board.PlacePiece(kingPosition, king);
		board.PlacePiece(pushedPiecePosition, pushedPiece);

		require(king.OnActivate(board, kingPosition), "Shockwave activation should complete.");
		require(waveDirections.size() == 1 && waveDirections.get(0) == expectedDirection,
				"Shockwave effect should travel in the same direction as the push.");
		require(board.GetPieceAtPosition(new Position(expectedDestinationRow, 1)) == pushedPiece,
				"Shockwave activation should preserve the existing push behavior.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
