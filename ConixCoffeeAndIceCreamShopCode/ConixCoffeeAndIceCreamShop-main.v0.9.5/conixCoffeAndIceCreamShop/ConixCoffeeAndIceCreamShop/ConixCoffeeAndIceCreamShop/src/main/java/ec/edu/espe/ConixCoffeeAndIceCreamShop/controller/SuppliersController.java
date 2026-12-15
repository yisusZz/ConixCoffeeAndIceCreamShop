/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Supplier;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.SupplierMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmSuppliers;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class SuppliersController {

    private final FrmSuppliers view;
    private final SupplierMongoManager supplierManager;
    private List<Supplier> suppliers = new ArrayList<>();

    public SuppliersController(FrmSuppliers view) {
        this.view = view;
        this.supplierManager = new SupplierMongoManager();
        this.view.setAddListener(event -> addSupplier());
        this.view.setUpdateListener(event -> updateSupplier());
        this.view.setDeleteListener(event -> deleteSupplier());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadSuppliers();
    }

    private void loadSuppliers() {
        try {
            suppliers = supplierManager.readSuppliers();
            refreshTable();
            view.showMessage(suppliers.size() + " proveedores registrados.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private Supplier readSupplierFromForm() {
        return new Supplier(view.getNameText(), view.getPhoneText(),
                view.getEmailText());
    }

    private void addSupplier() {
        try {
            Supplier supplier = readSupplierFromForm();

            if (supplierManager.findByName(supplier.getName()) != null) {
                view.showMessage("Ya existe un proveedor con ese nombre.");
                return;
            }

            supplierManager.createSupplier(supplier);
            view.clearForm();
            loadSuppliers();
            view.showMessage("Proveedor agregado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el proveedor en MongoDB.");
        }
    }

    private void updateSupplier() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= suppliers.size()) {
            view.showMessage("Seleccione un proveedor de la tabla.");
            return;
        }

        String originalName = suppliers.get(row).getName();

        try {
            Supplier updated = readSupplierFromForm();

            if (!updated.getName().equals(originalName)
                    && supplierManager.findByName(updated.getName()) != null) {
                view.showMessage("Ya existe un proveedor con ese nombre.");
                return;
            }

            if (supplierManager.updateSupplier(originalName, updated)) {
                view.clearForm();
                loadSuppliers();
                view.showMessage("Proveedor actualizado correctamente.");
            } else {
                view.showMessage("No se encontró el proveedor en MongoDB.");
            }
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar el proveedor en MongoDB.");
        }
    }

    private void deleteSupplier() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= suppliers.size()) {
            view.showMessage("Seleccione un proveedor de la tabla.");
            return;
        }

        try {
            if (supplierManager.deleteByName(suppliers.get(row).getName())) {
                view.clearForm();
                loadSuppliers();
                view.showMessage("Proveedor eliminado correctamente.");
            } else {
                view.showMessage("No se encontró el proveedor en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el proveedor en MongoDB.");
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage(" ");
    }

    private void fillFormFromSelection() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= suppliers.size()) {
            return;
        }

        Supplier selected = suppliers.get(row);
        view.setNameText(selected.getName());
        view.setPhoneText(selected.getPhone());
        view.setEmailText(selected.getEmail());
    }

    private void refreshTable() {
        String[] columns = {"#", "Nombre", "Teléfono", "Correo"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < suppliers.size(); i++) {
            Supplier supplier = suppliers.get(i);
            model.addRow(new Object[]{
                i + 1,
                supplier.getName(),
                supplier.getPhone(),
                supplier.getEmail()
            });
        }

        view.setTableModel(model);
    }
}
