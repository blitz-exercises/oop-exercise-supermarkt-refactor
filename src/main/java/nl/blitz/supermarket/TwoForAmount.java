package nl.blitz.supermarket;

public class TwoForAmount extends Offer {
    private final double amount;

    public TwoForAmount(Product product, double amount) {
        super(product);
        this.amount = amount;
    }

    @Override
    public Discount apply(double quantity, double unitPrice) {
        int quantityAsInt = (int) quantity;
        if (quantityAsInt < 2) return null;

        int pairs = quantityAsInt / 2;
        int remainder = quantityAsInt % 2;

        double totalWithoutOffer = quantity * unitPrice;
        double totalWithOffer = pairs * amount + remainder * unitPrice;
        double discountAmount = totalWithoutOffer - totalWithOffer;

        return new Discount(product, "2 for " + amount, - discountAmount);
    }
}
