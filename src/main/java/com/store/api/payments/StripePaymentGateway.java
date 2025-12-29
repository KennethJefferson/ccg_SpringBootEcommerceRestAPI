package com.store.api.payments;

import com.store.api.entities.Order;
import com.store.api.entities.OrderItem;
import com.store.api.entities.OrderStatus;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * StripePaymentGateway - Stripe implementation of PaymentGateway interface.
 *
 * Lesson 86 - Decoupling from Stripe:
 * "All the details about Stripe is encapsulated inside this new class."
 *
 * This class implements payment processing using Stripe Checkout.
 * Stripe Checkout is a pre-built, hosted payment page that handles:
 * - Payment form UI
 * - Card validation
 * - 3D Secure authentication
 * - PCI compliance
 *
 * Checkout Flow:
 * 1. Create a Stripe Checkout Session with order details
 * 2. Redirect customer to session.url
 * 3. Customer enters payment details on Stripe's hosted page
 * 4. Stripe processes payment and redirects to success/cancel URL
 * 5. Stripe sends webhook event for payment confirmation
 *
 * Webhook Events Handled (Lesson 89):
 * - payment_intent.succeeded: Payment successful
 * - payment_intent.payment_failed: Payment failed
 *
 * Lesson 103 - Registering the Webhook Endpoint with Stripe:
 * "The final step is registering our webhook endpoint with Stripe."
 *
 * IMPORTANT FIX (Lesson 103):
 * "This is where we made a mistake. With this implementation we are adding
 * the order ID in the metadata of the session. Because this is where we're
 * creating a session. But when parsing the webhook request we're extracting
 * the order ID from payment intent."
 *
 * "So to fix this we have to go back to the method for creating a checkout
 * session. We're going to replace this line with set payment intent data."
 *
 * Stripe Documentation:
 * - Checkout: https://stripe.com/docs/checkout
 * - Webhooks: https://stripe.com/docs/webhooks
 * - Testing: https://stripe.com/docs/testing
 *
 * Test Cards:
 * - Success: 4242 4242 4242 4242
 * - Decline: 4000 0000 0000 0002
 * - 3D Secure: 4000 0025 0000 3155
 */
