import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.TransformRequest;
import com.imazeo.model.TransformSpec;
import com.imazeo.model.UploadSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class UploadTransformExample {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    if (args.length != 1) throw new IllegalArgumentException("Pass the path to a JPEG, PNG or WebP.");
    Path input = Path.of(args[0]);
    Path output = Path.of("out.webp");
    if (Files.exists(output)) throw new IllegalStateException("Move out.webp before running this example.");

    String filename = input.getFileName().toString();
    String type = switch (filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)) {
      case "jpeg", "jpg" -> "image/jpeg";
      case "png" -> "image/png";
      case "webp" -> "image/webp";
      default -> throw new IllegalArgumentException("Choose a JPEG, PNG or WebP file.");
    };
    var image = client.images.upload(UploadSource.of(Files.readAllBytes(input), filename, type));
    System.out.println("Stored original " + image.getId());

    var transformed = client.transforms.create(new TransformRequest()
        .setImageId(image.getId()).setMode("EPHEMERAL")
        .setTransform(new TransformSpec().setWidth(800).setFormat("webp").setQuality(80)));
    Files.write(output, transformed.data(), StandardOpenOption.CREATE_NEW);
    System.out.println("Saved " + output + " for request " + transformed.requestId());
  }
}
