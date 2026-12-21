import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.HtmlPdfInput;
import com.imazeo.model.PdfLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class HtmlReportExample {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    Path output = Path.of("inventory.pdf");
    if (Files.exists(output)) throw new IllegalStateException("Move inventory.pdf first.");

    var input = new HtmlPdfInput()
        .setLayout(new PdfLayout().setPaperSize("A4").setMarginTop(18.0))
        .setHtml("""
            <!doctype html>
            <html lang="en">
            <head><meta charset="utf-8"><title>Print stock</title></head>
            <body>
              <h1>Print stock</h1>
              <table>
                <thead><tr><th>Paper</th><th>Sheets on hand</th></tr></thead>
                <tbody>
                  <tr><td>A4 matte</td><td>320</td></tr>
                  <tr><td>A3 gloss</td><td>150</td></tr>
                </tbody>
              </table>
            </body>
            </html>
            """)
        .setCss("""
            body { font: 12pt sans-serif; color: #152746; }
            table { width: 100%; border-collapse: collapse; }
            th, td { text-align: left; padding: 8pt; border-bottom: 1pt solid #b9c7da; }
            th:last-child, td:last-child { text-align: right; }
            """);
    var report = client.pdf.htmlToPdf(input);
    Files.write(output, report.pdf(), StandardOpenOption.CREATE_NEW);
    System.out.println("Saved " + output + " for request " + report.requestId());
  }
}
