package core.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import core.engine.BoardManager;
import core.enums.BuffType;
import core.interfaces.IActivatable;
import core.interfaces.IBoardEffectListener;
import core.interfaces.IMovable;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position;

public class BoardPanel extends JPanel implements IBoardEffectListener {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final int TILE_SIZE = 100;
    private final int ROWS = 8;
    private final int COLS = 8;
    
    private Map<String, Image> imageCache = new HashMap<>();
    private final List<VisualEffect> visualEffects = new ArrayList<>();
    private final Timer effectTimer;
    private BoardManager board; 
    
    private Boolean winner = null;

    public int GetTileSize() {
    	return this.TILE_SIZE;
    }
    
    public BoardPanel(BoardManager boardManager) {
        this.board = boardManager;

        setPreferredSize(new java.awt.Dimension(COLS * TILE_SIZE, ROWS * TILE_SIZE));
        effectTimer = new Timer(16, event -> UpdateVisualEffects());
    }

    @Override
    public void OnShot(Position origin, Position target) {
        AddVisualEffect(new VisualEffect(EffectType.SHOT,
                new Position(origin.x, origin.y), new Position(target.x, target.y), 1));
    }

    @Override
    public void OnExplosion(Position center, int radius) {
        AddVisualEffect(new VisualEffect(EffectType.EXPLOSION,
                new Position(center.x, center.y), null, Math.max(1, radius)));
    }

    @Override
    public void OnSummon(Position position) {
        AddVisualEffect(new VisualEffect(EffectType.SUMMON,
                new Position(position.x, position.y), null, 1));
    }

