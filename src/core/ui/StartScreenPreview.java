package core.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

import core.audio.GameAudio;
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

                UiFonts.installDefaults();
                new PreviewController().showStartScreen();
            }
        });
    }

    private static final class PreviewController {
        private JFrame menuFrame;
        private JFrame gameFrame;
        private JFrame rulebookFrame;

        private void showStartScreen() {
            menuFrame = new JFrame("Chess 2.0");
            menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            menuFrame.setContentPane(new StartScreenPanel(
                    new Runnable() {
                        @Override
                        public void run() {
                            openGame();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            openRulebook();
                        }
                    }));
            menuFrame.setMinimumSize(new Dimension(980, 660));
            menuFrame.setSize(1240, 780);
            menuFrame.setLocationRelativeTo(null);
            menuFrame.setVisible(true);
        }

        private void openGame() {
            if (gameFrame != null && gameFrame.isDisplayable()) {
                gameFrame.toFront();
                return;
            }
            if (rulebookFrame != null && rulebookFrame.isDisplayable()) {
                rulebookFrame.toFront();
                return;
            }

            menuFrame.setVisible(false);
            GameAudio.StopMusic();

            final JFrame frame = new JFrame("Chess 2.0 - Game");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setResizable(false);
            addMenuRestoreListener(frame);
            gameFrame = frame;

            installGame(frame);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }

        private void installGame(final JFrame frame) {
            GameManager gameManager = new GameManager(new PiecePoolManager());
            GameAudio.PlayStartGame();
            GameAudio.PlayInGameMusic();
            final BoardPanel boardPanel = gameManager.GetBoardPanel();
            boardPanel.addMouseListener(new InputHandler(gameManager));
            boardPanel.SetGameOverActions(new Runnable() {
                @Override
                public void run() {
                    if (frame.isDisplayable()) {
                        installGame(frame);
                        frame.pack();
                        frame.revalidate();
                        frame.repaint();
                    }
                }
            }, new Runnable() {
                @Override
                public void run() {
                    if (frame.isDisplayable()) {
                        frame.dispose();
                    }
                }
            });
            frame.setContentPane(createGameScreen(boardPanel));
        }

        private JPanel createGameScreen(BoardPanel boardPanel) {
            JPanel gameScreen = new JPanel(new BorderLayout());
            gameScreen.setBackground(new Color(38, 42, 49));

            JPanel toolbar = new JPanel(new BorderLayout());
            toolbar.setPreferredSize(new Dimension(800, 48));
            toolbar.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 12));
            toolbar.setBackground(new Color(38, 42, 49));

            JLabel title = new JLabel("CHESS 2.0  /  VÁN ĐẤU");
            title.setFont(UiFonts.font(Font.BOLD, 12));
            title.setForeground(new Color(235, 226, 205));
            toolbar.add(title, BorderLayout.CENTER);

            JPanel closeButtonHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            closeButtonHolder.setOpaque(false);
            closeButtonHolder.add(new CloseButton());
            toolbar.add(closeButtonHolder, BorderLayout.EAST);

            JPanel boardHost = new JPanel(new GridBagLayout());
            boardHost.setBackground(new Color(38, 42, 49));
            boardHost.add(boardPanel);

            gameScreen.add(toolbar, BorderLayout.NORTH);
            gameScreen.add(boardHost, BorderLayout.CENTER);
            return gameScreen;
        }

        private void openRulebook() {
            if (rulebookFrame != null && rulebookFrame.isDisplayable()) {
                rulebookFrame.toFront();
                return;
            }
            if (gameFrame != null && gameFrame.isDisplayable()) {
                gameFrame.toFront();
                return;
            }

            menuFrame.setVisible(false);
            GameAudio.StopMusic();

            final JFrame frame = new JFrame("Chess 2.0 - Rulebook");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new RulebookPanel());
            frame.setMinimumSize(new Dimension(1040, 680));
            frame.setSize(1240, 820);
            addMenuRestoreListener(frame);
            rulebookFrame = frame;

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }

        private void addMenuRestoreListener(final JFrame screenFrame) {
            screenFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    if (screenFrame == gameFrame) {
                        gameFrame = null;
                    }
                    if (screenFrame == rulebookFrame) {
                        rulebookFrame = null;
                    }
                    if (menuFrame != null && menuFrame.isDisplayable()) {
                        menuFrame.setVisible(true);
                        menuFrame.toFront();
                        GameAudio.PlayMainMenuMusic();
                    }
                }
            });
        }
    }
}
