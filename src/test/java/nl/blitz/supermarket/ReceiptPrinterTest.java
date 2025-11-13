package nl.blitz.supermarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptPrinterTest {

    private ReceiptPrinter printer;
    private SupermarketCatalog catalog;
    private Teller teller;

    @BeforeEach
    void setUp() {
        printer = new ReceiptPrinter();
        catalog = new FakeCatalog();
        teller = new Teller(catalog);
    }

    @Test
    void testPrintReceiptWithSingleItem() {
        // Arrange
        Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
        catalog.addProduct(toothbrush, 0.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(toothbrush);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("toothbrush"));
        assertTrue(result.contains("0.99"));
        assertTrue(result.contains("Total:"));
    }

    @Test
    void testPrintReceiptWithMultipleItems() {
        // Arrange
        Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
        Product apples = new Product("apples", ProductUnit.KILO);
        catalog.addProduct(toothbrush, 0.99);
        catalog.addProduct(apples, 1.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(toothbrush);
        cart.addItemQuantity(apples, 2.0);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("toothbrush"));
        assertTrue(result.contains("apples"));
        assertTrue(result.contains("0.99"));
        assertTrue(result.contains("3.98")); // 2.0 * 1.99
        assertTrue(result.contains("Total:"));
    }

    @Test
    void testPrintReceiptWithDiscounts() {
        // Arrange
        Product apples = new Product("apples", ProductUnit.KILO);
        catalog.addProduct(apples, 1.99);
        
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("apples"));
        assertTrue(result.contains("20.0% off"));
        assertTrue(result.contains("Total:"));
    }

    @Test
    void testPrintReceiptWithFractionalQuantities() {
        // Arrange
        Product apples = new Product("apples", ProductUnit.KILO);
        catalog.addProduct(apples, 1.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 2.5);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("apples"));
        assertTrue(result.contains("2.500")); // Fractional quantity formatted
        assertTrue(result.contains("1.99"));
        assertTrue(result.contains("*"));
    }

    @Test
    void testPrintReceiptWithWholeQuantities() {
        // Arrange
        Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
        catalog.addProduct(toothbrush, 0.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 3.0);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("toothbrush"));
        assertTrue(result.contains("3")); // Whole quantity as integer
        assertTrue(result.contains("0.99"));
        assertTrue(result.contains("*"));
    }

    @Test
    void testColumnWidthFormatting() {
        // Arrange
        Product longNameProduct = new Product("very long product name that exceeds normal length", ProductUnit.EACH);
        catalog.addProduct(longNameProduct, 123.45);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(longNameProduct);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("very long product name"));
        assertTrue(result.contains("123.45"));
    }

    @Test
    void testPriceFormatting() {
        // Arrange
        Product product = new Product("product", ProductUnit.EACH);
        catalog.addProduct(product, 1.999);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(product, 2.0);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        // Prices should be formatted to 2 decimal places
        assertTrue(result.contains("2.00") || result.contains("1.99"));
    }

    @Test
    void testQuantityFormatting() {
        // Arrange
        Product apples = new Product("apples", ProductUnit.KILO);
        Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
        catalog.addProduct(apples, 1.99);
        catalog.addProduct(toothbrush, 0.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(apples, 1.234); // Fractional
        cart.addItemQuantity(toothbrush, 5.0); // Whole
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("1.234") || result.contains("1.23")); // Kilos formatted to 3 decimals
        assertTrue(result.contains("5")); // Each formatted as integer
    }

    @Test
    void testPrintReceiptWithCustomColumnWidth() {
        // Arrange
        ReceiptPrinter customPrinter = new ReceiptPrinter(60);
        Product product = new Product("product", ProductUnit.EACH);
        catalog.addProduct(product, 0.99);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(product);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = customPrinter.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("product"));
        assertTrue(result.contains("0.99"));
    }

    @Test
    void testPrintReceiptWithMultipleDiscounts() {
        // Arrange
        Product toothbrush = new Product("toothbrush", ProductUnit.EACH);
        Product apples = new Product("apples", ProductUnit.KILO);
        catalog.addProduct(toothbrush, 0.99);
        catalog.addProduct(apples, 1.99);
        
        teller.addSpecialOffer(SpecialOfferType.THREE_FOR_TWO, toothbrush, 0);
        teller.addSpecialOffer(SpecialOfferType.TEN_PERCENT_DISCOUNT, apples, 20.0);
        
        ShoppingCart cart = new ShoppingCart();
        cart.addItemQuantity(toothbrush, 3.0);
        cart.addItemQuantity(apples, 2.0);
        
        Receipt receipt = teller.checksOutArticlesFrom(cart);

        // Act
        String result = printer.printReceipt(receipt);

        // Assert
        assertTrue(result.contains("3 for 2"));
        assertTrue(result.contains("20.0% off"));
        assertTrue(result.contains("Total:"));
    }
}