    private void AddVisualEffect(final VisualEffect effect) {
        Runnable addEffect = new Runnable() {
            @Override
            public void run() {
                visualEffects.add(effect);
                if (!effectTimer.isRunning()) {
                    effectTimer.start();
                }
                repaint();
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            addEffect.run();
        } else {
            SwingUtilities.invokeLater(addEffect);
        }
    }

    private void UpdateVisualEffects() {
        long now = System.nanoTime();
        Iterator<VisualEffect> iterator = visualEffects.iterator();
        while (iterator.hasNext()) {
            VisualEffect effect = iterator.next();
            if (now - effect.startTimeNanos >= effect.durationNanos) {
                iterator.remove();
            }
        }

        if (visualEffects.isEmpty()) {
            effectTimer.stop();
        }
        repaint();
    }

    private void DrawVisualEffects(Graphics2D g2d) {
        long now = System.nanoTime();
        for (VisualEffect effect : visualEffects) {
            double progress = Math.min(1.0,
                    (double) (now - effect.startTimeNanos) / effect.durationNanos);
            Graphics2D effectGraphics = (Graphics2D) g2d.create();
            effectGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (effect.type == EffectType.SHOT) {
                DrawShotEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.EXPLOSION) {
                DrawExplosionEffect(effectGraphics, effect, progress);
            } else {
                DrawSummonEffect(effectGraphics, effect, progress);
            }
            effectGraphics.dispose();
        }
    }

    private void DrawShotEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double startX = (effect.origin.y + 0.5) * TILE_SIZE;
        double startY = (effect.origin.x + 0.5) * TILE_SIZE;
        double targetX = (effect.target.y + 0.5) * TILE_SIZE;
        double targetY = (effect.target.x + 0.5) * TILE_SIZE;
        double headX = startX + (targetX - startX) * progress;
        double headY = startY + (targetY - startY) * progress;
        float fade = (float) (1.0 - progress * 0.45);

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.55f));
        g2d.setColor(new Color(70, 220, 255));
        g2d.setStroke(new BasicStroke(9.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Line2D.Double(startX, startY, headX, headY));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setColor(new Color(235, 255, 255));
        g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Line2D.Double(startX, startY, headX, headY));
        g2d.fill(new Ellipse2D.Double(headX - 7, headY - 7, 14, 14));

        if (progress > 0.65) {
            double impactProgress = (progress - 0.65) / 0.35;
            double impactRadius = 8 + impactProgress * 24;
            g2d.setComposite(AlphaComposite.SrcOver.derive((float) (1.0 - impactProgress)));
            g2d.setColor(new Color(130, 235, 255));
            g2d.setStroke(new BasicStroke(3.0f));
            g2d.draw(new Ellipse2D.Double(targetX - impactRadius, targetY - impactRadius,
                    impactRadius * 2, impactRadius * 2));
        }
    }

    private void DrawExplosionEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double maxRadius = effect.radius * TILE_SIZE * 0.9;
        double ringRadius = maxRadius * (0.25 + progress * 0.75);
        double coreRadius = TILE_SIZE * (0.3 - progress * 0.18);
        float fade = (float) (1.0 - progress);

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.25f));
        g2d.setColor(new Color(255, 75, 12));
        g2d.fill(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setColor(new Color(255, 150, 25));
        g2d.setStroke(new BasicStroke(5.0f));
        g2d.draw(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.8f));
        g2d.setColor(new Color(255, 75, 20));
        g2d.fill(new Ellipse2D.Double(centerX - coreRadius, centerY - coreRadius,
                coreRadius * 2, coreRadius * 2));
        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setColor(new Color(255, 240, 150));
        double flashRadius = coreRadius * 0.45;
        g2d.fill(new Ellipse2D.Double(centerX - flashRadius, centerY - flashRadius,
                flashRadius * 2, flashRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.85f));
        g2d.setColor(new Color(255, 195, 65));
        g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int ray = 0; ray < 12; ray++) {
            double angle = Math.PI * 2.0 * ray / 12.0;
            double innerRadius = coreRadius * 0.8;
            double outerRadius = ringRadius * (1.15 + (ray % 2) * 0.12);
            g2d.draw(new Line2D.Double(
                    centerX + Math.cos(angle) * innerRadius,
                    centerY + Math.sin(angle) * innerRadius,
                    centerX + Math.cos(angle) * outerRadius,
                    centerY + Math.sin(angle) * outerRadius));
        }
    }

    private void DrawSummonEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double ringRadius = TILE_SIZE * (0.12 + progress * 0.38);
        float fade = (float) (1.0 - progress);
        double rotation = progress * Math.PI * 1.5;

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.2f));
        g2d.setColor(new Color(110, 75, 255));
        g2d.fill(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setColor(new Color(150, 115, 255));
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.draw(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        double innerRadius = ringRadius * 0.62;
        g2d.setColor(new Color(120, 235, 255));
        g2d.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10.0f, new float[] { 7.0f, 6.0f }, 0.0f));
        g2d.draw(new Ellipse2D.Double(centerX - innerRadius, centerY - innerRadius,
                innerRadius * 2, innerRadius * 2));

        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int ray = 0; ray < 8; ray++) {
            double angle = rotation + Math.PI * 2.0 * ray / 8.0;
            double particleRadius = ringRadius * (0.78 + (ray % 2) * 0.18);
            double particleX = centerX + Math.cos(angle) * particleRadius;
            double particleY = centerY + Math.sin(angle) * particleRadius;
            double particleSize = 3.0 + (ray % 3);
            g2d.fill(new Ellipse2D.Double(particleX - particleSize,
                    particleY - particleSize, particleSize * 2, particleSize * 2));
            g2d.draw(new Line2D.Double(
                    particleX - Math.cos(angle) * particleSize * 2,
                    particleY - Math.sin(angle) * particleSize * 2,
                    particleX + Math.cos(angle) * particleSize * 2,
                    particleY + Math.sin(angle) * particleSize * 2));
        }

        double flashRadius = TILE_SIZE * 0.28 * (1.0 - progress * 0.7);
        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.65f));
        g2d.setColor(new Color(220, 250, 255));
        g2d.fill(new Ellipse2D.Double(centerX - flashRadius, centerY - flashRadius,
                flashRadius * 2, flashRadius * 2));
    }

    private enum EffectType {
        SHOT,
        EXPLOSION,
        SUMMON
    }

    private static final class VisualEffect {
        private final EffectType type;
        private final Position origin;
        private final Position target;
        private final int radius;
        private final long startTimeNanos = System.nanoTime();
        private final long durationNanos;

        private VisualEffect(EffectType type, Position origin, Position target, int radius) {
            this.type = type;
            this.origin = origin;
            this.target = target;
            this.radius = radius;
            if (type == EffectType.SHOT) {
                this.durationNanos = 260_000_000L;
            } else if (type == EffectType.EXPLOSION) {
                this.durationNanos = 620_000_000L;
            } else {
                this.durationNanos = 760_000_000L;
            }
        }
    }

    private Image GetCachedImage(String fileName) {
        if (!imageCache.containsKey(fileName)) {
            try {
                Image img = ImageIO.read(getClass().getResource("/assets/" + fileName));
                imageCache.put(fileName, img);
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("Không tìm thấy sprite: " + fileName);
                return null;
            }
        }
        return imageCache.get(fileName);
    }

    private void DrawHeart(Graphics2D g2d, int x, int y, int size) {
        // Heart built from a parametric polygon so it scales cleanly with tile size.
        Path2D.Float heart = new Path2D.Float();
        for (int i = 0; i <= 100; i++) {
            double t = (Math.PI * 2.0 * i) / 100.0;
            double px = 16 * Math.pow(Math.sin(t), 3);
            double py = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);

            double normalizedX = (px + 16.0) / 32.0;
            double normalizedY = (17.0 - py) / 30.0;

            float drawX = (float) (x + normalizedX * size);
            float drawY = (float) (y + normalizedY * size);
            if (i == 0) {
                heart.moveTo(drawX, drawY);
            } else {
                heart.lineTo(drawX, drawY);
            }
        }
        heart.closePath();

        g2d.setColor(new Color(220, 20, 60));
        g2d.fill(heart);
    }

    private void DrawPieceHP(Graphics2D g2d, BasePiece piece, int tileX, int tileY) {
        int hp = Math.max(0, piece.GetHP());
        if (hp == 0) return;

        int heartSize = Math.max(1, TILE_SIZE / 10);
        for (int i = 0; i < hp; i++) {
            int row = i / 10;
            int col = i % 10;
            int drawX = tileX + col * heartSize;
            int drawY = tileY + row * heartSize;
            DrawHeart(g2d, drawX, drawY, heartSize);
        }
    }

    private void DrawPieceActivationLeft(Graphics2D g2d, BasePiece piece, int tileX, int tileY) {
        if (!(piece instanceof IActivatable)) return;

        int activationLeft = ((IActivatable) piece).GetActivationLeft();
        if (activationLeft < 0) return;

        int heartSize = Math.max(1, TILE_SIZE / 10);
        Font originalFont = g2d.getFont();
        g2d.setFont(originalFont.deriveFont((float) heartSize));
        FontMetrics metrics = g2d.getFontMetrics();

        String text = String.valueOf(activationLeft);
        int textWidth = metrics.stringWidth(text);
        int drawX = tileX + TILE_SIZE - textWidth - 1;
        int drawY = tileY + TILE_SIZE - 1;

        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.drawString(text, drawX + 1, drawY + 1);
        g2d.setColor(new Color(255, 255, 255));
        g2d.drawString(text, drawX, drawY);

        g2d.setFont(originalFont);
    }

    private void DrawPieceBuffs(Graphics2D g2d, BasePiece piece, int tileX, int tileY) {
        int iconSize = Math.max(1, TILE_SIZE / 5);
        int iconY = tileY + TILE_SIZE - iconSize;
        int iconX = tileX;

        if (piece.HasBuff(BuffType.DEFUSE)) {
            Image defuseImg = GetCachedImage("DEFUSE_BUFF.png");
            if (defuseImg != null) {
                g2d.drawImage(defuseImg, iconX, iconY, iconSize, iconSize, null);
            }
            iconX += iconSize;
        }

        if (piece.HasBuff(BuffType.INSTAKILL)) {
            Image skullImg = GetCachedImage("INSTAKILL_BUFF.png");
            if (skullImg != null) {
                g2d.drawImage(skullImg, iconX, iconY, iconSize, iconSize, null);
            }
        }
    }
    
    private void DrawBoard(Graphics2D g2d) {
    	for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                

            	String tileName = ((row + col) % 2 == 0) ? "W_TILE.png" : "B_TILE.png";
            	Image tileImg = GetCachedImage(tileName); 

            	if (tileImg != null) {
            	    g2d.drawImage(tileImg, col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
            	} else {
            	    if ((row + col) % 2 == 0) {
            	        g2d.setColor(new Color(240, 217, 181)); 
            	    } else {
            	        g2d.setColor(new Color(181, 136, 99));  
            	    }
            	    g2d.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            	}

            	//Draw Pieces
                Position currentPos = new Position(row, col);
                BasePiece piece = board.GetPieceAtPosition(currentPos);
                
                if (piece != null) {
                    String spriteName = piece.GetSpriteName();
                    Image pieceImg = GetCachedImage(spriteName);
                    
                    if (pieceImg != null) {
                        boolean isMirrored = piece.HasBuff(BuffType.MIRRORED);
                        
                        //Draw mirrored pieces with lower opacity
                        if (isMirrored) {
                            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                        }
                        
                        g2d.drawImage(pieceImg, col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
                        
                        if (isMirrored) {
                            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        }
                    }

                    DrawPieceHP(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                    DrawPieceActivationLeft(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                    DrawPieceBuffs(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                }
            }
        }
    }

    private void DrawMoves(Graphics2D g2d) {
    	MoveResult currentValidMoves = null;
    	
    	BasePiece chosenPiece = board.GetChosenPiece();
    	
    	if (chosenPiece != null && chosenPiece instanceof IMovable) {
			currentValidMoves = ((IMovable) chosenPiece).GetReachableSquares(board);
    	}
    	
    	if (currentValidMoves != null) {

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int dotSize = TILE_SIZE / 3;
            int offset = (TILE_SIZE - dotSize) / 2; 

            //Reachable Square green color
            g2d.setColor(new Color(0, 255, 0, 150)); 
            for (Position pos : currentValidMoves.reachableSquares) {
                int drawX = pos.y * TILE_SIZE + offset; 
                int drawY = pos.x * TILE_SIZE + offset;
                g2d.fillOval(drawX, drawY, dotSize, dotSize);
            }

            //Capturable Square green color
            for (Position pos : currentValidMoves.capturableSquares) {
                int drawX = pos.y * TILE_SIZE + offset; 
                int drawY = pos.x * TILE_SIZE + offset;
                g2d.fillOval(drawX, drawY, dotSize, dotSize);
            }
        }
    }
    
    private void DrawActivation(Graphics2D g2d) {
    	BasePiece chosenPiece = board.GetChosenPiece();
    	List<Position> currentValidActivations = null;
    	if (chosenPiece != null && chosenPiece instanceof IActivatable) {
    		currentValidActivations = ((IActivatable) chosenPiece).GetValidActivationSquares(board);
    	}
    	
        if (currentValidActivations != null) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int dotSize = TILE_SIZE / 3;
            int offset = (TILE_SIZE - dotSize) / 2;

            g2d.setColor(new Color(255, 0, 0, 150));
            
            for (Position pos : currentValidActivations) {
                int drawX = pos.y * TILE_SIZE + offset;
                int drawY = pos.x * TILE_SIZE + offset;
                g2d.fillOval(drawX, drawY, dotSize, dotSize);
            }
        }
    }
    
    private void DrawSelectedPiece(Graphics2D g2d) {
    	Position selectedPosition = board.GetChosenPiece() == null ? null : board.GetChosenPiece().GetPosition();
    	
        if (selectedPosition != null) {
            int drawX = selectedPosition.y * TILE_SIZE; 
            int drawY = selectedPosition.x * TILE_SIZE; 

            g2d.setColor(new Color(255, 215, 0)); 
            
            g2d.setStroke(new BasicStroke(3)); 
            
            g2d.drawRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
            
            g2d.setColor(new Color(255, 255, 0, 100));
            g2d.fillRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
        }
    }
    
    public void ShowGameOverScreen(boolean isWhiteWinner) {
        this.winner = isWhiteWinner;
        this.repaint(); 
    }
    
    private void DrawGameOver(Graphics2D g2d) {

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String titleText = "Game Over";
        Color titleColor = new Color(255, 215, 0); // Vàng Gold
        Font titleFont = new Font("Lucida Handwriting", Font.BOLD, 68);
        g2d.setFont(titleFont);
        
        FontMetrics fmTitle = g2d.getFontMetrics();
        int titleX = (getWidth() - fmTitle.stringWidth(titleText)) / 2;
        int titleY = getHeight() / 2 - 30;

        g2d.setColor(Color.BLACK);
        g2d.drawString(titleText, titleX + 4, titleY + 4);
        g2d.setColor(titleColor);
        g2d.drawString(titleText, titleX, titleY);

        String subText = this.winner ? "Team A win" : "Team B win";

        Color subColor = this.winner ? new Color(50, 255, 50) : new Color(50, 200, 255);
        
        Font subFont = new Font("Arial", Font.BOLD, 40);
        g2d.setFont(subFont);
        
        FontMetrics fmSub = g2d.getFontMetrics();
        int subX = (getWidth() - fmSub.stringWidth(subText)) / 2;
        int subY = titleY + 60;

        g2d.setColor(Color.BLACK);
        g2d.drawString(subText, subX + 3, subY + 3);
        g2d.setColor(subColor);
        g2d.drawString(subText, subX, subY);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        if (this.winner != null) {
            this.DrawGameOver(g2d);
            return;
        }
        
        this.DrawBoard(g2d);
        
        this.DrawSelectedPiece(g2d);
        this.DrawMoves(g2d);
        this.DrawActivation(g2d);
        this.DrawVisualEffects(g2d);
        
    }
}