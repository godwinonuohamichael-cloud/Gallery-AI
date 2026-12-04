import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class VerifyOutputImage {
    public static void main(String[] args) throws Exception {
        File f = new File(args[0]);
        BufferedImage image = ImageIO.read(f);
        if (image == null) throw new IllegalStateException("ImageIO could not decode JPEG");
        System.out.println("JPEG_VALID=true");
        System.out.println("WIDTH=" + image.getWidth());
        System.out.println("HEIGHT=" + image.getHeight());
        System.out.println("BYTES=" + f.length());
    }
}