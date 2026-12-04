import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class VerifyTransparentPng {
    public static void main(String[] args) throws Exception {
        File file = new File(args[0]);
        BufferedImage image = ImageIO.read(file);
        if (image == null) throw new IllegalStateException("ImageIO could not decode PNG");
        if (!image.getColorModel().hasAlpha()) {
            throw new IllegalStateException("PNG does not contain an alpha channel");
        }

        long transparent = 0;
        long partial = 0;
        long opaque = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha == 0) transparent++;
                else if (alpha == 255) opaque++;
                else partial++;
            }
        }

        long total = (long) image.getWidth() * image.getHeight();
        if (transparent == 0 || opaque == 0 || partial == 0) {
            throw new IllegalStateException("Expected transparent, partial and opaque pixels; got "
                + transparent + "/" + partial + "/" + opaque);
        }
        System.out.println("PNG_VALID=true");
        System.out.println("HAS_ALPHA=true");
        System.out.println("WIDTH=" + image.getWidth());
        System.out.println("HEIGHT=" + image.getHeight());
        System.out.println("PIXELS=" + total);
        System.out.println("TRANSPARENT_PIXELS=" + transparent);
        System.out.println("PARTIAL_ALPHA_PIXELS=" + partial);
        System.out.println("OPAQUE_PIXELS=" + opaque);
        System.out.println("PERSON_TORSO_ALPHA=" + ((image.getRGB(256, 240) >>> 24) & 0xFF));
        System.out.println("BACKGROUND_CORNER_ALPHA=" + ((image.getRGB(10, 10) >>> 24) & 0xFF));
        System.out.println("HEAD_ALPHA=" + ((image.getRGB(256, 110) >>> 24) & 0xFF));
        System.out.println("BYTES=" + file.length());
    }
}