package com.sk.talenthub.ai.service;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import com.sk.talenthub.common.exception.BusinessException;

@Component
public class PdfTextExtractor {

    public String extractText(byte[] pdfBytes) {
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new BusinessException("PDF file is empty");
        }
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                throw new BusinessException("Could not extract readable text from PDF resume");
            }
            return text.trim();
        } catch (IOException e) {
            throw new BusinessException("Failed to read PDF resume: " + e.getMessage());
        }
    }
}
