package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.AppContext;
import org.example.DataSeeder;
import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.request.AddressRequest;
import org.example.service.request.CardDetails;
import org.example.service.request.ProfileUpdateRequest;
import org.example.service.request.ReviewRequest;
import org.junit.jupiter.api.Test;

/**
 * End-to-end smoke covering register through review.
 */
class CheckoutSmokeTest {

  @Test
  void fullCustomerJourney() {
    AppContext context = AppContext.create();
    new DataSeeder().seed(context);

    User user = context.getUserService()
        .registerCustomer("journey@shop.com", "09123334455", "Password1");
    context.getUserService().updateProfile(
        user,
        new ProfileUpdateRequest("Jane Doe", "journey@shop.com", "09123334455"));
    context.getAuthService().login("journey@shop.com", "Password1");

    Product product = context.getProductService().listActiveProducts().get(0);
    context.getProductSearchService().searchProducts("Wireless", null, null);
    context.getCartService().addToCart(user, product.getId(), 1);

    Address address = context.getAddressService().addAddress(
        user,
        new AddressRequest(
            "Home",
            "Jane Doe",
            "09123334455",
            "Iran",
            "Tehran",
            "Enghelab",
            "1111122222"));

    Order order = context.getOrderService().placeOrder(user, address.getId());
    Payment ok = context.getPaymentService().payOrder(
        user,
        order.getId(),
        new CardDetails("4242424242424242", "01/30", "999"));
    assertTrue(ok.isSuccessful());
    assertTrue(order.isPaid());

    context.getReviewService().addReview(
        user,
        product.getId(),
        new ReviewRequest(5, "Excellent headphones"));
    assertEquals(1, context.getReviewService().getReviewsOf(product.getId()).size());
    assertEquals(
        "Jane",
        context.getReviewService().getReviewsOf(product.getId()).get(0).getAuthorDisplayName());
  }
}
