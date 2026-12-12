/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Employee;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.EmployeeMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmEmployees;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class EmployeesController {

    private final FrmEmployees view;
    private final EmployeeMongoManager employeeManager;
    private List<Employee> employees = new ArrayList<>();

    public EmployeesController(FrmEmployees view) {
        this.view = view;
        this.employeeManager = new EmployeeMongoManager();
        this.view.setAddListener(event -> addEmployee());
        this.view.setToggleListener(event -> toggleClockedIn());
        this.view.setDeleteListener(event -> deleteEmployee());
        this.view.setRefreshListener(event -> load(" "));
    }

    public void start() {
        view.setVisible(true);
        load(" ");
    }

    private void load(String messageAfter) {
        view.showMessage("Cargando empleados...");

        new SwingWorker<List<Employee>, Void>() {
            @Override
            protected List<Employee> doInBackground() {
                return employeeManager.readEmployees();
            }

            @Override
            protected void done() {
                try {
                    employees = get();
                    showEmployees();
                    view.showMessage(messageAfter.isBlank()
                            ? employees.size() + " empleados."
                            : messageAfter);
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar los empleados.");
                }
            }
        }.execute();
    }

    private void showEmployees() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Usuario", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Employee employee : employees) {
            model.addRow(new Object[]{
                employee.getUsername(),
                employee.isClockedIn() ? "En turno" : "Fuera de turno"
            });
        }

        view.setEmployeesModel(model);
    }

    private void addEmployee() {
        Employee employee;

        try {
            employee = new Employee(view.getUsername(), view.getPassword(),
                    false);
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
            return;
        }

        view.showMessage("Guardando empleado...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                if (employeeManager.findByUsername(employee.getUsername())
                        != null) {
                    return false;
                }
                employeeManager.createEmployee(employee);
                return true;
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        view.clearForm();
                        load("Empleado agregado.");
                    } else {
                        view.showMessage("Ya existe un empleado con ese usuario.");
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo guardar el empleado.");
                }
            }
        }.execute();
    }

    private void toggleClockedIn() {
        String username = view.getSelectedUsername();

        if (username == null) {
            view.showMessage("Seleccione un empleado.");
            return;
        }

        boolean clockedIn = false;
        for (Employee employee : employees) {
            if (employee.getUsername().equals(username)) {
                clockedIn = employee.isClockedIn();
            }
        }

        boolean newState = !clockedIn;

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return employeeManager.updateClockedIn(username, newState);
            }

            @Override
            protected void done() {
                try {
                    get();
                    load(newState ? "Entrada registrada." : "Salida registrada.");
                } catch (Exception e) {
                    view.showMessage("No se pudo actualizar el empleado.");
                }
            }
        }.execute();
    }

    private void deleteEmployee() {
        String username = view.getSelectedUsername();

        if (username == null) {
            view.showMessage("Seleccione un empleado.");
            return;
        }

        if (!view.confirm("¿Eliminar al empleado " + username + "?")) {
            return;
        }

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return employeeManager.deleteEmployee(username);
            }

            @Override
            protected void done() {
                try {
                    get();
                    load("Empleado eliminado.");
                } catch (Exception e) {
                    view.showMessage("No se pudo eliminar el empleado.");
                }
            }
        }.execute();
    }
}
