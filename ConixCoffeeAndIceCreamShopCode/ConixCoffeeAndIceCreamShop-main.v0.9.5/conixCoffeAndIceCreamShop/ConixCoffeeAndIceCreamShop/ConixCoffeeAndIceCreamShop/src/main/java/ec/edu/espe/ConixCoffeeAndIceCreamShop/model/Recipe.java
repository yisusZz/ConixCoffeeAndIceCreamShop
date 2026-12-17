package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

import java.util.ArrayList;

public class Recipe {

    private int productId;
    private final ArrayList<RecipeItem> items = new ArrayList<>();

    public Recipe(int productId) {
        setProductId(productId);
    }

    public void addIngredient(int ingredientId, double quantity) {
        RecipeItem existing = findItem(ingredientId);

        if (existing != null) {
            existing.setQuantity(quantity);
        } else {
            items.add(new RecipeItem(ingredientId, quantity));
        }
    }

    public boolean removeIngredient(int ingredientId) {
        RecipeItem existing = findItem(ingredientId);

        if (existing == null) {
            return false;
        }

        items.remove(existing);
        return true;
    }

    public boolean hasIngredient(int ingredientId) {
        return findItem(ingredientId) != null;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public ArrayList<RecipeItem> getItems() {
        return new ArrayList<>(items);
    }

    private RecipeItem findItem(int ingredientId) {
        for (RecipeItem item : items) {
            if (item.getIngredientId() == ingredientId) {
                return item;
            }
        }

        return null;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "El id del producto debe ser mayor que cero."
            );
        }

        this.productId = productId;
    }
}
