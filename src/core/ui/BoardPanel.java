package core.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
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

import core.audio.GameAudio;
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
    private boolean blackInitialSwapMode;
    private boolean choosingTokenMode;
    
    private Boolean winner = null;
    private BufferedImage frozenBlurredBoard;
    private Runnable replayAction;
    private Runnable closeAction;

    public int GetTileSize() {
    	return this.TILE_SIZE;
    }

    public void SetBlackInitialSwapMode(boolean enabled) {
        this.blackInitialSwapMode = enabled;
        repaint();
    }

    public void SetChoosingTokenMode(boolean enabled) {
        this.choosingTokenMode = enabled;
        repaint();
    }

    public void SetGameOverActions(Runnable replayAction, Runnable closeAction) {
        this.replayAction = replayAction;
        this.closeAction = closeAction;
    }
    
    public BoardPanel(BoardManager boardManager) {
        this.board = boardManager;

        setPreferredSize(new java.awt.Dimension(COLS * TILE_SIZE, ROWS * TILE_SIZE));
        effectTimer = new Timer(16, event -> UpdateVisualEffects());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                HandleGameOverClick(event);
            }
        });
    }

    private void HandleGameOverClick(MouseEvent event) {
        if (winner == null) {
            return;
        }

        if (GetGameOverCloseBounds().contains(event.getPoint())) {
            if (closeAction != null) {
                GameAudio.PlayMove();
                closeAction.run();
            }
            return;
        }

        if (GetGameOverReplayBounds().contains(event.getPoint()) && replayAction != null) {
            GameAudio.PlayMove();
            replayAction.run();
        }
    }

    @Override
    public void OnShot(Position origin, Position target) {
        GameAudio.PlayShot();
        AddVisualEffect(new VisualEffect(EffectType.SHOT,
                new Position(origin.x, origin.y), new Position(target.x, target.y), 1));
    }

    @Override
    public void OnMove(Position origin, Position target) {
        GameAudio.PlayMove();
    }

    @Override
    public void OnCapture(Position target) {
        GameAudio.PlayCapture();
    }

    @Override
    public void OnOrbFusion(Position target) {
        GameAudio.PlayOrbFusion();
    }

    @Override
    public void OnEaterFeed(Position position) {
        GameAudio.PlayEater();
    }

    @Override
    public void OnConsumable(Position position) {
        GameAudio.PlayConsumable();
    }

    @Override
    public void OnExplosion(Position center, int radius) {
        OnExplosion(center, radius, 1.0);
    }

    @Override
    public void OnExplosion(Position center, int radius, double visualScale) {
        GameAudio.PlayExplosion();
        AddVisualEffect(new VisualEffect(EffectType.EXPLOSION,
                new Position(center.x, center.y), null, Math.max(1, radius), visualScale));
    }

    @Override
    public void OnSummon(Position position) {
        GameAudio.PlaySummon();
        AddVisualEffect(new VisualEffect(EffectType.SUMMON,
                new Position(position.x, position.y), null, 1));
    }

    @Override
    public void OnSlash(Position origin, int forwardDirection) {
        AddVisualEffect(new VisualEffect(EffectType.SLASH,
                new Position(origin.x, origin.y), null, 1, forwardDirection));
    }

    @Override
    public void OnSacrifice(Position position) {
        AddVisualEffect(new VisualEffect(EffectType.SACRIFICE,
                new Position(position.x, position.y), null, 1));
    }

    @Override
    public void OnNuke(Position center, int radius) {
        GameAudio.PlayExplosion();
        AddVisualEffect(new VisualEffect(EffectType.NUKE,
                new Position(center.x, center.y), null, Math.max(1, radius)));
    }

    @Override
    public void OnShockwave(int forwardDirection) {
        GameAudio.PlayShockwave();
        AddVisualEffect(new VisualEffect(EffectType.SHOCKWAVE,
                null, null, 1, forwardDirection));
    }

    @Override
    public void OnSwap(Position firstPosition, Position secondPosition) {
        GameAudio.PlayTeleport();
        AddVisualEffect(new VisualEffect(EffectType.SWAP,
                new Position(firstPosition.x, firstPosition.y),
                new Position(secondPosition.x, secondPosition.y), 1));
    }

    @Override
    public void OnBlackHole(Position center) {
        GameAudio.PlayBlackHole();
        AddVisualEffect(new VisualEffect(EffectType.BLACK_HOLE,
                new Position(center.x, center.y), null, 1));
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
            } else if (effect.type == EffectType.SUMMON) {
                DrawSummonEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.SACRIFICE) {
                DrawSacrificeEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.NUKE) {
                DrawNukeEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.SHOCKWAVE) {
                DrawShockwaveEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.SWAP) {
                DrawSwapEffect(effectGraphics, effect, progress);
            } else if (effect.type == EffectType.BLACK_HOLE) {
                DrawBlackHoleEffect(effectGraphics, effect, progress);
            } else {
                DrawSlashEffect(effectGraphics, effect, progress);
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
        g2d.translate(centerX, centerY);
        g2d.scale(effect.visualScale, effect.visualScale);
        g2d.translate(-centerX, -centerY);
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

    private void DrawBlackHoleEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double outerRadius = TILE_SIZE * 0.62;
        double coreRadius = TILE_SIZE * (0.1 + progress * 0.13);
        float fade = (float) (1.0 - progress);
        double rotation = progress * Math.PI * 4.0;

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.32f));
        g2d.setColor(new Color(36, 16, 68));
        g2d.fill(new Ellipse2D.Double(centerX - outerRadius, centerY - outerRadius,
                outerRadius * 2, outerRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.8f));
        for (int arm = 0; arm < 3; arm++) {
            Path2D.Double spiral = new Path2D.Double();
            double armOffset = Math.PI * 2.0 * arm / 3.0 + rotation;
            int steps = 48;
            for (int step = 0; step <= steps; step++) {
                double progressAlongSpiral = (double) step / steps;
                double angle = armOffset + progressAlongSpiral * Math.PI * 2.2;
                double radius = outerRadius * (0.94 - progressAlongSpiral * 0.78);
                double x = centerX + Math.cos(angle) * radius;
                double y = centerY + Math.sin(angle) * radius;
                if (step == 0) {
                    spiral.moveTo(x, y);
                } else {
                    spiral.lineTo(x, y);
                }
            }
            g2d.setColor(arm == 1
                    ? new Color(160, 130, 220)
                    : new Color(95, 75, 145));
            g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.draw(spiral);
        }

        for (int particle = 0; particle < 12; particle++) {
            double particleProgress = Math.min(1.0, progress * 1.25);
            double angle = Math.PI * 2.0 * particle / 12.0
                    + rotation * (particle % 2 == 0 ? 1.0 : -1.0);
            double radius = outerRadius * (1.0 - particleProgress);
            double x = centerX + Math.cos(angle) * radius;
            double y = centerY + Math.sin(angle) * radius;
            double particleSize = 2.0 + (particle % 3);

            g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.3f));
            g2d.setColor(Color.WHITE);
            g2d.fill(new Ellipse2D.Double(x - particleSize * 2.2, y - particleSize * 2.2,
                    particleSize * 4.4, particleSize * 4.4));
            g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
            g2d.fill(new Ellipse2D.Double(x - particleSize, y - particleSize,
                    particleSize * 2, particleSize * 2));
        }

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.9f));
        g2d.setColor(new Color(10, 7, 18));
        g2d.fill(new Ellipse2D.Double(centerX - coreRadius, centerY - coreRadius,
                coreRadius * 2, coreRadius * 2));
        g2d.setColor(new Color(190, 170, 235));
        g2d.setStroke(new BasicStroke(2.0f));
        double rimRadius = coreRadius * 1.18;
        g2d.draw(new Ellipse2D.Double(centerX - rimRadius, centerY - rimRadius,
                rimRadius * 2, rimRadius * 2));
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

    private void DrawSlashEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double facingAngle = effect.forwardDirection < 0 ? -Math.PI / 2.0 : Math.PI / 2.0;
        double sweepDirection = effect.forwardDirection < 0 ? 1.0 : -1.0;
        double startAngle = facingAngle - sweepDirection * Math.toRadians(60.0);
        double currentAngle = startAngle
                + sweepDirection * Math.toRadians(120.0) * progress;
        double radius = TILE_SIZE * Math.sqrt(2.0);
        float fade = (float) (1.0 - progress);

        Path2D.Double fan = new Path2D.Double();
        fan.moveTo(centerX, centerY);
        fan.lineTo(centerX + Math.cos(startAngle) * radius,
                centerY + Math.sin(startAngle) * radius);
        int arcSteps = Math.max(1, (int) Math.ceil(36.0 * progress));
        for (int step = 1; step <= arcSteps; step++) {
            double angle = startAngle + (currentAngle - startAngle) * step / arcSteps;
            fan.lineTo(centerX + Math.cos(angle) * radius,
                    centerY + Math.sin(angle) * radius);
        }
        fan.closePath();

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.24f));
        g2d.setColor(Color.WHITE);
        g2d.fill(fan);

        Path2D.Double arcTrail = new Path2D.Double();
        for (int step = 0; step <= arcSteps; step++) {
            double angle = startAngle + (currentAngle - startAngle) * step / arcSteps;
            double x = centerX + Math.cos(angle) * radius;
            double y = centerY + Math.sin(angle) * radius;
            if (step == 0) {
                arcTrail.moveTo(x, y);
            } else {
                arcTrail.lineTo(x, y);
            }
        }
        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.75f));
        g2d.setColor(new Color(255, 255, 255));
        g2d.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(arcTrail);

        double bladeX = centerX + Math.cos(currentAngle) * radius;
        double bladeY = centerY + Math.sin(currentAngle) * radius;
        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Line2D.Double(centerX, centerY, bladeX, bladeY));
    }

    private void DrawSacrificeEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double fade = 1.0 - progress;
        double ringRadius = TILE_SIZE * (0.12 + progress * 0.38);
        double rise = TILE_SIZE * progress * 0.55;

        g2d.setComposite(AlphaComposite.SrcOver.derive((float) (fade * 0.28)));
        g2d.setColor(new Color(130, 55, 220));
        g2d.fill(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive((float) fade));
        g2d.setColor(new Color(205, 155, 255));
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.draw(new Ellipse2D.Double(centerX - ringRadius, centerY - ringRadius,
                ringRadius * 2, ringRadius * 2));

        g2d.setColor(new Color(255, 230, 160));
        g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(new Line2D.Double(centerX, centerY + TILE_SIZE * 0.2,
                centerX, centerY - rise));

        for (int particle = 0; particle < 8; particle++) {
            double angle = Math.PI * 2.0 * particle / 8.0 + progress * Math.PI;
            double distance = TILE_SIZE * (0.12 + progress * 0.28);
            double x = centerX + Math.cos(angle) * distance;
            double y = centerY + Math.sin(angle) * distance - rise;
            double size = 4.0 + (particle % 3) * 2.0;
            g2d.setColor(particle % 2 == 0
                    ? new Color(225, 190, 255)
                    : new Color(255, 218, 130));
            g2d.fill(new Ellipse2D.Double(x - size, y - size, size * 2, size * 2));
        }
    }

    private void DrawNukeEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double centerX = (effect.origin.y + 0.5) * TILE_SIZE;
        double centerY = (effect.origin.x + 0.5) * TILE_SIZE;
        double maxRadius = effect.radius * TILE_SIZE * 0.9;
        double shockwaveRadius = maxRadius * (0.08 + progress * 0.92);
        float fade = (float) (1.0 - progress);
        double cloudScale = 0.45 + progress * 0.75;
        double cloudWidth = TILE_SIZE * cloudScale;
        double cloudHeight = TILE_SIZE * cloudScale * 0.55;
        double cloudY = centerY - TILE_SIZE * (0.12 + progress * 0.48);
        double stemWidth = cloudWidth * 0.28;
        double stemHeight = cloudHeight * 0.9;

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.18f));
        g2d.setColor(new Color(255, 96, 20));
        g2d.fill(new Ellipse2D.Double(centerX - shockwaveRadius, centerY - shockwaveRadius,
                shockwaveRadius * 2, shockwaveRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade));
        g2d.setColor(new Color(255, 190, 75));
        g2d.setStroke(new BasicStroke(5.0f));
        g2d.draw(new Ellipse2D.Double(centerX - shockwaveRadius, centerY - shockwaveRadius,
                shockwaveRadius * 2, shockwaveRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.9f));
        g2d.setColor(new Color(255, 116, 28));
        g2d.fill(new Ellipse2D.Double(centerX - stemWidth / 2.0,
                cloudY + cloudHeight * 0.45, stemWidth, stemHeight));
        g2d.fill(new Ellipse2D.Double(centerX - cloudWidth * 0.36, cloudY + cloudHeight * 0.18,
                cloudWidth * 0.72, cloudHeight * 0.62));
        g2d.fill(new Ellipse2D.Double(centerX - cloudWidth * 0.5, cloudY + cloudHeight * 0.38,
                cloudWidth * 0.52, cloudHeight * 0.48));
        g2d.fill(new Ellipse2D.Double(centerX - cloudWidth * 0.02, cloudY + cloudHeight * 0.34,
                cloudWidth * 0.52, cloudHeight * 0.48));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.85f));
        g2d.setColor(new Color(255, 238, 170));
        double flashRadius = TILE_SIZE * (0.34 - progress * 0.22);
        g2d.fill(new Ellipse2D.Double(centerX - flashRadius, centerY - flashRadius,
                flashRadius * 2, flashRadius * 2));

        g2d.setComposite(AlphaComposite.SrcOver.derive(fade * 0.65f));
        g2d.setColor(new Color(255, 225, 150));
        g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int ray = 0; ray < 16; ray++) {
            double angle = Math.PI * 2.0 * ray / 16.0;
            double innerRadius = flashRadius * 0.8;
            double outerRadius = shockwaveRadius * (1.1 + (ray % 2) * 0.12);
            g2d.draw(new Line2D.Double(
                    centerX + Math.cos(angle) * innerRadius,
                    centerY + Math.sin(angle) * innerRadius,
                    centerX + Math.cos(angle) * outerRadius,
                    centerY + Math.sin(angle) * outerRadius));
        }
    }

    private void DrawShockwaveEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        double waveMargin = TILE_SIZE * 0.6;
        double travelDistance = getHeight() + waveMargin * 2.0;
        double waveY;
        if (effect.forwardDirection > 0) {
            waveY = -waveMargin + travelDistance * progress;
        } else {
            waveY = getHeight() + waveMargin - travelDistance * progress;
        }

        double trailLength = TILE_SIZE * 1.8;
        double trailStart;
        double trailEnd;
        Color trailStartColor;
        Color trailEndColor;
        if (effect.forwardDirection > 0) {
            trailStart = waveY - trailLength;
            trailEnd = waveY;
            trailStartColor = new Color(255, 255, 255, 0);
            trailEndColor = new Color(245, 252, 255, 150);
        } else {
            trailStart = waveY;
            trailEnd = waveY + trailLength;
            trailStartColor = new Color(245, 252, 255, 150);
            trailEndColor = new Color(255, 255, 255, 0);
        }

        g2d.setPaint(new java.awt.GradientPaint(0.0f, (float) trailStart, trailStartColor,
                0.0f, (float) trailEnd, trailEndColor));
        g2d.fillRect(0, (int) Math.floor(Math.min(trailStart, trailEnd)),
                getWidth(), (int) Math.ceil(Math.abs(trailEnd - trailStart)));

        Path2D.Double waveFront = new Path2D.Double();
        double amplitude = 10.0;
        waveFront.moveTo(0.0, waveY + Math.sin(progress * Math.PI * 8.0) * amplitude);
        for (int x = 8; x <= getWidth(); x += 8) {
            double y = waveY + Math.sin(x * 0.035 + progress * Math.PI * 8.0) * amplitude;
            waveFront.lineTo(x, y);
        }

        g2d.setColor(new Color(225, 246, 255, 150));
        g2d.setStroke(new BasicStroke(22.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(waveFront);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(waveFront);
        g2d.setColor(new Color(255, 255, 255, 210));
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.draw(new Line2D.Double(0.0, waveY, getWidth(), waveY));
    }

    private void DrawSwapEffect(Graphics2D g2d, VisualEffect effect, double progress) {
        DrawSwapVortex(g2d, effect.origin, progress);
        DrawSwapVortex(g2d, effect.target, progress);
    }

    private void DrawSwapVortex(Graphics2D g2d, Position position, double progress) {
        double centerX = (position.y + 0.5) * TILE_SIZE;
        double centerY = (position.x + 0.5) * TILE_SIZE;
        double fade = 1.0 - progress;
        double maxRadius = TILE_SIZE * (0.12 + progress * 0.38);
        double rotation = progress * Math.PI * 6.0;

        g2d.setComposite(AlphaComposite.SrcOver.derive((float) (fade * 0.22)));
        g2d.setColor(new Color(132, 52, 220));
        g2d.fill(new Ellipse2D.Double(centerX - maxRadius, centerY - maxRadius * 0.72,
                maxRadius * 2, maxRadius * 1.44));

        g2d.setComposite(AlphaComposite.SrcOver.derive((float) fade));
        for (int spiralIndex = 0; spiralIndex < 2; spiralIndex++) {
            Path2D.Double spiral = new Path2D.Double();
            int steps = 72;
            double phase = rotation + spiralIndex * Math.PI;
            for (int step = 0; step <= steps; step++) {
                double progressAlongSpiral = (double) step / steps;
                double angle = phase + progressAlongSpiral * Math.PI * 4.0;
                double radius = maxRadius * (0.12 + progressAlongSpiral * 0.88);
                double x = centerX + Math.cos(angle) * radius;
                double y = centerY + Math.sin(angle) * radius * 0.72;
                if (step == 0) {
                    spiral.moveTo(x, y);
                } else {
                    spiral.lineTo(x, y);
                }
            }

            g2d.setColor(spiralIndex == 0
                    ? new Color(220, 180, 255)
                    : new Color(155, 90, 245));
            g2d.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.draw(spiral);
        }

        double coreRadius = TILE_SIZE * 0.07 * fade;
        g2d.setColor(new Color(245, 225, 255));
        g2d.fill(new Ellipse2D.Double(centerX - coreRadius, centerY - coreRadius,
                coreRadius * 2, coreRadius * 2));
    }

    private enum EffectType {
        SHOT,
        EXPLOSION,
        SUMMON,
        SLASH,
        SACRIFICE,
        NUKE,
        SHOCKWAVE,
        SWAP,
        BLACK_HOLE
    }

    private static final class VisualEffect {
        private final EffectType type;
        private final Position origin;
        private final Position target;
        private final int radius;
        private final int forwardDirection;
        private final double visualScale;
        private final long startTimeNanos = System.nanoTime();
        private final long durationNanos;

        private VisualEffect(EffectType type, Position origin, Position target, int radius) {
            this(type, origin, target, radius, 0, 1.0);
        }

        private VisualEffect(EffectType type, Position origin, Position target, int radius,
                double visualScale) {
            this(type, origin, target, radius, 0, visualScale);
        }

        private VisualEffect(EffectType type, Position origin, Position target, int radius,
                int forwardDirection) {
            this(type, origin, target, radius, forwardDirection, 1.0);
        }

        private VisualEffect(EffectType type, Position origin, Position target, int radius,
                int forwardDirection, double visualScale) {
            this.type = type;
            this.origin = origin;
            this.target = target;
            this.radius = radius;
            this.forwardDirection = forwardDirection;
            this.visualScale = visualScale;
            if (type == EffectType.SHOT) {
                this.durationNanos = 260_000_000L;
            } else if (type == EffectType.EXPLOSION) {
                this.durationNanos = 620_000_000L;
            } else if (type == EffectType.SLASH) {
                this.durationNanos = 360_000_000L;
            } else if (type == EffectType.SACRIFICE) {
                this.durationNanos = 720_000_000L;
            } else if (type == EffectType.NUKE) {
                this.durationNanos = 1_100_000_000L;
            } else if (type == EffectType.SHOCKWAVE) {
                this.durationNanos = 900_000_000L;
            } else if (type == EffectType.SWAP) {
                this.durationNanos = 800_000_000L;
            } else if (type == EffectType.BLACK_HOLE) {
                this.durationNanos = 1_000_000_000L;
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

        for (BuffType buff : BuffType.values()) {
            if (piece.HasBuff(buff)) {
                DrawBuffIcon(g2d, buff, iconX, iconY, iconSize);
                iconX += iconSize;
            }
        }
    }

    private void DrawBuffIcon(Graphics2D g2d, BuffType buff, int x, int y, int size) {
        String spriteName = null;
        String label = null;
        Color background = new Color(65, 77, 95, 235);

        switch (buff) {
        case DEFUSE:
            spriteName = "DEFUSE_BUFF.png";
            label = "DEF";
            background = new Color(55, 150, 100, 235);
            break;
        case INSTAKILL:
            spriteName = "INSTAKILL_BUFF.png";
            label = "1K";
            background = new Color(175, 55, 55, 235);
            break;
        case MIRRORED:
            label = "MIR";
            background = new Color(125, 85, 180, 235);
            break;
        case PARALYZED:
            label = "PAR";
            background = new Color(205, 135, 35, 235);
            break;
        case EXODIA_WIN:
            label = "EXO";
            background = new Color(195, 145, 35, 235);
            break;
        default:
            return;
        }

        Image icon = spriteName == null ? null : GetCachedImage(spriteName);
        if (icon != null) {
            g2d.drawImage(icon, x, y, size, size, null);
            return;
        }

        g2d.setColor(background);
        g2d.fillRoundRect(x, y, size, size, Math.max(3, size / 4), Math.max(3, size / 4));
        if (buff == BuffType.PARALYZED) {
            g2d.setColor(Color.WHITE);
            DrawStar(g2d, x + size / 2 - size / 8, y + size / 2 + size / 10,
                    Math.max(2, size / 4), Math.max(1, size / 9), -Math.PI / 2.0);
            DrawStar(g2d, x + size / 2 + size / 4, y + size / 2 - size / 5,
                    Math.max(2, size / 6), Math.max(1, size / 12), -Math.PI / 3.0);
        } else {
            Font originalFont = g2d.getFont();
            g2d.setFont(originalFont.deriveFont(Font.BOLD, Math.max(7.0f, size * 0.38f)));
            FontMetrics metrics = g2d.getFontMetrics();
            g2d.setColor(Color.WHITE);
            g2d.drawString(label, x + (size - metrics.stringWidth(label)) / 2,
                    y + (size - metrics.getHeight()) / 2 + metrics.getAscent());
            g2d.setFont(originalFont);
        }
    }

    private void DrawParalyzedEffect(Graphics2D g2d, int tileX, int tileY) {
        Graphics2D dizzyGraphics = (Graphics2D) g2d.create();
        dizzyGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        dizzyGraphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dizzyGraphics.setColor(new Color(255, 218, 92, 220));
        dizzyGraphics.drawArc(tileX + 19, tileY + 8, 62, 31, 205, 135);
        dizzyGraphics.setColor(new Color(192, 143, 250, 210));
        dizzyGraphics.drawArc(tileX + 20, tileY + 11, 60, 31, 24, 135);
        dizzyGraphics.setColor(new Color(255, 231, 138, 240));
        DrawStar(dizzyGraphics, tileX + 28, tileY + 28, 8, 3, -Math.PI / 2.0);
        DrawStar(dizzyGraphics, tileX + TILE_SIZE / 2, tileY + 14, 11, 4, -Math.PI / 2.0);
        DrawStar(dizzyGraphics, tileX + 72, tileY + 26, 7, 3, -Math.PI / 3.0);
        dizzyGraphics.dispose();
    }

    private void DrawStar(Graphics2D g2d, int centerX, int centerY,
            int outerRadius, int innerRadius, double rotation) {
        Path2D.Double star = new Path2D.Double();
        for (int point = 0; point < 10; point++) {
            double angle = rotation + Math.PI * point / 5.0;
            int radius = point % 2 == 0 ? outerRadius : innerRadius;
            double x = centerX + Math.cos(angle) * radius;
            double y = centerY + Math.sin(angle) * radius;
            if (point == 0) {
                star.moveTo(x, y);
            } else {
                star.lineTo(x, y);
            }
        }
        star.closePath();
        g2d.fill(star);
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

					if (piece.HasBuff(BuffType.PARALYZED)) {
						DrawParalyzedEffect(g2d, col * TILE_SIZE, row * TILE_SIZE);
					}
                    DrawPieceHP(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                    DrawPieceActivationLeft(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                    DrawPieceBuffs(g2d, piece, col * TILE_SIZE, row * TILE_SIZE);
                }
            }
        }
    }

    private void DrawMoves(Graphics2D g2d) {
        if (choosingTokenMode) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int dotSize = TILE_SIZE / 3;
            int offset = (TILE_SIZE - dotSize) / 2;
            g2d.setColor(new Color(0, 255, 0, 150));
            for (Position position : board.GetTokenPositions()) {
                DrawMoveMarker(g2d, position, dotSize, offset);
            }
            return;
        }

    	BasePiece chosenPiece = board.GetChosenPiece();
        if (chosenPiece == null) return;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int dotSize = TILE_SIZE / 3;
        int offset = (TILE_SIZE - dotSize) / 2;

        g2d.setColor(new Color(0, 255, 0, 150));
        if (blackInitialSwapMode) {
            for (Position position : board.GetAllyPositions(false)) {
                if (!position.equals(chosenPiece.GetPosition())) {
                    DrawMoveMarker(g2d, position, dotSize, offset);
                }
            }
            return;
        }

        if (chosenPiece instanceof IMovable && !chosenPiece.HasBuff(BuffType.PARALYZED)) {
            MoveResult currentValidMoves = ((IMovable) chosenPiece).GetReachableSquares(board);
            for (Position position : currentValidMoves.reachableSquares) {
                DrawMoveMarker(g2d, position, dotSize, offset);
            }
            for (Position position : currentValidMoves.capturableSquares) {
                DrawMoveMarker(g2d, position, dotSize, offset);
            }
        }
    }

    private void DrawMoveMarker(Graphics2D g2d, Position position, int dotSize, int offset) {
        int drawX = position.y * TILE_SIZE + offset;
        int drawY = position.x * TILE_SIZE + offset;
        g2d.fillOval(drawX, drawY, dotSize, dotSize);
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
        this.frozenBlurredBoard = CaptureBlurredBoard();
        this.winner = isWhiteWinner;
        this.repaint(); 
    }
    
    private BufferedImage CaptureBlurredBoard() {
        int width = Math.max(COLS * TILE_SIZE, getWidth());
        int height = Math.max(ROWS * TILE_SIZE, getHeight());
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(getBackground());
        graphics.fillRect(0, 0, width, height);
        DrawBoard(graphics);
        DrawSelectedPiece(graphics);
        DrawMoves(graphics);
        if (!blackInitialSwapMode) {
            DrawActivation(graphics);
        }
        DrawVisualEffects(graphics);
        graphics.dispose();

        return BlurBoardImage(image);
    }

    private BufferedImage BlurBoardImage(BufferedImage source) {
        int kernelSize = 9;
        float sigma = 2.2f;
        float[] weights = new float[kernelSize * kernelSize];
        float totalWeight = 0.0f;
        int radius = kernelSize / 2;
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                float weight = (float) Math.exp(-(x * x + y * y) / (2.0f * sigma * sigma));
                weights[(y + radius) * kernelSize + x + radius] = weight;
                totalWeight += weight;
            }
        }
        for (int index = 0; index < weights.length; index++) {
            weights[index] /= totalWeight;
        }

        Kernel kernel = new Kernel(kernelSize, kernelSize, weights);
        ConvolveOp blur = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        BufferedImage blurred = new BufferedImage(
                source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        blur.filter(source, blurred);
        BufferedImage softened = new BufferedImage(
                source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        blur.filter(blurred, softened);
        return softened;
    }

    private Rectangle GetGameOverCardBounds() {
        int cardWidth = Math.min(480, Math.max(320, getWidth() - 40));
        int cardHeight = 300;
        return new Rectangle(
                (getWidth() - cardWidth) / 2,
                (getHeight() - cardHeight) / 2,
                cardWidth,
                cardHeight);
    }

    private Rectangle GetGameOverCloseBounds() {
        Rectangle card = GetGameOverCardBounds();
        return new Rectangle(card.x + card.width - 56, card.y + 18, 38, 38);
    }

    private Rectangle GetGameOverReplayBounds() {
        Rectangle card = GetGameOverCardBounds();
        int buttonWidth = Math.min(320, card.width - 64);
        return new Rectangle(
                card.x + (card.width - buttonWidth) / 2,
                card.y + 204,
                buttonWidth,
                54);
    }

    private void DrawGameOver(Graphics2D g2d) {
        if (frozenBlurredBoard != null) {
            g2d.drawImage(frozenBlurredBoard, 0, 0, getWidth(), getHeight(), null);
        } else {
            g2d.setColor(new Color(35, 38, 46));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
        g2d.setColor(new Color(6, 8, 14, 105));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Rectangle card = GetGameOverCardBounds();
        g2d.setColor(new Color(22, 25, 34, 235));
        g2d.fillRoundRect(card.x, card.y, card.width, card.height, 26, 26);
        g2d.setColor(new Color(225, 190, 110, 210));
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.drawRoundRect(card.x, card.y, card.width, card.height, 26, 26);

        String titleText = "GAME OVER";
        g2d.setFont(UiFonts.font(Font.BOLD, 40));
        FontMetrics fmTitle = g2d.getFontMetrics();
        int titleX = card.x + (card.width - fmTitle.stringWidth(titleText)) / 2;
        int titleY = card.y + 82;
        g2d.setColor(new Color(255, 222, 150));
        g2d.drawString(titleText, titleX, titleY);

        String subText = this.winner ? "Team A chiến thắng" : "Team B chiến thắng";
        g2d.setFont(UiFonts.font(Font.BOLD, 24));
        FontMetrics fmSub = g2d.getFontMetrics();
        int subX = card.x + (card.width - fmSub.stringWidth(subText)) / 2;
        g2d.setColor(Color.WHITE);
        g2d.drawString(subText, subX, card.y + 132);

        Rectangle replay = GetGameOverReplayBounds();
        g2d.setColor(new Color(47, 133, 92));
        g2d.fillRoundRect(replay.x, replay.y, replay.width, replay.height, 14, 14);
        g2d.setColor(new Color(117, 223, 165));
        g2d.drawRoundRect(replay.x, replay.y, replay.width, replay.height, 14, 14);
        String replayText = "Chơi lại";
        g2d.setFont(UiFonts.font(Font.BOLD, 22));
        FontMetrics fmReplay = g2d.getFontMetrics();
        g2d.setColor(Color.WHITE);
        g2d.drawString(replayText,
                replay.x + (replay.width - fmReplay.stringWidth(replayText)) / 2,
                replay.y + 35);

        Rectangle close = GetGameOverCloseBounds();
        g2d.setColor(new Color(190, 48, 48));
        g2d.fillRoundRect(close.x, close.y, close.width, close.height, 9, 9);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int inset = 12;
        g2d.drawLine(close.x + inset, close.y + inset,
                close.x + close.width - inset, close.y + close.height - inset);
        g2d.drawLine(close.x + close.width - inset, close.y + inset,
                close.x + inset, close.y + close.height - inset);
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
        if (!blackInitialSwapMode) {
            this.DrawActivation(g2d);
        }
        this.DrawVisualEffects(g2d);
        
    }
}