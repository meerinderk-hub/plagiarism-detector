package com.plagiarism.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;

/** Extracts selectable text from TXT, PDF and DOCX on the Java server. No remote services. */
public final class DocumentTextExtractor {
    public static final int MAX_FILE_BYTES = 5 * 1024 * 1024;
    private DocumentTextExtractor() { }

    public static String extract(String name, byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) throw new IOException("The file is empty.");
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("Files must be 5 MB or smaller.");
        String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".txt")) return new String(bytes, StandardCharsets.UTF_8);
        if (lower.endsWith(".pdf")) {
            // PDFBox 3 reads PDFs locally; scanned/image-only PDFs require OCR (not supported).
            try (PDDocument pdf = Loader.loadPDF(bytes)) {
                return new PDFTextStripper().getText(pdf);
            }
        }
        if (lower.endsWith(".docx")) {
            try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes));
                 XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                return extractor.getText();
            }
        }
        throw new IOException("Unsupported file. Upload .txt, .pdf or .docx only.");
    }
}
