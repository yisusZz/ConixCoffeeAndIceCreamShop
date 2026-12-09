/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.RecipeMongoManager;
import java.util.List;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class RecipeService {

    private final IngredientMongoManager ingredientManager;
    private final RecipeMongoManager recipeManager;
    private final ProductMongoManager productManager;

    public RecipeService() {
        this(new IngredientMongoManager(), new RecipeMongoManager(),
                new ProductMongoManager());
    }

    public RecipeService(IngredientMongoManager ingredientManager,
            RecipeMongoManager recipeManager,
            ProductMongoManager productManager) {
        this.ingredientManager = ingredientManager;
        this.recipeManager = recipeManager;
        this.productManager = productManager;
    }

    public void createIngredient(Ingredient ingredient) {
        if (ingredient == null) {
            throw new IllegalArgumentException(
                    "El ingrediente no puede ser nulo."
            );
        }

        if (ingredientManager.findIngredientById(ingredient.getId()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un ingrediente con ese id."
            );
        }

        ingredientManager.createIngredient(ingredient);
    }

    public List<Ingredient> getIngredients() {
        return ingredientManager.readIngredients();
    }

    public Ingredient findIngredient(int ingredientId) {
        return ingredientManager.findIngredientById(ingredientId);
    }

    public Recipe createRecipe(int productId) {
        validateProductExists(productId);

        if (recipeManager.findRecipeByProductId(productId) != null) {
            throw new IllegalArgumentException(
                    "Ese producto ya tiene una receta."
            );
        }

        Recipe recipe = new Recipe(productId);
        recipeManager.saveRecipe(recipe);

        return recipe;
    }

    public Recipe findRecipe(int productId) {
        return recipeManager.findRecipeByProductId(productId);
    }

    public Recipe addIngredientToRecipe(int productId, int ingredientId,
            double quantity) {
        validateProductExists(productId);

        if (ingredientManager.findIngredientById(ingredientId) == null) {
            throw new IllegalArgumentException("El ingrediente no existe.");
        }

        Recipe recipe = recipeManager.findRecipeByProductId(productId);

        if (recipe == null) {
            recipe = new Recipe(productId);
        }

        recipe.addIngredient(ingredientId, quantity);
        recipeManager.saveRecipe(recipe);

        return recipe;
    }

    public boolean removeIngredientFromRecipe(int productId,
            int ingredientId) {
        Recipe recipe = recipeManager.findRecipeByProductId(productId);

        if (recipe == null) {
            return false;
        }

        boolean removed = recipe.removeIngredient(ingredientId);

        if (removed) {
            recipeManager.saveRecipe(recipe);
        }

        return removed;
    }

    public boolean deleteRecipe(int productId) {
        return recipeManager.deleteRecipe(productId);
    }

    private void validateProductExists(int productId) {
        if (productManager.findProductById(productId) == null) {
            throw new IllegalArgumentException("El producto no existe.");
        }
    }
}
