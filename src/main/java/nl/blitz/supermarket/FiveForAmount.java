package nl.blitz.supermarket;

public class FiveForAmount extends Offer {
    private final double amount;

    public FiveForAmount(Product product, double amount) {
        super(product);
        this.amount = amount;
    }

    @Override
    public Discount apply(double quantity, double unitPrice) {
        int quantityAsInt = (int) quantity;
        if (quantityAsInt < 5) return null;

        int fives = quantityAsInt / 5;
        int remainder = quantityAsInt % 5;

        double totalWithoutOffer = quantity * unitPrice;
        double totalWithOffer = fives * amount + remainder * unitPrice;
        double discountAmount = totalWithoutOffer - totalWithOffer;

        return new Discount(product, "5 for " + amount, - discountAmount);
    }
}
