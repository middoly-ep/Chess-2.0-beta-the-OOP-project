package core.engine;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import core.lists.BuffType;
import core.pieces.BasePiece;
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
    private BoardManager boardManager; 

    // Constructor nhận BoardManager từ ngoài truyền vào
    public BoardPanel(BoardManager boardManager) {
        this.boardManager = boardManager;
        // Thiết lập kích thước fix cứng cho bàn cờ 8x8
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Quét toàn bộ bàn cờ từ trên xuống dưới, trái qua phải
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                
                // Vẽ ô caro nền
            	// Lựa chọn tên file ảnh nền dựa vào ô chẵn/lẻ
            	String tileName = ((row + col) % 2 == 0) ? "W_TILE.png" : "B_TILE.png";
            	Image tileImg = GetCachedImage(tileName); // Dùng lại đúng hàm GetCachedImage() của ông

            	if (tileImg != null) {
            	    // Nếu tìm thấy ảnh trong assets, vẽ ảnh vân gỗ/sỏi đá full kích thước ô
            	    g2d.drawImage(tileImg, col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
            	} else {
            	    // Lớp giáp an toàn (Fallback): Nếu chưa kịp ném ảnh vào thư mục thì vẽ màu mặc định
            	    if ((row + col) % 2 == 0) {
            	        g2d.setColor(new Color(240, 217, 181)); 
            	    } else {
            	        g2d.setColor(new Color(181, 136, 99));  
            	    }
            	    g2d.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            	}

                // Lấy quân cờ tại tọa độ hiện tại
                Position currentPos = new Position(row, col);
                BasePiece piece = boardManager.GetPieceAtPosition(currentPos);
                
                // Nếu ô này có quân cờ đứng, tiến hành vẽ đè lên
                if (piece != null) {
                    // Tự động gọi hàm getSpriteName() của BasePiece (hoặc Orb đã override)
                    String spriteName = piece.GetSpriteName();
                    Image pieceImg = GetCachedImage(spriteName);
                    
                    if (pieceImg != null) {
                        boolean isMirrored = piece.HasBuff(BuffType.MIRRORED);
                        
                        if (isMirrored) {
                            // Hạ Opacity xuống 50%
                            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                        }
                        
                        // Vẽ ảnh quân cờ khớp với tọa độ ô
                        g2d.drawImage(pieceImg, col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
                        
                        if (isMirrored) {
                            // Trả lại Opacity 100% để không làm mờ quân cờ ở ô tiếp theo
                            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        }
                    }
                }
            }
        }
    }
}