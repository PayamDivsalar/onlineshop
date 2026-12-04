package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.exception.InvalidOperationException;
import org.example.model.exception.PaymentAmountMismatchException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.ProductDraft;
import org.example.model.valueobject.Rating;
import org.example.model.valueobject.ReviewContent;
import org.example.model.valueobject.ShippingAddress;
import org.junit.jupiter.api.Test;

class OrderPaymentReviewTest {

  @Test
  void placeAndPayOrderWithMatchingAmount() {
    User customer = User.registerCustomer(Email.of("buyer@shop.com"), null, "hash-value");
    customer.updateProfile("Alice Buyer", Email.of("buyer@shop.com"), null);
    Product product = sampleProduct(5);
    Cart cart = new Cart(customer);
    cart.addProduct(product, 2);
    Address address = Address.builder()
        .title("Home")
        .recipientName("Alice")
        .phone(PhoneNumber.of("09121234567"))
        .country("IR")
        .city("Tehran")
        .street("Street 1")
        .postalCode("12345")
        .build();
    ShippingAddress shipping = address.toShippingAddress();
    Order order = Order.place(customer, cart, shipping);
    assertTrue(order.isPendingPayment());
    Payment payment = Payment.start(order);
    payment.markSuccessful("REF-1");
    order.markAsPaid(order.getTotalAmount());
    assertTrue(order.isPaid());
    assertTrue(payment.isSuccessful());
  }

  @Test
  void rejectsEmptyCartAndAmountMismatch() {
    User customer = User.registerCustomer(Email.of("buyer2@shop.com"), null, "hash-value");
    Cart empty = new Cart(customer);
    Address address = Address.builder()
        .title("Home")
        .recipientName("Alice")
        .phone(PhoneNumber.of("09121234567"))
        .country("IR")
        .city("Tehran")
        .street("Street 1")
        .postalCode("12345")
        .build();
    assertThrows(
        ValidationException.class,
        () -> Order.place(customer, empty, address.toShippingAddress()));

    Product product = sampleProduct(3);
    Cart cart = new Cart(customer);
    cart.addProduct(product, 1);
    Order order = Order.place(customer, cart, address.toShippingAddress());
    assertThrows(
        PaymentAmountMismatchException.class,
        () -> order.markAsPaid(Money.of("1.00")));
  }

  @Test
  void paymentTransitionsAndReviewDisplayName() {
    User customer = User.registerCustomer(Email.of("buyer3@shop.com"), null, "hash-value");
    customer.updateProfile("Bob Smith", Email.of("buyer3@shop.com"), null);
    Product product = sampleProduct(2);
    Cart cart = new Cart(customer);
    cart.addProduct(product, 1);
    Address address = Address.builder()
        .title("Home")
        .recipientName("Bob")
        .phone(PhoneNumber.of("+989121234567"))
        .country("IR")
        .city("Tehran")
        .street("Street 2")
        .postalCode("54321")
        .build();
    Order order = Order.place(customer, cart, address.toShippingAddress());
    Payment payment = Payment.start(order);
    payment.markFailed("declined");
    assertTrue(payment.isFailed());
    assertThrows(InvalidOperationException.class, () -> payment.markSuccessful("x"));

    Review review = Review.create(
        product,
        customer,
        ReviewContent.of(Rating.of(5), "Great product"));
    assertEquals("Bob", review.getAuthorDisplayName());
  }

  private static Product sampleProduct(int stock) {
    return Product.create(ProductDraft.builder()
        .name("Item")
        .description("Desc")
        .price(Money.of("15.00"))
        .stockQuantity(stock)
        .category(new Category("Cat"))
        .brand("Brand")
        .build());
  }
}
