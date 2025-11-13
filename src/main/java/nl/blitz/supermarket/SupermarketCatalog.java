package nl.blitz.supermarket;

public interface SupermarketCatalog {

    // - **SupermarketCatalog**: Interface for product pricing information

    void addProduct(Product product, double price);

    double getUnitPrice(Product product);
}

