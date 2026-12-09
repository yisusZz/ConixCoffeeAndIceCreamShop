/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.OrderService;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmNewOrder;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class NewOrderController {

    private final FrmNewOrder view;
    private final ProductMongoManager productManager;
    private final OrderMongoManager orderManager;
    private final OrderService orderService;

    private List<Product> products = new ArrayList<>();
    private Order order = new Order();

    public NewOrderController(FrmNewOrder view) {
        this.view = view;
        this.productManager = new ProductMongoManager();
        this.orderManager = new OrderMongoManager();
        this.orderService = new OrderService();
        this.view.setAddListener(event -> addProduct());
        this.view.setRemoveListener(event -> removeProduct());
        this.view.setCalculateListener(event -> calculateTotals());
        this.view.setSaveListener(event -> saveOrder());
        this.view.setNewOrderListener(event -> newOrder());
    }

    public void start() {
        view.setVisible(true);
        loadProducts();
    }

    private void loadProducts() {
        view.showMessage("Cargando...");

        new SwingWorker<List<Product>, Void>() {
            @Override
            protected List<Product> doInBackground() {
                return productManager.readProducts();
            }

            @Override
            protected void done() {
                try {
                    products = get();
                    fillOptions();
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información.");
                }
            }
        }.execute();
    }

    private void fillOptions() {
        String[] options = new String[products.size()];

        for (int i = 0; i < products.size(); i++) {
            options[i] = products.get(i).getName() + " - $"
                    + String.format("%.2f",
                    products.get(i).calculateFinalPrice());
        }

        view.setProductOptions(options);
        view.adjustSize();

        if (products.isEmpty()) {
            view.showMessage("No hay productos registrados.");
        } else {
            view.showMessage(" ");
        }

        refresh();
    }

    private Product selectedProduct() {
        int index = view.getSelectedProductIndex();

        if (index < 0 || index >= products.size()) {
            return null;
        }

        return products.get(index);
    }

    private void addProduct() {
        Product product = selectedProduct();

        if (product == null) {
            view.showMessage("Seleccione un producto.");
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(view.getQuantityText().trim());
        } catch (NumberFormatException e) {
            view.showMessage("La cantidad debe ser un número entero.");
            return;
        }

        if (quantity <= 0) {
            view.showMessage("La cantidad debe ser mayor que cero.");
            return;
        }

        try {
            OrderDetail existing = findDetail(product);

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                existing.calculateSubtotal();
            } else {
                orderService.addProduct(order, new OrderDetail(product,
                        quantity, product.calculateFinalPrice()));
            }

            view.resetQuantity();

            if (refresh()) {
                view.showMessage("Producto agregado al pedido.");
            }
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        }
    }

    private OrderDetail findDetail(Product product) {
        for (OrderDetail detail : orderService.getOrderDetails(order)) {
            if (detail.getProduct().getId() == product.getId()) {
                return detail;
            }
        }

        return null;
    }

    private void removeProduct() {
        int row = view.getSelectedRow();
        List<OrderDetail> details = orderService.getOrderDetails(order);

        if (row < 0 || row >= details.size()) {
            view.showMessage("Seleccione un producto de la tabla.");
            return;
        }

        orderService.removeProduct(order, details.get(row));
        if (refresh()) {
            view.showMessage("Producto quitado del pedido.");
        }
    }

    private void calculateTotals() {
        if (refresh()) {
            view.showMessage("Total calculado.");
        }
    }

    private void saveOrder() {
        if (order.isEmpty()) {
            view.showMessage("Agregue al menos un producto al pedido.");
            return;
        }

        if (!refresh()) {
            return;
        }

        Order orderToSave = order;
        view.showMessage("Guardando pedido...");

        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return orderManager.saveOrder(orderToSave);
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    order = new Order();
                    view.resetQuantity();
                    refresh();
                    view.showMessage("Pedido " + id + " guardado.");
                } catch (Exception e) {
                    view.showMessage("No se pudo guardar el pedido.");
                }
            }
        }.execute();
    }

    private void newOrder() {
        order = new Order();
        view.resetQuantity();
        if (refresh()) {
            view.showMessage("Nuevo pedido iniciado.");
        }
    }

    private boolean refresh() {
        view.setTableModel(buildOrderModel());

        double taxRate;

        try {
            String text = view.getTaxText().trim().replace(',', '.');
            taxRate = text.isEmpty() ? 0 : Double.parseDouble(text);
            orderService.configureTax(order, taxRate);
        } catch (NumberFormatException e) {
            view.showMessage("El IVA debe ser un número.");
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El IVA debe estar entre 0 y 100.");
            return false;
        }

        double subtotal = orderService.calculateSubtotal(order);
        double total = orderService.calculateTotal(order);

        view.setTotals(
                String.format("Subtotal: $%.2f", subtotal),
                String.format("IVA: $%.2f", order.addTaxTotal()),
                String.format("Total: $%.2f", total)
        );

        return true;
    }

    private DefaultTableModel buildOrderModel() {
        String[] columns = {"Producto", "Cantidad", "Precio unitario",
            "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (OrderDetail detail : orderService.getOrderDetails(order)) {
            model.addRow(new Object[]{
                detail.getProduct().getName(),
                detail.getQuantity(),
                String.format("%.2f", detail.getUnitPrice()),
                String.format("%.2f", detail.calculateTotal())
            });
        }

        return model;
    }
}