@Service
public class StripePaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentGateway.class);

    /**
     * Stripe-Signature header name (lowercase due to Spring normalization).
     *
     * Lesson 90: "When we inject all the headers into a map inside our controller,
     * Spring automatically normalizes the header names to lowercase."
     */
    private static final String STRIPE_SIGNATURE_HEADER = "stripe-signature";

    private final StripeConfig stripeConfig;

    /**
     * Website URL for constructing success/cancel URLs.
     *
     * Lesson 84: "We don't want to hard code the URL of our website in our code
     * because this is going to be different in our development, staging and
     * production environments."
     */
    @Value("${website-url:http://localhost:8080}")
    private String websiteUrl;

    /**
     * Webhook secret key for verifying webhook signatures.
     *
     * Lesson 87: "The secret is not the secret we defined earlier. It's a
     * different secret specifically for webhooks."
     *
     * Lesson 90: "This is a setting related to Stripe. So it shouldn't be
     * in a controller or a service. It should be where we have all the
     * details for working with Stripe."
     *
     * Lesson 103: "This endpoint has a signing secret, so let's reveal it.
     * Now we're going to add this as an environment variable in our
     * production environment."
     */
    @Value("${stripe.webhook-secret:}")
    private String webhookSecretKey;

    public StripePaymentGateway(StripeConfig stripeConfig) {
        this.stripeConfig = stripeConfig;
    }

    /**
     * Create a Stripe Checkout Session for the order.
     *
     * Lesson 84 - Creating a Checkout Session:
     * "We're going to write a lot of code in this lesson, pay close attention."
     *
     * Lesson 103 - CRITICAL FIX:
     * "So to fix this we have to go back to the method for creating a checkout
     * session. We're going to replace this line with set payment intent data."
     *
     * Builds line items from order items and creates a hosted checkout session.
     * Each order item becomes a line item with name, price, and quantity.
     *
     * IMPORTANT: Order ID is added to PaymentIntent metadata (not session metadata)
     * so it can be extracted in webhook events.
     *
     * @param order The order to process
     * @return CheckoutSession with the Stripe checkout URL
     * @throws PaymentException if session creation fails
     */
    @Override
    public CheckoutSession createCheckoutSession(Order order) {
        if (!isAvailable()) {
            throw PaymentException.configurationError("Stripe is not configured");
        }

        try {
            // Build session create params using the builder pattern
            SessionCreateParams.Builder builder = SessionCreateParams.builder()
                    // Lesson 84: "Mode is for one of payments. We also have subscription."
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    // Success and cancel URLs
                    .setSuccessUrl(websiteUrl + "/checkout/success?order_id=" + order.getId())
                    .setCancelUrl(websiteUrl + "/checkout/cancel")
                    // Lesson 103 FIX: Add metadata to PaymentIntent, NOT session
                    // "We're going to replace this line with set payment intent data."
                    .setPaymentIntentData(createPaymentIntentData(order));

            // Add all order items as line items
            for (OrderItem item : order.getItems()) {
                SessionCreateParams.LineItem lineItem = createLineItem(item);
                builder.addLineItem(lineItem);
            }

            // Build params and create session
            SessionCreateParams sessionCreateParams = builder.build();
            Session session = Session.create(sessionCreateParams);

            log.info("Created Stripe checkout session {} for order {}", session.getId(), order.getId());

            return CheckoutSession.withPaymentIntent(
                    session.getId(),
                    session.getUrl(),
                    session.getPaymentIntent(),
                    order.getId(),
                    session.getExpiresAt()
            );

        } catch (StripeException e) {
            // Lesson 85: "Log this exception using a login service."
            log.error("Failed to create Stripe checkout session for order {}: {}",
                    order.getId(), e.getMessage());
            throw new PaymentException("Failed to create checkout session: " + e.getMessage(), e);
        }
    }

    /**
     * Create PaymentIntent data with order metadata.
     *
     * Lesson 103 - Critical Fix:
     * "Now here we should use a builder object. So we call session create params
     * dot payment intent data dot builder. Next we call put metadata provide
     * order ID and get the value from order dot get ID and convert it to a string.
     * And finally we build."
     *
     * "Now just like the other methods here we can extract this logic into a
     * separate method. So we go to refactor extract method and call this
     * create payment intent data. Or just payment intent. That's better."
     *
     * @param order The order being processed
     * @return PaymentIntentData with order_id in metadata
     */
    private SessionCreateParams.PaymentIntentData createPaymentIntentData(Order order) {
        return SessionCreateParams.PaymentIntentData.builder()
                .putMetadata("order_id", order.getId().toString())
                .build();
    }

    /**
     * Create a Stripe line item from an order item.
     *
     * Lesson 84 - Creating a Checkout Session:
     * "We should set price data dynamically... set the currency to US dollars...
     * then set unit amount."
     *
     * Lesson 85: "When passing this to Stripe, we should use the amount in the
     * smallest currency unit. So instead of passing this as US dollars, we
     * should pass it in cents, which means we should multiply this by 100."
     *
     * @param item The order item
     * @return Stripe LineItem
     */
    private SessionCreateParams.LineItem createLineItem(OrderItem item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity(Long.valueOf(item.getQuantity()))
                .setPriceData(createPriceData(item))
                .build();
    }

    /**
     * Create price data for a line item.
     *
     * Lesson 86 - Refactoring:
     * "Over these few lines, we are trying to create a price data object.
     * So we can select these lines and extract them into a method."
     *
     * @param item The order item
     * @return PriceData object
     */
    private SessionCreateParams.LineItem.PriceData createPriceData(OrderItem item) {
        // Lesson 85: Multiply by 100 to convert to cents
        BigDecimal amountInCents = item.getProductPrice()
                .multiply(BigDecimal.valueOf(100));

        return SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency(stripeConfig.getCurrency())
                .setUnitAmountDecimal(amountInCents)
                .setProductData(createProductData(item))
                .build();
    }

    /**
     * Create product data for price data.
     *
     * Lesson 86 - Refactoring:
     * "Over these few lines, we are trying to create a product data object.
     * So we can select these lines and extract them into a method."
     *
     * @param item The order item
     * @return ProductData object
     */
    private SessionCreateParams.LineItem.PriceData.ProductData createProductData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(item.getProductName())
                .build();
    }

    /**
     * Parse a webhook request and extract payment result.
     *
     * Lesson 90 - Refactoring the Webhook Logic:
     * "In this method, we have this try catch block at the top level. We get
     * the payload and headers from the request. We create an event, then,
     * check the type of the event."
     *
     * @param request WebhookRequest containing headers and payload
     * @return Optional containing PaymentResult if event is relevant
     * @throws PaymentException if signature verification fails
     */
    @Override
    public Optional<PaymentResult> parseWebhookRequest(WebhookRequest request) {
        try {
            // Extract payload and signature from request
            String payload = request.getPayload();
            String signature = request.getHeader(STRIPE_SIGNATURE_HEADER);

            // Lesson 87: "We call webhook, construct event method, and give it
            // three arguments: payload, signature, and a secret."
            Event event = Webhook.constructEvent(payload, signature, webhookSecretKey);

            // Print event type for debugging
            log.info("Processing Stripe webhook event: {}", event.getType());

            // Lesson 89-90: Handle different event types
            return switch (event.getType()) {
                case "payment_intent.succeeded" ->
                        Optional.of(new PaymentResult(extractOrderId(event), OrderStatus.PAID));
                case "payment_intent.payment_failed" ->
                        Optional.of(new PaymentResult(extractOrderId(event), OrderStatus.FAILED));
                default -> {
                    // Lesson 90: "If we get to this point, that means there is a
                    // different kind of event... we return optional.empty"
                    log.debug("Ignoring event type: {}", event.getType());
                    yield Optional.empty();
                }
            };

        } catch (SignatureVerificationException e) {
            // Lesson 90: "If we get to the catch clause, we have to throw a new
            // exception that is not tied to Stripe."
            log.error("Webhook signature verification failed: {}", e.getMessage());
            throw new PaymentException("Invalid signature", "WEBHOOK_VERIFICATION_FAILED");
        }
    }

    /**
     * Extract order ID from a Stripe event.
     *
     * Lesson 90 - Helper Method:
     * "What is the purpose of these lines? All these lines for deserializing
     * the event data, getting the metadata and accessing the order ID."
     *
     * Lesson 103: "When parsing the webhook request we're extracting the order
     * ID from payment intent." This is why we MUST add metadata to PaymentIntent
     * (not session) when creating the checkout session.
     *
     * @param event The Stripe event
     * @return The order ID from metadata
     * @throws PaymentException if deserialization fails
     */
    private Long extractOrderId(Event event) {
        // Lesson 90: Deserialize event data
        var stripeObject = event.getDataObjectDeserializer()
                .getObject()
                // Lesson 90: "Instead of returning null, we should throw an exception.
                // If you cannot deserialize this event, that means the version of
                // Stripe SDK is not compatible with the Stripe API."
                .orElseThrow(() -> new PaymentException(
                        "Could not deserialize Stripe event. Check SDK and API version.",
                        "DESERIALIZATION_ERROR"
                ));

        // Cast to PaymentIntent and get order ID from metadata
        // Lesson 103: This is where the fix matters - metadata MUST be on PaymentIntent
        PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
        String orderId = paymentIntent.getMetadata().get("order_id");

        if (orderId == null || orderId.isEmpty()) {
            log.error("No order_id found in PaymentIntent metadata");
            throw new PaymentException(
                    "Missing order_id in payment metadata",
                    "MISSING_ORDER_ID"
            );
        }

        return Long.valueOf(orderId);
    }

    /**
     * Get the gateway name.
     *
     * @return "Stripe"
     */
    @Override
    public String getGatewayName() {
        return "Stripe";
    }

    /**
     * Check if Stripe is available.
     *
     * @return true if Stripe API key is configured
     */
    @Override
    public boolean isAvailable() {
        return stripeConfig.isConfigured();
    }
}
