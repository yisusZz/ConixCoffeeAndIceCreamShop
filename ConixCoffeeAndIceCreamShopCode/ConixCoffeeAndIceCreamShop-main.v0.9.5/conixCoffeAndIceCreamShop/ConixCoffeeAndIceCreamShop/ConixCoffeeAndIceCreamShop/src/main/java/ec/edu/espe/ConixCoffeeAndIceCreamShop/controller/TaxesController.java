/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.TaxMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmTaxes;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class TaxesController {

    private final FrmTaxes view;
    private final TaxMongoManager taxManager;
    private List<String> names = new ArrayList<>();

    public TaxesController(FrmTaxes view) {
        this.view = view;
        this.taxManager = new TaxMongoManager();
        this.view.setAddListener(event -> addTax());
        this.view.setUpdateListener(event -> updateTax());
        this.view.setDeleteListener(event -> deleteTax());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadTaxes();
    }

    private void loadTaxes() {
        try {
            names = taxManager.readTaxNames();
            refreshTable();
            view.showMessage(names.size() + " impuestos registrados.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private Tax readTaxFromForm() {
        double rate;

        try {
            rate = Double.parseDouble(
                    view.getRateText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La tasa debe ser un número.");
        }

        return new Tax(rate);
    }

    private void addTax() {
        String name = view.getNameText().trim();

        try {
            Tax tax = readTaxFromForm();

            if (taxManager.findTax(name) != null) {
                view.showMessage("Ya existe un impuesto con ese nombre.");
                return;
            }

            taxManager.saveTax(name, tax);
            view.clearForm();
            loadTaxes();
            view.showMessage("Impuesto agregado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el impuesto en MongoDB.");
        }
    }

    private void updateTax() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione un impuesto de la tabla.");
            return;
        }

        String name = names.get(row);
        if (!view.getNameText().trim().equals(name)) {
            view.showMessage("No se puede cambiar el nombre. "
                    + "Elimine el impuesto y cree uno nuevo.");
            return;
        }

        try {
            taxManager.saveTax(name, readTaxFromForm());
            view.clearForm();
            loadTaxes();
            view.showMessage("Impuesto actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar el impuesto en MongoDB.");
        }
    }

    private void deleteTax() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione un impuesto de la tabla.");
            return;
        }

        try {
            if (taxManager.deleteTax(names.get(row))) {
                view.clearForm();
                loadTaxes();
                view.showMessage("Impuesto eliminado correctamente.");
            } else {
                view.showMessage("No se encontró el impuesto en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el impuesto en MongoDB.");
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

        Tax tax = taxManager.findTax(names.get(row));
        if (tax == null) {
            return;
        }

        view.setNameText(names.get(row));
        view.setRateText(String.valueOf(tax.getTaxRate()));
    }

    private void refreshTable() {
        String[] columns = {"#", "Nombre", "Tasa (%)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < names.size(); i++) {
            Tax tax = taxManager.findTax(names.get(i));
            model.addRow(new Object[]{
                i + 1,
                names.get(i),
                tax.getTaxRate()
            });
        }

        view.setTableModel(model);
    }
}
