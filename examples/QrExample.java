import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.QrGenerateInput;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class QrExample {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    Path output = Path.of("qr.png");
    if (Files.exists(output)) throw new IllegalStateException("Move qr.png before running this example.");

    var qr = client.qr.generate(
        new QrGenerateInput("https://imazeo.com/docs/").setFormat("png").setSize(384));
    Files.write(output, qr.data(), StandardOpenOption.CREATE_NEW);
    System.out.println("Saved " + output + " for request " + qr.requestId());
  }
}
