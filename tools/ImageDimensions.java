import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public final class ImageDimensions {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: ImageDimensions <image-file>");
        }
        File file = new File(args[0]);
        if (!file.isFile()) {
            throw new IllegalArgumentException("Image file not found: " + file.getAbsolutePath());
        }
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IllegalArgumentException("Unsupported or invalid image: " + file.getAbsolutePath());
        }
        System.out.println("FILE=" + file.getName());
        System.out.println("DIMENSIONS=" + image.getWidth() + "x" + image.getHeight());
        System.out.println("ASPECT=" + String.format(java.util.Locale.ROOT, "%.5f", (double) image.getWidth() / image.getHeight()));
        System.out.println("BYTES=" + file.length());
        image.flush();
    }
}