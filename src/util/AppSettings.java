package util;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import javax.swing.ImageIcon;

public final class AppSettings {

    private static final Path FILE = Paths.get(System.getProperty("user.home"),
            ".pharmastock", "settings.properties");
    private static final Path AVATAR_DIR = Paths.get(System.getProperty("user.home"),
            ".pharmastock", "avatars");

    private static final AppSettings INSTANCE = new AppSettings();

    private final Properties props = new Properties();
    private final List<Runnable> listeners = new ArrayList<>();

    private AppSettings() {
        load();
    }

    // Retrieves  for the current operation.
    public static AppSettings get() {
        return INSTANCE;
    }

    // ---------- theme ----------

    public boolean isDarkMode() {
        return Boolean.parseBoolean(props.getProperty("darkMode", "false"));
    }

    // Saves or updates dark mode using the supplied values.
    public void setDarkMode(boolean dark) {
        props.setProperty("darkMode", String.valueOf(dark));
        save();
        fire();
    }

    // ---------- store / inventory ----------

    public String getStoreName() {
        return props.getProperty("storeName", "PharmaStock Pharmacy");
    }

    // Saves or updates store name using the supplied values.
    public void setStoreName(String v) {
        props.setProperty("storeName", safe(v, "PharmaStock Pharmacy"));
    }

    // Retrieves store address for the current operation.
    public String getStoreAddress() {
        return props.getProperty("storeAddress", "");
    }

    // Saves or updates store address using the supplied values.
    public void setStoreAddress(String v) {
        props.setProperty("storeAddress", v == null ? "" : v.trim());
    }

    // Retrieves store contact for the current operation.
    public String getStoreContact() {
        return props.getProperty("storeContact", "");
    }

    // Saves or updates store contact using the supplied values.
    public void setStoreContact(String v) {
        props.setProperty("storeContact", v == null ? "" : v.trim());
    }

    /** Default reorder / low-stock threshold used when a product has no explicit level. */
    // Retrieves low stock threshold for the current operation.
    public int getLowStockThreshold() {
        return intProp("lowStockThreshold", 10);
    }

    // Saves or updates low stock threshold using the supplied values.
    public void setLowStockThreshold(int n) {
        props.setProperty("lowStockThreshold", String.valueOf(Math.max(1, n)));
    }

    /** Days before expiry that count as "near expiry" on Alerts. */
    // Retrieves near expiry days for the current operation.
    public int getNearExpiryDays() {
        return intProp("nearExpiryDays", 90);
    }

    // Saves or updates near expiry days using the supplied values.
    public void setNearExpiryDays(int n) {
        props.setProperty("nearExpiryDays", String.valueOf(Math.max(1, Math.min(365, n))));
    }

    // ---------- discounts ----------

    public int getSeniorDiscountPercent() {
        return intProp("seniorDiscount", 20);
    }

    // Saves or updates senior discount percent using the supplied values.
    public void setSeniorDiscountPercent(int n) {
        props.setProperty("seniorDiscount", String.valueOf(clampPercent(n)));
    }

    // Retrieves pwd discount percent for the current operation.
    public int getPwdDiscountPercent() {
        return intProp("pwdDiscount", 20);
    }

    // Saves or updates pwd discount percent using the supplied values.
    public void setPwdDiscountPercent(int n) {
        props.setProperty("pwdDiscount", String.valueOf(clampPercent(n)));
    }

    // Checks is vat exempt senior pwd and returns whether the condition is satisfied.
    public boolean isVatExemptSeniorPwd() {
        return Boolean.parseBoolean(props.getProperty("vatExemptSeniorPwd", "true"));
    }

    // Saves or updates vat exempt senior pwd using the supplied values.
    public void setVatExemptSeniorPwd(boolean on) {
        props.setProperty("vatExemptSeniorPwd", String.valueOf(on));
    }

    /** Comma-separated promo presets, e.g. "10,15,25". */
    // Retrieves promo presets for the current operation.
    public String getPromoPresets() {
        return props.getProperty("promoPresets", "10,15,25");
    }

    // Saves or updates promo presets using the supplied values.
    public void setPromoPresets(String csv) {
        props.setProperty("promoPresets", csv == null ? "" : csv.trim());
    }

    // Performs promo preset percents as part of this class's responsibility.
    public int[] promoPresetPercents() {
        String raw = getPromoPresets();
        if (raw.isBlank()) {
            return new int[0];
        }
        String[] parts = raw.split("[,\\s]+");
        List<Integer> list = new ArrayList<>();
        for (String p : parts) {
            try {
                int n = Integer.parseInt(p.trim());
                if (n > 0 && n <= 100) {
                    list.add(n);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    // ---------- profile picture ----------

    public Path avatarPath(int userId) {
        return AVATAR_DIR.resolve("user_" + userId + ".png");
    }

    // Retrieves avatar for the current operation.
    public ImageIcon loadAvatar(int userId, int size) {
        Path path = avatarPath(userId);
        if (!Files.isRegularFile(path)) {
            return null;
        }
        try {
            ImageIcon raw = new ImageIcon(path.toUri().toURL());
            Image scaled = raw.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (IOException e) {
            return null;
        }
    }

    // Saves or updates avatar using the supplied values.
    public void saveAvatar(int userId, ImageIcon icon) throws IOException {
        Files.createDirectories(AVATAR_DIR);
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                icon.getIconWidth(), icon.getIconHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(icon.getImage(), 0, 0, null);
        g.dispose();
        javax.imageio.ImageIO.write(img, "png", avatarPath(userId).toFile());
    }

    // Removes the requested avatar while preserving related data rules.
    public void clearAvatar(int userId) {
        try {
            Files.deleteIfExists(avatarPath(userId));
        } catch (IOException ignored) {
        }
    }

    // ---------- persistence ----------

    public void saveAll() {
        save();
        fire();
    }

    // Performs add listener as part of this class's responsibility.
    public void addListener(Runnable r) {
        if (r != null) {
            listeners.add(r);
        }
    }

    // Performs fire as part of this class's responsibility.
    private void fire() {
        for (Runnable r : List.copyOf(listeners)) {
            try {
                r.run();
            } catch (RuntimeException ignored) {
            }
        }
    }

    // Retrieves  for the current operation.
    private void load() {
        if (!Files.isRegularFile(FILE)) {
            return;
        }
        try (InputStream in = Files.newInputStream(FILE)) {
            props.load(in);
        } catch (IOException ignored) {
        }
    }

    // Saves or updates  using the supplied values.
    private void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                props.store(out, "PharmaStock settings");
            }
        } catch (IOException ignored) {
        }
    }

    // Performs int prop as part of this class's responsibility.
    private int intProp(String key, int def) {
        try {
            return Integer.parseInt(props.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    // Performs clamp percent as part of this class's responsibility.
    private static int clampPercent(int n) {
        return Math.max(0, Math.min(100, n));
    }

    // Performs safe as part of this class's responsibility.
    private static String safe(String v, String def) {
        return v == null || v.isBlank() ? def : v.trim();
    }
}
