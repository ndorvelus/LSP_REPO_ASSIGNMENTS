package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Context class of the Strategy pattern: processes tuition payments by delegating
 * to the currently selected {@link PaymentStrategy}.
 *
 * <p>The payment method can be changed at any time with {@link #setPaymentType(String)}
 * (or {@link #setPaymentStrategy(PaymentStrategy)}) on the same instance.
 * {@link #processPayment(double)} contains no payment-type conditionals; it simply
 * asks the selected strategy to do the work.</p>
 */
public class PaymentProcessor {

    /** Message used when an unknown payment type is requested. */
    private static final String UNSUPPORTED_TYPE_MESSAGE = "Unsupported payment type";

    /** Maps an upper-case payment type name to the strategy that handles it. */
    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    /** The currently selected strategy, or {@code null} if none has been selected yet. */
    private PaymentStrategy currentStrategy;

    /**
     * Creates a payment processor that supports the "CREDIT", "PAYPAL", and "BANK"
     * payment types. No payment type is selected until {@link #setPaymentType(String)}
     * is called.
     */
    public PaymentProcessor() {
        strategies.put("CREDIT", new CreditCardPayment());
        strategies.put("PAYPAL", new PayPalPayment());
        strategies.put("BANK", new BankTransferPayment());
    }

    /**
     * Adds (or replaces) a named payment type, so new payment methods can be supported
     * without changing any existing strategy or {@link #processPayment(double)}.
     *
     * @param paymentType the case-insensitive name of the payment type
     * @param strategy    the strategy that processes payments of this type
     * @throws IllegalArgumentException if either argument is {@code null}
     */
    public void registerPaymentType(String paymentType, PaymentStrategy strategy) {
        if (paymentType == null || strategy == null) {
            throw new IllegalArgumentException("Payment type and strategy must not be null");
        }
        strategies.put(paymentType.toUpperCase(Locale.ROOT), strategy);
    }

    /**
     * Selects the payment method by name. Names are case-insensitive.
     *
     * @param paymentType "CREDIT", "PAYPAL", "BANK", or any other registered type name
     * @throws IllegalArgumentException with the message "Unsupported payment type" if the
     *                                  name is {@code null} or not registered; the
     *                                  previously selected payment type is kept
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy strategy = (paymentType == null)
                ? null
                : strategies.get(paymentType.toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new IllegalArgumentException(UNSUPPORTED_TYPE_MESSAGE);
        }
        currentStrategy = strategy;
    }

    /**
     * Selects a payment strategy object directly, without looking it up by name.
     *
     * @param strategy the strategy to use for subsequent payments
     * @throws IllegalArgumentException if {@code strategy} is {@code null}
     */
    public void setPaymentStrategy(PaymentStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Payment strategy must not be null");
        }
        currentStrategy = strategy;
    }

    /**
     * Processes a payment using the currently selected payment method.
     *
     * @param amount the payment amount; zero and negative amounts are not validated
     * @return the message produced by the selected payment method
     * @throws IllegalStateException if no payment type has been selected yet
     */
    public String processPayment(double amount) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No payment type has been selected");
        }
        return currentStrategy.pay(amount);
    }
}
