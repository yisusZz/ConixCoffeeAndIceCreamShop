/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class OrderMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("orders");
    }

    public int saveOrder(Order order) {
        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe tener al menos un producto."
            );
        }

        int id = nextId();
        getCollection().insertOne(toDocument(id, order));
        return id;
    }

    public double findOrderTotal(int id) {
        Document document = getCollection()
                .find(Filters.eq("_id", id))
                .first();

        if (document == null) {
            return -1;
        }

        return ((Number) document.get("total")).doubleValue();
    }

    public boolean deleteOrder(int id) {
        return getCollection()
                .deleteOne(Filters.eq("_id", id))
                .getDeletedCount() > 0;
    }

    public long countOrders() {
        return getCollection().countDocuments();
    }

    private int nextId() {
        Document last = getCollection().find()
                .sort(Sorts.descending("_id"))
                .first();

        if (last == null) {
            return 1;
        }

        return ((Number) last.get("_id")).intValue() + 1;
    }

    private Document toDocument(int id, Order order) {
        List<Document> details = new ArrayList<>();

        for (OrderDetail detail : order.getOrderDetails()) {
            details.add(new Document("productId",
                    detail.getProduct().getId())
                    .append("productName", detail.getProduct().getName())
                    .append("quantity", detail.getQuantity())
                    .append("unitPrice", (double) detail.getUnitPrice())
                    .append("subtotal", detail.calculateTotal()));
        }

        double taxRate = 0;
        if (order.getTax() != null) {
            taxRate = order.getTax().getTaxRate();
        }

        return new Document("_id", id)
                .append("date", new Date())
                .append("details", details)
                .append("subtotal", order.calculateOrderSubtotal())
                .append("taxRate", taxRate)
                .append("taxTotal", order.addTaxTotal())
                .append("total", order.calculateOrderTotal());
    }
}
