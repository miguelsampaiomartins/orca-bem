package br.com.bolsoclaro;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Cria um relatório financeiro PDF local usando somente recursos do JDK. */
public final class FinancialReportPdf {
    private static final Charset PDF_TEXT = Charset.forName("windows-1252");
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 44;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FinancialReportPdf() { }

    public record Section(String title, List<String> lines) {
        public Section {
            title = Objects.requireNonNull(title, "title");
            lines = List.copyOf(lines == null ? List.of() : lines);
        }
    }

    public static void write(Path destination, String profileName, String subtitle, List<Section> sections) throws IOException {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(sections, "sections");
        String profile = profileName == null || profileName.isBlank() ? "Perfil" : profileName.strip();
        List<StringBuilder> pages = new ArrayList<>();
        Page page = new Page(pages, profile, subtitle == null ? "" : subtitle);
        for (Section section : sections) page.addSection(Objects.requireNonNull(section));
        page.finish();

        Path absolute = destination.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.write(absolute, pdfBytes(pages));
    }

    private static byte[] pdfBytes(List<StringBuilder> pages) throws IOException {
        List<byte[]> objects = new ArrayList<>();
        objects.add(new byte[0]);
        objects.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) kids.append(5 + i * 2).append(" 0 R ");
        objects.add(ascii("<< /Type /Pages /Kids [" + kids + "] /Count " + pages.size() + " >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));

        int totalPages = pages.size();
        for (int i = 0; i < totalPages; i++) {
            int pageObject = 5 + i * 2;
            int contentObject = pageObject + 1;
            String footer = "Página " + (i + 1) + " de " + totalPages;
            StringBuilder content = new StringBuilder(pages.get(i));
            drawText(content, 45, 25, 8, false, "Relatorio local - " + LocalDate.now().format(DATE));
            drawText(content, 515, 25, 8, true, footer);
            byte[] stream = content.toString().getBytes(StandardCharsets.ISO_8859_1);
            objects.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObject + " 0 R >>"));
            ByteArrayOutputStream streamObject = new ByteArrayOutputStream();
            streamObject.write(ascii("<< /Length " + stream.length + " >>\nstream\n"));
            streamObject.write(stream);
            streamObject.write(ascii("\nendstream"));
            objects.add(streamObject.toByteArray());
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.write(ascii("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n"));
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int i = 1; i < objects.size(); i++) {
            offsets.add(output.size());
            output.write(ascii(i + " 0 obj\n"));
            output.write(objects.get(i));
            output.write(ascii("\nendobj\n"));
        }
        int xrefOffset = output.size();
        output.write(ascii("xref\n0 " + objects.size() + "\n"));
        output.write(ascii("0000000000 65535 f \n"));
        for (int i = 1; i < offsets.size(); i++) output.write(ascii(String.format(java.util.Locale.ROOT, "%010d 00000 n \n", offsets.get(i))));
        output.write(ascii("trailer\n<< /Size " + objects.size() + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n"));
        return output.toByteArray();
    }

    private static byte[] ascii(String text) { return text.getBytes(StandardCharsets.ISO_8859_1); }

    private static void drawText(StringBuilder content, double x, double y, double size, boolean bold, String text) {
        byte[] bytes = safeText(text).getBytes(PDF_TEXT);
        StringBuilder literal = new StringBuilder();
        for (byte value : bytes) {
            int ch = value & 0xff;
            if (ch == '(' || ch == ')' || ch == '\\') literal.append('\\');
            if (ch < 32 || ch == 127) literal.append(' ');
            else literal.append((char) ch);
        }
        content.append("BT /").append(bold ? "F2" : "F1").append(' ').append(size).append(" Tf ")
                .append(format(x)).append(' ').append(format(y)).append(" Td (").append(literal).append(") Tj ET\n");
    }

    private static String safeText(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\n' || ch == '\r' || ch == '\t') result.append(' ');
            else if (PDF_TEXT.newEncoder().canEncode(ch)) result.append(ch);
            else result.append('?');
        }
        return result.toString();
    }

    private static String format(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    private static final class Page {
        private final List<StringBuilder> pages;
        private final String profile;
        private final String subtitle;
        private StringBuilder content;
        private int pageNumber;
        private double y;

        private Page(List<StringBuilder> pages, String profile, String subtitle) {
            this.pages = pages;
            this.profile = profile;
            this.subtitle = subtitle;
            newPage();
        }

        private void newPage() {
            content = new StringBuilder();
            pages.add(content);
            pageNumber++;
            content.append("0.035 0.13 0.115 rg 0 746 595 96 re f\n");
            content.append("0.22 0.76 0.56 rg 0 742 595 4 re f\n");
            content.append("1 1 1 rg\n");
            if (pageNumber == 1) {
                drawText(content, MARGIN, 804, 21, true, "OrçaBem | Relatório financeiro geral");
                drawText(content, MARGIN, 781, 11, false, "Perfil: " + profile);
                drawText(content, MARGIN, 762, 9, false, subtitle);
            } else {
                drawText(content, MARGIN, 802, 13, true, "OrçaBem | Relatório financeiro geral");
                drawText(content, MARGIN, 780, 10, false, "Perfil: " + profile);
            }
            content.append("0.12 0.17 0.15 rg\n");
            y = 718;
        }

        private void addSection(Section section) {
            ensureSpace(42);
            content.append("0.18 0.70 0.50 rg ").append(MARGIN).append(' ').append(format(y - 3)).append(" 3 16 re f\n");
            drawText(content, MARGIN + 11, y, 12, true, section.title());
            content.append("0.12 0.17 0.15 rg\n");
            y -= 21;
            for (String raw : section.lines()) {
                if (raw == null || raw.isBlank()) { y -= 5; continue; }
                for (String line : wrap(raw, 106)) {
                    ensureSpace(14);
                    drawText(content, MARGIN + 9, y, 9, false, line);
                    y -= 13;
                }
            }
            y -= 8;
        }

        private void ensureSpace(double needed) {
            if (y - needed < 48) newPage();
        }

        private void finish() { }
    }

    private static List<String> wrap(String text, int maxCharacters) {
        String clean = text.replace('\n', ' ').replace('\r', ' ').strip();
        if (clean.isEmpty()) return List.of("");
        List<String> lines = new ArrayList<>();
        while (clean.length() > maxCharacters) {
            int split = clean.lastIndexOf(' ', maxCharacters);
            if (split < maxCharacters / 2) split = maxCharacters;
            lines.add(clean.substring(0, split).strip());
            clean = clean.substring(split).strip();
        }
        if (!clean.isEmpty()) lines.add(clean);
        return lines;
    }
}
