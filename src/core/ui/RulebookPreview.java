package core.ui;

import java.awt.Dimension;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.UIManager;

public final class RulebookPreview {
    private RulebookPreview() {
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
                JFrame frame = new JFrame("Rulebook Preview - Chess 2.0");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setContentPane(new RulebookPanel());
                frame.setMinimumSize(new Dimension(1040, 680));
                frame.setSize(1240, 820);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }
        });
    }
}
