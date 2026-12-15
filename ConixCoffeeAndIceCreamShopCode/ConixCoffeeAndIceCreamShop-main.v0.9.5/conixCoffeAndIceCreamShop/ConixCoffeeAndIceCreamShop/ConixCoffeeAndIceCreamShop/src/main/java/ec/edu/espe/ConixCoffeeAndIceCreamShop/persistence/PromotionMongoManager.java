/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Promotion;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class PromotionMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("promotions");
    }

    public void savePromotion(String name, Promotion promotion) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la promoción no puede estar vacío."
            );
        }

        getCollection().replaceOne(
                Filters.eq("_id", name.trim()),
                toDocument(name.trim(), promotion),
                new ReplaceOptions().upsert(true)
        );
    }

    public Promotion findPromotion(String name) {
        Document document = getCollection()
                .find(Filters.eq("_id", name))
                .first();

        if (document == null) {
            return null;
        }

        return toPromotion(document);
    }

    public List<String> readPromotionNames() {
        List<String> names = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            names.add(document.getString("_id"));
        }

        return names;
    }

    public boolean deletePromotion(String name) {
        return getCollection()
                .deleteOne(Filters.eq("_id", name))
                .getDeletedCount() > 0;
    }

    public long countPromotions() {
        return getCollection().countDocuments();
    }

    private Document toDocument(String name, Promotion promotion) {
        return new Document("_id", name)
                .append("valid", promotion.isValid())
                .append("discountPercentage",
                        promotion.getDiscountPercentage());
    }

    private Promotion toPromotion(Document document) {
        return new Promotion(document.getBoolean("valid"),
                ((Number) document.get("discountPercentage")).doubleValue());
    }
}
