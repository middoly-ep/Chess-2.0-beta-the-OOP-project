package core.ui;

import java.awt.Font;
import java.util.Enumeration;

import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class UiFonts {
    private static final String FAMILY = "Times New Roman";

    private UiFonts() {
    }

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    public static void installDefaults() {
        UIDefaults defaults = UIManager.getDefaults();
        Enumeration<?> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof Font) {
                Font font = (Font) value;
                defaults.put(key, new FontUIResource(FAMILY, font.getStyle(), font.getSize()));
            }
        }
    }
}
