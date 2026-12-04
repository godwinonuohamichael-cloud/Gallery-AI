import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GeneratePhotoBackgroundFixture {
    public static void main(String[] args) throws Exception {
        int width = 800;
        int height = 600;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(72, 151, 220), 0, height, new Color(183, 220, 239)));
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(255, 221, 115));
        g.fillOval(565, 78, 112, 112);

        Path2D farHill = new Path2D.Float();
        farHill.moveTo(0, 430);
        farHill.curveTo(145, 300, 245, 340, 360, 435);
        farHill.curveTo(500, 520, 640, 310, 800, 405);
        farHill.lineTo(800, 600);
        farHill.lineTo(0, 600);
        farHill.closePath();
        g.setColor(new Color(115, 174, 112));
        g.fill(farHill);

        Path2D nearHill = new Path2D.Float();
        nearHill.moveTo(0, 510);
        nearHill.curveTo(180, 410, 300, 525, 430, 485);
        nearHill.curveTo(570, 440, 650, 500, 800, 450);
        nearHill.lineTo(800, 600);
        nearHill.lineTo(0, 600);
        nearHill.closePath();
        g.setColor(new Color(47, 128, 83));
        g.fill(nearHill);

        g.dispose();
        File output = new File(args[0]);
        output.getParentFile().mkdirs();
        ImageIO.write(image, "png", output);
        System.out.println("Created synthetic photo background: " + output.getAbsolutePath()
            + " (" + output.length() + " bytes, " + width + "x" + height + ")");
    }
}