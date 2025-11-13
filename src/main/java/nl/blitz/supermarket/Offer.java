package nl.blitz.supermarket;

public abstract class Offer {

    protected final Product product;

    public Offer(Product product)  {
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }

    public abstract Discount apply(double quantity, double unitPrice);
}