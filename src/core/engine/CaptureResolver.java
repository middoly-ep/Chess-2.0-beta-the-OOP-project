package core.engine;

import core.enums.BuffType;
import core.kings.King;
import core.pieces.BasePiece;
import core.pieces.Eater;
import core.pieces.Mirror;
import core.utils.Position;

public final class CaptureResolver {
	private final BoardManager board;
	private BasePiece lastCapturedBlackPiece;
	private BasePiece lastCapturedWhitePiece;
	private long lastCapturedBlackPieceVersion;
	private long lastCapturedWhitePieceVersion;

	public CaptureResolver(BoardManager board) {
		this.board = board;
	}

	public BasePiece GetLastCapturedPiece(boolean color) {
		if (color) {
			return this.lastCapturedWhitePiece;
		} else {
			return this.lastCapturedBlackPiece;
		}
	}

	public long GetLastCapturedPieceVersion(boolean color) {
		if (color) {
			return this.lastCapturedWhitePieceVersion;
		}
		return this.lastCapturedBlackPieceVersion;
	}

	public void ClearLastCapturedPiece(boolean color) {
		if (color) {
			this.lastCapturedWhitePiece = null;
		} else {
			this.lastCapturedBlackPiece = null;
		}
	}

	public boolean AttackPiece(Position position, BasePiece piece, boolean isShooting) {

//piece: Quân tấn công ban đầu
//attacker: Quân được hàm OnCapture trả về

		if (piece != null && board.isValidSquare(piece.GetPosition())) {
			BasePiece boardPiece = board.GetPieceAtPosition(piece.GetPosition());
			if (boardPiece instanceof Mirror && ((Mirror) boardPiece).IsMirroredPiece(piece)) {
				piece = boardPiece;
			}
		}

		BasePiece target = board.GetPieceAtPosition(position);
		if (target == null) return false;

		BasePiece pristineTarget = target.Clone();

		int damageToApply = 1;
		if (piece != null && piece.HasBuff(BuffType.INSTAKILL)) {
			damageToApply = target.GetHP();
		}

		if (target.TakeDamage(damageToApply, piece, board)) {
			if (!(target instanceof King)) {
				if (target.GetColor()) {
					this.lastCapturedWhitePiece = target;
					this.lastCapturedWhitePieceVersion++;
				} else {
					this.lastCapturedBlackPiece = target;
					this.lastCapturedBlackPieceVersion++;
				}
				board.NotifyCapture(position);
			}

			BasePiece attacker = piece.OnCapture(pristineTarget);
			if (IsEater(piece) && !(target instanceof King)) {
				board.NotifyEaterFeed(piece.GetPosition());
			}
			board.RemovePiece(position);

			if (attacker != null && !isShooting) {
				if (board.GetPieceAtPosition(piece.GetPosition()) == piece
						|| board.GetPieceAtPosition(piece.GetPosition()) == attacker) {
					Position from = piece.GetPosition();
					board.RemovePiece(from);
					if (attacker != piece) {
						piece.SetPosition(position);
					}
					board.PlacePiece(position, attacker);
				}
			}

			target.OnBeingCaptured(board, piece);

			if (target instanceof King) {
				board.HandleKingDefeat(target);
			}

			return true;
		}

		return false;
	}

	private boolean IsEater(BasePiece piece) {
		if (piece instanceof Eater) {
			return true;
		}
		if (piece instanceof Mirror) {
			return ((Mirror) piece).CloneMirroredPiece() instanceof Eater;
		}
		return false;
	}
}
