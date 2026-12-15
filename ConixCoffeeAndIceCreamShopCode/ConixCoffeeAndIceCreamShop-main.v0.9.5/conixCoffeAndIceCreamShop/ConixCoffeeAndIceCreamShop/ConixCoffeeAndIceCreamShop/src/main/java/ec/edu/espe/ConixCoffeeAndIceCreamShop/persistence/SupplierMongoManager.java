/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Supplier;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class SupplierMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("suppliers");
    }

    public void createSupplier(Supplier supplier) {
        getCollection().insertOne(toDocument(supplier));
    }

    public List<Supplier> readSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("name"))) {
            suppliers.add(toSupplier(document));
        }

        return suppliers;
    }

    public Supplier findByName(String name) {
        Document document = getCollection()
                .find(Filters.eq("name", name))
                .first();

        if (document == null) {
            return null;
        }

        return toSupplier(document);
    }

    public boolean updateSupplier(String originalName, Supplier supplier) {
        return getCollection()
                .replaceOne(Filters.eq("name", originalName),
                        toDocument(supplier))
                .getMatchedCount() > 0;
    }

    public boolean deleteByName(String name) {
        return getCollection()
                .deleteOne(Filters.eq("name", name))
                .getDeletedCount() > 0;
    }

    public long countSuppliers() {
        return getCollection().countDocuments();
    }

    private Document toDocument(Supplier supplier) {
        return new Document("name", supplier.getName())
                .append("phone", supplier.getPhone())
                .append("email", supplier.getEmail());
    }

    private Supplier toSupplier(Document document) {
        return new Supplier(document.getString("name"),
                document.getString("phone"),
                document.getString("email"));
    }
}
