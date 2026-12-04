/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Beverage;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.IceCream;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OtherProduct;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class ProductMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("products");
    }

    public void createProduct(Product product) {
        getCollection().insertOne(toDocument(product));
    }

    public List<Product> readProducts() {
        List<Product> products = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            products.add(toProduct(document));
        }

        return products;
    }
    
    // FIND BY ID
    public Product findProductById(int id) {
        Document document = getCollection()
                .find(Filters.eq("_id", id))
                .first();

        if (document == null) {
            return null;
        }

        return toProduct(document);
    }


    public boolean updateProduct(Product product) {
        return getCollection()
                .replaceOne(Filters.eq("_id", product.getId()),
                        toDocument(product))
                .getMatchedCount() > 0;
    }

    public boolean deleteProduct(int id) {
        return getCollection()
                .deleteOne(Filters.eq("_id", id))
                .getDeletedCount() > 0;
    }
    

    private Document toDocument(Product product) {
        Document document = new Document("_id", product.getId())
                .append("name", product.getName())
                .append("sellingPrice", toDouble(product.getSellingPrice()))
                .append("cost", toDouble(product.getCost()));

        if (product instanceof IceCream iceCream) {
            document.append("type", "ICECREAM")
                    .append("portion", iceCream.getPortion())
                    .append("extrasCost", toDouble(iceCream.getExtrasCost()))
                    .append("flavour", iceCream.getFlavour());
        } else if (product instanceof Beverage beverage) {
            document.append("type", "BEVERAGE")
                    .append("size", String.valueOf(beverage.getSize()))
                    .append("temperature", beverage.isTemperature());
        } else if (product instanceof OtherProduct) {
            document.append("type", "OTHER");
        }

        return document;
    }

    private Product toProduct(Document document) {
    int id = document.get("_id", Number.class).intValue();
    String name = document.getString("name");
    float price = document.get("sellingPrice", Number.class).floatValue();
    float cost = document.get("cost", Number.class).floatValue();

    return switch (document.getString("type")) {
        case "ICECREAM" -> new IceCream(
                document.get("portion", Number.class).intValue(),
                document.get("extrasCost", Number.class).floatValue(),
                document.getString("flavour"),
                id, name, price, cost
            );

        case "BEVERAGE" -> new Beverage(
                document.getString("size").charAt(0),
                document.getBoolean("temperature"),
                id, name, price, cost
            );

        case "OTHER", "PRODUCT" -> new OtherProduct(
                id, name, price, cost
        );

        default -> throw new IllegalArgumentException(
                "Unknown product type in database."
            );
        };
    }

    
    private double toDouble(float value) {
        return value;
    }
}
