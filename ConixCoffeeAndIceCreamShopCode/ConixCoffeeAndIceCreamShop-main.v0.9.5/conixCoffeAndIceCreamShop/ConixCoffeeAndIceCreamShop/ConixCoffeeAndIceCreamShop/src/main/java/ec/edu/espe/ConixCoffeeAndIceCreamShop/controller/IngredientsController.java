/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.RecipeMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmIngredients;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class IngredientsController {

    private final FrmIngredients view;
    private final IngredientMongoManager ingredientManager;
    private final RecipeMongoManager recipeManager;
    private List<Ingredient> ingredients = new ArrayList<>();

    public IngredientsController(FrmIngredients view) {
        this.view = view;
        this.ingredientManager = new IngredientMongoManager();
        this.recipeManager = new RecipeMongoManager();
        this.view.setAddListener(event -> addIngredient());
        this.view.setUpdateListener(event -> updateIngredient());
        this.view.setDeleteListener(event -> deleteIngredient());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadIngredients();
    }

    private void loadIngredients() {
        try {
            ingredients = ingredientManager.readIngredients();
            refreshTable();
            view.showMessage(ingredients.size() + " ingredientes registrados.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private double readNumber(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo " + fieldName + " debe ser un número.");
        }
    }

    private int readId() {
        try {
            return Integer.parseInt(view.getIdText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El ID debe ser un número entero.");
        }
    }

    private Ingredient readIngredientFromForm() {
        return new Ingredient(readId(),
                view.getNameText(),
                view.getUnitText(),
                readNumber(view.getStockText(), "Stock"),
                readNumber(view.getMinimumStockText(), "Stock mínimo"),
                readNumber(view.getUnitCostText(), "Costo unitario"));
    }

    private void addIngredient() {
        try {
            Ingredient ingredient = readIngredientFromForm();

            if (ingredientManager.findIngredientById(ingredient.getId())
                    != null) {
                view.showMessage("Ya existe un ingrediente con ese ID.");
                return;
            }

            ingredientManager.createIngredient(ingredient);
            view.clearForm();
            loadIngredients();
            view.showMessage("Ingrediente agregado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el ingrediente en MongoDB.");
        }
    }

    private void updateIngredient() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= ingredients.size()) {
            view.showMessage("Seleccione un ingrediente de la tabla.");
            return;
        }

        int originalId = ingredients.get(row).getId();
        if (!view.getIdText().trim().equals(String.valueOf(originalId))) {
            view.showMessage("No se puede cambiar el ID. "
                    + "Elimine el ingrediente y cree uno nuevo.");
            return;
        }

        try {
            if (ingredientManager.updateIngredient(readIngredientFromForm())) {
                view.clearForm();
                loadIngredients();
                view.showMessage("Ingrediente actualizado correctamente.");
            } else {
                view.showMessage("No se encontró el ingrediente en MongoDB.");
            }
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar el ingrediente en MongoDB.");
        }
    }

    private void deleteIngredient() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= ingredients.size()) {
            view.showMessage("Seleccione un ingrediente de la tabla.");
            return;
        }

        int id = ingredients.get(row).getId();

        try {
            for (Recipe recipe : recipeManager.readRecipes()) {
                if (recipe.hasIngredient(id)) {
                    view.showMessage("No se puede eliminar: "
                            + "el ingrediente se usa en una receta.");
                    return;
                }
            }

            if (ingredientManager.deleteIngredient(id)) {
                view.clearForm();
                loadIngredients();
                view.showMessage("Ingrediente eliminado correctamente.");
            } else {
                view.showMessage("No se encontró el ingrediente en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el ingrediente en MongoDB.");
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage(" ");
    }

    private void fillFormFromSelection() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= ingredients.size()) {
            return;
        }

        Ingredient selected = ingredients.get(row);
        view.setIdText(String.valueOf(selected.getId()));
        view.setNameText(selected.getName());
        view.setUnitText(selected.getUnit());
        view.setStockText(String.valueOf(selected.getStock()));
        view.setMinimumStockText(String.valueOf(selected.getMinimumStock()));
        view.setUnitCostText(String.valueOf(selected.getUnitCost()));
    }

    private void refreshTable() {
        String[] columns = {"#", "ID", "Nombre", "Unidad", "Stock",
            "Stock mínimo", "Costo unitario"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ingredient = ingredients.get(i);
            model.addRow(new Object[]{
                i + 1,
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit(),
                ingredient.getStock(),
                ingredient.getMinimumStock(),
                ingredient.getUnitCost()
            });
        }

        view.setTableModel(model);
    }
}
