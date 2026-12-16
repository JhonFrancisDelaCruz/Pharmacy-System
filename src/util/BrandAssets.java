package util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Shared PharmaStock logo loader for application branding. */
public final class BrandAssets {
    private static final String LOGO_RESOURCE = "/components/imgs/logo.jpeg";
    private static final int EDGE_TOLERANCE = 54;

    private BrandAssets() {}

    /**
     * Loads the original logo, trims the plain outer margin, and scales it
     * without stretching. High-quality rendering keeps the mark crisp at
     * sidebar and window-icon sizes.
     */
    public static ImageIcon logo(int width, int height) {
        URL resource = BrandAssets.class.getResource(LOGO_RESOURCE);
        if (resource == null || width <= 0 || height <= 0) return null;

        try {
            BufferedImage source = ImageIO.read(resource);
            if (source == null) return null;

            BufferedImage cropped = trimOuterBorder(source);
            BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = output.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double scale = Math.min((double) width / cropped.getWidth(),
                    (double) height / cropped.getHeight());
            int drawWidth = Math.max(1, (int) Math.round(cropped.getWidth() * scale));
            int drawHeight = Math.max(1, (int) Math.round(cropped.getHeight() * scale));
            int x = (width - drawWidth) / 2;
            int y = (height - drawHeight) / 2;
            g2.drawImage(cropped, x, y, drawWidth, drawHeight, null);
            g2.dispose();
            return new ImageIcon(output);
        } catch (IOException ex) {
            return null;
        }
    }

    /** Removes a uniform light/dark margin while preserving the complete logo. */
    private static BufferedImage trimOuterBorder(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width < 8 || height < 8) return source;

        int[] corners = {
            source.getRGB(0, 0), source.getRGB(width - 1, 0),
            source.getRGB(0, height - 1), source.getRGB(width - 1, height - 1)
        };
        int bgR = 0, bgG = 0, bgB = 0;
        for (int color : corners) {
            bgR += (color >> 16) & 0xff;
            bgG += (color >> 8) & 0xff;
            bgB += color & 0xff;
        }
        bgR /= corners.length;
        bgG /= corners.length;
        bgB /= corners.length;

        int left = width, top = height, right = -1, bottom = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = source.getRGB(x, y);
                int r = (color >> 16) & 0xff;
                int g = (color >> 8) & 0xff;
                int b = color & 0xff;
                int distance = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                if (distance > EDGE_TOLERANCE) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }

        if (right < left || bottom < top) return source;
        int contentWidth = right - left + 1;
        int contentHeight = bottom - top + 1;
        if (contentWidth < width * 0.35 || contentHeight < height * 0.35) return source;

        int padding = Math.max(2, Math.round(Math.min(contentWidth, contentHeight) * 0.025f));
        left = Math.max(0, left - padding);
        top = Math.max(0, top - padding);
        right = Math.min(width - 1, right + padding);
        bottom = Math.min(height - 1, bottom + padding);
        int cropWidth = right - left + 1;
        int cropHeight = bottom - top + 1;

        if (cropWidth >= width * 0.98 && cropHeight >= height * 0.98) return source;
        return source.getSubimage(left, top, cropWidth, cropHeight);
    }

    /**
     * Draws the original PharmaStock app mark: emerald rounded square
     * with a centered white medical plus. Used by every JFrame title bar.
     */
    public static Image windowIcon() {
        int size = 64;
        BufferedImage output = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new java.awt.Color(16, 185, 129));
        g2.fillRoundRect(0, 0, size, size, 24, 24);
        g2.setColor(java.awt.Color.WHITE);
        int center = size / 2;
        g2.fillRoundRect(center - 5, center - 17, 10, 34, 4, 4);
        g2.fillRoundRect(center - 17, center - 5, 34, 10, 4, 4);
        g2.dispose();
        return output;
    }
}
