package com.bookstore.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.OutputStream;

@Component
public class PdfGeneratorUtil {

    public void generateBasicReport(OutputStream out, String title, String content) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph heading = new Paragraph(title, font);
        heading.setAlignment(Element.ALIGN_CENTER);
        document.add(heading);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(content));

        document.close();
    }
}
