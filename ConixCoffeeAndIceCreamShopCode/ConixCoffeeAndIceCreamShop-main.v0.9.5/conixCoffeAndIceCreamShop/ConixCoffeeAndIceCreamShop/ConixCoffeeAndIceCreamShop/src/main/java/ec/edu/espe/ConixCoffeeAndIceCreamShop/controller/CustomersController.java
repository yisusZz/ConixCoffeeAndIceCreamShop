/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmCustomers;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Aleandro Fuel
 */
public class CustomersController {

    private final FrmCustomers view;
    private final CustomerMongoManager customerMongoManager;

    private List<Customer> customers = new ArrayList<>();
    private List<Customer> filteredCustomers = new ArrayList<>();

    public CustomersController(FrmCustomers view) {
        this.view = view;
        this.customerMongoManager = new CustomerMongoManager();
        this.view.setSearchListener(event -> searchCustomers());
        this.view.setShowAllListener(event -> showAllCustomers());
        this.view.setAddListener(event -> addCustomer());
        this.view.setUpdateListener(event -> updateCustomer());
        this.view.setDeleteListener(event -> deleteCustomer());
        this.view.setClearListener(event -> clearForm());
        this.view.setTableSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadCustomers();
    }

    private void loadCustomers() {
        view.showMessage("Cargando...");

        new SwingWorker<List<Customer>, Void>() {
            @Override
            protected List<Customer> doInBackground() {
                return customerMongoManager.readCustomers();
            }

            @Override
            protected void done() {
                try {
                    customers = get();
                    filteredCustomers = new ArrayList<>(customers);
                    refreshTable();
                    view.adjustSize();

                    if (customers.isEmpty()) {
                        view.showMessage("No hay clientes registrados.");
                    } else {
                        view.showMessage(customers.size() + " clientes registrados.");
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información de MongoDB.");
                }
            }
        }.execute();
    }

    private void searchCustomers() {
        String query = view.getSearchText().trim().toLowerCase();

        if (query.isEmpty()) {
            showAllCustomers();
            return;
        }

        filteredCustomers = new ArrayList<>();
        for (Customer customer : customers) {
            if (customer.getName().toLowerCase().contains(query)
                    || customer.getPhone().toLowerCase().contains(query)
                    || customer.getEmail().toLowerCase().contains(query)) {
                filteredCustomers.add(customer);
            }
        }

        refreshTable();
        view.showMessage(filteredCustomers.size() + " cliente(s) encontrado(s).");
    }

    private void showAllCustomers() {
        view.setSearchText("");
        filteredCustomers = new ArrayList<>(customers);
        refreshTable();
        view.showMessage(customers.isEmpty()
                ? "No hay clientes registrados."
                : customers.size() + " clientes registrados.");
    }

    private void addCustomer() {
        Customer customer;
        try {
            customer = new Customer(
                    view.getNameText(),
                    view.getPhoneText(),
                    view.getEmailText()
            );
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
            return;
        }

        for (Customer existing : customers) {
            if (existing.getEmail().equalsIgnoreCase(customer.getEmail())) {
                view.showMessage("Ya existe un cliente con ese correo electrónico.");
                return;
            }
        }

        view.showMessage("Guardando...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                customerMongoManager.createCustomer(customer);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.clearForm();
                    view.setSearchText("");
                    loadCustomers();
                    view.showMessage("Cliente agregado correctamente.");
                } catch (Exception e) {
                    view.showMessage("No se pudo guardar el cliente en MongoDB.");
                }
            }
        }.execute();
    }

    private void updateCustomer() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= filteredCustomers.size()) {
            view.showMessage("Seleccione un cliente de la tabla.");
            return;
        }

        Customer selected = filteredCustomers.get(row);
        String originalEmail = selected.getEmail();

        Customer updated;
        try {
            updated = new Customer(
                    view.getNameText(),
                    view.getPhoneText(),
                    view.getEmailText()
            );
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
            return;
        }

        for (Customer existing : customers) {
            if (existing != selected
                    && existing.getEmail().equalsIgnoreCase(updated.getEmail())) {
                view.showMessage("Ya existe un cliente con ese correo electrónico.");
                return;
            }
        }

        view.showMessage("Actualizando...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return customerMongoManager.updateCustomer(originalEmail, updated);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        view.clearForm();
                        loadCustomers();
                        view.showMessage("Cliente actualizado correctamente.");
                    } else {
                        view.showMessage("No se encontró el cliente en MongoDB.");
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo actualizar el cliente en MongoDB.");
                }
            }
        }.execute();
    }

    private void deleteCustomer() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= filteredCustomers.size()) {
            view.showMessage("Seleccione un cliente de la tabla.");
            return;
        }

        String email = filteredCustomers.get(row).getEmail();
        view.showMessage("Eliminando...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return customerMongoManager.deleteCustomer(email);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        view.clearForm();
                        loadCustomers();
                        view.showMessage("Cliente eliminado correctamente.");
                    } else {
                        view.showMessage("No se encontró el cliente en MongoDB.");
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo eliminar el cliente en MongoDB.");
                }
            }
        }.execute();
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage(" ");
    }

    private void fillFormFromSelection() {
        int row = view.getSelectedRow();
        if (row < 0 || row >= filteredCustomers.size()) {
            return;
        }

        Customer selected = filteredCustomers.get(row);
        view.setNameText(selected.getName());
        view.setPhoneText(selected.getPhone());
        view.setEmailText(selected.getEmail());
    }

    private void refreshTable() {
        view.setTableModel(buildCustomersModel());
    }

    private DefaultTableModel buildCustomersModel() {
        String[] columns = {"#", "Nombre", "Teléfono", "Correo"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < filteredCustomers.size(); i++) {
            Customer customer = filteredCustomers.get(i);
            model.addRow(new Object[]{
                i + 1,
                customer.getName(),
                customer.getPhone(),
                customer.getEmail()
            });
        }

        return model;
    }
}
