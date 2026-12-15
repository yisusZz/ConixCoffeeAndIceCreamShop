/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Shift;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ShiftMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmShifts;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class ShiftsController {

    private final FrmShifts view;
    private final ShiftMongoManager shiftManager;
    private List<String> names = new ArrayList<>();

    public ShiftsController(FrmShifts view) {
        this.view = view;
        this.shiftManager = new ShiftMongoManager();
        this.view.setAddListener(event -> addShift());
        this.view.setUpdateListener(event -> updateShift());
        this.view.setDeleteListener(event -> deleteShift());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadShifts();
    }

    private void loadShifts() {
        try {
            names = shiftManager.readShiftNames();
            refreshTable();
            view.showMessage(names.size() + " turnos registrados.");
        } catch (RuntimeException e) {
            view.showMessage("No se pudo cargar la información de MongoDB.");
        }
    }

    private Shift readShiftFromForm() {
        try {
            return new Shift(LocalTime.parse(view.getStartText().trim()),
                    LocalTime.parse(view.getEndText().trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Use el formato HH:mm, por ejemplo 07:30.");
        }
    }

    private void addShift() {
        String name = view.getNameText().trim();

        try {
            Shift shift = readShiftFromForm();

            if (shiftManager.findShift(name) != null) {
                view.showMessage("Ya existe un turno con ese nombre.");
                return;
            }

            shiftManager.saveShift(name, shift);
            view.clearForm();
            loadShifts();
            view.showMessage("Turno agregado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo guardar el turno en MongoDB.");
        }
    }

    private void updateShift() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione un turno de la tabla.");
            return;
        }

        String name = names.get(row);
        if (!view.getNameText().trim().equals(name)) {
            view.showMessage("No se puede cambiar el nombre. "
                    + "Elimine el turno y cree uno nuevo.");
            return;
        }

        try {
            shiftManager.saveShift(name, readShiftFromForm());
            view.clearForm();
            loadShifts();
            view.showMessage("Turno actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        } catch (RuntimeException e) {
            view.showMessage("No se pudo actualizar el turno en MongoDB.");
        }
    }

    private void deleteShift() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= names.size()) {
            view.showMessage("Seleccione un turno de la tabla.");
            return;
        }

        try {
            if (shiftManager.deleteShift(names.get(row))) {
                view.clearForm();
                loadShifts();
                view.showMessage("Turno eliminado correctamente.");
            } else {
                view.showMessage("No se encontró el turno en MongoDB.");
            }
        } catch (RuntimeException e) {
            view.showMessage("No se pudo eliminar el turno en MongoDB.");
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

        Shift shift = shiftManager.findShift(names.get(row));
        if (shift == null) {
            return;
        }

        view.setNameText(names.get(row));
        view.setStartText(shift.getStartTime().toString());
        view.setEndText(shift.getEndTime().toString());
    }

    private void refreshTable() {
        String[] columns = {"#", "Nombre", "Entrada", "Salida", "Horas"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < names.size(); i++) {
            Shift shift = shiftManager.findShift(names.get(i));
            model.addRow(new Object[]{
                i + 1,
                names.get(i),
                shift.getStartTime(),
                shift.getEndTime(),
                shift.calculateShiftHours()
            });
        }

        view.setTableModel(model);
    }
}
