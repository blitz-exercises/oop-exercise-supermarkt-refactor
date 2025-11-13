package nl.blitz.supermarket;

public class TenPercentDiscount extends Offer {

    private final double percent = 0.1 ;

    public TenPercentDiscount(Product product) {
        super(product);
    }
    @Override
    public Discount apply(double quantity, double unitPrice) {
        double discountAmount = quantity * unitPrice * percent / 100.0;
        return new Discount(product, percent + "% off", - discountAmount);

    }
    
}
