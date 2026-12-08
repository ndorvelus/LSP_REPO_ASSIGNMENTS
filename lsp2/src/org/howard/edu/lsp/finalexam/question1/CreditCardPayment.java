package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes a payment by credit card.
 */
public class CreditCardPayment implements PaymentStrategy {

    /**
     * Processes a credit card payment.
     *
     * @param amount the payment amount
     * @return a message in the form {@code "Credit Card payment: $<amount>"}
     */
    @Override
    public String pay(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
