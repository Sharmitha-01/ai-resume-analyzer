package com.sharmitha.resumeanalyzer.util;

import com.sharmitha.resumeanalyzer.exception.InvalidFileException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public final class PDFUtil {

    private PDFUtil() {
    }

    /**
     * Extracts text from an uploaded PDF.
     *
     * @throws InvalidFileException if the file is missing, not a PDF, or has no readable text
     */
    public static String extractText(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException(label + " file is empty.");
        }
        String name = file.getOriginalFilename();
        if (name != null && !name.toLowerCase().endsWith(".pdf")) {
            throw new InvalidFileException(label + " must be a PDF file.");
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            String text = new PDFTextStripper().getText(document);
            if (text == null || text.isBlank()) {
                throw new InvalidFileException(
                        label + " PDF has no readable text (scanned images are not supported).");
            }
            return text;
        } catch (IOException e) {
            throw new InvalidFileException(label + " could not be read as a PDF.");
        }
    }

    public static String extractText(MultipartFile file) {
        return extractText(file, "Uploaded");
    }
}
