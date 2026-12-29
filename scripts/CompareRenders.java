import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;

/**
 * Compares the Showcase renders with the approved images, pixel for pixel.
 *
 * <p>Usage: java scripts/CompareRenders.java APPROVED_DIR RENDERED_DIR REPORT_DIR
 *
 * <p>Exits with 1 if any screen changed, is missing or has no approved image, and then writes
 * REPORT_DIR/visual-changes.html, one self-contained page. See "Visual changes" in CONTRIBUTING.md.
 */
public class CompareRenders {
    private static final int MARK = 0xFFFF00FF;

    /** One screen that does not match. An absent image is null. */
    record Change(String name, String what, byte[] approved, byte[] rendered, byte[] marked) {}

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.err.println("Usage: java scripts/CompareRenders.java APPROVED_DIR RENDERED_DIR REPORT_DIR");
            System.exit(2);
        }
        System.setProperty("java.awt.headless", "true");
        Path approvedDir = Path.of(args[0]);
        Path renderedDir = Path.of(args[1]);
        Path report = Path.of(args[2]).resolve("visual-changes.html");
        Files.deleteIfExists(report);

        TreeSet<String> approved = images(approvedDir);
        TreeSet<String> rendered = images(renderedDir);
        // Comparing nothing with nothing must not count as a pass.
        if (approved.isEmpty()) throw new IOException("No approved images in " + approvedDir);
        if (rendered.isEmpty()) throw new IOException("No rendered images in " + renderedDir);

        TreeSet<String> names = new TreeSet<>(approved);
        names.addAll(rendered);
        List<Change> changes = new ArrayList<>();
        for (String name : names) {
            byte[] before = approved.contains(name) ? Files.readAllBytes(approvedDir.resolve(name)) : null;
            byte[] after = rendered.contains(name) ? Files.readAllBytes(renderedDir.resolve(name)) : null;
            Change change = compare(name, before, after);
            if (change != null) changes.add(change);
        }

        if (changes.isEmpty()) {
            System.out.println("All " + names.size() + " screens match their approved images.");
            summarize("All " + names.size() + " Showcase screens match their approved images.\n");
            return;
        }
        Files.createDirectories(report.getParent());
        Files.writeString(report, page(changes, names.size()));
        String title = changes.size() + " of " + names.size() + " screens do not match their approved images";
        for (Change change : changes) System.out.println(change.name + ": " + change.what);
        System.out.println(title + ". Open " + report + " to see them.");
        if (System.getenv("GITHUB_ACTIONS") != null) {
            System.out.println("::error title=Visual changes::" + title + ". Open the visual-changes.html artifact of this run.");
        }
        summarize("### " + title + "\n\nOpen the `visual-changes.html` artifact of this run to see them. If the change is "
            + "intended, approve it as described under \"Visual changes\" in `CONTRIBUTING.md`.\n\n| Screen | Change |\n| --- | --- |\n"
            + changes.stream().map(c -> "| " + c.name + " | " + c.what + " |\n").collect(Collectors.joining()));
        System.exit(1);
    }

    private static TreeSet<String> images(Path dir) throws IOException {
        try (var files = Files.list(dir)) {
            return files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".png")).collect(Collectors.toCollection(TreeSet::new));
        }
    }

    private static Change compare(String name, byte[] before, byte[] after) throws IOException {
        if (after == null) return new Change(name, "Not rendered", before, null, null);
        BufferedImage b = decode(name, after);
        if (before == null) return new Change(name, "No approved image yet", null, after, null);
        BufferedImage a = decode(name, before);
        int width = a.getWidth();
        int height = a.getHeight();
        if (width != b.getWidth() || height != b.getHeight()) {
            return new Change(name, "Size changed from " + width + "×" + height + " to " + b.getWidth() + "×" + b.getHeight(), before, after, null);
        }
        BufferedImage marked = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        long count = 0;
        int largest = 0;
        int left = width, top = height, right = 0, bottom = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = a.getRGB(x, y);
                int q = b.getRGB(x, y);
                if (p == q) {
                    // A faint copy of the screen, so the marked pixels can be placed.
                    int gray = 200 + ((p >> 16 & 255) + (p >> 8 & 255) + (p & 255)) * 55 / 765;
                    marked.setRGB(x, y, gray << 16 | gray << 8 | gray);
                    continue;
                }
                marked.setRGB(x, y, MARK);
                count++;
                for (int shift = 0; shift < 32; shift += 8) largest = Math.max(largest, Math.abs((p >> shift & 255) - (q >> shift & 255)));
                left = Math.min(left, x);
                top = Math.min(top, y);
                right = Math.max(right, x);
                bottom = Math.max(bottom, y);
            }
        }
        if (count == 0) return null;
        String what = String.format("%,d pixels (%.2f%%) changed, by up to %d of 255, between (%d, %d) and (%d, %d)",
            count, 100.0 * count / ((long) width * height), largest, left, top, right, bottom);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(marked, "png", png);
        return new Change(name, what, before, after, png.toByteArray());
    }

    private static BufferedImage decode(String name, byte[] data) throws IOException {
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(data));
        if (image == null) throw new IOException(name + " is not a readable image");
        return image;
    }

    private static void summarize(String markdown) throws IOException {
        String file = System.getenv("GITHUB_STEP_SUMMARY");
        if (file != null) Files.writeString(Path.of(file), markdown, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static String page(List<Change> changes, int total) {
        StringBuilder html = new StringBuilder("""
            <!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width">
            <title>Visual changes</title><style>
            body { font: 15px system-ui, sans-serif; margin: 24px; background: #f4f4f4; color: #111 }
            section { margin: 40px 0 } h2 { margin: 0; font-size: 18px } p { margin: 4px 0 12px }
            .row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px } figure { margin: 0 }
            figcaption { margin-bottom: 6px; font-weight: 600 } img { width: 100%; border: 1px solid #bbb; box-sizing: border-box }
            </style>
            """);
        html.append("<h1>").append(changes.size()).append(" of ").append(total).append(" screens do not match</h1>")
            .append("<p>Changed pixels are marked in magenta. Open an image in a new tab to see it at full size.</p>");
        for (Change change : changes) {
            html.append("<section><h2>").append(escape(change.name)).append("</h2><p>").append(escape(change.what)).append("</p><div class=\"row\">");
            figure(html, "Approved", change.approved);
            figure(html, "This change", change.rendered);
            figure(html, "Changed pixels", change.marked);
            html.append("</div></section>");
        }
        return html.append("</html>").toString();
    }

    private static void figure(StringBuilder html, String caption, byte[] png) {
        html.append("<figure><figcaption>").append(caption).append("</figcaption>");
        if (png == null) html.append("None");
        else html.append("<img alt=\"").append(caption).append("\" src=\"data:image/png;base64,").append(Base64.getEncoder().encodeToString(png)).append("\">");
        html.append("</figure>");
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
