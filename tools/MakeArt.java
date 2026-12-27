import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Redraws every Embercine image over the resource files it replaces, each at its current size.
 * Same look as Emberpick: warm near-black, a mark in the accent colour and the line of light
 * under it. The mark is a clapperboard.
 *
 * Run from the repository root: java tools/MakeArt.java <outDir>, which writes PNGs mirroring
 * app/src/main/res (the .webp splash images are written as .png, to be converted).
 */
public final class MakeArt {

    private static final Color BG = new Color(0x141110), TEXT = new Color(0xF7F2EC);
    private static Color ACCENT, TOP, LOW;
    private static Font font;

    private static void accent(int rgb) {
        ACCENT = new Color(rgb);
        TOP = mix(ACCENT, Color.WHITE, 0.24);
        LOW = mix(ACCENT, new Color(0x7A1010), 0.14);
    }

    private static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static void main(String[] a) throws Exception {
        File res = new File("app/src/main/res"), out = new File(a[0]);
        font = Font.createFont(Font.TRUETYPE_FONT, new File(res, "font/dm_sans_variable.ttf"));
        // suffix of the file name, accent
        Object[][] themes = { { "", 0xFFAE45 }, { "_arctic_blue", 0x6CC4F5 }, { "_emerald", 0x3FCF8E },
                { "_rose_gold", 0xEBA0A0 }, { "_copper", 0xE08850 }, { "_graphite", 0xB9BEC6 },
                { "_gold", 0xE8C15A }, { "_jade", 0x52C7A8 } };
        for (Object[] t : themes) {
            String x = (String) t[0];
            accent((Integer) t[1]);
            for (File dir : res.listFiles()) {
                for (String kind : new String[] { "ic_launcher", "banner", "tv_banner", "app_logo_wordmark",
                        "app_logo_mark", "ic_splash_logo" }) {
                    for (String ext : new String[] { ".png", ".webp" }) {
                        File f = new File(dir, kind + x + ext);
                        if (!f.isFile()) continue;
                        int[] s = size(f);
                        BufferedImage img = kind.contains("banner") ? banner(s[0], s[1])
                                : kind.equals("app_logo_wordmark") ? wordmark(s[0], s[1])
                                : kind.equals("ic_splash_logo") ? splash(s[0]) : icon(s[0]);
                        File to = new File(new File(out, dir.getName()), kind + x + ".png");
                        to.getParentFile().mkdirs();
                        ImageIO.write(img, "png", to);
                    }
                }
            }
        }
    }

    /** ImageIO cannot read WebP; the only such files are the square splash images. */
    private static int[] size(File f) throws Exception {
        if (f.getName().endsWith(".webp")) return new int[] { 770, 770 };
        BufferedImage i = ImageIO.read(f);
        return new int[] { i.getWidth(), i.getHeight() };
    }

    private static BufferedImage icon(int s) {
        BufferedImage img = ground(s, s);
        Graphics2D g = smooth(img);
        sign(g, s * 0.5f, s * 0.455f, s * 0.50f);
        g.dispose();
        return img;
    }

    private static BufferedImage splash(int s) {
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = smooth(img);
        // Android shows only a circle two thirds as wide as the image: everything fits inside it.
        sign(g, s * 0.5f, s * 0.47f, s * 0.36f);
        g.dispose();
        return img;
    }

    private static BufferedImage banner(int w, int h) {
        BufferedImage img = ground(w, h);
        Graphics2D g = smooth(img);
        lockup(g, w, h, h * 0.36f, h * 0.21, 0.86);
        g.dispose();
        return img;
    }

    private static BufferedImage wordmark(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = smooth(img);
        lockup(g, w, h, h * 0.66f, h * 0.40, 0.98);
        g.dispose();
        return img;
    }

