package core.engine;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import core.enums.BuffType;
import core.interfaces.IActivatable;
import core.interfaces.IMovable;
import core.pieces.BasePiece;
import core.utils.MoveResult;
import core.utils.Position; // Khả năng cao Position nằm ở đây hoặc core.utils

public class BoardPanel extends JPanel {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final int TILE_SIZE = 100;
    private final int ROWS = 8;
    private final int COLS = 8;
    
    private Map<String, Image> imageCache = new HashMap<>();
    private BoardManager board; 
    
    private Boolean winner = null;

    public int GetTileSize() {
    	return this.TILE_SIZE;
    }
    
    public BoardPanel(BoardManager boardManager) {
        this.board = boardManager;

        setPreferredSize(new java.awt.Dimension(COLS * TILE_SIZE, ROWS * TILE_SIZE));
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

            g2d.setColor(new Color(255, 0, 0, 150)); // Màu đỏ trong suốt
            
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
            int drawX = selectedPosition.y * TILE_SIZE; // Cột
            int drawY = selectedPosition.x * TILE_SIZE; // Hàng

            g2d.setColor(new Color(255, 215, 0)); 
            
            g2d.setStroke(new BasicStroke(3)); 
            
            g2d.drawRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
            
            g2d.setColor(new Color(255, 255, 0, 100));
            g2d.fillRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
        }
    }
    
    public void ShowGameOverScreen(boolean isWhiteWinner) {
        this.winner = isWhiteWinner;
        this.repaint(); // Ép Swing gọi lại hàm paintComponent ngay lập tức
    }
    
    private void DrawGameOver(Graphics2D g2d) {
        // Phủ sương đen mờ
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Bật khử răng cưa cho nét chữ mềm mại
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Vẽ chữ "Game Over"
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

        // Vẽ thông báo "Team A / Team B"
        String subText = this.winner ? "Team A win" : "Team B win";
        // Team A (Trắng): Xanh lá sáng | Team B (Đen): Xanh dương sáng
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
        
    }
}