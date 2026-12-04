package org.example.cli;

/**
 * Named English constants for every CLI user-facing text.
 */
public final class CliMessages {

  public static final String ERROR_PREFIX = "Error: ";
  public static final String INVALID_INTEGER = "Please enter a valid integer.";
  public static final String INVALID_DECIMAL = "Please enter a valid decimal number.";
  public static final String INVALID_CONFIRMATION = "Please answer y or n.";
  public static final String INVALID_MENU_CHOICE = "Invalid menu choice.";
  public static final String PRESS_ENTER = "Press Enter to continue...";
  public static final String APP_TITLE = "Online Shop";
  public static final String GOODBYE = "Goodbye.";
  public static final String GUEST_MENU = "Guest Menu";
  public static final String CUSTOMER_MENU = "Customer Menu";
  public static final String ADMIN_MENU = "Admin Menu";
  public static final String PROFILE_MENU = "Profile";
  public static final String CATALOG_MENU = "Catalog";
  public static final String CART_MENU = "Cart";
  public static final String ORDERS_MENU = "Orders";
  public static final String PROMPT_CHOICE = "Choice: ";
  public static final String PROMPT_EMAIL = "Email (optional if phone provided): ";
  public static final String PROMPT_PHONE = "Phone (optional if email provided): ";
  public static final String PROMPT_PASSWORD = "Password: ";
  public static final String PROMPT_IDENTIFIER = "Email or phone: ";
  public static final String PROMPT_NEW_PASSWORD = "New password: ";
  public static final String PROMPT_FULL_NAME = "Full name: ";
  public static final String PROMPT_PRODUCT_ID = "Product id: ";
  public static final String PROMPT_QUANTITY = "Quantity: ";
  public static final String PROMPT_ADDRESS_ID = "Address id: ";
  public static final String PROMPT_ORDER_ID = "Order id: ";
  public static final String PROMPT_CATEGORY_ID = "Category id: ";
  public static final String PROMPT_KEYWORD = "Search keyword: ";
  public static final String PROMPT_CARD_NUMBER = "Card number: ";
  public static final String PROMPT_EXPIRY = "Expiry (MM/YY): ";
  public static final String PROMPT_CVV = "CVV: ";
  public static final String PROMPT_RATING = "Rating (1-5): ";
  public static final String PROMPT_COMMENT = "Comment: ";
  public static final String PROMPT_STOCK_CHANGE = "Stock change (+/-): ";
  public static final String PROMPT_TOKEN = "Reset token: ";
  public static final String PROMPT_TITLE = "Title: ";
  public static final String PROMPT_RECIPIENT_NAME = "Recipient name: ";
  public static final String PROMPT_COUNTRY = "Country: ";
  public static final String PROMPT_CITY = "City: ";
  public static final String PROMPT_STREET = "Street: ";
  public static final String PROMPT_POSTAL_CODE = "Postal code: ";
  public static final String PROMPT_CATEGORY_ID_OPTIONAL = "Category id (blank=any): ";
  public static final String PROMPT_MIN_PRICE_OPTIONAL = "Min price (blank=any): ";
  public static final String PROMPT_MAX_PRICE_OPTIONAL = "Max price (blank=any): ";
  public static final String PROMPT_BRAND_OPTIONAL = "Brand (blank=any): ";
  public static final String PROMPT_MIN_RATING_OPTIONAL = "Min rating (blank=any): ";
  public static final String PROMPT_IN_STOCK_ONLY = "In stock only?";
  public static final String PROMPT_SORT = "Sort: ";
  public static final String PROMPT_NAME = "Name: ";
  public static final String PROMPT_DESCRIPTION = "Description: ";
  public static final String PROMPT_PRICE = "Price: ";
  public static final String PROMPT_STOCK = "Stock: ";
  public static final String PROMPT_BRAND = "Brand: ";
  public static final String PROMPT_IMAGE_URL = "Image URL (optional): ";
  public static final String REGISTER_SUCCESS = "Registration successful.";
  public static final String LOGIN_SUCCESS = "Login successful.";
  public static final String LOGOUT_SUCCESS = "Logged out.";
  public static final String RESET_TOKEN_ISSUED = "Password reset token: ";
  public static final String PASSWORD_RESET_SUCCESS = "Password updated.";
  public static final String PROFILE_UPDATED = "Profile updated.";
  public static final String ADDRESS_ADDED = "Address added. Id: ";
  public static final String ADDRESS_UPDATED = "Address updated.";
  public static final String ADDRESS_DELETED = "Address deleted.";
  public static final String ADDRESS_DEFAULT_SET = "Default address updated.";
  public static final String CART_UPDATED = "Cart updated.";
  public static final String ORDER_PLACED = "Order placed. Id: ";
  public static final String PAYMENT_SUCCESS = "Payment successful.";
  public static final String PAYMENT_FAILED = "Payment failed: ";
  public static final String REVIEW_ADDED = "Review submitted.";
  public static final String PRODUCT_CREATED = "Product created. Id: ";
  public static final String PRODUCT_UPDATED = "Product updated.";
  public static final String PRODUCT_DEACTIVATED = "Product deactivated.";
  public static final String STOCK_ADJUSTED = "Stock adjusted.";
  public static final String EMPTY_LIST = "(none)";
  public static final String LOGIN_REQUIRED = "Please log in first.";
  public static final String CHECKOUT_NEEDS_ADDRESS = "Add an address before checkout.";
  public static final String CART_EMPTY = "Cart is empty.";
  public static final String MENU_REGISTER = "1. Register";
  public static final String MENU_LOGIN = "2. Login";
  public static final String MENU_RECOVER_PASSWORD = "3. Recover password";
  public static final String MENU_BACK = "0. Back";
  public static final String MENU_AUTH = "1. Auth (register / login / recover)";
  public static final String MENU_BROWSE_CATALOG = "2. Browse catalog";
  public static final String MENU_EXIT = "0. Exit";
  public static final String MENU_CATALOG = "1. Catalog";
  public static final String MENU_CART = "2. Cart";
  public static final String MENU_ORDERS = "3. Orders";
  public static final String MENU_PROFILE = "4. Profile";
  public static final String MENU_LOGOUT = "5. Logout";
  public static final String MENU_ADMIN_TOOLS = "1. Admin tools";
  public static final String MENU_ADMIN_CATALOG = "2. Catalog";
  public static final String MENU_ADMIN_PROFILE = "3. Profile";
  public static final String MENU_ADMIN_LOGOUT = "4. Logout";
  public static final String MENU_VIEW_PROFILE = "1. View profile";
  public static final String MENU_EDIT_PROFILE = "2. Edit profile";
  public static final String MENU_ADD_ADDRESS = "3. Add address";
  public static final String MENU_EDIT_ADDRESS = "4. Edit address";
  public static final String MENU_DELETE_ADDRESS = "5. Delete address";
  public static final String MENU_SET_DEFAULT_ADDRESS = "6. Set default address";
  public static final String MENU_LIST_PRODUCTS = "1. List products";
  public static final String MENU_PRODUCT_DETAILS = "2. Product details";
  public static final String MENU_SEARCH = "3. Search";
  public static final String MENU_FILTER_SORT = "4. Filter and sort";
  public static final String MENU_BROWSE_CATEGORIES = "5. Browse categories";
  public static final String MENU_ADD_REVIEW = "6. Add review";
  public static final String MENU_ADD_PRODUCT = "1. Add product";
  public static final String MENU_CHANGE_QUANTITY = "2. Change quantity";
  public static final String MENU_REMOVE_PRODUCT = "3. Remove product";
  public static final String MENU_CLEAR_CART = "4. Clear cart";
  public static final String MENU_CHECKOUT = "1. Checkout";
  public static final String MENU_PAY_ORDER = "2. Pay order";
  public static final String MENU_LIST_ORDERS = "3. List orders";
  public static final String MENU_ORDER_DETAILS = "4. Order details";
  public static final String MENU_INVENTORY = "1. Inventory overview";
  public static final String MENU_ADJUST_STOCK = "2. Adjust stock";
  public static final String MENU_CREATE_PRODUCT = "3. Create product";
  public static final String MENU_EDIT_PRODUCT = "4. Edit product";
  public static final String MENU_DEACTIVATE_PRODUCT = "5. Deactivate product";
  public static final String MENU_MANAGE_ORDERS = "6. Manage orders";
  public static final String MENU_ALL_ORDERS = "1. All orders";
  public static final String MENU_PENDING_PAYMENT_ORDERS = "2. Pending payment";
  public static final String MENU_PAID_ORDERS = "3. Paid";
  public static final String SORT_OPTIONS_HINT =
      "1.CHEAPEST 2.MOST_EXPENSIVE 3.NEWEST 4.MOST_POPULAR 5.HIGHEST_RATED";
  public static final String YES = "y";
  public static final String NO = "n";

