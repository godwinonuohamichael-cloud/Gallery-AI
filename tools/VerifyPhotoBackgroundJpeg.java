import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class VerifyPhotoBackgroundJpeg {
    public static void main(String[] args) throws Exception {
        File file = new File(args[0]);
        BufferedImage image = ImageIO.read(file);
        if (image == null) throw new IllegalStateException("ImageIO could not decode the JPEG");
        if (image.getWidth() != 512 || image.getHeight() != 512) {
            throw new IllegalStateException("Unexpected dimensions: " + image.getWidth() + "x" + image.getHeight());
        }
        if (image.getColorModel().hasAlpha()) {
            throw new IllegalStateException("A JPEG photo composite should not retain an alpha channel");
        }

        int sky = image.getRGB(10, 10);
        int subject = image.getRGB(256, 240);
        int ground = image.getRGB(10, 500);

        int skyR = (sky >>> 16) & 255;
        int skyG = (sky >>> 8) & 255;
        int skyB = sky & 255;
        int subjectR = (subject >>> 16) & 255;
        int subjectG = (subject >>> 8) & 255;
        int subjectB = subject & 255;
        int groundR = (ground >>> 16) & 255;
        int groundG = (ground >>> 8) & 255;
        int groundB = ground & 255;

        // The synthetic replacement image starts with blue sky. Its center-cropped
        // top-left corner should remain blue; a black person torso sample should
        // stay visibly above that background.
        if (skyB < skyR + 40 || skyB < skyG + 20) {
            throw new IllegalStateException(String.format(
                "Top-left is not the expected blue sky: RGB(%d,%d,%d)", skyR, skyG, skyB));
        }
        if (subjectR > 110 || subjectG > 110 || subjectB > 120) {
            throw new IllegalStateException(String.format(
                "Person torso sample does not appear in foreground: RGB(%d,%d,%d)",
                subjectR, subjectG, subjectB));
        }
        if (groundG < groundR || groundG < groundB - 20) {
            throw new IllegalStateException(String.format(
                "Bottom-left expected green ground, got RGB(%d,%d,%d)",
                groundR, groundG, groundB));
        }

        System.out.println("JPEG_VALID=true");
        System.out.println("HAS_ALPHA=false");
        System.out.println("WIDTH=" + image.getWidth());
        System.out.println("HEIGHT=" + image.getHeight());
        System.out.println(String.format("SKY_CORNER_RGB=%d,%d,%d", skyR, skyG, skyB));
        System.out.println(String.format("SUBJECT_TORSO_RGB=%d,%d,%d", subjectR, subjectG, subjectB));
        System.out.println(String.format("GROUND_CORNER_RGB=%d,%d,%d", groundR, groundG, groundB));
        System.out.println("BYTES=" + file.length());
    }
}