    /** The mark and the name side by side, centred. */
    private static void lockup(Graphics2D g, int w, int h, float size, double cap, double width) {
        float gap = size * 0.34f;
        Shape word = font.deriveFont(1000f).createGlyphVector(new FontRenderContext(null, true, true),
                "Embercine").getOutline();
        Rectangle2D b = word.getBounds2D();
        double capital = -font.deriveFont(1000f).createGlyphVector(new FontRenderContext(null, true, true), "E")
                .getVisualBounds().getY();
        double scale = Math.min(cap / capital, (w * width - size - gap) / b.getWidth());
        double left = (w - size - gap - b.getWidth() * scale) / 2;
        sign(g, (float) left + size / 2, h * 0.475f, size);
        AffineTransform t = new AffineTransform();
        t.translate(left + size + gap, h * 0.475 + capital / 2 * scale);
        t.scale(scale, scale);
        t.translate(-b.getX(), 0);
        g.setColor(TEXT);
        Shape name = t.createTransformedShape(word);
        g.fill(name);
        // The variable font only renders its regular weight here: thicken it to a medium.
        g.setStroke(new BasicStroke((float) (capital * scale * 0.045), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(name);
    }

    /** Near-black, warm in the top right corner and fainter and redder in the bottom left. */
    private static BufferedImage ground(int w, int h) {
        return ground(w, h, 1);
    }

    /** The same, with the glows set for the central 1/zoom of the image. */
    private static BufferedImage ground(int w, int h, double zoom) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double u = (x / (double) w - 0.5) * zoom + 0.5, v = (y / (double) h - 0.5) * zoom + 0.5;
                // A little noise hides the bands that slow, dark gradients leave.
                double n = ((x * 7919 + y * 104729 + x * y * 31) % 256 / 256.0 - 0.5) * 1.2;
                double warm = 0.75 * reach(1 - u, v), red = 0.45 * reach(u, 1 - v);
                int rgb = 0;
                for (int i = 16; i >= 0; i -= 8) {
                    double c = BG.getRGB() >> i & 255, acc = ACCENT.getRGB() >> i & 255;
                    c += (acc * 0.55 - c) * warm;
                    c += (acc * 0.35 + (0x7A1010 >> i & 255) * 0.65 - c) * red;
                    rgb |= (int) Math.max(0, Math.min(255, Math.round(c + n))) << i;
                }
                img.setRGB(x, y, rgb);
            }
        }
        return img;
    }

    private static double reach(double dx, double dy) {
        double d = 1 - Math.sqrt(dx * dx / 0.53 + dy * dy / 0.72);
        return d <= 0 ? 0 : d * Math.sqrt(d);
    }

    /** The mark, with a soft glow behind it and the line of light under it. */
    private static void sign(Graphics2D g, float cx, float cy, float size) {
        glow(g, cx, cy, size * 0.95f, size * 0.95f, 60);
        AffineTransform t = AffineTransform.getTranslateInstance(cx, cy);
        t.scale(size / 100, size / 100);
        Shape m = t.createTransformedShape(mark());
        g.setPaint(new GradientPaint(0, cy - size / 2, TOP, 0, cy + size / 2, LOW));
        g.fill(m);

        float y = cy + size * 0.69f, half = size * 0.36f, thick = size * 0.055f;
        glow(g, cx, y, half * 1.35f, size * 0.17f, 150);
        g.setColor(ACCENT);
        g.fill(new RoundRectangle2D.Float(cx - half, y - thick / 2, 2 * half, thick, thick, thick));
    }

    private static void glow(Graphics2D g, float cx, float cy, float rx, float ry, int alpha) {
        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.scale(rx, ry);
        int c = ACCENT.getRGB() & 0xFFFFFF;
        g.setPaint(new RadialGradientPaint(0, 0, 1, new float[] { 0f, .5f, 1f }, new Color[] {
                new Color(alpha << 24 | c, true), new Color(alpha / 3 << 24 | c, true), new Color(c, true) }));
        g.fill(new Rectangle2D.Float(-1, -1, 2, 2));
        g.setTransform(old);
    }

    /** A clapperboard with play cut out of it, in a box of 100 centred on 0,0. */
    private static Shape mark() {
        Area board = new Area(new RoundRectangle2D.Float(-50, -14, 100, 62, 22, 22));
        Path2D.Float play = new Path2D.Float();
        play.moveTo(-9, 4);
        play.lineTo(14, 17);
        play.lineTo(-9, 30);
        play.closePath();
        board.subtract(rounded(play, 4));
        Area clap = new Area(new RoundRectangle2D.Float(-50, -38, 100, 18, 9, 9));
        for (int x = -34; x < 50; x += 28) {
            Path2D.Float cut = new Path2D.Float();
            cut.moveTo(x, -39);
            cut.lineTo(x + 10, -39);
            cut.lineTo(x - 1, -19);
            cut.lineTo(x - 11, -19);
            cut.closePath();
            clap.subtract(new Area(cut));
        }
        clap.transform(AffineTransform.getRotateInstance(Math.toRadians(-9), -50, -20));
        board.add(clap);
        return board;
    }

    private static Area rounded(Shape s, float r) {
        Area a = new Area(new BasicStroke(2 * r, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(s));
        a.add(new Area(s));
        return a;
    }

    private static Graphics2D smooth(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
}
