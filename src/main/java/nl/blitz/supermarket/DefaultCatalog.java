package nl.blitz.supermarket;

import java.util.HashMap;
import java.util.Map;

public class DefaultCatalog implements SupermarketCatalog {
    private final Map<Product, Double> prices = new HashMap<>();

    @Override
    public void addProduct(Product product, double price) {
        prices.put(product, price);
    }


    @Override
    public double getUnitPrice(Product product) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUnitPrice'");
    }
}

