package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductDraft;
import org.junit.jupiter.api.Test;

class CartAndProductTest {

  @Test
  void adjustStockRejectsNegativeResult() {
    Product product = sampleProduct(2);
    assertThrows(InsufficientStockException.class, () -> product.adjustStock(-3));
  }

  @Test
  void cartMergesLinesAndEnforcesStock() {
    User customer = User.registerCustomer(Email.of("a@shop.com"), null, "hash-value");
    Product product = sampleProduct(5);
    Cart cart = new Cart(customer);
    cart.addProduct(product, 2);
    cart.addProduct(product, 1);
    assertEquals(3, cart.findItem(product.getId()).orElseThrow().getQuantity());
    assertEquals(Money.of("30.00"), cart.calculateTotal());
    assertThrows(InsufficientStockException.class, () -> cart.addProduct(product, 3));
    assertThrows(ValidationException.class, () -> cart.addProduct(product, 0));
    assertTrue(cart.isOwnedBy(customer.getId()));
  }

  private static Product sampleProduct(int stock) {
    Category category = new Category("Gadgets");
    return Product.create(ProductDraft.builder()
        .name("Gadget")
        .description("Nice")
        .price(Money.of("10.00"))
        .stockQuantity(stock)
        .category(category)
        .brand("Brand")
        .build());
  }
}
