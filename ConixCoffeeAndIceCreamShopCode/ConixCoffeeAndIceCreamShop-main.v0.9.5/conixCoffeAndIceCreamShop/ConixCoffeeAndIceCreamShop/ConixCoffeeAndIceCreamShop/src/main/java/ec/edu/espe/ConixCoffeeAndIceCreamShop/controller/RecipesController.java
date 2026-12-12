/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.RecipeItem;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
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
    private final IngredientMongoManager ingredientManager;
    private final RecipeService recipeService;
    private final ProductCostService costService;
    private final InventoryService inventoryService;

    private List<Product> products = new ArrayList<>();
    private List<Ingredient> ingredients = new ArrayList<>();
    private Recipe currentRecipe;
    private boolean fillingOptions;

    public RecipesController(FrmRecipes view) {
        this.view = view;
        this.productManager = new ProductMongoManager();
        this.ingredientManager = new IngredientMongoManager();
        this.recipeService = new RecipeService();
        this.costService = new ProductCostService();
        this.inventoryService = new InventoryService();

        // Tab 1: Recetas y Rentabilidad
        this.view.setProductListener(event -> {
            if (!fillingOptions) {
                showRecipe();
            }
        });
        this.view.setRefreshListener(event -> loadData());
        this.view.setRecipeSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                onRecipeRowSelected();
            }
        });
        this.view.setAddListener(event -> addIngredient());
        this.view.setRemoveListener(event -> removeIngredient());
        this.view.setClearRecipeListener(event -> clearRecipe());
        this.view.setCalculateListener(event -> calculateCost());
        this.view.setRecalculateAllListener(event -> recalculateAllCosts());
        this.view.setSuggestPriceListener(event -> suggestPrice());

        // Tab 2: Inventario de Ingredientes
        this.view.setIngredientSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                onIngredientRowSelected();
            }
        });
        this.view.setStockListener(event -> addStock());
        this.view.setNewIngredientListener(event -> prepareNewIngredient());
        this.view.setSaveIngredientListener(event -> saveIngredient());
        this.view.setDeleteIngredientListener(event -> deleteIngredient());
    }

    public void start() {
        view.setVisible(true);
        loadData();
    }

    private void loadData() {
        view.showMessage("Cargando productos, recetas e ingredientes...");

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
                    refreshIngredientsTable();
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información.", true);
                }
            }
        }.execute();
    }

    private void fillOptions() {
        fillingOptions = true;
        int prevProdIdx = view.getSelectedProductIndex();
        int prevIngIdx = view.getSelectedIngredientIndex();

        String[] productOptions = new String[products.size()];
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            productOptions[i] = String.format("%d - %s ($%.2f)",
                    p.getId(), p.getName(), p.getSellingPrice());
        }

        String[] ingredientOptions = new String[ingredients.size()];
        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ing = ingredients.get(i);
            ingredientOptions[i] = String.format("%s (%s) - $%.2f",
                    ing.getName(), ing.getUnit(), ing.getUnitCost());
        }

        view.setProductOptions(productOptions);
        view.setIngredientOptions(ingredientOptions);

        if (prevProdIdx >= 0 && prevProdIdx < products.size()) {
            view.setSelectedProductIndex(prevProdIdx);
        }
        if (prevIngIdx >= 0 && prevIngIdx < ingredients.size()) {
            view.setSelectedIngredientIndex(prevIngIdx);
        }
        fillingOptions = false;

        if (products.isEmpty()) {
            view.setTableModel(buildRecipeModel());
            view.showMessage("No hay productos registrados.", true);
            return;
        }

        if (ingredients.isEmpty()) {
            view.showMessage("No hay ingredientes. Agrega ingredientes en la pestaña 'Inventario de Ingredientes'.", true);
        } else {
            view.showMessage("Listo. Selecciona un producto para ver o editar su receta.");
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

    private Ingredient selectedComboIngredient() {
        int index = view.getSelectedIngredientIndex();
        if (index < 0 || index >= ingredients.size()) {
            return null;
        }
        return ingredients.get(index);
    }

    private Ingredient selectedTableIngredient() {
        int row = view.getSelectedIngredientTableRow();
        if (row < 0 || row >= ingredients.size()) {
            return null;
        }
        return ingredients.get(row);
    }

    private void showRecipe() {
        Product product = selectedProduct();
        if (product == null) {
            return;
        }

        try {
            currentRecipe = recipeService.findRecipe(product.getId());
            view.setTableModel(buildRecipeModel());
            updateKpis(product);
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la receta del producto.", true);
        }
    }

    private DefaultTableModel buildRecipeModel() {
        String[] columns = {
            "ID", "Ingrediente", "Unidad", "Cant. receta",
            "Stock disp.", "Costo unit.", "Subtotal"
        };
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
                    item.getIngredientId(),
                    "Ingrediente #" + item.getIngredientId() + " (no existe)",
                    "-",
                    String.format("%.2f", item.getQuantity()),
                    "-",
                    "-",
                    "-"
                });
            } else {
                double subtotal = item.getQuantity() * ingredient.getUnitCost();
                model.addRow(new Object[]{
                    ingredient.getId(),
                    ingredient.getName(),
                    ingredient.getUnit(),
                    String.format("%.2f", item.getQuantity()),
                    String.format("%.2f %s", ingredient.getStock(), ingredient.getUnit()),
                    String.format("$%.3f", ingredient.getUnitCost()),
                    String.format("$%.2f", subtotal)
                });
            }
        }

        return model;
    }

    private void updateKpis(Product product) {
        double sellingPrice = product.getSellingPrice();
        double savedCost = product.getCost();
        boolean hasRecipe = currentRecipe != null && !currentRecipe.isEmpty();

        double recipeCost = 0.0;
        long maxUnits = Long.MAX_VALUE;
        String limitingIngredient = null;

        if (hasRecipe) {
            for (RecipeItem item : currentRecipe.getItems()) {
                Ingredient ing = findIngredient(item.getIngredientId());
                if (ing == null) {
                    maxUnits = 0;
                    limitingIngredient = "Ingrediente #" + item.getIngredientId();
                    continue;
                }
                recipeCost += item.getQuantity() * ing.getUnitCost();

                if (item.getQuantity() > 0) {
                    long possible = (long) Math.floor(ing.getStock() / item.getQuantity());
                    if (possible < maxUnits) {
                        maxUnits = possible;
                        limitingIngredient = ing.getName();
                    }
                }
            }
        }

        view.setSellingPriceText(String.format("$%.2f", sellingPrice));

        if (!hasRecipe) {
            view.setCostComparisonText(
                    String.format("Guardado: $%.2f | Sin receta", savedCost), false);
            double profit = sellingPrice - savedCost;
            double margin = sellingPrice > 0 ? (profit / sellingPrice) * 100.0 : 0.0;
            view.setProfitText(String.format("%s$%.2f (%.1f%%)",
                    profit >= 0 ? "+" : "-", Math.abs(profit), margin), profit > 0);
            view.setCapacityText("Sin receta definida", false);
        } else {
            boolean needsSync = Math.abs(savedCost - recipeCost) > 0.009;
            view.setCostComparisonText(
                    String.format("Guardado: $%.2f | Receta: $%.2f%s",
                            savedCost, recipeCost, needsSync ? " *" : ""),
                    needsSync);

            double profit = sellingPrice - recipeCost;
            double margin = sellingPrice > 0 ? (profit / sellingPrice) * 100.0 : 0.0;
            view.setProfitText(String.format("%s$%.2f (%.1f%%)",
                    profit >= 0 ? "+" : "-", Math.abs(profit), margin), profit > 0);

            if (maxUnits <= 0 || maxUnits == Long.MAX_VALUE) {
                view.setCapacityText(limitingIngredient != null
                        ? "0 uds (falta: " + limitingIngredient + ")"
                        : "0 uds", false);
            } else {
                view.setCapacityText(String.format("Puedes preparar: %d uds", maxUnits), true);
            }
        }
    }

    private void onRecipeRowSelected() {
        int row = view.getSelectedRecipeRow();
        if (currentRecipe == null || row < 0 || row >= currentRecipe.getItems().size()) {
            return;
        }
        RecipeItem item = currentRecipe.getItems().get(row);
        for (int i = 0; i < ingredients.size(); i++) {
            if (ingredients.get(i).getId() == item.getIngredientId()) {
                view.setSelectedIngredientIndex(i);
                break;
            }
        }
        view.setQuantityText(String.valueOf(item.getQuantity()));
    }

    private Ingredient findIngredient(int ingredientId) {
        for (Ingredient ingredient : ingredients) {
            if (ingredient.getId() == ingredientId) {
                return ingredient;
            }
        }
        return null;
    }

    private Double readNumber(String text) {
        if (text == null) {
            return null;
        }
        try {
            double value = Double.parseDouble(text.trim().replace(',', '.'));
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addIngredient() {
        Product product = selectedProduct();
        Ingredient ingredient = selectedComboIngredient();

        if (product == null) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }
        if (ingredient == null) {
            view.showMessage("Seleccione un ingrediente.", true);
            return;
        }

        Double quantity = readNumber(view.getQuantityText());
        if (quantity == null || quantity <= 0) {
            view.showMessage("La cantidad debe ser un número mayor que cero.", true);
            return;
        }

        try {
            recipeService.addIngredientToRecipe(product.getId(),
                    ingredient.getId(), quantity);
            view.clearQuantity();
            showRecipe();
            view.showMessage(String.format(
                    "Ingrediente '%s' guardado en la receta. Recuerda guardar el costo si cambió.",
                    ingredient.getName()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el ingrediente en la receta.", true);
        }
    }

    private void removeIngredient() {
        Product product = selectedProduct();
        int row = view.getSelectedRecipeRow();

        if (product == null || currentRecipe == null || row < 0
                || row >= currentRecipe.getItems().size()) {
            view.showMessage("Seleccione una fila de la tabla de receta para quitar.", true);
            return;
        }

        int ingredientId = currentRecipe.getItems().get(row).getIngredientId();

        try {
            recipeService.removeIngredientFromRecipe(product.getId(), ingredientId);
            showRecipe();
            view.showMessage("Ingrediente quitado de la receta.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo quitar el ingrediente.", true);
        }
    }

    private void clearRecipe() {
        Product product = selectedProduct();
        if (product == null) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }
        if (currentRecipe == null || currentRecipe.isEmpty()) {
            view.showMessage("Este producto no tiene ingredientes en su receta.", true);
            return;
        }
        if (!view.confirmAction("Limpiar receta",
                "¿Seguro que deseas eliminar toda la receta de \"" + product.getName() + "\"?")) {
            return;
        }

        try {
            recipeService.deleteRecipe(product.getId());
            showRecipe();
            view.showMessage("Receta eliminada para " + product.getName() + ".");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar la receta.", true);
        }
    }

    private void calculateCost() {
        Product product = selectedProduct();
        if (product == null) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }

        try {
            double cost = costService.updateProductCost(product.getId());
            product.setCost((float) cost);
            updateKpis(product);
            view.showMessage(String.format(
                    "Costo de '%s' actualizado a $%.2f en la base de datos.",
                    product.getName(), cost));
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el costo del producto.", true);
        }
    }

    private void recalculateAllCosts() {
        if (products.isEmpty()) {
            view.showMessage("No hay productos registrados.", true);
            return;
        }

        int updated = 0;
        for (Product product : products) {
            try {
                Recipe recipe = recipeService.findRecipe(product.getId());
                if (recipe != null && !recipe.isEmpty()) {
                    double cost = costService.updateProductCost(product.getId());
                    product.setCost((float) cost);
                    updated++;
                }
            } catch (RuntimeException ignored) {
                // Continuar con los demás productos
            }
        }

        showRecipe();
        if (updated == 0) {
            view.showMessage("Ningún producto tenía receta completa para recalcular.", true);
        } else {
            view.showMessage(String.format(
                    "Se recalculó y guardó el costo de %d producto(s) con receta.", updated));
        }
    }

    private void suggestPrice() {
        Product product = selectedProduct();
        if (product == null) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }

        double baseCost = product.getCost();
        if (currentRecipe != null && !currentRecipe.isEmpty()) {
            try {
                baseCost = costService.calculateProductionCost(currentRecipe);
            } catch (RuntimeException ignored) {
                // Usar costo guardado si falla algún ingrediente
            }
        }

        if (baseCost <= 0) {
            view.showMessage("Primero define una receta con costo mayor a $0.00.", true);
            return;
        }

        String input = view.askDesiredMargin();
        if (input == null) {
            return;
        }

        Double margin = readNumber(input);
        if (margin == null || margin <= 0 || margin >= 100) {
            view.showMessage("El margen debe estar entre 1% y 99%.", true);
            return;
        }

        double suggestedPrice = baseCost / (1.0 - (margin / 100.0));
        String message = String.format(
                "Costo base: $%.2f\nMargen deseado: %.1f%%\n\nPrecio actual: $%.2f\nPrecio sugerido: $%.2f\n\n¿Deseas actualizar el precio de venta de \"%s\" a $%.2f?",
                baseCost, margin, product.getSellingPrice(), suggestedPrice,
                product.getName(), suggestedPrice);

        if (view.confirmAction("Sugerencia de precio", message)) {
            try {
                product.setSellingPrice((float) suggestedPrice);
                productManager.updateProduct(product);
                fillOptions();
                view.showMessage(String.format(
                        "Precio de venta de '%s' actualizado a $%.2f.",
                        product.getName(), suggestedPrice));
            } catch (RuntimeException e) {
                view.showMessage("No se pudo actualizar el precio del producto.", true);
            }
        }
    }

    // --- Tab 2: Inventario de Ingredientes ---

    private void refreshIngredientsTable() {
        String[] columns = {
            "ID", "Ingrediente", "Unidad", "Stock actual",
            "Stock mínimo", "Costo unit. ($)", "Estado"
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Ingredient ing : ingredients) {
            String status;
            if (ing.getStock() <= 0) {
                status = "Sin stock";
            } else if (ing.getStock() <= ing.getMinimumStock()) {
                status = "Stock bajo";
            } else {
                status = "Disponible";
            }

            model.addRow(new Object[]{
                ing.getId(),
                ing.getName(),
                ing.getUnit(),
                String.format("%.2f", ing.getStock()),
                String.format("%.2f", ing.getMinimumStock()),
                String.format("$%.3f", ing.getUnitCost()),
                status
            });
        }

        view.setIngredientsTableModel(model);
    }

    private void onIngredientRowSelected() {
        Ingredient ing = selectedTableIngredient();
        if (ing == null) {
            return;
        }
        view.setSelectedIngredientLabel(ing.getName() + " (" + ing.getUnit() + ")");
        view.fillIngredientForm(
                String.valueOf(ing.getId()),
                ing.getName(),
                ing.getUnit(),
                String.valueOf(ing.getStock()),
                String.valueOf(ing.getMinimumStock()),
                String.valueOf(ing.getUnitCost()),
                true
        );
    }

    private void addStock() {
        Ingredient ingredient = selectedTableIngredient();
        if (ingredient == null) {
            view.showMessage("Selecciona un ingrediente en la tabla de inventario.", true);
            return;
        }

        Double quantity = readNumber(view.getStockDeltaText());
        if (quantity == null || quantity <= 0) {
            view.showMessage("La cantidad a sumar debe ser mayor que cero.", true);
            return;
        }

        try {
            double newStock = inventoryService.addStock(ingredient.getId(), quantity);
            ingredient.setStock(newStock);
            view.clearStockDelta();
            refreshIngredientsTable();
            showRecipe();
            view.showMessage(String.format("Stock actualizado: %s ahora tiene %.2f %s.",
                    ingredient.getName(), newStock, ingredient.getUnit()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            view.showMessage("No se pudo agregar el stock.", true);
        }
    }

    private void prepareNewIngredient() {
        int nextId = 1;
        for (Ingredient ing : ingredients) {
            if (ing.getId() >= nextId) {
                nextId = ing.getId() + 1;
            }
        }
        view.clearIngredientForm(String.valueOf(nextId));
        view.showMessage("Completa los datos y presiona 'Guardar ingrediente'.");
    }

    private void saveIngredient() {
        Double idVal = readNumber(view.getIngredientIdText());
        String name = view.getIngredientNameText().trim();
        String unit = view.getIngredientUnitText().trim();
        Double stock = readNumber(view.getIngredientStockText());
        Double minStock = readNumber(view.getIngredientMinStockText());
        Double unitCost = readNumber(view.getIngredientUnitCostText());

        if (idVal == null || idVal <= 0 || idVal != Math.floor(idVal)) {
            view.showMessage("El ID debe ser un número entero mayor que cero.", true);
            return;
        }
        if (name.isEmpty() || unit.isEmpty()) {
            view.showMessage("Nombre y unidad son obligatorios.", true);
            return;
        }
        if (stock == null || stock < 0 || minStock == null || minStock < 0 || unitCost == null || unitCost < 0) {
            view.showMessage("Stock, stock mínimo y costo unitario deben ser números >= 0.", true);
            return;
        }

        int id = idVal.intValue();
        try {
            Ingredient ingredient = new Ingredient(id, name, unit, stock, minStock, unitCost);
            boolean isEditing = view.isIngredientIdLocked();

            if (isEditing) {
                ingredientManager.updateIngredient(ingredient);
                view.showMessage("Ingrediente '" + name + "' actualizado correctamente.");
            } else {
                recipeService.createIngredient(ingredient);
                view.showMessage("Ingrediente '" + name + "' creado correctamente.");
            }

            ingredients = recipeService.getIngredients();
            fillOptions();
            refreshIngredientsTable();
            prepareNewIngredient();
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage(), true);
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el ingrediente.", true);
        }
    }

    private void deleteIngredient() {
        Ingredient ing = selectedTableIngredient();
        if (ing == null) {
            view.showMessage("Selecciona un ingrediente de la tabla para eliminar.", true);
            return;
        }

        if (!view.confirmAction("Eliminar ingrediente",
                "¿Eliminar el ingrediente \"" + ing.getName() + "\"? Esto puede afectar recetas que lo usen.")) {
            return;
        }

        try {
            ingredientManager.deleteIngredient(ing.getId());
            ingredients = recipeService.getIngredients();
            fillOptions();
            refreshIngredientsTable();
            prepareNewIngredient();
            view.showMessage("Ingrediente '" + ing.getName() + "' eliminado.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el ingrediente.", true);
        }
    }
}
