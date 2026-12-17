package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;

public class InventoryService {

    private final IngredientMongoManager ingredientManager;

    public InventoryService() {
        this(new IngredientMongoManager());
    }

    public InventoryService(IngredientMongoManager ingredientManager) {
        this.ingredientManager = ingredientManager;
    }

    public double addStock(int ingredientId, double quantity) {
        Ingredient ingredient =
                ingredientManager.findIngredientById(ingredientId);

        if (ingredient == null) {
            throw new IllegalArgumentException("El ingrediente no existe.");
        }

        ingredient.addStock(quantity);
        ingredientManager.updateIngredient(ingredient);

        return ingredient.getStock();
    }
}
