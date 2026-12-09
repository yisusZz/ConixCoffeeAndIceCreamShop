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
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OtherProduct;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;

/**
 *
 * @author Aleandro Fuel
 */
public class OrderMongoManager {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ProductMongoManager productMongoManager;

    public OrderMongoManager() {
        this.productMongoManager = new ProductMongoManager();
    }

    public static class OrderRecord {

        private final int id;
        private final String customerName;
        private final String customerEmail;
        private final String status;
        private final String createdAt;
        private final Order order;

        public OrderRecord(
                int id,
                String customerName,
                String customerEmail,
                String status,
                String createdAt,
                Order order) {
            this.id = id;
            this.customerName = customerName;
            this.customerEmail = customerEmail;
            this.status = status;
            this.createdAt = createdAt;
            this.order = order;
        }

        public int getId() {
            return id;
        }

        public String getCustomerName() {
            return customerName;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public String getStatus() {
            return status;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public Order getOrder() {
            return order;
        }
    }

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("orders");
    }

    public int createOrder(
            String customerName,
            String customerEmail,
            String status,
            Order order) {
        int nextId = generateNextId();
        String createdAt = LocalDateTime.now().format(DATE_FORMAT);
        Document doc = toDocument(nextId, customerName, customerEmail, status,
                createdAt, order);
        getCollection().insertOne(doc);
        return nextId;
    }

    public List<OrderRecord> readOrders() {
        Map<Integer, Product> productsById = loadProductMap();
        List<OrderRecord> records = new ArrayList<>();

        for (Document doc : getCollection().find()
                .sort(Sorts.descending("_id"))) {
            records.add(toOrderRecord(doc, productsById));
        }

        return records;
    }

    public boolean updateOrder(
            int id,
            String customerName,
            String customerEmail,
            String status,
            String createdAt,
            Order order) {
        Document doc = toDocument(id, customerName, customerEmail, status,
                createdAt, order);
        return getCollection()
                .replaceOne(Filters.eq("_id", id), doc)
                .getMatchedCount() > 0;
    }

    public int saveOrder(Order order) {
        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe tener al menos un producto."
            );
        }

        return createOrder("Consumidor final", "", "Pendiente", order);
    }

    public long countOrders() {
        return getCollection().countDocuments();
    }

    public boolean deleteOrder(int id) {
        return getCollection()
                .deleteOne(Filters.eq("_id", id))
                .getDeletedCount() > 0;
    }

    private int generateNextId() {
        Document last = getCollection().find()
                .sort(Sorts.descending("_id"))
                .first();
        if (last == null || last.get("_id") == null) {
            return 1;
        }
        return last.get("_id", Number.class).intValue() + 1;
    }

    private Map<Integer, Product> loadProductMap() {
        Map<Integer, Product> map = new HashMap<>();
        for (Product product : productMongoManager.readProducts()) {
            map.put(product.getId(), product);
        }
        return map;
    }

    private Document toDocument(
            int id,
            String customerName,
            String customerEmail,
            String status,
            String createdAt,
            Order order) {
        List<Document> detailDocs = new ArrayList<>();
        for (OrderDetail detail : order.getOrderDetails()) {
            detailDocs.add(new Document("productId", detail.getProduct().getId())
                    .append("productName", detail.getProduct().getName())
                    .append("quantity", detail.getQuantity())
                    .append("unitPrice", (double) detail.getUnitPrice())
                    .append("discountPercentage", detail.getDiscountPercentage()));
        }

        double taxRate = order.getTax() != null ? order.getTax().getTaxRate() : 0.0;

        Document doc = new Document("_id", id)
                .append("customerName", customerName)
                .append("customerEmail", customerEmail)
                .append("status", status)
                .append("createdAt", createdAt)
                .append("details", detailDocs)
                .append("discount", order.getDiscount())
                .append("taxRate", taxRate)
                .append("subtotal", order.calculateOrderSubtotal())
                .append("taxTotal", order.addTaxTotal())
                .append("packagingTotal", order.addPackagingTotalCost())
                .append("total", order.calculateOrderTotal())
                .append("totalItems", order.calculateTotalItemsSold());

        Packaging packaging = order.getPackaging();
        if (packaging != null) {
            doc.append("packagingType", packaging.getPackagingType())
                    .append("packagingUnitCost", packaging.getUnitCost())
                    .append("packagingQuantity", packaging.getQuantity());
        } else {
            doc.append("packagingType", "Ninguno")
                    .append("packagingUnitCost", 0.0)
                    .append("packagingQuantity", 0);
        }

        return doc;
    }

    private OrderRecord toOrderRecord(
            Document doc,
            Map<Integer, Product> productsById) {
        int id = doc.get("_id", Number.class).intValue();
        String customerName = doc.getString("customerName");
        String customerEmail = doc.getString("customerEmail");
        String status = doc.getString("status");
        String createdAt = doc.getString("createdAt");

        Order order = new Order();
        List<Document> detailDocs = doc.getList("details", Document.class);
        if (detailDocs != null) {
            for (Document d : detailDocs) {
                int productId = d.get("productId", Number.class).intValue();
                String productName = d.getString("productName");
                int quantity = d.get("quantity", Number.class).intValue();
                float unitPrice = d.get("unitPrice", Number.class).floatValue();
                double discountPct = d.get("discountPercentage", Number.class)
                        .doubleValue();

                Product product = productsById.get(productId);
                if (product == null) {
                    product = new OtherProduct(
                            productId,
                            productName != null ? productName : "Producto #" + productId,
                            unitPrice,
                            0f
                    );
                }

                order.addOrderDetail(new OrderDetail(
                        product, quantity, unitPrice, discountPct));
            }
        }

        Number discountNum = doc.get("discount", Number.class);
        if (discountNum != null) {
            double discount = discountNum.doubleValue();
            if (discount >= 0 && discount <= order.calculateOrderSubtotal()) {
                order.setDiscount(discount);
            }
        }

        Number taxNum = doc.get("taxRate", Number.class);
        if (taxNum != null) {
            order.setTax(new Tax(taxNum.doubleValue()));
        }

        String pkgType = doc.getString("packagingType");
        Number pkgCost = doc.get("packagingUnitCost", Number.class);
        Number pkgQty = doc.get("packagingQuantity", Number.class);
        if (pkgType != null && !pkgType.isBlank() && pkgCost != null && pkgQty != null) {
            order.setPackaging(new Packaging(
                    pkgType, pkgCost.doubleValue(), pkgQty.intValue()));
        }

        return new OrderRecord(
                id,
                customerName != null ? customerName : "Consumidor final",
                customerEmail != null ? customerEmail : "",
                status != null ? status : "Pendiente",
                createdAt != null ? createdAt : "",
                order
        );
    }
}
