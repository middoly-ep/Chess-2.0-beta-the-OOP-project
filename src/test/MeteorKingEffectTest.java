package test;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IBoardEffectListener;
import core.kings.MeteorKing;
import core.pieces.Pawn;
import core.utils.Position;

public final class MeteorKingEffectTest {
	private MeteorKingEffectTest() {
	}

	public static void main(String[] args) {
		BoardManager board = new BoardManager();
		final List<Position> sacrifices = new ArrayList<Position>();
		final List<String> effectOrder = new ArrayList<String>();
		final Position targetPosition = new Position(1, 4);
		final int[] nukeRadius = new int[1];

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
			public void OnSacrifice(Position position) {
				sacrifices.add(new Position(position.x, position.y));
				effectOrder.add("sacrifice");
			}

			@Override
			public void OnNuke(Position center, int radius) {
				require(targetPosition.equals(center), "Nuke should be centered on its target.");
				nukeRadius[0] = radius;
				effectOrder.add("nuke");
			}
		});

		MeteorKing meteorKing = new MeteorKing(new Position(7, 4), true);
		board.PlacePiece(meteorKing.GetPosition(), meteorKing);
		List<Position> sacrificeCandidates = new ArrayList<Position>();
		for (int column = 0; column < 4; column++) {
			Position position = new Position(6, column);
			sacrificeCandidates.add(position);
			board.PlacePiece(position, new Pawn(position, true));
		}
		board.PlacePiece(targetPosition, new Pawn(targetPosition, false));

		require(!meteorKing.OnActivate(board, targetPosition),
				"Selecting a target should begin the sacrifice sequence.");

		boolean completed = false;
		int candidateIndex = 0;
		while (!completed && candidateIndex < sacrificeCandidates.size()) {
			completed = meteorKing.OnActivate(board, sacrificeCandidates.get(candidateIndex));
			candidateIndex++;
		}

		require(completed, "Meteor King should finish after its required sacrifices.");
		require(!sacrifices.isEmpty() && sacrifices.size() <= 3,
				"Each sacrificed piece should receive exactly one sacrifice effect.");
		for (Position position : sacrifices) {
			require(board.GetPieceAtPosition(position) == null,
					"A piece with a sacrifice effect should be removed from the board.");
		}
		require(board.GetPieceAtPosition(targetPosition) == null,
				"Meteor King's nuke should still damage its selected target.");
		require(nukeRadius[0] == 3 && effectOrder.get(effectOrder.size() - 1).equals("nuke"),
				"The nuke effect should follow all sacrifice effects.");
		System.out.println("Meteor King effect test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