  public static final String HEADER_FORMAT = "=== %s ===";
  public static final String CONFIRM_PROMPT_FORMAT = "%s (%s/%s): ";
  public static final String PRODUCT_ROW_FORMAT = "%s | %s | %s | stock=%d | rating=%.1f";
  public static final String PRODUCT_DETAILS_FORMAT =
      "Id: %s%nName: %s%nBrand: %s%nCategory: %s%nPrice: %s%nStock: %d%nActive: %s%n"
          + "Rating: %.1f (%d)%nDescription: %s";
  public static final String CART_ITEM_FORMAT = "%s | %s x%d = %s%n";
  public static final String CART_TOTAL_FORMAT = "Total: %s";
  public static final String ORDER_HEADER_FORMAT = "Order %s | %s | total=%s%n";
  public static final String ORDER_LINE_FORMAT = "  - %s x%d @ %s%n";
  public static final String ORDER_SHIP_TO_FORMAT = "Ship to: %s, %s";
  public static final String PROFILE_FORMAT =
      "Id: %s%nName: %s%nEmail: %s%nPhone: %s%nRole: %s";
  public static final String ADDRESS_ROW_FORMAT = "%s | %s | %s | %s, %s | default=%s";
  public static final String REVIEW_FORMAT = "%s rated %d/5: %s";
  public static final String INVENTORY_ROW_FORMAT = "%s | %s | stock=%d | active=%s";
  public static final String ID_NAME_FORMAT = "%s | %s";
  public static final String ORDER_SUMMARY_FORMAT = "%s | %s | %s";
  public static final String INVENTORY_LOG_FORMAT = "%s | %d -> %d | %s";
  public static final String MISSING_VALUE = "-";

  private CliMessages() {
  }
}
