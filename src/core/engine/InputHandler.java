package core.engine;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import core.utils.Position;

public class InputHandler implements MouseListener {
	private GameManager gameManager;
	
	public InputHandler(GameManager gameManager) {
		this.gameManager = gameManager;
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {

		boolean shiftDown = e.isShiftDown();
		boolean activateSkill = (e.getButton() == MouseEvent.BUTTON3);

		gameManager.HandleBoardClick(
				Position.MouseToBoardPosition(e.getX(), e.getY(), gameManager.GetBoardPanel().GetTileSize()),
				shiftDown,
				activateSkill);
	}

	@Override
	public void mousePressed(MouseEvent e) {
		return;

	}

	@Override
	public void mouseReleased(MouseEvent e) {
		return;

	}

	@Override
	public void mouseEntered(MouseEvent e) {
		return;

	}

	@Override
	public void mouseExited(MouseEvent e) {
		return;

	}

}
