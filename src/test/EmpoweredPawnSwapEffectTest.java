package test;

import java.util.ArrayList;
import java.util.List;

import core.engine.BoardManager;
import core.interfaces.IBoardEffectListener;
import core.pieces.EmpoweredPawn;
import core.pieces.Pawn;
import core.utils.Position;

public final class EmpoweredPawnSwapEffectTest {
	private EmpoweredPawnSwapEffectTest() {
	}

	public static void main(String[] args) {
		BoardManager board = new BoardManager();
		final List<Position> swapPositions = new ArrayList<Position>();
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
			public void OnSwap(Position firstPosition, Position secondPosition) {
				swapPositions.add(new Position(firstPosition.x, firstPosition.y));
				swapPositions.add(new Position(secondPosition.x, secondPosition.y));
			}
		});

		Position empoweredPosition = new Position(4, 3);
		Position allyPosition = new Position(1, 6);
		EmpoweredPawn empoweredPawn = new EmpoweredPawn(empoweredPosition, true);
		Pawn ally = new Pawn(allyPosition, true);
		board.PlacePiece(empoweredPosition, empoweredPawn);
		board.PlacePiece(allyPosition, ally);

		require(empoweredPawn.OnActivate(board, allyPosition),
				"Empowered Pawn's swap activation should complete.");
		require(board.GetPieceAtPosition(empoweredPosition) == ally
				&& board.GetPieceAtPosition(allyPosition) == empoweredPawn,
				"Empowered Pawn should still swap places with its ally.");
		require(swapPositions.size() == 2
				&& empoweredPosition.equals(swapPositions.get(0))
				&& allyPosition.equals(swapPositions.get(1)),
				"Swap effect should receive both positions.");
		System.out.println("Empowered Pawn swap effect test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
