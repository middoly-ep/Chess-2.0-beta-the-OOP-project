package core.engine;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import core.interfaces.IMovable;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public class InputHandler implements MouseListener {
	
	BoardManager board;
	BoardPanel boardPanel;
	
	public InputHandler(BoardManager board, BoardPanel boardPanel) {
		this.board = board;
		this.boardPanel = boardPanel;
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
    int tileSize = boardPanel.GetTileSize();
    Position clickPos = Position.MouseToBoardPosition(e.getX(), e.getY(), tileSize);

    if (board.isValidSquare(clickPos)) {
        BasePiece chosenPiece = board.GetPieceAtPosition(clickPos);
        
        if (chosenPiece == null) {
            System.out.println("null");
            boardPanel.SetValidMoves(null); 
        } else {
            System.out.println(chosenPiece.GetPieceType().name());
            
            if (chosenPiece instanceof IMovable) {
                IMovable movablePiece = (IMovable) chosenPiece;
                
                MoveResult result = movablePiece.GetReachableSquares(board);
                
                boardPanel.SetValidMoves(result);
            }
            else {
            	boardPanel.SetValidMoves(null);
            }
        }
        
    }
	}

	@Override
	public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub

	}

}
