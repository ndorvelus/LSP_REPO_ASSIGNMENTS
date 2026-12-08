package org.howard.edu.lsp.finalexam.question2;

/**
 * Product interface of the Factory Method pattern: a document that can be generated.
 *
 * <p>No real file is produced; generation is represented by a message string.</p>
 */
public interface Document {

    /**
     * Generates this document.
     *
     * @return a message describing the generated document
     */
    String generate();
}
