/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.RecipeItem;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.InventoryService;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.ProductCostService;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.RecipeService;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmRecipes;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class RecipesController {

    private final FrmRecipes view;
    private final ProductMongoManager productManager;
    private final RecipeService recipeService;
    private final ProductCostService costService;
    private final InventoryService inventoryService;

    private List<Product> products = new ArrayList<>();
    private List<Ingredient> ingredients = new ArrayList<>();
    private Recipe currentRecipe;

    public RecipesController(FrmRecipes view) {
        this.view = view;
        this.productManager = new ProductMongoManager();
        this.recipeService = new RecipeService();
        this.costService = new ProductCostService();
        this.inventoryService = new InventoryService();
        this.view.setProductListener(event -> showRecipe());
        this.view.setAddListener(event -> addIngredient());
        this.view.setRemoveListener(event -> removeIngredient());
        this.view.setCalculateListener(event -> calculateCost());
        this.view.setStockListener(event -> addStock());
    }

    public void start() {
        view.setVisible(true);
        loadData();
    }

    private void loadData() {
        view.showMessage("Cargando...");

        new SwingWorker<Void, Void>() {
            private List<Product> loadedProducts;
            private List<Ingredient> loadedIngredients;

            @Override
            protected Void doInBackground() {
                loadedProducts = productManager.readProducts();
                loadedIngredients = recipeService.getIngredients();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    products = loadedProducts;
                    ingredients = loadedIngredients;
                    fillOptions();
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información.");
                }
            }
        }.execute();
    }

    private void fillOptions() {
        String[] productOptions = new String[products.size()];

        for (int i = 0; i < products.size(); i++) {
            productOptions[i] = products.get(i).getId() + " - "
                    + products.get(i).getName();
        }

        String[] ingredientOptions = new String[ingredients.size()];

        for (int i = 0; i < ingredients.size(); i++) {
            ingredientOptions[i] = ingredients.get(i).getName() + " ("
                    + ingredients.get(i).getUnit() + ")";
        }

        view.setProductOptions(productOptions);
        view.setIngredientOptions(ingredientOptions);
        view.adjustSize();

        if (products.isEmpty()) {
            view.showMessage("No hay productos registrados.");
            return;
        }

        if (ingredients.isEmpty()) {
            view.showMessage("No hay ingredientes registrados.");
        } else {
            view.showMessage(" ");
        }

        showRecipe();
    }

    private Product selectedProduct() {
        int index = view.getSelectedProductIndex();

        if (index < 0 || index >= products.size()) {
            return null;
        }

        return products.get(index);
    }

    private Ingredient selectedIngredient() {
        int index = view.getSelectedIngredientIndex();

        if (index < 0 || index >= ingredients.size()) {
            return null;
        }

        return ingredients.get(index);
    }

    private void showRecipe() {
        Product product = selectedProduct();

        if (product == null) {
            return;
        }

        try {
            currentRecipe = recipeService.findRecipe(product.getId());
            view.setTableModel(buildRecipeModel());
            view.setCostText(String.format("Costo guardado: $%.2f",
                    product.getCost()));
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la receta.");
        }
    }

    private DefaultTableModel buildRecipeModel() {
        String[] columns = {"Ingrediente", "Unidad", "Cantidad",
            "Costo unitario", "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (currentRecipe == null) {
            return model;
        }

        for (RecipeItem item : currentRecipe.getItems()) {
            Ingredient ingredient = findIngredient(item.getIngredientId());

            if (ingredient == null) {
                model.addRow(new Object[]{
                    "Id " + item.getIngredientId() + " (no existe)",
                    "-",
                    String.format("%.2f", item.getQuantity()),
                    "-",
                    "-"
                });
            } else {
                model.addRow(new Object[]{
                    ingredient.getName(),
                    ingredient.getUnit(),
                    String.format("%.2f", item.getQuantity()),
                    String.format("%.3f", ingredient.getUnitCost()),
                    String.format("%.2f",
                    item.getQuantity() * ingredient.getUnitCost())
                });
            }
        }

        return model;
    }

    private Ingredient findIngredient(int ingredientId) {
        for (Ingredient ingredient : ingredients) {
            if (ingredient.getId() == ingredientId) {
                return ingredient;
            }
        }

        return null;
    }

    private Double readQuantity(String text) {
        try {
            double quantity = Double.parseDouble(
                    text.trim().replace(',', '.'));

            if (Double.isNaN(quantity) || Double.isInfinite(quantity)) {
                return null;
            }

            return quantity;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addIngredient() {
        Product product = selectedProduct();
        Ingredient ingredient = selectedIngredient();

        if (product == null) {
            view.showMessage("Seleccione un producto.");
            return;
        }

        if (ingredient == null) {
            view.showMessage("Seleccione un ingrediente.");
            return;
        }

        Double quantity = readQuantity(view.getQuantityText());

        if (quantity == null) {
            view.showMessage("La cantidad debe ser un número.");
            return;
        }

        try {
            recipeService.addIngredientToRecipe(product.getId(),
                    ingredient.getId(), quantity);
            view.clearQuantity();
            showRecipe();
            view.showMessage("Ingrediente agregado a la receta.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar la receta.");
        }
    }

    private void removeIngredient() {
        Product product = selectedProduct();
        int row = view.getSelectedRecipeRow();

        if (product == null || currentRecipe == null || row < 0
                || row >= currentRecipe.getItems().size()) {
            view.showMessage("Seleccione un ingrediente de la tabla.");
            return;
        }

        int ingredientId = currentRecipe.getItems().get(row)
                .getIngredientId();

        try {
            recipeService.removeIngredientFromRecipe(product.getId(),
                    ingredientId);
            showRecipe();
            view.showMessage("Ingrediente quitado de la receta.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo quitar el ingrediente.");
        }
    }

    private void calculateCost() {
        Product product = selectedProduct();

        if (product == null) {
            view.showMessage("Seleccione un producto.");
            return;
        }

        try {
            double cost = costService.updateProductCost(product.getId());
            product.setCost((float) cost);
            view.setCostText(String.format("Costo guardado: $%.2f", cost));
            view.showMessage("Costo calculado y guardado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el costo.");
        }
    }

    private void addStock() {
        Ingredient ingredient = selectedIngredient();

        if (ingredient == null) {
            view.showMessage("Seleccione un ingrediente.");
            return;
        }

        String text = view.askStockQuantity(ingredient.getName());

        if (text == null) {
            return;
        }

        Double quantity = readQuantity(text);

        if (quantity == null) {
            view.showMessage("La cantidad debe ser un número.");
            return;
        }

        try {
            double stock = inventoryService.addStock(ingredient.getId(),
                    quantity);
            ingredient.setStock(stock);
            view.showMessage(String.format("Stock actual de %s: %.2f %s",
                    ingredient.getName(), stock, ingredient.getUnit()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo agregar el stock.");
        }
    }
}
