package core.engine;

import core.enums.BuffType;
import core.interfaces.IActivatable;
import core.interfaces.IMovable;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public final class TurnActionExecutor {
	public enum ActionResult {
		INVALID_TARGET,
		ACTION_PENDING,
		ACTION_COMPLETED
	}

	private final BoardManager board;

	public TurnActionExecutor(BoardManager board) {
		this.board = board;
	}

	public ActionResult ExecuteSelectedAction(BasePiece chosenPiece, Position position,
			boolean activateSkill, boolean isShiftDown) {
		if (activateSkill && chosenPiece instanceof IActivatable) {
			return ExecuteActivation((IActivatable) chosenPiece, position);
		} else if (chosenPiece instanceof IMovable) {
			return ExecuteMovement((IMovable) chosenPiece, position, isShiftDown);
		}

		return ActionResult.INVALID_TARGET;
	}

	public ActionResult ExecuteTargetAction(BasePiece chosenPiece, Position position,
			boolean isSkillLocked) {
		if (isSkillLocked && chosenPiece instanceof IActivatable) {
			return ExecuteActivation((IActivatable) chosenPiece, position);
		} else if (!isSkillLocked && chosenPiece instanceof IMovable) {
			return ExecuteMovement((IMovable) chosenPiece, position, false);
		}

		return ActionResult.INVALID_TARGET;
	}

	private ActionResult ExecuteActivation(IActivatable activatablePiece, Position position) {
		if (((BasePiece) activatablePiece).HasBuff(BuffType.PARALYZED)) {
			return ActionResult.INVALID_TARGET;
		}

		if (!activatablePiece.GetValidActivationSquares(board).contains(position)) {
			return ActionResult.INVALID_TARGET;
		}

		if (activatablePiece.OnActivate(board, position)) {
			return ActionResult.ACTION_COMPLETED;
		}
		return ActionResult.ACTION_PENDING;
	}

	private ActionResult ExecuteMovement(IMovable movablePiece, Position position,
			boolean isShiftDown) {
		if (((BasePiece) movablePiece).HasBuff(BuffType.PARALYZED)) {
			return ActionResult.INVALID_TARGET;
		}

		MoveResult moves = movablePiece.GetReachableSquares(board);
		boolean actionTaken;

		if (moves.reachableSquares.contains(position)) {
			actionTaken = movablePiece.Move(board, position);
		} else if (moves.capturableSquares.contains(position)) {
			actionTaken = movablePiece.Capture(board, position, isShiftDown);
		} else {
			return ActionResult.INVALID_TARGET;
		}

		if (actionTaken) {
			return ActionResult.ACTION_COMPLETED;
		}
		return ActionResult.ACTION_PENDING;
	}
}
