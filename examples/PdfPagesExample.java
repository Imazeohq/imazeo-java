import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.PdfPageNumbersOptions;
import com.imazeo.model.UploadSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class PdfPagesExample {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    if (args.length != 1) throw new IllegalArgumentException("Pass the path to a PDF.");
    Path output = Path.of("numbered.pdf");
    Path preview = Path.of("preview.png");
    if (Files.exists(output) || Files.exists(preview)) {
      throw new IllegalStateException("Move numbered.pdf and preview.png before running this example.");
    }

    var source = UploadSource.of(Files.readAllBytes(Path.of(args[0])));
    var options = new PdfPageNumbersOptions()
        .setNumberFormat("page-of-total").setPosition("bottom-center").setPreview(true);
    var result = client.pdf.pageNumbers(source, options);
    Files.write(output, result.pdf(), StandardOpenOption.CREATE_NEW);
    System.out.println("Saved " + output + " with " + result.pageCount() + " pages");
    if (result.firstPage() != null) {
      Files.write(preview, result.firstPage(), StandardOpenOption.CREATE_NEW);
      System.out.println("Saved " + preview);
    }
  }
}
