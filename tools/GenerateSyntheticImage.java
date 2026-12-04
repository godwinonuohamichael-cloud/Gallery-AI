import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GenerateSyntheticImage {
    public static void main(String[] args) throws Exception {
        int w = 256, h = 192;
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int r = (x * 255) / (w - 1);
                int b = (y * 255) / (h - 1);
                int green = (int)(127 + 90 * Math.sin(x * 0.19) * Math.cos(y * 0.15));
                image.setRGB(x, y, new Color(r, Math.max(0, Math.min(255, green)), b).getRGB());
            }
        }
        g.setColor(Color.WHITE);
        g.drawOval(70, 36, 110, 110);
        g.setStroke(new java.awt.BasicStroke(3f));
        g.drawLine(0, 0, w - 1, h - 1);
        g.drawLine(w - 1, 0, 0, h - 1);
        g.setColor(new Color(10, 10, 10));
        for (int y = 12; y < h; y += 24) for (int x = 12; x < w; x += 24) g.fillRect(x, y, 3, 3);
        g.dispose();
        File out = new File(args[0]);
        out.getParentFile().mkdirs();
        ImageIO.write(image, "png", out);
        System.out.println("Wrote " + out.getAbsolutePath() + " bytes=" + out.length());
    }
}