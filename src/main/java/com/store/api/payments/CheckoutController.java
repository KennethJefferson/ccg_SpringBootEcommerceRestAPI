package com.store.api.payments;

import com.store.api.dtos.ErrorDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * CheckoutController - REST controller for checkout and Stripe webhook.
 *
 * Lesson 87 - Building a Webhook Endpoint:
 * "When the user wants to checkout, the client sends a post request to our
 * checkout endpoint."
 *
 * Lesson 90 - Refactoring the Webhook Logic:
 * "Our controller should only be responsible for handling HTTP requests.
 * All the details should go inside a service."
 *
 * Endpoints:
 * - POST /checkout: Initiate checkout for a cart
 * - POST /checkout/webhook: Handle Stripe webhook events
 * - GET /checkout/success: Success page after payment
 * - GET /checkout/cancel: Cancel page when payment cancelled
 *
 * Checkout Flow:
 * 1. Client POSTs to /checkout with cart ID
 * 2. Server creates order and Stripe checkout session
 * 3. Server returns checkout URL
 * 4. Client redirects user to Stripe checkout
 * 5. User completes (or cancels) payment
 * 6. Stripe redirects to success/cancel URL
 * 7. Stripe sends webhook to /checkout/webhook
 * 8. Server updates order status based on webhook
 *
 * Security:
 * - /checkout requires authentication (handled by SecurityConfig)
 * - /checkout/webhook is public but verifies Stripe signature
 * - Success/cancel pages are public (contain session ID for verification)
 */
@RestController
@RequestMapping("/checkout")
@Tag(name = "Checkout", description = "Payment and checkout operations")
public class CheckoutController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutController.class);

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    /**
     * Initiate checkout for a shopping cart.
     *
     * Creates an order from the cart and returns a Stripe checkout URL.
     * The client should redirect the user to this URL to complete payment.
     *
     * Request:
     * ```json
     * {
     *   "cartId": "uuid-string",
     *   "successUrl": "optional-override",
     *   "cancelUrl": "optional-override"
     * }
     * ```
     *
     * Response:
     * ```json
     * {
     *   "orderId": 123,
     *   "checkoutUrl": "https://checkout.stripe.com/...",
     *   "sessionId": "cs_...",
     *   "message": "Checkout session created successfully"
     * }
     * ```
     *
     * @param request The checkout request with cart ID
     * @return CheckoutResponse with payment URL
     */
    @PostMapping
    @Operation(
            summary = "Initiate checkout",
            description = "Create an order from the cart and get a Stripe checkout URL"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Checkout session created",
                    content = @Content(schema = @Schema(implementation = CheckoutResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Cart is empty or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cart not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Payment gateway error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))
            )
    })
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        log.info("Checkout request for cart: {}", request.cartId());
        return checkoutService.checkout(request);
    }

    /**
     * Handle Stripe webhook events.
     *
     * Lesson 87 - Building a Webhook Endpoint:
     * "This endpoint receives events from Stripe about payment status changes.
     * The signature is verified to ensure events are genuinely from Stripe."
     *
     * Lesson 90 - Refactoring:
     * "Instead of passing two parameters we can encapsulate these two parameters
     * inside an object... That's a better API design."
     *
     * "Instead of working with this signature, we can work with all the request
     * headers. So we change the type of this parameter to map of string to a
     * string. Now our controller knows absolutely nothing about Stripe."
     *
     * Important: This endpoint must:
     * - Be publicly accessible (no auth)
     * - Accept raw body (not parsed JSON)
     * - Return 200 quickly to avoid retries
     *
     * @param headers  All HTTP request headers
     * @param payload  Raw JSON payload from Stripe
     * @return 200 OK if processed, 400 if verification fails
     */
    @PostMapping("/webhook")
    @Operation(
            summary = "Handle Stripe webhook",
            description = "Receives and processes webhook events from Stripe"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Webhook processed"),
            @ApiResponse(responseCode = "400", description = "Invalid signature or payload")
    })
    public void handleWebhook(
            @RequestHeader Map<String, String> headers,
            @RequestBody String payload
    ) {
        log.debug("Received Stripe webhook");

        // Lesson 90: Encapsulate headers and payload into WebhookRequest
        WebhookRequest request = new WebhookRequest(headers, payload);

        // Delegate to service - controller knows nothing about Stripe
        checkoutService.handleWebhookEvent(request);
    }

    /**
     * Success page after payment.
     *
     * Users are redirected here after successful payment.
     * The session_id query parameter can be used to verify the payment.
     *
     * In a real application, this would render a success page or
     * redirect to a frontend success route.
     *
     * @param orderId The order ID (optional, for display)
     * @return Success message
     */
    @GetMapping("/success")
    @Operation(
            summary = "Payment success page",
            description = "Displayed after successful payment completion"
    )
    public ResponseEntity<String> checkoutSuccess(
            @RequestParam(value = "order_id", required = false) Long orderId
    ) {
        log.info("Checkout success callback, order: {}", orderId);

        // In production, verify the session and show order details
        // For now, just return a success message
        return ResponseEntity.ok("Payment successful! Thank you for your order.");
    }

    /**
     * Cancel page when payment cancelled.
     *
     * Users are redirected here if they cancel the payment process.
     * The cart should still have their items for retry.
     *
     * @return Cancel message
     */
    @GetMapping("/cancel")
    @Operation(
            summary = "Payment cancelled page",
            description = "Displayed when user cancels payment"
    )
    public ResponseEntity<String> checkoutCancel() {
        log.info("Checkout cancelled by user");

        return ResponseEntity.ok("Payment cancelled. Your cart items have been saved.");
    }

    /**
     * Check if payment processing is available.
     *
     * Useful for clients to check if they should show checkout option.
     *
     * @return 200 if available, 503 if not
     */
    @GetMapping("/status")
    @Operation(
            summary = "Check payment availability",
            description = "Check if the payment gateway is configured and available"
    )
    public ResponseEntity<Void> checkPaymentStatus() {
        if (checkoutService.isPaymentAvailable()) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    /**
     * Handle PaymentException.
     *
     * Lesson 86 - Exception Handler:
     * "Because the payment exception class extends the runtime exception, we
     * don't even need this try catch block here. We can handle this exception
     * using an exception handler."
     *
     * Returns appropriate error response for payment failures.
     */
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorDto> handlePaymentException(PaymentException e) {
        log.error("Payment error: {} - {}", e.getErrorCode(), e.getMessage());

        ErrorDto error = new ErrorDto(e.getMessage());

        // Map error codes to HTTP status
        HttpStatus status = switch (e.getErrorCode()) {
            case "CONFIGURATION_ERROR" -> HttpStatus.INTERNAL_SERVER_ERROR;
            case "GATEWAY_UNAVAILABLE" -> HttpStatus.SERVICE_UNAVAILABLE;
            case "WEBHOOK_VERIFICATION_FAILED" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return ResponseEntity.status(status).body(error);
    }
}
