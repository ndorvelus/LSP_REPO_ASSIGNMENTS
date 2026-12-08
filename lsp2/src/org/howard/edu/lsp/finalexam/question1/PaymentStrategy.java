package org.howard.edu.lsp.finalexam.question1;

/**
 * Strategy interface for processing a tuition payment.
 *
 * <p>Each payment method (Credit Card, PayPal, Bank Transfer, ...) implements this
 * interface in its own class, so {@link PaymentProcessor} can run any payment method
 * without knowing which one it is.</p>
 */
public interface PaymentStrategy {

    /**
     * Processes a payment of the given amount and returns a message describing it.
     *
     * @param amount the payment amount; no validation is applied, so zero and
     *               negative amounts are processed as given
     * @return a message describing the processed payment
     */
    String pay(double amount);
}
