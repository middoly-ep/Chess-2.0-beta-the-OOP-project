package core.engine;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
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
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        this.DrawBoard(g2d);
        
        this.DrawSelectedPiece(g2d);
        this.DrawMoves(g2d);
        this.DrawActivation(g2d);
        
    }
}