import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.jsoup.*;
import org.jsoup.nodes.*;
import org.jsoup.select.Elements;

/*
 * ProductScraperGUI.java
 * Requires jsoup library (https://jsoup.org/). Download jsoup-x.x.x.jar and add to classpath when compiling/running.
 *
 * Compile:
 *   javac -cp .;jsoup-1.16.1.jar ProductScraperGUI.java
 * Run:
 *   java -cp .;jsoup-1.16.1.jar ProductScraperGUI
 */

public class ProductScraperGUI extends JFrame {
    private JTextArea logArea;
    private JButton loadSampleBtn, scrapeBtn, openCsvBtn;
    private File sampleFile = new File("sample_products.html");
    private File outputCsv = new File("products_output.csv");

    public ProductScraperGUI() {
        setTitle("Product Scraper GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        loadSampleBtn = new JButton("Write Sample HTML");
        scrapeBtn = new JButton("Scrape & Save CSV");
        openCsvBtn = new JButton("Show CSV content");
        top.add(loadSampleBtn);
        top.add(scrapeBtn);
        top.add(openCsvBtn);
        add(top, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        loadSampleBtn.addActionListener(e -> writeSampleHtml());
        scrapeBtn.addActionListener(e -> {
            try { scrapeAndSave(); } catch (Exception ex) { log("Error: " + ex.getMessage()); }
        });
        openCsvBtn.addActionListener(e -> showCsv());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void log(String s) {
        logArea.append(s + "\\n");
    }

    private void writeSampleHtml() {
        String html = \"\"\"
<!doctype html>
<html>
<head><meta charset="utf-8"><title>Sample Products</title></head>
<body>
  <div class="product">
    <h2 class="name">Wireless Headphones</h2>
    <span class="price">$59.99</span>
    <div class="rating">4.5</div>
  </div>
  <div class="product">
    <h2 class="name">USB-C Charger</h2>
    <span class="price">$19.99</span>
    <div class="rating">4.2</div>
  </div>
  <div class="product">
    <h2 class="name">Smart Watch</h2>
    <span class="price">$129.99</span>
    <div class="rating">4.7</div>
  </div>
</body>
</html>
\"\"\";
        try (FileWriter fw = new FileWriter(sampleFile)) {
            fw.write(html);
            log("Sample HTML written to " + sampleFile.getAbsolutePath());
        } catch (IOException ex) {
            log("Failed to write sample HTML: " + ex.getMessage());
        }
    }

    private void scrapeAndSave() throws Exception {
        if (!sampleFile.exists()) {
            log("Sample HTML not found. Click 'Write Sample HTML' first.");
            return;
        }
        Document doc = Jsoup.parse(sampleFile, "UTF-8");
        Elements products = doc.select(".product");
        StringBuilder sb = new StringBuilder();
        sb.append("Name,Price,Rating\\n");
        for (Element p : products) {
            String name = p.selectFirst(".name") != null ? p.selectFirst(".name").text() : "";
            String price = p.selectFirst(".price") != null ? p.selectFirst(".price").text() : "";
            String rating = p.selectFirst(".rating") != null ? p.selectFirst(".rating").text() : "";
            // sanitize commas
            name = name.replaceAll(",", " ");
            sb.append(name).append(",").append(price).append(",").append(rating).append("\\n");
            log("Found: " + name + " | " + price + " | " + rating);
        }
        Files.write(outputCsv.toPath(), sb.toString().getBytes());
        log("Saved CSV to " + outputCsv.getAbsolutePath());
    }

    private void showCsv() {
        try {
            if (!outputCsv.exists()) {
                log("CSV not found. Run 'Scrape & Save CSV' first.");
                return;
            }
            List<String> lines = Files.readAllLines(outputCsv.toPath());
            JTextArea ta = new JTextArea(String.join("\\n", lines));
            ta.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(ta), "CSV Content", JOptionPane.PLAIN_MESSAGE);
        } catch (IOException ex) {
            log("Failed to read CSV: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProductScraperGUI());
    }
}