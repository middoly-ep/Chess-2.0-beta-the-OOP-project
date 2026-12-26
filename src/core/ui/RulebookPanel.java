package core.ui;

import java.awt.AWTEvent;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;

import core.audio.GameAudio;

public final class RulebookPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(46, 34, 26);
    private static final Color PAPER = new Color(244, 230, 205);
    private static final Color PAPER_LIGHT = new Color(251, 243, 224);
    private static final Color ACCENT = new Color(137, 83, 48);
    private static final Color GOLD = new Color(231, 190, 113);
    private static final Color MUTED = new Color(105, 78, 57);
    private static final Color DARK_TEXT = new Color(245, 232, 209);
    private static final Color DETAIL_MUTED = new Color(218, 196, 163);
    private static final Font BODY_FONT = UiFonts.font(Font.PLAIN, 18);
    private static final Font SMALL_FONT = UiFonts.font(Font.PLAIN, 16);

    private final Map<String, PieceInfo> pieces = createPieces();
    private final Map<String, BufferedImage> spriteCache = new HashMap<String, BufferedImage>();
    private final Map<String, ImageIcon> iconCache = new HashMap<String, ImageIcon>();
    private final BufferedImage lightWood;
    private final BufferedImage darkWood;

    private JTree pieceTree;
    private JScrollPane detailScroll;
    private WoodDetailPanel detailPanel;
    private final AWTEventListener clickSoundListener = new AWTEventListener() {
        @Override
        public void eventDispatched(AWTEvent event) {
            if (!(event instanceof MouseEvent)) {
                return;
            }

            MouseEvent mouseEvent = (MouseEvent) event;
            if (mouseEvent.getID() != MouseEvent.MOUSE_PRESSED
                    || !SwingUtilities.isLeftMouseButton(mouseEvent)) {
                return;
            }

            Component source = mouseEvent.getComponent();
            if (source == null || source instanceof CloseButton) {
                return;
            }
            if (source == RulebookPanel.this
                    || SwingUtilities.isDescendingFrom(source, RulebookPanel.this)) {
                GameAudio.PlayMove();
            }
        }
    };

    public RulebookPanel() {
        UiFonts.installDefaults();
        lightWood = loadWoodTile("RULEBOOK_WOOD_LIGHT_TILE.png", false);
        darkWood = loadWoodTile("RULEBOOK_WOOD_DARK_TILE.png", true);

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        add(createHeader(), BorderLayout.NORTH);
        add(createColumns(), BorderLayout.CENTER);

        showEmptyDetails();
        pieceTree.setSelectionRow(0);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Toolkit.getDefaultToolkit().addAWTEventListener(
                clickSoundListener, AWTEvent.MOUSE_EVENT_MASK);
        GameAudio.PlayMainMenuMusic();
    }

    @Override
    public void removeNotify() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(clickSoundListener);
        GameAudio.StopMusic();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();
        int tileSize = 126;
        int row = 0;
        for (int y = 0; y < getHeight(); y += tileSize) {
            int column = 0;
            for (int x = 0; x < getWidth(); x += tileSize) {
                BufferedImage tile = (row + column) % 2 == 0 ? lightWood : darkWood;
                g2.drawImage(tile, x, y, tileSize, tileSize, null);
                column++;
            }
            row++;
        }
        g2.dispose();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel kicker = new JLabel("CHESS 2.0  /  SỔ TAY");
        kicker.setFont(UiFonts.font(Font.BOLD, 16));
        kicker.setForeground(ACCENT);

        JLabel title = new JLabel("Rulebook");
        title.setFont(UiFonts.font(Font.BOLD, 35));
        title.setForeground(INK);

        JLabel subtitle = new JLabel("Chọn hướng dẫn, danh mục hoặc quân cờ để xem thông tin.");
        subtitle.setFont(BODY_FONT);
        subtitle.setForeground(Color.WHITE);

        titleBlock.add(kicker);
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(3));
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.CENTER);

        CloseButton closeButton = new CloseButton();
        JPanel closeButtonHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeButtonHolder.setOpaque(false);
        closeButtonHolder.add(closeButton);
        header.add(closeButtonHolder, BorderLayout.EAST);
        return header;
    }

    private JSplitPane createColumns() {
        JPanel navigation = createNavigationPanel();
        detailPanel = createDetailPanel();

        JSplitPane columns = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, navigation, detailPanel);
        columns.setBorder(BorderFactory.createEmptyBorder());
        columns.setOpaque(false);
        columns.setBackground(new Color(73, 43, 29));
        columns.setDividerSize(8);
        columns.setResizeWeight(0.29);
        columns.setDividerLocation(325);
        columns.setContinuousLayout(true);
        columns.setOneTouchExpandable(true);
        return columns;
    }

    private JPanel createNavigationPanel() {
        PaperPanel paper = new PaperPanel();
        paper.setLayout(new BorderLayout(0, 8));
        paper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(116, 77, 48), 2),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel label = new JLabel("HƯỚNG DẪN & QUÂN CỜ");
        label.setFont(UiFonts.font(Font.BOLD, 17));
        label.setForeground(ACCENT);
        heading.add(label, BorderLayout.WEST);

        JLabel hint = new JLabel("Bấm để mở / thu gọn");
        hint.setFont(SMALL_FONT);
        hint.setForeground(MUTED);
        heading.add(hint, BorderLayout.EAST);
        paper.add(heading, BorderLayout.NORTH);

        pieceTree = createPieceTree();
        JScrollPane treeScroll = new JScrollPane(pieceTree);
        treeScroll.setBorder(BorderFactory.createEmptyBorder());
        treeScroll.setOpaque(false);
        treeScroll.getViewport().setOpaque(false);
        treeScroll.getVerticalScrollBar().setUnitIncrement(18);
        paper.add(treeScroll, BorderLayout.CENTER);

        JLabel footer = new JLabel("Classics bao gồm các biến thể Empowered.");
        footer.setFont(SMALL_FONT);
        footer.setForeground(MUTED);
        paper.add(footer, BorderLayout.SOUTH);
        return paper;
    }

    private JTree createPieceTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(
                new TreeItem("Rulebook", null, null, "Chọn một danh mục hoặc quân cờ."));

        addGroup(root, "Hướng dẫn chung", null,
                "Trình tự bắt đầu ván: Chọn ngẫu nhiên 15 quân -> Chọn King -> "
                + "Đen được đổi chỗ một cặp quân của mình một lần để bắt đầu -> "
                + "Di chuyển luân phiên.\n\n"
                + "Điều khiển:\n"
                + "- Bấm chuột trái để di chuyển quân đến ô được chọn.\n"
                + "- Giữ Shift và bấm chuột trái để sử dụng thao tác bắn.\n"
                + "- Bấm chuột phải để kích hoạt kỹ năng của quân.\n"
                + "- Bấm chuột để chọn hoặc tương tác với các mục trong sổ tay.\n\n"
                + "Quy ước: Mỗi lần kích hoạt kỹ năng chủ động đều tiêu tốn lượt đi.");

        addGroup(root, "Hiệu ứng", null,
                "PARALYZED: Quân không thể di chuyển hoặc kích hoạt kỹ năng. Hiệu ứng hết sau "
                + "hành động kế tiếp của phe sở hữu.\n"
                + "INSTAKILL: Đòn tấn công của quân mang hiệu ứng gây sát thương bằng toàn bộ "
                + "HP của mục tiêu.\n"
                + "DEFUSE: Cho phép bắt Bomb mà không kích hoạt vụ nổ.");

        DefaultMutableTreeNode classics = addGroup(root, "Classics", "W_PAWN.png",
                "Các quân cờ cơ bản và những biến thể Empowered.");
        addPieceNode(classics, "pawn", "empowered_pawn");
        addPieceNode(classics, "rook", "empowered_rook");
        addPieceNode(classics, "knight", "empowered_knight");
        addPieceNode(classics, "bishop", "empowered_bishop");
        addPieceNode(classics, "queen", "empowered_queen");

        DefaultMutableTreeNode kings = addGroup(root, "Kings", "W_MUSCULAR_KING.png",
                "Mọi King di chuyển và bắt như King cờ vua; mỗi biến thể có luật riêng.");
        addPieceNode(kings, "muscular_king");
        addPieceNode(kings, "pawn_king");
        addPieceNode(kings, "wall_king");
        addPieceNode(kings, "meteor_king");
        addPieceNode(kings, "medium_king");
        addPieceNode(kings, "summoner_king");
        addPieceNode(kings, "shockwave_king");
        addPieceNode(kings, "empowerer_king");
        addPieceNode(kings, "archer_king");
        addPieceNode(kings, "clown_king");

        DefaultMutableTreeNode special = addGroup(root, "Special", "W_ORB_1.png",
                "Các quân có cơ chế riêng: hợp nhất, biến đổi, bẫy hoặc cách di chuyển khác thường.");
        addPieceNode(special, "shield");
        addPieceNode(special, "lucky_shield");
        addPieceNode(special, "eater");
        addPieceNode(special, "orb", "orb_1", "orb_2", "orb_3", "orb_4");
        addPieceNode(special, "wall");
        addPieceNode(special, "three_headed_pawn");
        addPieceNode(special, "black_hole");
        addPieceNode(special, "bomb", "nested_bomb", "nuclear_bomb");
        addPieceNode(special, "star");
        addPieceNode(special, "lucky_piece");
        addPieceNode(special, "clown");
        addPieceNode(special, "mirror");
        addPieceNode(special, "defuser");
        addPieceNode(special, "cannon");

        DefaultMutableTreeNode consumables = addGroup(root, "Consumables", "W_KING_ENCHANTER.png",
                "Quân có thể hy sinh hoặc được tiêu thụ để trao hiệu ứng.");
        addPieceNode(consumables, "king_token");
        addPieceNode(consumables, "king_enchanter");
        addPieceNode(consumables, "skull");
        addPieceNode(consumables, "defuse_guidebook");

        DefaultMutableTreeNode active = addGroup(root, "Active Skills", "W_PAWN_KING.png",
                "Danh sách lọc các quân có kỹ năng chủ động; kỹ năng chủ động tiêu tốn một lượt.");
        addPieceNode(active, "empowered_pawn");
        addPieceNode(active, "king_enchanter");
        addPieceNode(active, "skull");
        addPieceNode(active, "bomb");
        addPieceNode(active, "nested_bomb");
        addPieceNode(active, "nuclear_bomb");
        addPieceNode(active, "orb_4");
        addPieceNode(active, "pawn_king");
        addPieceNode(active, "wall_king");
        addPieceNode(active, "meteor_king");
        addPieceNode(active, "medium_king");
        addPieceNode(active, "summoner_king");
        addPieceNode(active, "shockwave_king");
        addPieceNode(active, "archer_king");
        addPieceNode(active, "clown_king");
        addPieceNode(active, "mirror");

        JTree tree = new JTree(root);
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.setToggleClickCount(0);
        tree.setRowHeight(35);
        tree.setOpaque(false);
        tree.setBackground(new Color(245, 232, 208));
        tree.setFont(BODY_FONT);
        tree.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        tree.setCellRenderer(new RulebookTreeRenderer());
        tree.setScrollsOnExpand(true);
        tree.getSelectionModel().setSelectionMode(
                javax.swing.tree.TreeSelectionModel.SINGLE_TREE_SELECTION);

        tree.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent event) {
                TreePath path = event.getPath();
                if (path == null) {
                    return;
                }
                Object nodeObject = path.getLastPathComponent();
                if (!(nodeObject instanceof DefaultMutableTreeNode)) {
                    return;
                }
                Object userObject = ((DefaultMutableTreeNode) nodeObject).getUserObject();
                if (userObject instanceof TreeItem) {
                    TreeItem item = (TreeItem) userObject;
                    showTreeItem(item);
                }
            }
        });

        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (!SwingUtilities.isLeftMouseButton(event) || event.getClickCount() != 1) {
                    return;
                }
                TreePath path = tree.getPathForLocation(event.getX(), event.getY());
                if (path == null) {
                    return;
                }

                tree.setSelectionPath(path);
                Object nodeObject = path.getLastPathComponent();
                if (!(nodeObject instanceof DefaultMutableTreeNode)) {
                    return;
                }
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodeObject;
                if (node.getChildCount() == 0) {
                    return;
                }
                if (tree.isExpanded(path)) {
                    tree.collapsePath(path);
                } else {
                    tree.expandPath(path);
                }
            }
        });
        return tree;
    }

    private DefaultMutableTreeNode addGroup(DefaultMutableTreeNode parent, String title,
            String sprite, String description) {
        TreeItem item = new TreeItem(title, sprite, null, description);
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(item);
        parent.add(node);
        return node;
    }

    private void addPieceNode(DefaultMutableTreeNode parent, String pieceId, String... childIds) {
        PieceInfo piece = pieces.get(pieceId);
        if (piece == null) {
            System.err.println("Không tìm thấy dữ liệu Rulebook cho quân: " + pieceId);
            return;
        }

        TreeItem item = new TreeItem(piece.name, piece.sprite, piece, null);
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(item);
        parent.add(node);

        for (String childId : childIds) {
            addPieceNode(node, childId);
        }
    }

    private WoodDetailPanel createDetailPanel() {
        WoodDetailPanel panel = new WoodDetailPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(74, 43, 27), 2),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));

        detailScroll = new JScrollPane();
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailScroll.setOpaque(false);
        detailScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailScroll.getViewport().setOpaque(false);
        detailScroll.getVerticalScrollBar().setUnitIncrement(18);
        panel.add(detailScroll, BorderLayout.CENTER);
        return panel;
    }

    private void showTreeItem(TreeItem item) {
        if (item.piece != null) {
            showPieceDetails(item.piece);
        } else {
            showGroupDetails(item);
        }
    }

    private void showEmptyDetails() {
        DetailContentPanel empty = new DetailContentPanel(new GridBagLayout());
        empty.setOpaque(false);
        JLabel prompt = new JLabel("Chọn một quân cờ ở danh mục bên trái");
        prompt.setFont(UiFonts.font(Font.PLAIN, 25));
        prompt.setForeground(DARK_TEXT);
        empty.add(prompt);
        detailScroll.setViewportView(empty);
    }

    private void showGroupDetails(TreeItem group) {
        DetailContentPanel content = new DetailContentPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(60, 28, 30, 28));

        JLabel title = new JLabel(group.title);
        title.setFont(UiFonts.font(Font.BOLD, 33));
        title.setForeground(DARK_TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea description = createDescriptionText(group.description, 20);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setForeground(DETAIL_MUTED);

        JLabel prompt = new JLabel("Chọn mục bên trái để xem hướng dẫn hoặc mở rộng danh mục.");
        prompt.setFont(BODY_FONT);
        prompt.setForeground(GOLD);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (group.sprite != null) {
            JLabel icon = new JLabel(getPieceIcon(group.sprite, group.title, 132));
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(icon);
            content.add(Box.createVerticalStrut(18));
        }
        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(description);
        content.add(Box.createVerticalStrut(24));
        content.add(prompt);
        detailScroll.setViewportView(content);
        detailScroll.getVerticalScrollBar().setValue(0);
    }

    private void showPieceDetails(PieceInfo piece) {
        DetailContentPanel content = new DetailContentPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(4, 8, 24, 8));

        JPanel hero = new JPanel(new BorderLayout(20, 0));
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(4, 4, 18, 4));

        JLabel image = new JLabel(getPieceIcon(piece.sprite, piece.name, 142));
        image.setPreferredSize(new Dimension(150, 150));
        image.setHorizontalAlignment(SwingConstants.CENTER);
        image.setVerticalAlignment(SwingConstants.CENTER);
        hero.add(image, BorderLayout.WEST);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel category = new JLabel(piece.category.toUpperCase());
        category.setFont(UiFonts.font(Font.BOLD, 16));
        category.setForeground(GOLD);

        JLabel title = new JLabel(piece.name);
        title.setFont(UiFonts.font(Font.BOLD, 33));
        title.setForeground(DARK_TEXT);

        JLabel status = new JLabel(piece.active.equals("Không có.") ? "NỘI TẠI / CƠ BẢN" : "CÓ KỸ NĂNG CHỦ ĐỘNG");
        status.setFont(UiFonts.font(Font.BOLD, 15));
        status.setForeground(DETAIL_MUTED);

        titleBlock.add(category);
        titleBlock.add(Box.createVerticalStrut(8));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(9));
        titleBlock.add(status);
        hero.add(titleBlock, BorderLayout.CENTER);
        content.add(hero);

        addDetailSection(content, "DI CHUYỂN", piece.movement);
        addDetailSection(content, "TẤN CÔNG", piece.attack);
        addDetailSection(content, "NỘI TẠI", piece.passive, "Black Hole".equals(piece.name));
        addDetailSection(content, "KỸ NĂNG CHỦ ĐỘNG", piece.active);

        detailScroll.setViewportView(content);
        detailScroll.getVerticalScrollBar().setValue(0);
    }

    private void addDetailSection(JPanel content, String headingText, String bodyText) {
        addDetailSection(content, headingText, bodyText, false);
    }

    private void addDetailSection(JPanel content, String headingText, String bodyText, boolean boldBody) {
        JLabel heading = new JLabel(headingText);
        heading.setFont(UiFonts.font(Font.BOLD, 16));
        heading.setForeground(GOLD);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        JTextArea body = createDescriptionText(bodyText, 18);
        if (boldBody) {
            body.setFont(UiFonts.font(Font.BOLD, 18));
        }
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        content.add(heading);
        content.add(body);
        content.add(Box.createVerticalStrut(3));
    }

    private JTextArea createDescriptionText(String text, int fontSize) {
        JTextArea body = new JTextArea(text);
        body.setFont(UiFonts.font(Font.PLAIN, fontSize));
        body.setForeground(DARK_TEXT);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setEditable(false);
        body.setFocusable(false);
        body.setOpaque(false);
        body.setColumns(55);
        body.setRows(Math.max(1, (text.length() + 54) / 55));
        body.setBorder(BorderFactory.createEmptyBorder());
        return body;
    }

    private ImageIcon getPieceIcon(String sprite, String fallbackLabel, int size) {
        String key = sprite;
        if (key == null) {
            key = "missing:" + fallbackLabel;
        }
        key = key + ":" + size;

        ImageIcon cached = iconCache.get(key);
        if (cached != null) {
            return cached;
        }

        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = result.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        BufferedImage original = null;
        if (sprite != null) {
            original = spriteCache.get(sprite);
            if (original == null && !spriteCache.containsKey(sprite)) {
                URL url = getClass().getResource("/assets/" + sprite);
                if (url != null) {
                    try {
                        original = ImageIO.read(url);
                    } catch (IOException exception) {
                        System.err.println("Không thể đọc sprite " + sprite + ": " + exception.getMessage());
                    }
                }
                if (original == null) {
                    System.err.println("Không tìm thấy sprite: /assets/" + sprite + "; dùng biểu tượng thay thế.");
                }
                spriteCache.put(sprite, original);
            }
        }

        if (original != null) {
            int inset = 4;
            double scale = Math.min((double) (size - inset * 2) / original.getWidth(),
                    (double) (size - inset * 2) / original.getHeight());
            int width = (int) Math.round(original.getWidth() * scale);
            int height = (int) Math.round(original.getHeight() * scale);
            int x = (size - width) / 2;
            int y = (size - height) / 2;
            g2.drawImage(original, x, y, width, height, null);
        } else {
            drawMissingPieceIcon(g2, fallbackLabel, size);
        }

        g2.dispose();
        ImageIcon icon = new ImageIcon(result);
        iconCache.put(key, icon);
        return icon;
    }

    private void drawMissingPieceIcon(Graphics2D g2, String label, int size) {
        int inset = Math.max(3, size / 12);
        g2.setColor(new Color(226, 198, 155));
        g2.fill(new Ellipse2D.Double(inset, inset, size - inset * 2, size - inset * 2));
        g2.setColor(new Color(89, 55, 34));
        g2.setStroke(new java.awt.BasicStroke(Math.max(1.0f, size / 42.0f)));
        g2.draw(new Ellipse2D.Double(inset, inset, size - inset * 2, size - inset * 2));

        String initials = "??";
        if (label != null && !label.trim().isEmpty()) {
            String trimmed = label.trim();
            if (trimmed.length() > 1) {
                initials = trimmed.substring(0, 2).toUpperCase();
            } else {
                initials = trimmed.toUpperCase();
            }
        }
        g2.setFont(UiFonts.font(Font.BOLD, Math.max(12, size / 4 + 1)));
        g2.setColor(new Color(73, 43, 29));
        int textWidth = g2.getFontMetrics().stringWidth(initials);
        g2.drawString(initials, (size - textWidth) / 2, size / 2 + g2.getFontMetrics().getAscent() / 3);
    }

    private BufferedImage loadWoodTile(String fileName, boolean dark) {
        URL url = getClass().getResource("/assets/" + fileName);
        if (url != null) {
            try {
                BufferedImage image = ImageIO.read(url);
                if (image != null) {
                    return image;
                }
            } catch (IOException exception) {
                System.err.println("Không thể đọc texture " + fileName + ": " + exception.getMessage());
            }
        } else {
            System.err.println("Không tìm thấy texture /assets/" + fileName + "; dùng texture gỗ tạo sẵn.");
        }
        return createWoodTexture(dark);
    }

    private BufferedImage createWoodTexture(boolean dark) {
        int size = 160;
        BufferedImage texture = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = texture.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color base = new Color(198, 157, 105);
        Color light = new Color(226, 190, 139);
        Color grain = new Color(120, 78, 43);
        if (dark) {
            base = new Color(84, 51, 32);
            light = new Color(122, 79, 48);
            grain = new Color(38, 24, 17);
        }

        g2.setPaint(new GradientPaint(0, 0, light, size, size, base));
        g2.fillRect(0, 0, size, size);

        Random random = new Random(dark ? 47L : 31L);
        for (int line = 0; line < 95; line++) {
            int startY = random.nextInt(size);
            int alpha = 12 + random.nextInt(35);
            g2.setColor(new Color(grain.getRed(), grain.getGreen(), grain.getBlue(), alpha));
            Path2D path = new Path2D.Double();
            path.moveTo(0, startY);
            for (int x = 0; x <= size; x += 8) {
                double wave = Math.sin((x + line * 7) * 0.045) * (1 + random.nextDouble() * 2.5);
                path.lineTo(x, startY + wave);
            }
            g2.draw(path);
        }

        for (int knot = 0; knot < 3; knot++) {
            int x = 20 + random.nextInt(size - 40);
            int y = 20 + random.nextInt(size - 40);
            g2.setColor(new Color(grain.getRed(), grain.getGreen(), grain.getBlue(), 42));
            g2.draw(new Ellipse2D.Double(x - 10, y - 4, 20, 8));
            g2.draw(new Ellipse2D.Double(x - 5, y - 2, 10, 4));
        }

        g2.dispose();
        return texture;
    }

    private final class DetailContentPanel extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        private DetailContentPanel() {
            super();
        }

        private DetailContentPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(18, visibleRect.height - 18);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private Map<String, PieceInfo> createPieces() {
        Map<String, PieceInfo> result = new LinkedHashMap<String, PieceInfo>();

        add(result, "pawn", "Pawn", "W_PAWN.png", "Classics",
                "Đi thẳng 1 ô; có thể đi 2 ô từ vị trí khởi đầu.",
                "Bắt chéo 1 ô về phía trước.",
                "Không có.",
                "Không có.",
                "Không có en passant.");
        add(result, "empowered_pawn", "Empowered Pawn", "W_EMPOWERED_PAWN.png", "Classics / Empowered",
                "Di chuyển như Pawn.",
                "Tấn công như Pawn.",
                "Không có.",
                "Đổi vị trí với một quân đồng minh. Hiệu ứng hoàn tất ở cuối lượt tại vị trí mới. Không giới hạn số lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "knight", "Knight", "W_KNIGHT.png", "Classics",
                "Di chuyển theo hình chữ L như Knight trong cờ vua.",
                "Bắt tại các ô theo hình chữ L.",
                "Không có.",
                "Không có.",
                "Không có.");
        add(result, "empowered_knight", "Empowered Knight", "W_EMPOWERED_KNIGHT.png", "Classics / Empowered",
                "Di chuyển như Knight.",
                "Bắt như Knight.",
                "Có thể di chuyển hai lần trong một lượt.",
                "Không có.",
                "Không có.");
        add(result, "bishop", "Bishop", "W_BISHOP.png", "Classics",
                "Di chuyển theo đường chéo như Bishop trong cờ vua.",
                "Bắt theo đường chéo.",
                "Không có.",
                "Không có.",
                "Không có.");
        add(result, "empowered_bishop", "Empowered Bishop", "W_EMPOWERED_BISHOP.png", "Classics / Empowered",
                "Di chuyển như Bishop.",
                "Bắt như Bishop.",
                "Sau khi bắt quân, có thể chọn ở lại ô cũ thay vì đi vào ô mục tiêu.",
                "Không có.",
                "Không có.");
        add(result, "rook", "Rook", "W_ROOK.png", "Classics",
                "Di chuyển theo hàng hoặc cột như Rook trong cờ vua.",
                "Bắt theo hàng hoặc cột.",
                "Không có.",
                "Không có.",
                "Không có.");
        add(result, "empowered_rook", "Empowered Rook", "W_EMPOWERED_ROOK.png", "Classics / Empowered",
                "Di chuyển như Rook.",
                "Bắt như Rook.",
                "Sau khi bắt quân, có thể chọn ở lại ô cũ thay vì đi vào ô mục tiêu.",
                "Không có.",
                "Không có.");
        add(result, "queen", "Queen", "W_QUEEN.png", "Classics",
                "Di chuyển theo hàng, cột hoặc đường chéo như Queen trong cờ vua.",
                "Bắt theo hàng, cột hoặc đường chéo.",
                "Không có.",
                "Không có.",
                "Không có.");
        add(result, "empowered_queen", "Empowered Queen", "W_EMPOWERED_QUEEN.png", "Classics / Empowered",
                "Di chuyển như Queen.",
                "Bắt như Queen.",
                "Sau khi bắt quân, có thể chọn ở lại ô cũ thay vì đi vào ô mục tiêu.",
                "Không có.",
                "Không có.");

        add(result, "muscular_king", "Muscular King", "W_MUSCULAR_KING.png", "Kings",
                "Di chuyển 1 ô theo mọi hướng như King.",
                "Bắt 1 ô theo mọi hướng.",
                "Có 3 HP.",
                "Không có.",
                "Mọi biến thể King di chuyển và bắt theo luật King cơ bản.");
        add(result, "pawn_king", "Pawn King", "W_PAWN_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Triệu hồi Pawn vào một ô trống, không được đặt ở hàng phong cấp. 10 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "wall_king", "Wall King", "W_WALL_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Triệu hồi Wall vào một ô trống. 10 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "meteor_king", "Meteor King", "W_METEOR_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Phá hủy một quân địch không phải King; đổi lại hy sinh ngẫu nhiên 1-3 quân đồng minh do người chơi chọn. Dùng không giới hạn.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "medium_king", "Medium King", "W_MEDIUM_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Hồi sinh một quân đồng minh chết ở lượt trước vào ô trống kề bên. 3 lần dùng.",
                "Không thể dùng nếu không còn ô trống kề bên. Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "summoner_king", "Summoner King", "W_SUMMONER_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Triệu hồi một quân ngẫu nhiên vào một ô trống. 5 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "shockwave_king", "Shockwave King", "W_SHOCKWAVE_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Đẩy quân địch lùi lại. 5 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "empowerer_king", "Empowerer King", "W_EMPOWERER_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Cường hóa các quân cờ cổ điển đồng minh.",
                "Không có.",
                "Chỉ xuất hiện khi có ít nhất 3 quân cờ cổ điển.");
        add(result, "archer_king", "Archer King", "W_ARCHER_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Tấn công theo 3 hướng phía trước. 5 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "clown_king", "Clown King", "W_CLOWN_KING.png", "Kings",
                "Di chuyển và bắt như King.",
                "Bắt như King.",
                "Không có.",
                "Triệu hồi Clown vào một ô trống. 7 lần dùng.",
                "Kỹ năng chủ động tiêu tốn một lượt.");

        add(result, "shield", "Shield", "W_SHIELD.png", "Special",
                "Di chuyển 1 ô theo mọi hướng như King.",
                "Bắt 1 ô theo mọi hướng.",
                "Có 2 HP.",
                "Không có.",
                "Không có.");
        add(result, "lucky_shield", "Lucky Shield", "W_LUCKY_SHIELD.png", "Special",
                "Di chuyển 1 ô theo mọi hướng như King.",
                "Bắt 1 ô theo mọi hướng.",
                "Có từ 1 đến 6 HP, chọn ngẫu nhiên khi khởi tạo.",
                "Không có.",
                "Không có.");
        add(result, "eater", "Eater", "W_EATER.png", "Special",
                "Di chuyển 1 ô theo mọi hướng như King.",
                "Bắt 1 ô theo mọi hướng.",
                "Hồi 1 HP sau mỗi lần bắt quân.",
                "Không có.",
                "Không có.");
        add(result, "orb", "Orb", "W_ORB_1.png", "Special",
                "Mặc định di chuyển như King. Từ 3 số khác nhau trở lên, nhảy đến ô trong phạm vi 2 ô.",
                "Bắt như King; từ 3 số khác nhau trở lên có thể bắt trong phạm vi 2 ô.",
                "Có thể hợp nhất với Orb đồng minh, cộng tập hợp số của hai Orb. Khi lần đầu đạt 2 số khác nhau, hồi 1 HP.",
                "Khi có đủ 4 số khác nhau, kích hoạt để thắng ván.",
                "Mở rộng Orb để xem các mốc 1-4 số.");
        add(result, "orb_1", "Orb - 1 số", "W_ORB_1.png", "Special / Orb",
                "Di chuyển như King.",
                "Bắt như King.",
                "Có thể hợp nhất với Orb đồng minh.",
                "Không có.",
                "Mốc Orb khởi đầu.");
        add(result, "orb_2", "Orb - 2 số", "W_ORB_12.png", "Special / Orb",
                "Di chuyển như King.",
                "Bắt như King.",
                "Khi lần đầu đạt 2 số khác nhau, hồi 1 HP.",
                "Không có.",
                "Có thể hợp nhất với Orb đồng minh.");
        add(result, "orb_3", "Orb - 3 số", "W_ORB_123.png", "Special / Orb",
                "Nhảy đến ô trong phạm vi 2 ô.",
                "Tấn công trong phạm vi 2 ô.",
                "Giữ hiệu ứng hồi 1 HP đã nhận khi đạt 2 số khác nhau.",
                "Không có.",
                "Phạm vi nhảy dựa theo các ô hợp lệ của Star.");
        add(result, "orb_4", "Orb - 4 số", "W_ORB_1234.png", "Special / Orb",
                "Nhảy đến ô trong phạm vi 2 ô.",
                "Tấn công trong phạm vi 2 ô.",
                "Có thể kích hoạt để thắng ván.",
                "Kích hoạt Orb để thắng ván đấu.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "wall", "Wall", "W_WALL.png", "Special",
                "Không thể di chuyển.",
                "Không thể bắt quân.",
                "Là chướng ngại trên bàn cờ. Khi bị bắt, làm quân bắt nó bị tê liệt (PARALYZED).",
                "Không có.",
                "Không có.");
        add(result, "three_headed_pawn", "Three-Headed Pawn", "W_THREE_HEADED_PAWN.png", "Special",
                "Di chuyển như Pawn.",
                "Tấn công như Pawn: chéo 1 ô về phía trước.",
                "Khi kết thúc di chuyển, chém và tấn công các quân ở 3 ô phía trước.",
                "Không có.",
                "Không có.");
        add(result, "black_hole", "Black Hole", "W_BLACK_HOLE.png", "Special",
                "Không thể tự di chuyển.",
                "Không thể tự bắt quân; có thể bị quân đồng minh bắt.",
                "Khi bị đồng minh bắt, phá hủy các quân đồng minh ở ô kề, kể cả King. Quân bắt được cộng 1 HP cho mỗi quân bị phá hủy.",
                "Không có.",
                "Phạm vi ô kề cần được đối chiếu với luật trong game.");
        add(result, "bomb", "Bomb", "W_BOMB.png", "Special",
                "Di chuyển như King nhưng không thể bắt quân.",
                "Không thể bắt quân.",
                "Khi bị bắt, phát nổ và gây 1 sát thương lên quân địch không phải King ở các ô kề.",
                "Tự gây 1 sát thương để phát nổ, gây 1 sát thương lên quân địch không phải King ở các ô kề.",
                "Defuser hoặc hiệu ứng Defuse có thể ngăn vụ nổ khi bắt Bomb.");
        add(result, "nested_bomb", "Nested Bomb", "W_NESTED_BOMB.png", "Special / Bomb",
                "Di chuyển như King nhưng không thể bắt quân.",
                "Không thể bắt quân.",
                "Có 2 HP; khả năng nổ như Bomb.",
                "Tự gây 1 sát thương để phát nổ.",
                "Defuser hoặc hiệu ứng Defuse có thể ngăn vụ nổ khi bắt.");
        add(result, "nuclear_bomb", "Nuclear Bomb", "W_NUCLEAR_BOMB.png", "Special / Bomb",
                "Di chuyển như King nhưng không thể bắt quân.",
                "Không thể bắt quân.",
                "Bán kính nổ 2 ô.",
                "Tự gây 1 sát thương để phát nổ.",
                "Defuser hoặc hiệu ứng Defuse có thể ngăn vụ nổ khi bắt.");
        add(result, "star", "Star", "W_STAR.png", "Special",
                "Nhảy đến ô bất kỳ trong phạm vi 2 ô.",
                "Tấn công ô trong phạm vi 2 ô.",
                "Không có.",
                "Không có.",
                "Không đi theo đường thẳng; có thể nhảy qua quân cờ.");
        add(result, "lucky_piece", "Lucky Piece", null, "Special",
                "Chỉ xuất hiện trong giai đoạn khởi tạo ván.",
                "Không có.",
                "Biến mất ngay sau khi kích hoạt.",
                "Tạo thêm 5 quân; số quân tăng ròng là 4 vì Lucky Piece biến mất.",
                "Sprite chưa có; đang dùng biểu tượng thay thế.");
        add(result, "clown", "Clown", "W_CLOWN.png", "Special",
                "Di chuyển 1 ô theo mọi hướng như King.",
                "Bắt 1 ô theo mọi hướng.",
                "Khi bắt quân, biến thành bản sao đồng minh của quân vừa bắt.",
                "Không có.",
                "Không có.");
        add(result, "mirror", "Mirror", "W_MIRROR.png", "Special",
                "Sao chép khả năng di chuyển của quân địch vừa di chuyển hoặc kích hoạt.",
                "Sao chép khả năng bắt của quân được mô phỏng.",
                "Mô phỏng trạng thái của quân địch gần nhất được ghi nhận.",
                "Có thể dùng kỹ năng chủ động nếu quân được mô phỏng có kỹ năng đó.",
                "Khi chưa mô phỏng quân nào, Mirror chưa có nước đi hợp lệ.");
        add(result, "defuser", "Defuser", "W_DEFUSER.png", "Special",
                "Nhảy đến ô bất kỳ trong phạm vi 2 ô.",
                "Chỉ có thể bắt Bomb.",
                "Miễn nhiễm với mọi sát thương; bắt Bomb mà không kích hoạt vụ nổ.",
                "Không có.",
                "Có thể bắt Nested Bomb và Nuclear Bomb theo luật bắt Bomb.");
        add(result, "cannon", "Cannon", "W_CANNON.png", "Special",
                "Di chuyển 1 ô sang trái hoặc phải.",
                "Tấn công theo cột về phía trước.",
                "Chỉ có thể bắn mục tiêu.",
                "Không có.",
                "Không bắt theo cách thông thường.");

        add(result, "king_token", "King Token", "W_KING_TOKEN.png", "Consumables",
                "Di chuyển như King.",
                "Không thể bắt quân.",
                "Khi King đồng minh bị bắt, hy sinh Token để hồi sinh King tại vị trí Token với 1 HP.",
                "Không có.",
                "Token được tiêu thụ khi hiệu ứng hồi sinh xảy ra.");
        add(result, "king_enchanter", "King Enchanter", "W_KING_ENCHANTER.png", "Consumables",
                "Không thể di chuyển.",
                "Không thể bắt quân.",
                "Không có.",
                "Hy sinh bản thân để tăng 1 HP cho King đồng minh.",
                "Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "skull", "Skull", "W_SKULL.png", "Consumables",
                "Không thể di chuyển.",
                "Không thể bắt quân.",
                "Không có.",
                "Hy sinh bản thân để trao hiệu ứng Instakill cho một quân đồng minh.",
                "Instakill khiến lần bắt tiếp theo hạ gục mục tiêu bất kể HP. Kỹ năng chủ động tiêu tốn một lượt.");
        add(result, "defuse_guidebook", "Defuse Guidebook", "W_DEFUSE_GUIDEBOOK.png", "Consumables",
                "Không thể di chuyển.",
                "Không thể bắt quân.",
                "Có thể bị quân đồng minh bắt để trao hiệu ứng Defuse.",
                "Không có.",
                "Defuse cho phép bắt Bomb mà không kích hoạt vụ nổ.");

        return result;
    }

    private void add(Map<String, PieceInfo> target, String id, String name, String sprite,
            String category, String movement, String attack, String passive, String active, String note) {
        PieceInfo piece = new PieceInfo(name, sprite, category, movement, attack, passive, active, note);
        target.put(id, piece);
    }

    private final class RulebookTreeRenderer extends DefaultTreeCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
                boolean expanded, boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
            setOpaque(selected);
            setFont(UiFonts.font(Font.PLAIN, 18));
            setForeground(selected ? PAPER_LIGHT : INK);

            if (value instanceof DefaultMutableTreeNode) {
                Object userObject = ((DefaultMutableTreeNode) value).getUserObject();
                if (userObject instanceof TreeItem) {
                    TreeItem item = (TreeItem) userObject;
                    setText(item.title);
                    setIcon(item.sprite == null ? null : getPieceIcon(item.sprite, item.title, 27));
                    if (item.piece == null) {
                        setFont(UiFonts.font(Font.BOLD, 18));
                    }
                }
            }

            if (selected) {
                setBackground(new Color(112, 67, 42));
                setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            } else {
                setBackgroundNonSelectionColor(new Color(0, 0, 0, 0));
                setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            }
            return this;
        }
    }

    private final class PaperPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private PaperPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setColor(new Color(PAPER.getRed(), PAPER.getGreen(), PAPER.getBlue(), 238));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(new Color(130, 88, 52, 65));
            g2.drawRoundRect(5, 5, getWidth() - 11, getHeight() - 11, 9, 9);
            g2.dispose();
        }
    }

    private final class WoodDetailPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private WoodDetailPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.drawImage(darkWood, 0, 0, getWidth(), getHeight(), null);
            g2.setComposite(AlphaComposite.SrcOver.derive(0.35f));
            g2.setColor(new Color(18, 12, 9));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static final class TreeItem {
        private final String title;
        private final String sprite;
        private final PieceInfo piece;
        private final String description;

        private TreeItem(String title, String sprite, PieceInfo piece, String description) {
            this.title = title;
            this.sprite = sprite;
            this.piece = piece;
            this.description = description;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private static final class PieceInfo {
        private final String name;
        private final String sprite;
        private final String category;
        private final String movement;
        private final String attack;
        private final String passive;
        private final String active;
        private final String note;

        private PieceInfo(String name, String sprite, String category,
                String movement, String attack, String passive, String active, String note) {
            this.name = name;
            this.sprite = sprite;
            this.category = category;
            this.movement = movement;
            this.attack = attack;
            this.passive = passive;
            this.active = active;
            this.note = note;
        }
    }
}
