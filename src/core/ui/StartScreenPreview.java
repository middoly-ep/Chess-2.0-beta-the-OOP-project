package core.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;

import core.engine.BoardPanel;
import core.engine.GameManager;
import core.engine.InputHandler;
import core.engine.PiecePoolManager;

public final class StartScreenPreview {
    private StartScreenPreview() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception exception) {
                    System.err.println("Không thể áp dụng giao diện hệ thống: " + exception.getMessage());
                }

                final JFrame menuFrame = new JFrame("Chess 2.0 - Start Screen Demo");
                menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                menuFrame.setContentPane(new StartScreenPanel(
                        new Runnable() {
                            @Override
                            public void run() {
                                showGameWindow();
                            }
                        },
                        new Runnable() {
                            @Override
                            public void run() {
                                showRulebookWindow();
                            }
                        }));
                menuFrame.setMinimumSize(new Dimension(980, 660));
                menuFrame.setSize(1240, 780);
                menuFrame.setLocationRelativeTo(null);
                menuFrame.setVisible(true);
            }
        });
    }

    private static void showGameWindow() {
        PiecePoolManager piecePoolManager = new PiecePoolManager();
        GameManager gameManager = new GameManager(piecePoolManager);
        BoardPanel boardPanel = gameManager.GetBoardPanel();
        boardPanel.addMouseListener(new InputHandler(gameManager));

        JFrame gameFrame = new JFrame("Chess 2.0 - Game");
        gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        gameFrame.setResizable(false);

        JPanel boardHost = new JPanel(new GridBagLayout());
        boardHost.add(boardPanel);
        gameFrame.add(boardHost, BorderLayout.CENTER);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setVisible(true);
    }

    private static void showRulebookWindow() {
        JFrame rulebookFrame = new JFrame("Chess 2.0 - Rulebook");
        rulebookFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        rulebookFrame.setContentPane(new RulebookPanel());
        rulebookFrame.setMinimumSize(new Dimension(1040, 680));
        rulebookFrame.setSize(1240, 820);
        rulebookFrame.setLocationRelativeTo(null);
        rulebookFrame.setVisible(true);
    }
}
