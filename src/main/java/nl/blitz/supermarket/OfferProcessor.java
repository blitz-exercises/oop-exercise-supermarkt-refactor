package nl.blitz.supermarket;

import java.util.Collections;
import java.util.Map;

public class OfferProcessor {


    Map<Product, Double> productQuantities(ShoppingCart shoppingCart) {
        return Collections.unmodifiableMap(shoppingCart.getProductQuantities());
    }

    void handleOffers(Receipt receipt, Map<Product, Offer> offers, SupermarketCatalog catalog, ShoppingCart shoppingCart) {
         for (Product p: productQuantities(shoppingCart).keySet()) {
            double quantity = productQuantities(shoppingCart).get(p);
            if (offers.containsKey(p)) {
                Offer offer = offers.get(p);
                double unitPrice = catalog.getUnitPrice(p);
                int quantityAsInt = (int) quantity;
                Discount discount = null;
                int x = 1;

                }
                if (discount != null)
                    receipt.addDiscount(discount);
            }
        }
    
}
