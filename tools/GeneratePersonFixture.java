import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GeneratePersonFixture {
    public static void main(String[] args) throws Exception {
        int width = 512;
        int height = 512;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float t = y / (float) (height - 1);
                int r = (int) (116 + 35 * t + 18 * Math.sin(x * 0.028));
                int gr = (int) (144 + 26 * t + 12 * Math.cos(y * 0.035));
                int b = (int) (164 + 30 * (1f - t));
                image.setRGB(x, y, new Color(r, gr, b).getRGB());
            }
        }

        g.setColor(new Color(28, 31, 38));
        g.fillOval(208, 58, 96, 112);
        g.fillRoundRect(232, 150, 48, 36, 12, 12);

        Path2D torso = new Path2D.Float();
        torso.moveTo(228, 174);
        torso.curveTo(192, 176, 166, 192, 150, 229);
        torso.lineTo(130, 344);
        torso.quadTo(128, 367, 151, 370);
        torso.lineTo(361, 370);
        torso.quadTo(384, 367, 382, 344);
        torso.lineTo(362, 229);
        torso.curveTo(346, 192, 320, 176, 284, 174);
        torso.closePath();
        g.fill(torso);

        g.setStroke(new BasicStroke(42, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(171, 216, 108, 331);
        g.drawLine(341, 216, 404, 331);
        g.setStroke(new BasicStroke(48, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(218, 350, 192, 482);
        g.drawLine(294, 350, 320, 482);

        g.dispose();
        File output = new File(args[0]);
        output.getParentFile().mkdirs();
        ImageIO.write(image, "png", output);
        System.out.println("Created synthetic person fixture: " + output.getAbsolutePath()
            + " (" + output.length() + " bytes, " + width + "x" + height + ")");
    }
}