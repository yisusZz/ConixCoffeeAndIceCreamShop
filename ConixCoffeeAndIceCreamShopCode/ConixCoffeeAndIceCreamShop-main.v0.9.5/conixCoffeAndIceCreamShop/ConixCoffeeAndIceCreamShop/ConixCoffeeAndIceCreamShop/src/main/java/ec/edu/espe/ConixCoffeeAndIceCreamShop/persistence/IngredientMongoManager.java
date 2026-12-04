/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class IngredientMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("ingredients");
    }

    public void createIngredient(Ingredient ingredient) {
        getCollection().insertOne(toDocument(ingredient));
    }

    public List<Ingredient> readIngredients() {
        List<Ingredient> ingredients = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            ingredients.add(toIngredient(document));
        }

        return ingredients;
    }

    public Ingredient findIngredientById(int id) {
        Document document = getCollection()
                .find(Filters.eq("_id", id))
                .first();

        if (document == null) {
            return null;
        }

        return toIngredient(document);
    }

    public boolean updateIngredient(Ingredient ingredient) {
        return getCollection()
                .replaceOne(Filters.eq("_id", ingredient.getId()),
                        toDocument(ingredient))
                .getMatchedCount() > 0;
    }

    public boolean deleteIngredient(int id) {
        return getCollection()
                .deleteOne(Filters.eq("_id", id))
                .getDeletedCount() > 0;
    }

    private Document toDocument(Ingredient ingredient) {
        return new Document("_id", ingredient.getId())
                .append("name", ingredient.getName())
                .append("unit", ingredient.getUnit())
                .append("stock", ingredient.getStock())
                .append("minimumStock", ingredient.getMinimumStock())
                .append("unitCost", ingredient.getUnitCost());
    }

    private Ingredient toIngredient(Document document) {
        return new Ingredient(document.getInteger("_id"),
                document.getString("name"),
                document.getString("unit"),
                toDouble(document.get("stock")),
                toDouble(document.get("minimumStock")),
                toDouble(document.get("unitCost")));
    }

    private double toDouble(Object value) {
        return ((Number) value).doubleValue();
    }
}
