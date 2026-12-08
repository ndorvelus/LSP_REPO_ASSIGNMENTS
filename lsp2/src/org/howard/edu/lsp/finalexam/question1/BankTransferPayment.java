package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes a payment by bank transfer.
 */
public class BankTransferPayment implements PaymentStrategy {

    /**
     * Processes a bank transfer payment.
     *
     * @param amount the payment amount
     * @return a message in the form {@code "Bank Transfer payment: $<amount>"}
     */
    @Override
    public String pay(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
