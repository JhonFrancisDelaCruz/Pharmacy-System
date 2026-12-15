package util;

import dao.ReorderDAO.Suggestion;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Saves the reorder list as a Word (.docx), plain text (.txt) or Excel-friendly (.csv) file. */
public class ReorderExport {

    private ReorderExport() {
    }

    /** Picks the format from the file name ending (.docx, .txt or .csv). */
    // Saves or updates  using the supplied values.
    public static void save(Path file, List<Suggestion> items) throws IOException {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".docx")) {
            docx(file, items);
        } else if (name.endsWith(".csv")) {
            csv(file, items);
        } else {
            txt(file, items);
        }
    }

    // Performs by supplier as part of this class's responsibility.
    private static Map<String, List<Suggestion>> bySupplier(List<Suggestion> items) {
        Map<String, List<Suggestion>> map = new LinkedHashMap<>();
        for (Suggestion s : items) {
            map.computeIfAbsent(s.supplierName, k -> new java.util.ArrayList<>()).add(s);
        }
        return map;
    }

    // Performs total as part of this class's responsibility.
    private static BigDecimal total(List<Suggestion> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Suggestion s : items) {
            sum = sum.add(s.cost());
        }
        return sum.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // Performs money as part of this class's responsibility.
    private static String money(BigDecimal value) {
        return "₱" + value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // ---------- plain text ----------

    private static void txt(Path file, List<Suggestion> items) throws IOException {
        StringBuilder out = new StringBuilder();
        out.append("PharmaStock - Reorder list\n").append("Date: ").append(LocalDate.now()).append("\n");
        for (Map.Entry<String, List<Suggestion>> group : bySupplier(items).entrySet()) {
            out.append("\nSupplier: ").append(group.getKey()).append("\n");
            out.append(String.format("%-30s %8s %10s %12s %12s%n", "Medicine", "In stock", "Order qty", "Unit cost", "Cost"));
            out.append("-".repeat(76)).append("\n");
            for (Suggestion s : group.getValue()) {
                out.append(String.format("%-30s %8d %10d %12s %12s%n", cut(s.name, 30), s.stock, s.quantity,
                        money(s.unitCost), money(s.cost())));
            }
            out.append(String.format("%-62s %12s%n", "Supplier total", money(total(group.getValue()))));
        }
        out.append("\nGrand total: ").append(money(total(items))).append("\n");
        out.append("Costs are estimated at 70% of the selling price.\n");
        Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
    }

    // Performs cut as part of this class's responsibility.
    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }

    // ---------- csv ----------

    private static void csv(Path file, List<Suggestion> items) throws IOException {
        StringBuilder out = new StringBuilder("﻿"); // byte order mark so Excel reads the peso sign
        out.append("Supplier,Medicine,In stock,Sold per week,Missed requests,Order quantity,Unit cost,Cost,Reason\r\n");
        for (Suggestion s : items) {
            out.append(quote(s.supplierName)).append(',').append(quote(s.name)).append(',').append(s.stock).append(',')
                    .append(String.format("%.1f", s.perWeek)).append(',').append(s.missedAsks).append(',')
                    .append(s.quantity).append(',').append(s.unitCost.setScale(2, java.math.RoundingMode.HALF_UP))
                    .append(',').append(s.cost().setScale(2, java.math.RoundingMode.HALF_UP)).append(',')
                    .append(quote(s.reason)).append("\r\n");
        }
        Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
    }

    // Performs quote as part of this class's responsibility.
    private static String quote(String text) {
        String value = text == null ? "" : text;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ---------- word ----------

    private static void docx(Path file, List<Suggestion> items) throws IOException {
        StringBuilder body = new StringBuilder();
        body.append(paragraph("PharmaStock - Reorder list", true, 36));
        body.append(paragraph("Date: " + LocalDate.now(), false, 22));
        for (Map.Entry<String, List<Suggestion>> group : bySupplier(items).entrySet()) {
            body.append(paragraph("Supplier: " + group.getKey(), true, 26));
            body.append("<w:tbl><w:tblPr><w:tblW w:w=\"5000\" w:type=\"pct\"/><w:tblBorders>");
            for (String side : new String[]{"top", "left", "bottom", "right", "insideH", "insideV"}) {
                body.append("<w:").append(side).append(" w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"999999\"/>");
            }
            body.append("</w:tblBorders></w:tblPr>");
            body.append(row(true, "Medicine", "In stock", "Order qty", "Unit cost", "Cost"));
            for (Suggestion s : group.getValue()) {
                body.append(row(false, s.name, String.valueOf(s.stock), String.valueOf(s.quantity),
                        money(s.unitCost), money(s.cost())));
            }
            body.append(row(true, "Supplier total", "", "", "", money(total(group.getValue()))));
            body.append("</w:tbl>").append(paragraph("", false, 22));
        }
        body.append(paragraph("Grand total: " + money(total(items)), true, 26));
        body.append(paragraph("Costs are estimated at 70% of the selling price.", false, 20));

        String document = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>"
                + body + "<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/>"
                + "<w:pgMar w:top=\"1134\" w:right=\"1134\" w:bottom=\"1134\" w:left=\"1134\"/></w:sectPr>"
                + "</w:body></w:document>";
        String types = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>"
                + "</Types>";
        String rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>"
                + "</Relationships>";
        try (OutputStream raw = Files.newOutputStream(file); ZipOutputStream zip = new ZipOutputStream(raw)) {
            put(zip, "[Content_Types].xml", types);
            put(zip, "_rels/.rels", rels);
            put(zip, "word/document.xml", document);
        }
    }

    // Performs put as part of this class's responsibility.
    private static void put(ZipOutputStream zip, String name, String text) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(text.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    // Performs paragraph as part of this class's responsibility.
    private static String paragraph(String text, boolean bold, int halfPoints) {
        return "<w:p><w:r><w:rPr>" + (bold ? "<w:b/>" : "") + "<w:sz w:val=\"" + halfPoints + "\"/></w:rPr>"
                + "<w:t xml:space=\"preserve\">" + xml(text) + "</w:t></w:r></w:p>";
    }

    // Performs row as part of this class's responsibility.
    private static String row(boolean bold, String... cells) {
        StringBuilder row = new StringBuilder("<w:tr>");
        for (String cell : cells) {
            row.append("<w:tc><w:p><w:r><w:rPr>").append(bold ? "<w:b/>" : "").append("<w:sz w:val=\"20\"/></w:rPr>")
                    .append("<w:t xml:space=\"preserve\">").append(xml(cell)).append("</w:t></w:r></w:p></w:tc>");
        }
        return row.append("</w:tr>").toString();
    }

    // Performs xml as part of this class's responsibility.
    private static String xml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
