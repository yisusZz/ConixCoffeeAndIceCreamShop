/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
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
