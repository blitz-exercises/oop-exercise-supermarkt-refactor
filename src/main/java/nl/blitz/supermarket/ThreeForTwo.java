package nl.blitz.supermarket;

public class ThreeForTwo extends Offer {

    public ThreeForTwo(Product product) {
        super(product);
    }

    @Override
    public Discount apply(double quantity, double unitPrice) {
        if (product.getUnit() != ProductUnit.EACH) {
            return null;
        }

        int quantityAsInt = (int) quantity;

        if (quantityAsInt < 3) {
            return null;
        }

        int trios = quantityAsInt / 3;
        int remainder = quantityAsInt % 3;

        double totalWithoutOffer = quantity * unitPrice;
        double totalWithOffer = trios * 2 * unitPrice + remainder * unitPrice;
        double discountAmount = totalWithoutOffer - totalWithOffer;

        return new Discount(product, "3 for 2", - discountAmount);
    }
}
