package uiPackage;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.JLabel;


@SuppressWarnings("serial")
public class ScaledImageLabel extends JLabel {
    private Icon cachedIcon;
    private Image artwork;

    public ScaledImageLabel() {
        setHorizontalAlignment(CENTER);
        setVerticalAlignment(CENTER);
    }

    @Override protected void paintComponent(Graphics graphics) {
        if (isOpaque()) {
            graphics.setColor(getBackground());
            graphics.fillRect(0, 0, getWidth(), getHeight());
        }
        Icon icon = getIcon();
        if (icon == null) return;
        if (icon != cachedIcon) {
            cachedIcon = icon;
            BufferedImage image = new BufferedImage(Math.max(1, icon.getIconWidth()),
                    Math.max(1, icon.getIconHeight()), BufferedImage.TYPE_INT_ARGB);
            Graphics2D painter = image.createGraphics();
            icon.paintIcon(this, painter, 0, 0);
            painter.dispose();
            artwork = visibleArea(image);
        }
        Insets padding = getInsets();
        int width = Math.max(1, getWidth() - padding.left - padding.right);
        int height = Math.max(1, getHeight() - padding.top - padding.bottom);
        double scale = Math.min((double) width / artwork.getWidth(null),
                (double) height / artwork.getHeight(null));
        int drawnWidth = (int) Math.round(artwork.getWidth(null) * scale);
        int drawnHeight = (int) Math.round(artwork.getHeight(null) * scale);
        Graphics2D painter = (Graphics2D) graphics.create();
        painter.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        painter.drawImage(artwork, padding.left + (width - drawnWidth) / 2,
                padding.top + (height - drawnHeight) / 2, drawnWidth, drawnHeight, null);
        painter.dispose();
    }

    private static BufferedImage visibleArea(BufferedImage image) {
        int left = image.getWidth(), top = image.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 20) {
                    left = Math.min(left, x); top = Math.min(top, y);
                    right = Math.max(right, x); bottom = Math.max(bottom, y);
                }
            }
        }
        return right < left ? image : image.getSubimage(left, top, right - left + 1, bottom - top + 1);
    }
}
