
package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private List<OrderDetail> orderDetails;
    private double discount;
    private Tax tax;
    private Packaging packaging;

    public Order() {
        this.orderDetails = new ArrayList<>();
        this.discount = 0.0;
    }
    public double applyDiscount() {
    return discount;
    }   

    public void addOrderDetail(OrderDetail orderDetail) {
        if (orderDetail == null) {
            throw new IllegalArgumentException(
                    "El order detail cannot be null."
            );
        }

        orderDetails.add(orderDetail);
    }

    public boolean removeOrderDetail(OrderDetail orderDetail) {
        return orderDetails.remove(orderDetail);
    }

    public void clearOrderDetails() {
        orderDetails.clear();
        discount = 0.0;
    }

    public boolean isEmpty() {
        return orderDetails.isEmpty();
    }

    public double calculateOrderSubtotal() {
        double subtotal = 0.0;

        for (OrderDetail detail : orderDetails) {
            subtotal += detail.calculateTotal();
        }

        return subtotal;
    }

    public double calculateDiscount() {
        return discount;
    }

    public double calculateSubtotalAfterDiscount() {
        return Math.max(0.0, calculateOrderSubtotal() - discount);
    }

    public double addTaxTotal() {
        if (tax == null) {
            return 0.0;
        }

        return tax.calculateTax(calculateSubtotalAfterDiscount());
    }

    public double addPackagingTotalCost() {
        if (packaging == null) {
            return 0.0;
        }

        return packaging.calculateAdditionalPackagingCost();
    }

    public double calculateOrderTotal() {
        return calculateSubtotalAfterDiscount()
                + addTaxTotal()
                + addPackagingTotalCost();
    }

    public int calculateTotalItemsSold() {
        int totalItems = 0;

        for (OrderDetail detail : orderDetails) {
            totalItems += detail.getQuantity();
        }

        return totalItems;
    }

    public List<OrderDetail> getOrderDetails() {
        return Collections.unmodifiableList(orderDetails);
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        if (!Double.isFinite(discount)
                || discount < 0
                || discount > calculateOrderSubtotal()) {
            throw new IllegalArgumentException(
                    "Discount must be valid and cannot exceed the subtotal."
            );
        }

        this.discount = discount;
    }

    public Tax getTax() {
        return tax;
    }

    public void setTax(Tax tax) {
        this.tax = tax;
    }

    public Packaging getPackaging() {
        return packaging;
    }

    public void setPackaging(Packaging packaging) {
        this.packaging = packaging;
    }

}
