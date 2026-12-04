import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GenerateAspectFixtures {
    private static void drawPerson(Graphics2D g) {
        g.setColor(new Color(25, 29, 37));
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
    }

    private static void generate(int width, int height, String outputPath) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        for (int y = 0; y < height; y++) {
            float t = y / (float) Math.max(1, height - 1);
            for (int x = 0; x < width; x++) {
                int r = (int) (65 + 90 * t + 22 * Math.sin(x * 0.035));
                int gr = (int) (132 + 42 * t + 15 * Math.cos(y * 0.041));
                int b = (int) (195 - 65 * t + 10 * Math.sin((x + y) * 0.02));
                image.setRGB(x, y, new Color(r, gr, b).getRGB());
            }
        }

        double scale = Math.min(width / 512.0, height / 512.0);
        double personCenterX = 256.0;
        double personCenterY = 270.0;
        double translateX = width / 2.0 - personCenterX * scale;
        double translateY = height / 2.0 - personCenterY * scale;
        g.translate(translateX, translateY);
        g.scale(scale, scale);
        drawPerson(g);
        g.dispose();

        File output = new File(outputPath);
        output.getParentFile().mkdirs();
        ImageIO.write(image, "png", output);
        System.out.println("FIXTURE=" + output.getAbsolutePath()
            + " SIZE=" + width + "x" + height + " BYTES=" + output.length());
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            throw new IllegalArgumentException("Expected width height outputPath");
        }
        generate(Integer.parseInt(args[0]), Integer.parseInt(args[1]), args[2]);
    }
}