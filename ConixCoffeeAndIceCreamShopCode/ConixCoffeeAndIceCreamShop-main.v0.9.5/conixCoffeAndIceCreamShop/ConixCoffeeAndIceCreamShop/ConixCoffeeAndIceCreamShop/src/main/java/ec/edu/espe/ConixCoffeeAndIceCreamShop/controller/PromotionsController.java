/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Promotion;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PromotionMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPromotions;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class PromotionsController {

    private final FrmPromotions view;
    private final PromotionMongoManager promotionManager;
    private List<String> names = new ArrayList<>();

    public PromotionsController(FrmPromotions view) {
        this.view = view;
        this.promotionManager = new PromotionMongoManager();
        this.view.setAddListener(event -> addPromotion());
        this.view.setUpdateListener(event -> updatePromotion());
        this.view.setDeleteListener(event -> deletePromotion());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadPromotions();
    }

    private void loadPromotions() {
        try {
            names = promotionManager.readPromotionNames();
            refreshTable();
            view.showMessage(names.size() + " promociones registradas.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private Promotion readPromotionFromForm() {
        double discount;

        try {
            discount = Double.parseDouble(
                    view.getDiscountText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El descuento debe ser un número.");
        }

        return new Promotion(view.isValidSelected(), discount);
    }

    private void addPromotion() {
        String name = view.getNameText().trim();

        try {
            Promotion promotion = readPromotionFromForm();

            if (promotionManager.findPromotion(name) != null) {
                view.showMessage("Ya existe una promoción con ese nombre.");
                return;
            }

            promotionManager.savePromotion(name, promotion);
            view.clearForm();
            loadPromotions();
            view.showMessage("Promoción agregada correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar la promoción en MongoDB.");
        }
    }

    private void updatePromotion() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione una promoción de la tabla.");
            return;
        }

        String name = names.get(row);
        if (!view.getNameText().trim().equals(name)) {
            view.showMessage("No se puede cambiar el nombre. "
                    + "Elimine la promoción y cree una nueva.");
            return;
        }

        try {
            promotionManager.savePromotion(name, readPromotionFromForm());
            view.clearForm();
            loadPromotions();
            view.showMessage("Promoción actualizada correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar la promoción en MongoDB.");
        }
    }

    private void deletePromotion() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione una promoción de la tabla.");
            return;
        }

        try {
            if (promotionManager.deletePromotion(names.get(row))) {
                view.clearForm();
                loadPromotions();
                view.showMessage("Promoción eliminada correctamente.");
            } else {
                view.showMessage("No se encontró la promoción en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar la promoción en MongoDB.");
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage(" ");
    }

    private void fillFormFromSelection() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            return;
        }

        Promotion promotion = promotionManager.findPromotion(names.get(row));
        if (promotion == null) {
            return;
        }

        view.setNameText(names.get(row));
        view.setDiscountText(String.valueOf(promotion.getDiscountPercentage()));
        view.setValidSelected(promotion.isValid());
    }

    private void refreshTable() {
        String[] columns = {"#", "Nombre", "Descuento (%)", "Vigente"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < names.size(); i++) {
            Promotion promotion = promotionManager.findPromotion(names.get(i));
            model.addRow(new Object[]{
                i + 1,
                names.get(i),
                promotion.getDiscountPercentage(),
                promotion.isValid() ? "Sí" : "No"
            });
        }

        view.setTableModel(model);
    }
}
