import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class VerifyBackgroundJpeg {
    public static void main(String[] args) throws Exception {
        File file = new File(args[0]);
        BufferedImage image = ImageIO.read(file);
        if (image == null) throw new IllegalStateException("ImageIO could not decode the JPEG");
        if (image.getWidth() != 512 || image.getHeight() != 512) {
            throw new IllegalStateException("Unexpected dimensions: " + image.getWidth() + "x" + image.getHeight());
        }
        if (image.getColorModel().hasAlpha()) {
            throw new IllegalStateException("A JPEG background composite should not retain an alpha channel");
        }

        int background = image.getRGB(10, 10);
        int foreground = image.getRGB(256, 240);
        int expectedR = 35;
        int expectedG = 39;
        int expectedB = 48;
        int actualR = (background >>> 16) & 255;
        int actualG = (background >>> 8) & 255;
        int actualB = background & 255;
        if (Math.abs(actualR - expectedR) > 12 ||
            Math.abs(actualG - expectedG) > 12 ||
            Math.abs(actualB - expectedB) > 12) {
            throw new IllegalStateException(String.format(
                "Corner does not match Charcoal fill: RGB(%d,%d,%d)", actualR, actualG, actualB));
        }

        System.out.println("JPEG_VALID=true");
        System.out.println("HAS_ALPHA=false");
        System.out.println("WIDTH=" + image.getWidth());
        System.out.println("HEIGHT=" + image.getHeight());
        System.out.println(String.format("BACKGROUND_CORNER_RGB=%d,%d,%d", actualR, actualG, actualB));
        System.out.println(String.format("FOREGROUND_TORSO_RGB=%d,%d,%d",
            (foreground >>> 16) & 255, (foreground >>> 8) & 255, foreground & 255));
        System.out.println("BYTES=" + file.length());
    }
}