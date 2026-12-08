package core.engine;

import core.enums.BuffType;
import core.pieces.BasePiece;
import core.pieces.EmpoweredBishop;
import core.pieces.EmpoweredKnight;
import core.pieces.EmpoweredPawn;
import core.pieces.EmpoweredQueen;
import core.pieces.EmpoweredRook;
import core.pieces.Mirror;
import core.utils.Position;

public final class BoardSpecialEffectResolver {
	private final BoardManager board;

	public BoardSpecialEffectResolver(BoardManager board) {
		this.board = board;
	}

	public void UpgradeClassicPiece(boolean color) {
		for (int x = 0; x < 8; x++) {
			for (int y = 0; y < 8; y++) {
				BasePiece piece = board.GetPieceAtPosition(new Position(x, y));
				if (piece != null && piece.GetColor() == color) {
					Position position = new Position(x, y);
					switch (piece.GetPieceType()) {
						case PAWN:
							board.PlacePiece(position, new EmpoweredPawn(position, color));
							break;
						case KNIGHT:
							board.PlacePiece(position, new EmpoweredKnight(position, color));
							break;
						case BISHOP:
							board.PlacePiece(position, new EmpoweredBishop(position, color));
							break;
						case ROOK:
							board.PlacePiece(position, new EmpoweredRook(position, color));
							break;
						case QUEEN:
							board.PlacePiece(position, new EmpoweredQueen(position, color));
							break;
						default:
							break;
					}
				}
			}
		}
	}

	public void PushPiece(boolean color) {
		int startX = color ? 7 : 0;
		int endX = color ? -1 : 8;
		int step = color ? -1 : 1;

		for (int y = 0; y < 8; y++) {
			int targetX = startX;

			while (board.isValidSquare(new Position(targetX, y))
					&& board.GetPieceAtPosition(new Position(targetX, y)) != null
					&& board.GetPieceAtPosition(new Position(targetX, y)).GetColor() != color) {
				targetX += step;
			}

			for (int x = startX; x != endX; x += step) {
				BasePiece piece = board.GetPieceAtPosition(new Position(x, y));

				if (piece != null && piece.GetColor() == color) {
					board.MovePiece(new Position(x, y), new Position(targetX, y));

					do {
						targetX += step;
					} while (board.isValidSquare(new Position(targetX, y))
							&& board.GetPieceAtPosition(new Position(targetX, y)) != null
							&& board.GetPieceAtPosition(new Position(targetX, y)).GetColor() != color);
				}
			}
		}
	}

	public void UpdateMirrors(BasePiece lastActionPiece) {
		if (lastActionPiece == null) return;

		boolean mirrorColor = !lastActionPiece.GetColor();
		boolean copySourceParalyzed = lastActionPiece.HasBuff(BuffType.PARALYZED);
		BasePiece copySource;
		if (lastActionPiece instanceof Mirror) {
			copySource = ((Mirror) lastActionPiece).CloneMirroredPiece();
		} else {
			copySource = lastActionPiece;
		}
		if (copySource == null) return;

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				BasePiece piece = board.GetPieceAtPosition(new Position(i, j));
				if (piece != null && piece.GetColor() == mirrorColor && piece instanceof Mirror) {
					BasePiece mirroredPiece = copySource.Clone();
					if (copySourceParalyzed) {
						mirroredPiece.AddBuff(BuffType.PARALYZED);
					}
					mirroredPiece.RemoveBuff(BuffType.MIRRORED);
					mirroredPiece.SetColor(mirrorColor);
					mirroredPiece.SetPosition(new Position(i, j));
					((Mirror) piece).SetMirroredPiece(mirroredPiece);
				}
			}
		}
	}
}
