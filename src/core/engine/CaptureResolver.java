package core.engine;

import core.enums.BuffType;
import core.interfaces.IShootable;
import core.kings.King;
import core.pieces.BasePiece;
import core.pieces.Cannon;
import core.pieces.Mirror;
import core.utils.Position;

public final class CaptureResolver {
	private final BoardManager board;
	private final KingManager kingManager;
	private BasePiece lastCapturedBlackPiece;
	private BasePiece lastCapturedWhitePiece;

	public CaptureResolver(BoardManager board, KingManager kingManager) {
		this.board = board;
		this.kingManager = kingManager;
	}

	public BasePiece GetLastCapturedPiece(boolean color) {
		if (color) {
			return this.lastCapturedWhitePiece;
		} else {
			return this.lastCapturedBlackPiece;
		}
	}

	public void ClearLastCapturedPiece(boolean color) {
		if (color) {
			this.lastCapturedWhitePiece = null;
		} else {
			this.lastCapturedBlackPiece = null;
		}
	}

	public boolean AttackPiece(Position position, BasePiece piece, boolean isShooting) {
		boolean attackerCanShoot = piece instanceof IShootable;
		if (piece != null && board.isValidSquare(piece.GetPosition())) {
			BasePiece boardPiece = board.GetPieceAtPosition(piece.GetPosition());
			if (boardPiece instanceof Mirror && ((Mirror) boardPiece).IsMirroredPiece(piece)) {
				piece = boardPiece;
			}
		}

		BasePiece target = board.GetPieceAtPosition(position);
		if (target == null) return false;
		if (attackerCanShoot && piece != null && (isShooting || piece instanceof Cannon)) {
			board.NotifyShot(piece.GetPosition(), position);
		}

		BasePiece pristineTarget = target.Clone();

		int damageToApply = 1;
		if (piece != null && piece.HasBuff(BuffType.INSTAKILL)) {
			damageToApply = target.GetHP();
		}

		if (target.TakeDamage(damageToApply, piece, board)) {
			if (!(target instanceof King)) {
				if (target.GetColor()) {
					this.lastCapturedWhitePiece = target;
				} else {
					this.lastCapturedBlackPiece = target;
				}
			}

			BasePiece attacker = piece.OnCapture(pristineTarget);
			board.RemovePiece(position);

			if (attacker != null && (!attackerCanShoot || !isShooting)) {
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
				kingManager.HandleKingDefeat(target);
			}

			return true;
		}

		return false;
	}
}
