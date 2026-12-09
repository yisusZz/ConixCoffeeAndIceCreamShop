/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class PackagingMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("packaging");
    }

    public void savePackaging(Packaging packaging) {
        getCollection().replaceOne(
                Filters.eq("_id", packaging.getPackagingType()),
                toDocument(packaging),
                new ReplaceOptions().upsert(true)
        );
    }

    public List<Packaging> readPackaging() {
        List<Packaging> packagings = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            packagings.add(toPackaging(document));
        }

        return packagings;
    }

    public Packaging findByType(String packagingType) {
        Document document = getCollection()
                .find(Filters.eq("_id", packagingType))
                .first();

        if (document == null) {
            return null;
        }

        return toPackaging(document);
    }

    public boolean deleteByType(String packagingType) {
        return getCollection()
                .deleteOne(Filters.eq("_id", packagingType))
                .getDeletedCount() > 0;
    }

    public long countPackaging() {
        return getCollection().countDocuments();
    }

    private Document toDocument(Packaging packaging) {
        return new Document("_id", packaging.getPackagingType())
                .append("unitCost", packaging.getUnitCost())
                .append("quantity", packaging.getQuantity());
    }

    private Packaging toPackaging(Document document) {
        return new Packaging(document.getString("_id"),
                ((Number) document.get("unitCost")).doubleValue(),
                ((Number) document.get("quantity")).intValue());
    }
}
