/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.RecipeItem;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.RecipeMongoManager;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class ProductCostService {

    private final IngredientMongoManager ingredientManager;
    private final RecipeMongoManager recipeManager;
    private final ProductMongoManager productManager;

    public ProductCostService() {
        this(new IngredientMongoManager(), new RecipeMongoManager(),
                new ProductMongoManager());
    }

    public ProductCostService(IngredientMongoManager ingredientManager,
            RecipeMongoManager recipeManager,
            ProductMongoManager productManager) {
        this.ingredientManager = ingredientManager;
        this.recipeManager = recipeManager;
        this.productManager = productManager;
    }

    public double calculateProductionCost(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(
                    "La receta no puede ser nula."
            );
        }

        if (recipe.isEmpty()) {
            throw new IllegalStateException(
                    "La receta no tiene ingredientes."
            );
        }

        double total = 0;

        for (RecipeItem item : recipe.getItems()) {
            Ingredient ingredient = ingredientManager
                    .findIngredientById(item.getIngredientId());

            if (ingredient == null) {
                throw new IllegalStateException(
                        "No existe el ingrediente con id "
                        + item.getIngredientId() + "."
                );
            }

            total += item.getQuantity() * ingredient.getUnitCost();
        }

        return total;
    }

    public double updateProductCost(int productId) {
        Product product = productManager.findProductById(productId);

        if (product == null) {
            throw new IllegalArgumentException("El producto no existe.");
        }

        Recipe recipe = recipeManager.findRecipeByProductId(productId);

        if (recipe == null) {
            throw new IllegalStateException("El producto no tiene receta.");
        }

        double cost = calculateProductionCost(recipe);

        product.setCost((float) cost);
        productManager.updateProduct(product);

        return cost;
    }
}
