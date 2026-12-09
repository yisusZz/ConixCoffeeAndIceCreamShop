/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class TaxMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("taxes");
    }

    public void saveTax(String name, Tax tax) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del impuesto no puede estar vacío."
            );
        }

        getCollection().replaceOne(
                Filters.eq("_id", name.trim()),
                toDocument(name.trim(), tax),
                new ReplaceOptions().upsert(true)
        );
    }

    public Tax findTax(String name) {
        Document document = getCollection()
                .find(Filters.eq("_id", name))
                .first();

        if (document == null) {
            return null;
        }

        return toTax(document);
    }

    public List<String> readTaxNames() {
        List<String> names = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            names.add(document.getString("_id"));
        }

        return names;
    }

    public boolean deleteTax(String name) {
        return getCollection()
                .deleteOne(Filters.eq("_id", name))
                .getDeletedCount() > 0;
    }

    public long countTaxes() {
        return getCollection().countDocuments();
    }

    private Document toDocument(String name, Tax tax) {
        return new Document("_id", name)
                .append("rate", tax.getTaxRate());
    }

    private Tax toTax(Document document) {
        return new Tax(((Number) document.get("rate")).doubleValue());
    }
}
