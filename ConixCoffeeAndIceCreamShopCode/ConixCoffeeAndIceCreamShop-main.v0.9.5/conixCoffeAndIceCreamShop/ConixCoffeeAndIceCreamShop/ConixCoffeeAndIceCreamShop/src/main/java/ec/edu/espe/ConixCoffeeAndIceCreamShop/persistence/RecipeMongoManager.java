/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.RecipeItem;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class RecipeMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("recipes");
    }

    public void saveRecipe(Recipe recipe) {
        getCollection().replaceOne(
                Filters.eq("_id", recipe.getProductId()),
                toDocument(recipe),
                new ReplaceOptions().upsert(true));
    }

    public List<Recipe> readRecipes() {
        List<Recipe> recipes = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            recipes.add(toRecipe(document));
        }

        return recipes;
    }

    public Recipe findRecipeByProductId(int productId) {
        Document document = getCollection()
                .find(Filters.eq("_id", productId))
                .first();

        if (document == null) {
            return null;
        }

        return toRecipe(document);
    }

    public boolean deleteRecipe(int productId) {
        return getCollection()
                .deleteOne(Filters.eq("_id", productId))
                .getDeletedCount() > 0;
    }

    private Document toDocument(Recipe recipe) {
        List<Document> items = new ArrayList<>();

        for (RecipeItem item : recipe.getItems()) {
            items.add(new Document("ingredientId", item.getIngredientId())
                    .append("quantity", item.getQuantity()));
        }

        return new Document("_id", recipe.getProductId())
                .append("items", items);
    }

    private Recipe toRecipe(Document document) {
        Recipe recipe = new Recipe(document.getInteger("_id"));
        List<Document> items = document.getList("items", Document.class);

        if (items != null) {
            for (Document item : items) {
                recipe.addIngredient(item.getInteger("ingredientId"),
                        ((Number) item.get("quantity")).doubleValue());
            }
        }

        return recipe;
    }
}
