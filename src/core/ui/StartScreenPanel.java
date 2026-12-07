package core.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import core.audio.GameAudio;

public final class StartScreenPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] ORBIT_SPRITES = {
        "W_PAWN.png",
        "W_KNIGHT.png",
        "W_ORB_12.png",
        "W_CLOWN.png",
        "W_BOMB.png",
        "W_STAR.png",
        "W_DEFUSER.png",
        "W_THREE_HEADED_PAWN.png",
        "B_BLACK_HOLE.png",
        "B_ARCHER_KING.png",
        "B_EATER.png",
        "B_SHOCKWAVE_KING.png"
    };

    private static final Color[] TILE_COLORS = {
        new Color(249, 242, 222),
        new Color(190, 177, 201)
    };

    private final Map<String, BufferedImage> spriteCache = new HashMap<String, BufferedImage>();
    private final Runnable startGameAction;
    private final Runnable rulebookAction;
    private final JLabel eyebrow = new JLabel("MỘT TRÒ CHƠI CHIẾN THUẬT");
    private final JLabel title = new JLabel("CHESS 2.0");
    private final JLabel subtitle = new JLabel("Cờ vua cổ điển. Những quân cờ đặc biệt thay đổi mọi chiến thuật.");
    private final JLabel footer = new JLabel("BẢN DEMO  /  CHỌN MỘT CHẾ ĐỘ ĐỂ BẮT ĐẦU");
    private final CloseButton closeButton = new CloseButton();
    private final MenuButton startButton = new MenuButton("Bắt đầu ván", true);
    private final MenuButton rulebookButton = new MenuButton("Sách luật", false);
    private final MenuButton exitButton = new MenuButton("Thoát", false);
    private final Timer animationTimer;
    private double animationPhase;

    public StartScreenPanel(Runnable startGameAction, Runnable rulebookAction) {
        this.startGameAction = startGameAction;
        this.rulebookAction = rulebookAction;

        setLayout(null);
        setOpaque(true);
        setPreferredSize(new Dimension(1240, 780));
        setBackground(new Color(89, 111, 143));

        configureLabels();
        configureButtons();

        animationTimer = new Timer(32, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                animationPhase += 0.035;
                if (animationPhase > Math.PI * 2.0) {
                    animationPhase -= Math.PI * 2.0;
                }
                repaint();
            }
        });
    }

    private void configureLabels() {
        eyebrow.setFont(UiFonts.font(Font.BOLD, 12));
        eyebrow.setForeground(new Color(248, 231, 189));

        title.setFont(UiFonts.font(Font.BOLD, 62));
        title.setForeground(new Color(252, 248, 234));
        title.setHorizontalAlignment(SwingConstants.LEFT);

        subtitle.setFont(UiFonts.font(Font.PLAIN, 17));
        subtitle.setForeground(new Color(235, 239, 242));

        footer.setFont(UiFonts.font(Font.BOLD, 10));
        footer.setForeground(new Color(214, 223, 235));

        add(eyebrow);
        add(title);
        add(subtitle);
        add(footer);
    }

    private void configureButtons() {
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (StartScreenPanel.this.startGameAction != null) {
                    GameAudio.PlayMove();
                    StartScreenPanel.this.startGameAction.run();
                }
            }
        });

        rulebookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (StartScreenPanel.this.rulebookAction != null) {
                    GameAudio.PlayMove();
                    StartScreenPanel.this.rulebookAction.run();
                }
            }
        });

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                java.awt.Window window = SwingUtilities.getWindowAncestor(StartScreenPanel.this);
                if (window != null) {
                    GameAudio.PlayMove();
                    window.dispatchEvent(new java.awt.event.WindowEvent(
                            window, java.awt.event.WindowEvent.WINDOW_CLOSING));
                }
            }
        });

        add(startButton);
        add(rulebookButton);
        add(exitButton);
        add(closeButton);
    }

    @Override
    public void doLayout() {
        int width = getWidth();
        int height = getHeight();
        int left = Math.max(42, (int) (width * 0.065));
        int textWidth = Math.min(540, width - left * 2);

        eyebrow.setBounds(left, (int) (height * 0.16), textWidth, 24);
        title.setBounds(left - 4, (int) (height * 0.195), textWidth, 82);
        subtitle.setBounds(left + 2, (int) (height * 0.31), textWidth, 54);

        int buttonWidth = Math.min(270, textWidth);
        int buttonHeight = 52;
        int buttonGap = 13;
        int buttonX = left + 2;
        int buttonY = (int) (height * 0.43);
        startButton.setBounds(buttonX, buttonY, buttonWidth, buttonHeight);
        rulebookButton.setBounds(buttonX, buttonY + buttonHeight + buttonGap,
                buttonWidth, buttonHeight);
        exitButton.setBounds(buttonX, buttonY + (buttonHeight + buttonGap) * 2,
                buttonWidth, buttonHeight);

        footer.setBounds(left + 2, height - 46, textWidth, 20);
        closeButton.setBounds(width - 58, 20, 38, 38);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int width = getWidth();
        int height = getHeight();
        drawBackdrop(g2, width, height);
        drawSpiralChessboard(g2, width, height);
        drawOrbitingPieces(g2, width, height);
        drawHeroPiece(g2, width, height);

        g2.dispose();
    }

    private void drawBackdrop(Graphics2D g2, int width, int height) {
        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(86, 108, 143),
                width, height, new Color(134, 151, 174)));
        g2.fillRect(0, 0, width, height);

        int glowX = (int) (width * 0.69);
        int glowY = (int) (height * 0.52);
        int glowRadius = Math.max(width, height);
        for (int ring = 12; ring >= 0; ring--) {
            float alpha = 0.012f + (12 - ring) * 0.004f;
            g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
            int diameter = glowRadius - ring * 42;
            if (diameter > 0) {
                g2.setColor(new Color(236, 239, 246));
                g2.fill(new Ellipse2D.Double(glowX - diameter / 2.0,
                        glowY - diameter / 2.0, diameter, diameter));
            }
        }
        g2.setComposite(AlphaComposite.SrcOver);

        drawStars(g2, width, height);
        drawSpiralLines(g2, glowX, glowY, Math.min(height * 0.52, width * 0.37));
    }

    private void drawStars(Graphics2D g2, int width, int height) {
        for (int i = 0; i < 44; i++) {
            int x = Math.floorMod(i * 193 + 71, Math.max(1, width));
            int y = Math.floorMod(i * 107 + 31, Math.max(1, height));
            int size = 1 + i % 3;
            int alpha = 28 + i % 70;
            g2.setColor(new Color(255, 255, 255, alpha));
            g2.fillOval(x, y, size, size);
        }
    }

    private void drawSpiralChessboard(Graphics2D g2, int width, int height) {
        double centerX = width * 0.69;
        double centerY = height * 0.53;
        double maximumRadius = Math.min(height * 0.52, width * 0.37);
        int ringCount = 8;
        int sectorCount = 32;
        double ringWidth = maximumRadius / ringCount;

        for (int ring = ringCount - 1; ring >= 0; ring--) {
            double innerRadius = ring * ringWidth + 8;
            double outerRadius = (ring + 1) * ringWidth + 8;
            double rotation = ring * 0.095;
            int alpha = 134 - ring * 8;

            for (int sector = 0; sector < sectorCount; sector++) {
                double startAngle = (Math.PI * 2.0 * sector / sectorCount) + rotation;
                double endAngle = (Math.PI * 2.0 * (sector + 1) / sectorCount) + rotation;
                int colorIndex = (ring + sector) % 2;
                Color tileColor = TILE_COLORS[colorIndex];
                g2.setColor(new Color(tileColor.getRed(), tileColor.getGreen(),
                        tileColor.getBlue(), alpha));

                Path2D tile = createAnnularTile(centerX, centerY, innerRadius,
                        outerRadius, startAngle, endAngle);
                g2.fill(tile);
                g2.setColor(new Color(255, 255, 255, 24));
                g2.setStroke(new BasicStroke(0.7f));
                g2.draw(tile);
            }
        }

        g2.setColor(new Color(246, 238, 219, 65));
        g2.setStroke(new BasicStroke(2.0f));
        g2.draw(new Ellipse2D.Double(centerX - 18, centerY - 18, 36, 36));
    }

    private Path2D createAnnularTile(double centerX, double centerY, double innerRadius,
            double outerRadius, double startAngle, double endAngle) {
        Path2D path = new Path2D.Double();
        int arcSteps = 5;

        for (int step = 0; step <= arcSteps; step++) {
            double angle = startAngle + (endAngle - startAngle) * step / arcSteps;
            double x = centerX + Math.cos(angle) * outerRadius;
            double y = centerY + Math.sin(angle) * outerRadius;
            if (step == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }

        for (int step = arcSteps; step >= 0; step--) {
            double angle = startAngle + (endAngle - startAngle) * step / arcSteps;
            double x = centerX + Math.cos(angle) * innerRadius;
            double y = centerY + Math.sin(angle) * innerRadius;
            path.lineTo(x, y);
        }
        path.closePath();
        return path;
    }

    private void drawSpiralLines(Graphics2D g2, double centerX, double centerY, double maxRadius) {
        g2.setStroke(new BasicStroke(2.0f));
        for (int line = 0; line < 3; line++) {
            Path2D spiral = new Path2D.Double();
            double angleOffset = line * Math.PI * 2.0 / 3.0;
            boolean started = false;
            for (double angle = 0; angle <= Math.PI * 5.2; angle += 0.035) {
                double radius = 8 + angle * maxRadius / (Math.PI * 5.2);
                double x = centerX + Math.cos(angle + angleOffset) * radius;
                double y = centerY + Math.sin(angle + angleOffset) * radius * 0.82;
                if (!started) {
                    spiral.moveTo(x, y);
                    started = true;
                } else {
                    spiral.lineTo(x, y);
                }
            }
            g2.setColor(new Color(255, 255, 255, 34));
            g2.draw(spiral);
        }
    }

    private void drawOrbitingPieces(Graphics2D g2, int width, int height) {
        double centerX = width * 0.68;
        double centerY = height * 0.53;
        double maxRadius = Math.min(height * 0.32, width * 0.23);

        for (int i = 0; i < ORBIT_SPRITES.length; i++) {
            double phase = animationPhase + i * Math.PI * 2.0 / ORBIT_SPRITES.length;
            double pulse = (Math.sin(phase * 0.8 + i * 0.4) + 1.0) / 2.0;
            double radius = 24 + pulse * maxRadius;
            double angle = phase + i * 0.18;
            int size = (int) (18 + pulse * 48);
            int x = (int) (centerX + Math.cos(angle) * radius);
            int y = (int) (centerY + Math.sin(angle) * radius * 0.68);
            float opacity = (float) (0.42 + pulse * 0.55);

            g2.setColor(new Color(248, 242, 222, (int) (opacity * 42)));
            g2.fill(new Ellipse2D.Double(x - size * 0.55, y - size * 0.55,
                    size * 1.1, size * 1.1));
            drawSprite(g2, ORBIT_SPRITES[i], x, y, size, opacity);
        }
    }

    private void drawHeroPiece(Graphics2D g2, int width, int height) {
        int centerX = (int) (width * 0.87);
        int centerY = (int) (height * 0.52);
        int size = Math.min(220, (int) (height * 0.32));

        g2.setColor(new Color(245, 240, 225, 28));
        g2.fill(new Ellipse2D.Double(centerX - size * 0.57, centerY - size * 0.57,
                size * 1.14, size * 1.14));
        g2.setColor(new Color(255, 255, 255, 50));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Ellipse2D.Double(centerX - size * 0.57, centerY - size * 0.57,
                size * 1.14, size * 1.14));

        drawSprite(g2, "W_METEOR_KING.png", centerX, centerY, size, 1.0f);
    }

    private void drawSprite(Graphics2D g2, String spriteName, int centerX, int centerY,
            int size, float opacity) {
        BufferedImage sprite = getSprite(spriteName);
        if (sprite == null) {
            return;
        }

        Graphics2D spriteGraphics = (Graphics2D) g2.create();
        spriteGraphics.setComposite(AlphaComposite.SrcOver.derive(opacity));
        spriteGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int x = centerX - size / 2;
        int y = centerY - size / 2;
        spriteGraphics.drawImage(sprite, x, y, size, size, null);
        spriteGraphics.dispose();
    }

    private BufferedImage getSprite(String spriteName) {
        if (spriteCache.containsKey(spriteName)) {
            return spriteCache.get(spriteName);
        }

        BufferedImage sprite = null;
        URL url = getClass().getResource("/assets/" + spriteName);
        if (url != null) {
            try {
                sprite = ImageIO.read(url);
            } catch (IOException exception) {
                System.err.println("Không thể đọc sprite " + spriteName + ": " + exception.getMessage());
            }
        } else {
            System.err.println("Không tìm thấy sprite /assets/" + spriteName);
        }
        spriteCache.put(spriteName, sprite);
        return sprite;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
        GameAudio.PlayMainMenuMusic();
    }

    @Override
    public void removeNotify() {
        animationTimer.stop();
        GameAudio.StopMusic();
        super.removeNotify();
    }

    private static final class MenuButton extends JButton {
        private static final long serialVersionUID = 1L;

        private final boolean primary;
        private boolean hovered;

        private MenuButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(UiFonts.font(Font.BOLD, 16));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setForeground(primary ? new Color(46, 54, 68) : new Color(250, 246, 234));
            setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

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
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = primary ? new Color(246, 240, 222, 245) : new Color(48, 61, 82, 205);
            if (hovered) {
                fill = primary ? new Color(255, 250, 235) : new Color(76, 91, 116, 235);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

            Color outline = primary ? new Color(255, 255, 255, 195) : new Color(230, 230, 230, 95);
            g2.setColor(outline);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
            g2.dispose();

            super.paintComponent(graphics);
        }
    }
}
