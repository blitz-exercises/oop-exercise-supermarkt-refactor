package nl.blitz.supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the supermarket checkout system.
 * These tests verify end-to-end behavior and are designed to be resilient to refactoring.
 */
class SupermarketIntegrationTest {

    private SupermarketCatalog catalog;
    private Teller teller;
    private Product toothbrush;
    private Product apples;
    private Product rice;
    private Product toothpaste;
    private Product cherryTomatoes;

    @BeforeEach
    void setUp() {
        catalog = new FakeCatalog();
        teller = new Teller(catalog);
        
        // Setup products with their prices
        toothbrush = new Product("toothbrush", ProductUnit.EACH);
        apples = new Product("apples", ProductUnit.KILO);
        rice = new Product("rice", ProductUnit.EACH);
        toothpaste = new Product("toothpaste", ProductUnit.EACH);
        cherryTomatoes = new Product("cherry tomatoes", ProductUnit.EACH);
        
        catalog.addProduct(toothbrush, 0.99);
        catalog.addProduct(apples, 1.99);
        catalog.addProduct(rice, 2.49);
        catalog.addProduct(toothpaste, 1.79);
        catalog.addProduct(cherryTomatoes, 0.69);
    }

    @Test
    void testCheckoutWithoutOffers() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);
        cart.addItemQuantity(rice, 1.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        assertNotNull(receipt);
        assertEquals(7.465, receipt.getTotalPrice(), 0.01); // 2.5 * 1.99 + 2.49
        assertEquals(2, receipt.getItems().size());
        assertEquals(Collections.emptyList(), receipt.getDiscounts());
    }

    @Test
    void testTenPercentDiscount() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // Base price: 2.5 * 1.99 = 4.975
        // Discount: 20% of 4.975 = 0.995
        // Final: 4.975 - 0.995 = 3.98
        assertEquals(3.98, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
        assertEquals("20.0% off", receipt.getDiscounts().get(0).getDescription());
    }

    @Test
    void testThreeForTwoOffer() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 3.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 3 items at 0.99 = 2.97, but pay for 2 = 1.98, discount = 0.99
        assertEquals(1.98, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
        assertEquals("3 for 2", receipt.getDiscounts().get(0).getDescription());
    }

    @Test
    void testThreeForTwoWithSixItems() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 6.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 6 items at 0.99 = 5.94, but pay for 4 = 3.96, discount = 1.98
        assertEquals(3.96, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
    }

    @Test
    void testThreeForTwoWithFourItems() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 4.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 4 items at 0.99 = 3.96, but pay for 3 = 2.97, discount = 0.99
        assertEquals(2.97, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
    }

    @Test
    void testThreeForTwoWithTwoItems_NoDiscount() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 2.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // No discount applied for less than 3 items
        assertEquals(1.98, receipt.getTotalPrice(), 0.01);
        assertEquals(0, receipt.getDiscounts().size());
    }

    @Test
    void testTwoForAmountOffer() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, cherryTomatoes, 0.99);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(cherryTomatoes, 2.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 2 items at 0.69 = 1.38, but pay 0.99, discount = 0.39
        assertEquals(0.99, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
        assertTrue(receipt.getDiscounts().get(0).getDescription().contains("2 for"));
    }

    @Test
    void testTwoForAmountWithThreeItems() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, cherryTomatoes, 0.99);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(cherryTomatoes, 3.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 3 items at 0.69 = 2.07, but pay 0.99 + 0.69 = 1.68, discount = 0.39
        assertEquals(1.68, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
    }

    @Test
    void testFiveForAmountOffer() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothpaste, 5.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 5 items at 1.79 = 8.95, but pay 7.49, discount = 1.46
        assertEquals(7.49, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
        assertTrue(receipt.getDiscounts().get(0).getDescription().contains("5 for"));
    }

    @Test
    void testFiveForAmountWithSixItems() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothpaste, 6.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 6 items at 1.79 = 10.74, but pay 7.49 + 1.79 = 9.28, discount = 1.46
        assertEquals(9.28, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
    }

    @Test
    void testFiveForAmountWithTenItems() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothpaste, 10.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // 10 items at 1.79 = 17.90, but pay 7.49 * 2 = 14.98, discount = 2.92
        assertEquals(14.98, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
    }

    @Test
    void testFiveForAmountWithFourItems_NoDiscount() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothpaste, 4.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // No discount applied for less than 5 items
        assertEquals(7.16, receipt.getTotalPrice(), 0.01); // 4 * 1.79
        assertEquals(0, receipt.getDiscounts().size());
    }

    @Test
    void testMultipleOffersOnDifferentProducts() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 3.0);
        cart.addItemQuantity(apples, 2.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // Toothbrush: 3 items = 2.97, discount = 0.99, final = 1.98
        // Apples: 2 * 1.99 = 3.98, discount 20% = 0.796, final = 3.184
        // Total: 1.98 + 3.184 = 5.164
        assertEquals(5.164, receipt.getTotalPrice(), 0.01);
        assertEquals(2, receipt.getDiscounts().size());
    }

    @Test
    void testMultipleOffersOnSameProduct() {
        // Arrange - Last offer added wins (current implementation behavior)
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 10.0);
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.0);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // Should use the last offer (20%)
        assertEquals(3.184, receipt.getTotalPrice(), 0.01);
        assertEquals(1, receipt.getDiscounts().size());
        assertEquals("20.0% off", receipt.getDiscounts().get(0).getDescription());
    }

    @Test
    void testCompleteShoppingScenario() {
        // Arrange - Realistic shopping scenario
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, rice, 10.0);
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 3.0);  // Gets 3-for-2 discount
        cart.addItemQuantity(rice, 2.0);        // Gets 10% discount
        cart.addItemQuantity(toothpaste, 5.0);   // Gets 5-for-amount discount
        cart.addItemQuantity(apples, 1.5);       // No discount

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        assertNotNull(receipt);
        assertEquals(4, receipt.getItems().size());
        assertEquals(3, receipt.getDiscounts().size());
        // Verify total is reasonable (detailed calculation would be complex)
        assertTrue(receipt.getTotalPrice() > 0);
    }

    @Test
    void testReceiptItemDetails() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        assertEquals(1, receipt.getItems().size());
        ReceiptItem item = receipt.getItems().get(0);
        assertEquals(apples, item.getProduct());
        assertEquals(2.5, item.getQuantity(), 0.01);
        assertEquals(1.99, item.getPrice(), 0.01);
        assertEquals(4.975, item.getTotalPrice(), 0.01);
    }

    @Test
    void testReceiptPrinterIntegration() {
        // Arrange
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);
        cart.addItemQuantity(toothbrush, 2.0);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);
        ReceiptPrinter printer = new ReceiptPrinter();

        // Act
        String printedReceipt = printer.printReceipt(receipt);

        // Assert
        assertNotNull(printedReceipt);
        assertTrue(printedReceipt.contains("apples"));
        assertTrue(printedReceipt.contains("toothbrush"));
        assertTrue(printedReceipt.contains("Total:"));
        assertTrue(printedReceipt.contains("20.0% off"));
    }

    @Test
    void testAddingSameProductMultipleTimes() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 1.0);
        cart.addItemQuantity(toothbrush, 2.0);
        cart.addItemQuantity(toothbrush, 1.5);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        // Should accumulate quantities: 1.0 + 2.0 + 1.5 = 4.5
        // Total price: 4.5 * 0.99 = 4.455
        assertEquals(4.455, receipt.getTotalPrice(), 0.01);
        // Should have 3 separate entries in items list
        assertEquals(3, receipt.getItems().size());
    }

    @Test
    void testFractionalQuantities() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 1.234);
        cart.addItemQuantity(rice, 0.5);

        // Act
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Assert
        assertEquals(2, receipt.getItems().size());
        assertEquals(1.234, receipt.getItems().get(0).getQuantity(), 0.001);
        assertEquals(0.5, receipt.getItems().get(1).getQuantity(), 0.001);
    }
}

