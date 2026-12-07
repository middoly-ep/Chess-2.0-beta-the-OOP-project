package test;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.engine.TurnActionExecutor;
import core.interfaces.IBoardEffectListener;
import core.kings.ArcherKing;
import core.pieces.Pawn;
import core.pieces.ThreeHeadedPawn;
import core.utils.Position;

public final class ShootingCaptureRegressionTest {
	private ShootingCaptureRegressionTest() {
	}

	public static void main(String[] args) {
		testThreeHeadedPawnSweepStaysInPlace();
		testArcherKingActivationStaysInPlace();
		System.out.println("Shooting capture regression tests passed.");
	}

	private static void testThreeHeadedPawnSweepStaysInPlace() {
		BoardManager board = new BoardManager();
		List<Position> shotOrigins = new ArrayList<Position>();
		List<Position> shotTargets = new ArrayList<Position>();
		List<Position> slashOrigins = new ArrayList<Position>();
		final int[] slashDirections = new int[1];
		board.SetEffectListener(new ShotListener(
				shotOrigins, shotTargets, slashOrigins, slashDirections));

		Position start = new Position(5, 1);
		Position afterMove = new Position(4, 1);
		Position targetPosition = new Position(3, 1);
		ThreeHeadedPawn attacker = new ThreeHeadedPawn(start, true);
		board.PlacePiece(start, attacker);
		board.PlacePiece(targetPosition, new Pawn(targetPosition, false));

		board.MovePiece(start, afterMove);
		attacker.OnMoveEnd(board);

		require(board.GetPieceAtPosition(afterMove) == attacker,
				"Three-Headed Pawn should stay on its post-move square.");
		require(board.GetPieceAtPosition(targetPosition) == null,
				"Three-Headed Pawn's sweep should capture the enemy.");
		require(shotOrigins.isEmpty(),
				"Three-Headed Pawn's sweep should not emit a shooting effect.");
		require(slashOrigins.size() == 1 && afterMove.equals(slashOrigins.get(0))
				&& slashDirections[0] == -1,
				"Three-Headed Pawn's sweep should emit a forward slash effect.");
	}

	private static void testArcherKingActivationStaysInPlace() {
		BoardManager board = new BoardManager();
		List<Position> shotOrigins = new ArrayList<Position>();
		List<Position> shotTargets = new ArrayList<Position>();
		board.SetEffectListener(new ShotListener(shotOrigins, shotTargets,
				new ArrayList<Position>(), new int[1]));

		Position archerPosition = new Position(4, 3);
		Position targetPosition = new Position(1, 3);
		ArcherKing archer = new ArcherKing(archerPosition, true);
		board.PlacePiece(archerPosition, archer);
		board.PlacePiece(targetPosition, new Pawn(targetPosition, false));

		TurnActionExecutor executor = new TurnActionExecutor(board);
		TurnActionExecutor.ActionResult result =
				executor.ExecuteSelectedAction(archer, archerPosition, true, false);

		require(result == TurnActionExecutor.ActionResult.ACTION_COMPLETED,
				"Archer King's activation should complete.");
		require(board.GetPieceAtPosition(archerPosition) == archer,
				"Archer King should stay on its square after shooting.");
		require(board.GetPieceAtPosition(targetPosition) == null,
				"Archer King's shot should capture the enemy.");
		require(shotOrigins.size() == 3 && shotTargets.size() == 3,
				"Archer King's activation should emit a shot in each of its three directions.");
		for (Position origin : shotOrigins) {
			require(archerPosition.equals(origin),
					"All Archer King shots should originate from its current square.");
		}
		require(new Position(1, 0).equals(shotTargets.get(0))
				&& targetPosition.equals(shotTargets.get(1))
				&& new Position(0, 7).equals(shotTargets.get(2)),
				"An empty Archer King shot lane should end at the board edge.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	private static final class ShotListener implements IBoardEffectListener {
		private final List<Position> shotOrigins;
		private final List<Position> shotTargets;
		private final List<Position> slashOrigins;
		private final int[] slashDirections;

		private ShotListener(List<Position> shotOrigins, List<Position> shotTargets,
				List<Position> slashOrigins, int[] slashDirections) {
			this.shotOrigins = shotOrigins;
			this.shotTargets = shotTargets;
			this.slashOrigins = slashOrigins;
			this.slashDirections = slashDirections;
		}

		@Override
		public void OnShot(Position origin, Position target) {
			shotOrigins.add(new Position(origin.x, origin.y));
			shotTargets.add(new Position(target.x, target.y));
		}

		@Override
		public void OnExplosion(Position center, int radius) {
		}

		@Override
		public void OnSummon(Position position) {
		}

		@Override
		public void OnSlash(Position origin, int forwardDirection) {
			slashOrigins.add(new Position(origin.x, origin.y));
			slashDirections[0] = forwardDirection;
		}
	}
}
