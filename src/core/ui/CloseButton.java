package core.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public final class CloseButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final Color RED = new Color(190, 48, 48);
    private static final Color RED_HOVER = new Color(225, 59, 59);

    private boolean hovered;

    public CloseButton() {
        setPreferredSize(new Dimension(38, 38));
        setMinimumSize(new Dimension(34, 34));
        setMaximumSize(new Dimension(42, 42));
        setToolTipText("Đóng");
        getAccessibleContext().setAccessibleName("Đóng");
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = false;
                repaint();
            }
        });

        addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                java.awt.Window window = SwingUtilities.getWindowAncestor(CloseButton.this);
                if (window != null) {
                    window.dispatchEvent(new java.awt.event.WindowEvent(
                            window, java.awt.event.WindowEvent.WINDOW_CLOSING));
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color background = hovered ? RED_HOVER : RED;
        if (getModel().isPressed()) {
            background = new Color(151, 34, 34);
        }
        g2.setColor(background);
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 9, 9);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int inset = Math.max(11, getWidth() / 3);
        g2.drawLine(inset, inset, getWidth() - inset, getHeight() - inset);
        g2.drawLine(getWidth() - inset, inset, inset, getHeight() - inset);
        g2.dispose();
    }
}
