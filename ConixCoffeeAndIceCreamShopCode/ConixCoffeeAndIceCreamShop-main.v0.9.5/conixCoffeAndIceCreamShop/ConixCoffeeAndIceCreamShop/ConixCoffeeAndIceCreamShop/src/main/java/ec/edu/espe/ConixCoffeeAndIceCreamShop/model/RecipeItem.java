package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

public class RecipeItem {

    private int ingredientId;
    private double quantity;

    public RecipeItem(int ingredientId, double quantity) {
        setIngredientId(ingredientId);
        setQuantity(quantity);
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(int ingredientId) {
        if (ingredientId <= 0) {
            throw new IllegalArgumentException(
                    "El id del ingrediente debe ser mayor que cero."
            );
        }

        this.ingredientId = ingredientId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        if (Double.isNaN(quantity) || Double.isInfinite(quantity)
                || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad del ingrediente debe ser mayor que cero."
            );
        }

        this.quantity = quantity;
    }
}
