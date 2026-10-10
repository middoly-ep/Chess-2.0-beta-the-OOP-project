package core;

import javax.swing.JFrame;

import core.engine.BoardManager;
import core.engine.BoardPanel;
import core.engine.GameManager;
import core.engine.InputHandler;
import core.engine.PiecePoolManager;

public class Main {
    
    public static void main(String[] args) {
        new PiecePoolManager();
        GameManager gameManager = new GameManager();
        BoardManager board = gameManager.GetBoard();
        
        
        BoardPanel boardPanel = gameManager.GetBoardPanel();

        SetUpGameWindow(boardPanel);
        
        InputHandler inputHandler = new InputHandler(gameManager);
        boardPanel.addMouseListener(inputHandler);
    }

    private static void SetUpGameWindow(BoardPanel boardPanel) {
        JFrame frame = new JFrame("Chess 2.0 - By MidDoly");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        
        frame.add(boardPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}