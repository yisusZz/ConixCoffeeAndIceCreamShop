
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import java.util.List;

public class OrderService {

    public Order createOrder(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        Order order = new Order();
        customer.placeOrder(order);

        return order;
    }

    public void addProduct(Order order, OrderDetail detail) {
        validateOrder(order);
        order.addOrderDetail(detail);
    }

    public boolean removeProduct(Order order, OrderDetail detail) {
        validateOrder(order);
        return order.removeOrderDetail(detail);
    }

    public void applyDiscount(Order order, double discount) {
        validateOrder(order);
        order.setDiscount(discount);
    }

    public void configureTax(Order order, double taxRate) {
        validateOrder(order);
        order.setTax(new Tax(taxRate));
    }

    public void configurePackaging(
            Order order,
            String packagingType,
            double unitCost,
            int quantity) {

        validateOrder(order);

        order.setPackaging(
                new Packaging(packagingType, unitCost, quantity)
        );
    }

    public double calculateSubtotal(Order order) {
        validateOrder(order);
        return order.calculateOrderSubtotal();
    }

    public double calculateTotal(Order order) {
        validateOrder(order);
        return order.calculateOrderTotal();
    }

    public int calculateTotalItems(Order order) {
        validateOrder(order);
        return order.calculateTotalItemsSold();
    }

    public List<OrderDetail> getOrderDetails(Order order) {
        validateOrder(order);
        return order.getOrderDetails();
    }

    public void clearOrder(Order order) {
        validateOrder(order);
        order.clearOrderDetails();
    }

    private void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }
    }
}
