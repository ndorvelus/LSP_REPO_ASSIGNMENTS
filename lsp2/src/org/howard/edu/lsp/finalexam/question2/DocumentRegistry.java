package org.howard.edu.lsp.finalexam.question2;

/**
 * Singleton that keeps the application-wide count of generated documents.
 *
 * <p>The constructor is private, so application code cannot create additional
 * registries; the single instance is obtained through {@link #getInstance()}.
 * The instance is created eagerly when the class is loaded, which is thread-safe
 * without extra locking.</p>
 */
public final class DocumentRegistry {

    /** The one and only registry instance. */
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();

    /** Number of documents generated so far by every generator in the application. */
    private int documentCount = 0;

    /** Private constructor prevents creation of other instances. */
    private DocumentRegistry() {
    }

    /**
     * Returns the single, shared registry instance.
     *
     * @return the application-wide {@code DocumentRegistry}
     */
    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Records that one document was generated successfully.
     */
    public synchronized void recordDocument() {
        documentCount++;
    }

    /**
     * Returns the number of documents generated across the whole application.
     *
     * @return the application-wide document count
     */
    public synchronized int getDocumentCount() {
        return documentCount;
    }
}
