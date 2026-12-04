/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class Recipe {

    private int productId;
    private final Map<Integer, Double> quantities = new LinkedHashMap<>();

    public Recipe(int productId) {
        setProductId(productId);
    }

    public void addIngredient(int ingredientId, double quantity) {
        if (ingredientId <= 0) {
            throw new IllegalArgumentException(
                    "El id del ingrediente debe ser mayor que cero."
            );
        }

        if (Double.isNaN(quantity) || Double.isInfinite(quantity)
                || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad del ingrediente debe ser mayor que cero."
            );
        }

        quantities.put(ingredientId, quantity);
    }

    public boolean removeIngredient(int ingredientId) {
        return quantities.remove(ingredientId) != null;
    }

    public boolean hasIngredient(int ingredientId) {
        return quantities.containsKey(ingredientId);
    }

    public boolean isEmpty() {
        return quantities.isEmpty();
    }

    public Map<Integer, Double> getQuantities() {
        return Collections.unmodifiableMap(quantities);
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
