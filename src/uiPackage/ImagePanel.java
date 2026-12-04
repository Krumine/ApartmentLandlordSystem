package uiPackage;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/** Background artwork bean: imageIcon and fadeColor appear in WindowBuilder Properties. */
@SuppressWarnings("serial")
public class ImagePanel extends JPanel {
    private ImageIcon imageIcon;
    private Color fadeColor = new Color(255, 248, 242);

    public ImagePanel() { }

    public ImageIcon getImageIcon() { return imageIcon; }
    public void setImageIcon(ImageIcon imageIcon) { this.imageIcon = imageIcon; repaint(); }
    public Color getFadeColor() { return fadeColor; }
    public void setFadeColor(Color fadeColor) { this.fadeColor = fadeColor; repaint(); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (imageIcon == null) return;
        Image image = imageIcon.getImage();
        if (image.getWidth(null) <= 0 || image.getHeight(null) <= 0) return;
        Graphics2D painter = (Graphics2D) graphics.create();
        painter.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.max((double) getWidth() / image.getWidth(null),
                (double) getHeight() / image.getHeight(null));
        int width = (int) Math.ceil(image.getWidth(null) * scale);
        int height = (int) Math.ceil(image.getHeight(null) * scale);
        painter.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
        if (fadeColor != null) {
            Color clear = new Color(fadeColor.getRed(), fadeColor.getGreen(), fadeColor.getBlue(), 0);
            Color top = new Color(fadeColor.getRed(), fadeColor.getGreen(), fadeColor.getBlue(), 225);
            Color bottom = new Color(fadeColor.getRed(), fadeColor.getGreen(), fadeColor.getBlue(), 240);
            painter.setPaint(new GradientPaint(0, 0, top, 0, 220, clear));
            painter.fillRect(0, 0, getWidth(), getHeight());
            painter.setPaint(new GradientPaint(0, getHeight() - 150, clear, 0, getHeight(), bottom));
            painter.fillRect(0, getHeight() - 150, getWidth(), 150);
        }
        painter.dispose();
    }
}
