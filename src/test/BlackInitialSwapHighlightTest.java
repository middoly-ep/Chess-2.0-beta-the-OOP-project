package test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import core.engine.BoardManager;
import core.pieces.Pawn;
import core.ui.BoardPanel;
import core.utils.Position;

public final class BlackInitialSwapHighlightTest {
	private BlackInitialSwapHighlightTest() {
	}

	public static void main(String[] args) {
		BoardManager board = new BoardManager();
		Position selectedPosition = new Position(4, 3);
		Position swapTarget = new Position(4, 4);
		Position regularMove = new Position(5, 3);
		Pawn selectedPiece = new Pawn(selectedPosition, false);

		board.PlacePiece(selectedPosition, selectedPiece);
		board.PlacePiece(swapTarget, new Pawn(swapTarget, false));
		board.SetChosenPiece(selectedPiece);

		BoardPanel panel = new BoardPanel(board);
		panel.setSize(800, 800);

		panel.SetBlackInitialSwapMode(false);
		BufferedImage normalMoveImage = render(panel);
		panel.SetBlackInitialSwapMode(true);
		BufferedImage swapImage = render(panel);

		require(colorAt(normalMoveImage, swapTarget) != colorAt(swapImage, swapTarget),
				"An allied piece should be highlighted as a swap target.");
		require(colorAt(normalMoveImage, regularMove) != colorAt(swapImage, regularMove),
				"A normal movement destination should not be highlighted during the swap phase.");
		System.out.println("Black initial swap highlight test passed.");
	}

	private static int colorAt(BufferedImage image, Position position) {
		int centerX = position.y * 100 + 50;
		int centerY = position.x * 100 + 50;
		return image.getRGB(centerX, centerY);
	}

	private static BufferedImage render(BoardPanel panel) {
		BufferedImage image = new BufferedImage(800, 800, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		panel.paint(graphics);
		graphics.dispose();
		return image;
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
