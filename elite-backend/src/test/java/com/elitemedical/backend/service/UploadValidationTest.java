package com.elitemedical.backend.service;

import com.elitemedical.backend.exception.FileStorageException;
import com.elitemedical.backend.service.storage.LocalFileStorageService;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionJavaScript;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;

class UploadValidationTest {
    @TempDir Path root;

    @Test
    void onlyStaticSheetsAreStoredAndTheirBytesArePreserved() throws Exception {
        var storage = new LocalFileStorageService(root.toString());
        try (var doc = new PDDocument()) {
            doc.addPage(new PDPage());
            var bytes = new ByteArrayOutputStream();
            doc.save(bytes);
            String url = storage.store(sheet(bytes.toByteArray()), "products/spec-sheets");
            assertArrayEquals(bytes.toByteArray(), Files.readAllBytes(root.resolve(url.substring(9))));
            doc.getDocumentCatalog().setOpenAction(new PDActionJavaScript("void(0)"));
            bytes.reset();
            doc.save(bytes);
            assertThrows(FileStorageException.class, () -> storage.store(sheet(bytes.toByteArray()), "products/spec-sheets"));
        }
        assertThrows(FileStorageException.class, () -> storage.store(sheet("%PDF-1.7".getBytes()), "products/spec-sheets"));
        var fake = new MockMultipartFile("image", "x.webp", "image/webp", "RIFF0000WEBPVP8 fake content".getBytes());
        assertThrows(FileStorageException.class, () -> storage.store(fake, "products/images"));
    }

    private MockMultipartFile sheet(byte[] bytes) {
        return new MockMultipartFile("sheet", "sheet.pdf", "application/pdf", bytes);
    }
}
