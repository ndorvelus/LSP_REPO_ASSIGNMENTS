package org.howard.edu.lsp.finalexam.question2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Factory Method document generators and the
 * Singleton {@link DocumentRegistry}.
 *
 * <p>The registry is shared by the whole JVM, so its count carries over between
 * tests. Tests that check the count therefore measure the change in the count
 * instead of assuming it starts at zero.</p>
 */
public class DocumentGeneratorTest {
    /** Verifies generating PDF produces the expected message. */
    @Test void testPDFGeneration() {
        DocumentGenerator generator = new PdfDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating PDF document", result);
    }
    /** Verifies generating Word produces the expected message. */
    @Test void testWordGeneration() {
        DocumentGenerator generator = new WordDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Word document", result);
    }
    /** Verifies generating Text produces the expected message. */
    @Test void testTextGeneration() {
        DocumentGenerator generator = new TextDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Text document", result);
    }
    /** Verifies repeated requests for the registry return the same object. */
    @Test void testSharedRegistryIdentity() {
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance();
        assertNotNull(registry1);
        assertSame(registry1, registry2);
    }
    /** Verifies three documents through different generators increment
     * the shared count by exactly three. Do not assume initial count zero. */
    @Test void testApplicationWideDocumentCount() {
        DocumentGenerator pdfGenerator = new PdfDocumentGenerator();
        DocumentGenerator wordGenerator = new WordDocumentGenerator();
        DocumentGenerator textGenerator = new TextDocumentGenerator();

        int initialCount = DocumentRegistry.getInstance().getDocumentCount();
        pdfGenerator.generate();
        wordGenerator.generate();
        textGenerator.generate();
        int finalCount = DocumentRegistry.getInstance().getDocumentCount();

        assertEquals(3, finalCount - initialCount);
        assertEquals(finalCount, pdfGenerator.getDocumentCount());
        assertEquals(finalCount, wordGenerator.getDocumentCount());
        assertEquals(finalCount, textGenerator.getDocumentCount());
    }
}
