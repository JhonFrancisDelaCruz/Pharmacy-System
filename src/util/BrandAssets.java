package util;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

/** Shared PharmaStock logo loader for application branding. */
public final class BrandAssets {
    private static final String LOGO_RESOURCE = "/components/imgs/logo.jpg";
    private BrandAssets() {}

    public static ImageIcon logo(int width, int height) {
        URL resource = BrandAssets.class.getResource(LOGO_RESOURCE);
        if (resource == null) return null;
        Image image = new ImageIcon(resource).getImage();
        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    public static Image windowIcon() {
        ImageIcon icon = logo(64, 64);
        return icon == null ? null : icon.getImage();
    }
}
