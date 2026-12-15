/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PackagingMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPackaging;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class PackagingController {

    private final FrmPackaging view;
    private final PackagingMongoManager packagingManager;
    private List<Packaging> packagingList = new ArrayList<>();

    public PackagingController(FrmPackaging view) {
        this.view = view;
        this.packagingManager = new PackagingMongoManager();
        this.view.setAddListener(event -> addPackaging());
        this.view.setUpdateListener(event -> updatePackaging());
        this.view.setDeleteListener(event -> deletePackaging());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadPackaging();
    }

    private void loadPackaging() {
        try {
            packagingList = packagingManager.readPackaging();
            refreshTable();
            view.showMessage(packagingList.size() + " empaques registrados.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private Packaging readPackagingFromForm() {
        double unitCost;
        int quantity;

        try {
            unitCost = Double.parseDouble(
                    view.getUnitCostText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El costo unitario debe ser un número.");
        }

        try {
            quantity = Integer.parseInt(view.getQuantityText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser un número entero.");
        }

        return new Packaging(view.getTypeText(), unitCost, quantity);
    }

    private void addPackaging() {
        try {
            Packaging packaging = readPackagingFromForm();

            if (packagingManager.findByType(packaging.getPackagingType())
                    != null) {
                view.showMessage("Ya existe un empaque con ese tipo.");
                return;
            }

            packagingManager.savePackaging(packaging);
            view.clearForm();
            loadPackaging();
            view.showMessage("Empaque agregado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el empaque en MongoDB.");
        }
    }

    private void updatePackaging() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= packagingList.size()) {
            view.showMessage("Seleccione un empaque de la tabla.");
            return;
        }

        String type = packagingList.get(row).getPackagingType();
        if (!view.getTypeText().trim().equals(type)) {
            view.showMessage("No se puede cambiar el tipo. "
                    + "Elimine el empaque y cree uno nuevo.");
            return;
        }

        try {
            packagingManager.savePackaging(readPackagingFromForm());
            view.clearForm();
            loadPackaging();
            view.showMessage("Empaque actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar el empaque en MongoDB.");
        }
    }

    private void deletePackaging() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= packagingList.size()) {
            view.showMessage("Seleccione un empaque de la tabla.");
            return;
        }

        try {
            if (packagingManager.deleteByType(
                    packagingList.get(row).getPackagingType())) {
                view.clearForm();
                loadPackaging();
                view.showMessage("Empaque eliminado correctamente.");
            } else {
                view.showMessage("No se encontró el empaque en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el empaque en MongoDB.");
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage(" ");
    }

    private void fillFormFromSelection() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= packagingList.size()) {
            return;
        }

        Packaging selected = packagingList.get(row);
        view.setTypeText(selected.getPackagingType());
        view.setUnitCostText(String.valueOf(selected.getUnitCost()));
        view.setQuantityText(String.valueOf(selected.getQuantity()));
    }

    private void refreshTable() {
        String[] columns = {"#", "Tipo", "Costo unitario", "Cantidad"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < packagingList.size(); i++) {
            Packaging packaging = packagingList.get(i);
            model.addRow(new Object[]{
                i + 1,
                packaging.getPackagingType(),
                packaging.getUnitCost(),
                packaging.getQuantity()
            });
        }

        view.setTableModel(model);
    }
}
