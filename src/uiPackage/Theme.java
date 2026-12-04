package uiPackage;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class Theme {
    public static final Color BACKGROUND = new Color(255, 248, 242);
    public static final Color SIDEBAR = new Color(151, 61, 22);
    public static final Color SIDEBAR_SELECTED = new Color(194, 82, 23);
    public static final Color SIDEBAR_TEXT = new Color(255, 235, 217);
    public static final Color SIDEBAR_MUTED = new Color(243, 199, 166);
    public static final Color TEXT = new Color(57, 39, 29);
    public static final Color MUTED = new Color(128, 105, 88);
    public static final Color LINE = new Color(238, 221, 207);
    public static final Color ACCENT = new Color(194, 82, 23);
    public static final Color PALE = new Color(255, 235, 217);
    public static final Color STRIPE = new Color(255, 252, 249);
    public static final Color DANGER = new Color(180, 57, 64);
    private Theme() { }

    public static void install() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ex) { System.err.println("Using the default Swing theme: " + ex.getMessage()); }
        FontUIResource font = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        for (Object key : UIManager.getDefaults().keySet().toArray())
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, font);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.selectionBackground", PALE);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("PasswordField.selectionBackground", PALE);
        UIManager.put("PasswordField.selectionForeground", TEXT);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", PALE);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.selectionBackground", PALE);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("OptionPane.background", BACKGROUND);
    }
}
