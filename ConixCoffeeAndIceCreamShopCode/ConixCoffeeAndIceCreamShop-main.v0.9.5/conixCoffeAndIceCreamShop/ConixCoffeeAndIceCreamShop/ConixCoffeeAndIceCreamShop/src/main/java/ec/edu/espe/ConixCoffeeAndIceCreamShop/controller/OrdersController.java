/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager.OrderRecord;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.OrderService;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmOrders;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Aleandro Fuel
 */
public class OrdersController {

    private final FrmOrders view;
    private final OrderMongoManager orderMongoManager;
    private final ProductMongoManager productMongoManager;
    private final CustomerMongoManager customerMongoManager;
    private final OrderService orderService;

    private List<Product> products = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<OrderRecord> allOrders = new ArrayList<>();
    private List<OrderRecord> filteredOrders = new ArrayList<>();

    private Order currentOrder = new Order();
    private OrderRecord selectedRecord = null;

    public OrdersController(FrmOrders view) {
        this.view = view;
        this.orderMongoManager = new OrderMongoManager();
        this.productMongoManager = new ProductMongoManager();
        this.customerMongoManager = new CustomerMongoManager();
        this.orderService = new OrderService();

        this.view.setFilterListener(event -> applyFilter());
        this.view.setSearchListener(event -> applyFilter());
        this.view.setAddDetailListener(event -> addDetail());
        this.view.setRemoveDetailListener(event -> removeDetail());
        this.view.setCalculateListener(event -> recalculate());
        this.view.setNewListener(event -> newOrder());
        this.view.setSaveListener(event -> saveOrder());
        this.view.setDeleteListener(event -> deleteOrder());
        this.view.setOrderSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelectedOrder();
            }
        });
    }

    public void start() {
        view.setVisible(true);
        loadInitialData();
    }

    private void loadInitialData() {
        view.showMessage("Cargando pedidos, clientes y productos...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                products = productMongoManager.readProducts();
                customers = customerMongoManager.readCustomers();
                allOrders = orderMongoManager.readOrders();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    fillCombos();
                    applyFilter();
                    refreshDetails();
                    view.adjustSize();
                    view.showMessage(allOrders.size() + " pedido(s) cargado(s).");
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información de MongoDB.");
                }
            }
        }.execute();
    }

    private void reloadOrders(String messageAfter) {
        new SwingWorker<List<OrderRecord>, Void>() {
            @Override
            protected List<OrderRecord> doInBackground() {
                return orderMongoManager.readOrders();
            }

            @Override
            protected void done() {
                try {
                    allOrders = get();
                    applyFilter();
                    if (messageAfter != null) {
                        view.showMessage(messageAfter);
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo actualizar la lista de pedidos.");
                }
            }
        }.execute();
    }

    private void fillCombos() {
        String[] customerOptions = new String[customers.size() + 1];
        customerOptions[0] = "Consumidor final";
        for (int i = 0; i < customers.size(); i++) {
            customerOptions[i + 1] = customers.get(i).getName()
                    + " (" + customers.get(i).getEmail() + ")";
        }
        view.setCustomerOptions(customerOptions);

        String[] productOptions = new String[products.size()];
        for (int i = 0; i < products.size(); i++) {
            productOptions[i] = products.get(i).getName() + " - $"
                    + String.format("%.2f",
                            products.get(i).calculateFinalPrice());
        }
        view.setProductOptions(productOptions);
    }

    private void applyFilter() {
        String statusFilter = view.getFilterStatus();
        String query = view.getSearchText().trim().toLowerCase();

        filteredOrders = new ArrayList<>();
        for (OrderRecord record : allOrders) {
            boolean matchesStatus = "Todos".equals(statusFilter)
                    || record.getStatus().equalsIgnoreCase(statusFilter);
            boolean matchesQuery = query.isEmpty()
                    || String.valueOf(record.getId()).contains(query)
                    || record.getCustomerName().toLowerCase().contains(query)
                    || record.getCustomerEmail().toLowerCase().contains(query);

            if (matchesStatus && matchesQuery) {
                filteredOrders.add(record);
            }
        }

        view.setOrdersTableModel(buildOrdersModel());
    }

    private void loadSelectedOrder() {
        int row = view.getSelectedOrderRow();
        if (row < 0 || row >= filteredOrders.size()) {
            return;
        }

        selectedRecord = filteredOrders.get(row);
        currentOrder = cloneOrder(selectedRecord.getOrder());

        selectCustomerInCombo(selectedRecord.getCustomerEmail());
        view.setSelectedStatus(selectedRecord.getStatus());
        view.setGeneralDiscountText(String.format("%.2f", currentOrder.getDiscount()));
        view.setTaxText(currentOrder.getTax() != null
                ? String.format("%.2f", currentOrder.getTax().getTaxRate())
                : "0");

        if (currentOrder.getPackaging() != null) {
            view.setPackagingTypeText(currentOrder.getPackaging().getPackagingType());
            view.setPackagingCostText(String.format("%.2f",
                    currentOrder.getPackaging().getUnitCost()));
            view.setPackagingQtyText(String.valueOf(
                    currentOrder.getPackaging().getQuantity()));
        } else {
            view.setPackagingTypeText("Estándar");
            view.setPackagingCostText("0");
            view.setPackagingQtyText("0");
        }

        refreshDetails();
        view.showMessage("Pedido #" + selectedRecord.getId() + " seleccionado.");
    }

    private void selectCustomerInCombo(String email) {
        if (email == null || email.isEmpty()) {
            view.setSelectedCustomerIndex(0);
            return;
        }
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getEmail().equalsIgnoreCase(email)) {
                view.setSelectedCustomerIndex(i + 1);
                return;
            }
        }
        view.setSelectedCustomerIndex(0);
    }

    private void addDetail() {
        int productIndex = view.getSelectedProductIndex();
        if (productIndex < 0 || productIndex >= products.size()) {
            view.showMessage("Seleccione un producto.");
            return;
        }

        Product product = products.get(productIndex);
        int quantity;
        double itemDiscount;

        try {
            quantity = Integer.parseInt(view.getQuantityText().trim());
        } catch (NumberFormatException e) {
            view.showMessage("La cantidad debe ser un número entero.");
            return;
        }

        try {
            String discText = view.getItemDiscountText().trim().replace(',', '.');
            itemDiscount = discText.isEmpty() ? 0.0 : Double.parseDouble(discText);
        } catch (NumberFormatException e) {
            view.showMessage("El descuento del producto debe ser un número.");
            return;
        }

        try {
            OrderDetail existing = findDetail(product, itemDiscount);
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                existing.calculateSubtotal();
            } else {
                orderService.addProduct(currentOrder, new OrderDetail(
                        product,
                        quantity,
                        product.calculateFinalPrice(),
                        itemDiscount));
            }

            view.resetQuantity();
            if (refreshDetails()) {
                view.showMessage("Producto agregado al pedido.");
            }
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        }
    }

    private OrderDetail findDetail(Product product, double discountPct) {
        for (OrderDetail detail : orderService.getOrderDetails(currentOrder)) {
            if (detail.getProduct().getId() == product.getId()
                    && Double.compare(detail.getDiscountPercentage(), discountPct) == 0) {
                return detail;
            }
        }
        return null;
    }

    private void removeDetail() {
        int row = view.getSelectedDetailRow();
        List<OrderDetail> details = orderService.getOrderDetails(currentOrder);

        if (row < 0 || row >= details.size()) {
            view.showMessage("Seleccione un producto del detalle.");
            return;
        }

        orderService.removeProduct(currentOrder, details.get(row));
        if (currentOrder.getDiscount() > currentOrder.calculateOrderSubtotal()) {
            currentOrder.setDiscount(0.0);
            view.setGeneralDiscountText("0");
        }

        if (refreshDetails()) {
            view.showMessage("Producto quitado del pedido.");
        }
    }

    private void recalculate() {
        if (refreshDetails()) {
            view.showMessage("Totales recalculados.");
        }
    }

    private void newOrder() {
        selectedRecord = null;
        currentOrder = new Order();
        view.clearOrderSelection();
        view.setSelectedCustomerIndex(0);
        view.setSelectedStatus("Pendiente");
        view.resetQuantity();
        view.setGeneralDiscountText("0");
        view.setTaxText("15");
        view.setPackagingTypeText("Estándar");
        view.setPackagingCostText("0");
        view.setPackagingQtyText("0");
        refreshDetails();
        view.showMessage("Nuevo pedido listo.");
    }

    private void saveOrder() {
        if (currentOrder.isEmpty()) {
            view.showMessage("Agregue al menos un producto al pedido.");
            return;
        }

        if (!applyOrderConfiguration()) {
            return;
        }

        int customerIdx = view.getSelectedCustomerIndex();
        String customerName = "Consumidor final";
        String customerEmail = "";
        if (customerIdx > 0 && customerIdx - 1 < customers.size()) {
            Customer customer = customers.get(customerIdx - 1);
            customerName = customer.getName();
            customerEmail = customer.getEmail();
        }

        String status = view.getSelectedStatus();
        final String finalName = customerName;
        final String finalEmail = customerEmail;
        final Order orderSnapshot = cloneOrder(currentOrder);

        view.showMessage("Guardando pedido en MongoDB...");

        if (selectedRecord == null) {
            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() {
                    return orderMongoManager.createOrder(
                            finalName, finalEmail, status, orderSnapshot);
                }

                @Override
                protected void done() {
                    try {
                        int newId = get();
                        newOrder();
                        reloadOrders("Pedido #" + newId + " guardado en MongoDB.");
                    } catch (Exception e) {
                        view.showMessage("No se pudo guardar el pedido en MongoDB.");
                    }
                }
            }.execute();
        } else {
            final int id = selectedRecord.getId();
            final String createdAt = selectedRecord.getCreatedAt();
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return orderMongoManager.updateOrder(
                            id, finalName, finalEmail, status, createdAt, orderSnapshot);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            reloadOrders("Pedido #" + id + " actualizado en MongoDB.");
                        } else {
                            view.showMessage("No se encontró el pedido en MongoDB.");
                        }
                    } catch (Exception e) {
                        view.showMessage("No se pudo actualizar el pedido en MongoDB.");
                    }
                }
            }.execute();
        }
    }

    private void deleteOrder() {
        if (selectedRecord == null) {
            view.showMessage("Seleccione un pedido de la tabla superior.");
            return;
        }

        int id = selectedRecord.getId();
        view.showMessage("Eliminando pedido #" + id + "...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return orderMongoManager.deleteOrder(id);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        newOrder();
                        reloadOrders("Pedido #" + id + " eliminado de MongoDB.");
                    } else {
                        view.showMessage("No se encontró el pedido en MongoDB.");
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo eliminar el pedido.");
                }
            }
        }.execute();
    }

    private boolean refreshDetails() {
        view.setDetailsTableModel(buildDetailsModel());
        boolean ok = applyOrderConfiguration();

        double subtotal = orderService.calculateSubtotal(currentOrder);
        double discount = currentOrder.calculateDiscount();
        double tax = currentOrder.addTaxTotal();
        double packaging = currentOrder.addPackagingTotalCost();
        double total = orderService.calculateTotal(currentOrder);

        view.setTotals(
                String.format("Subtotal: $%.2f", subtotal),
                String.format("Descuento: $%.2f", discount),
                String.format("IVA: $%.2f", tax),
                String.format("Empaque: $%.2f", packaging),
                String.format("Total: $%.2f", total)
        );
        return ok;
    }

    private boolean applyOrderConfiguration() {
        try {
            String discText = view.getGeneralDiscountText().trim().replace(',', '.');
            double discount = discText.isEmpty() ? 0.0 : Double.parseDouble(discText);
            orderService.applyDiscount(currentOrder, discount);
        } catch (NumberFormatException e) {
            view.showMessage("El descuento general debe ser un número.");
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El descuento no puede ser negativo ni mayor al subtotal.");
            return false;
        }

        try {
            String taxText = view.getTaxText().trim().replace(',', '.');
            double taxRate = taxText.isEmpty() ? 0.0 : Double.parseDouble(taxText);
            orderService.configureTax(currentOrder, taxRate);
        } catch (NumberFormatException e) {
            view.showMessage("El IVA debe ser un número.");
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El IVA debe estar entre 0 y 100.");
            return false;
        }

        try {
            String pkgType = view.getPackagingTypeText().trim();
            if (pkgType.isEmpty()) {
                pkgType = "Estándar";
            }
            String costText = view.getPackagingCostText().trim().replace(',', '.');
            double pkgCost = costText.isEmpty() ? 0.0 : Double.parseDouble(costText);
            String qtyText = view.getPackagingQtyText().trim();
            int pkgQty = qtyText.isEmpty() ? 0 : Integer.parseInt(qtyText);

            orderService.configurePackaging(currentOrder, pkgType, pkgCost, pkgQty);
        } catch (NumberFormatException e) {
            view.showMessage("Costo y cantidad de empaque deben ser numéricos.");
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());
            return false;
        }

        return true;
    }

    private DefaultTableModel buildOrdersModel() {
        String[] columns = {"ID", "Fecha", "Cliente", "Ítems", "Subtotal",
            "Descuento", "IVA", "Empaque", "Total", "Estado"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (OrderRecord record : filteredOrders) {
            Order order = record.getOrder();
            model.addRow(new Object[]{
                record.getId(),
                record.getCreatedAt(),
                record.getCustomerName(),
                order.calculateTotalItemsSold(),
                String.format("$%.2f", order.calculateOrderSubtotal()),
                String.format("$%.2f", order.calculateDiscount()),
                String.format("$%.2f", order.addTaxTotal()),
                String.format("$%.2f", order.addPackagingTotalCost()),
                String.format("$%.2f", order.calculateOrderTotal()),
                record.getStatus()
            });
        }

        return model;
    }

    private DefaultTableModel buildDetailsModel() {
        String[] columns = {"Producto", "Cantidad", "Precio unit.",
            "Desc. %", "Subtotal", "Total línea"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (OrderDetail detail : orderService.getOrderDetails(currentOrder)) {
            model.addRow(new Object[]{
                detail.getProduct().getName(),
                detail.getQuantity(),
                String.format("$%.2f", detail.getUnitPrice()),
                String.format("%.1f%%", detail.getDiscountPercentage()),
                String.format("$%.2f", detail.calculateSubtotal()),
                String.format("$%.2f", detail.calculateTotal())
            });
        }

        return model;
    }

    private Order cloneOrder(Order source) {
        Order copy = new Order();
        for (OrderDetail detail : source.getOrderDetails()) {
            copy.addOrderDetail(new OrderDetail(
                    detail.getProduct(),
                    detail.getQuantity(),
                    detail.getUnitPrice(),
                    detail.getDiscountPercentage()));
        }
        copy.setDiscount(source.getDiscount());
        if (source.getTax() != null) {
            copy.setTax(new ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax(
                    source.getTax().getTaxRate()));
        }
        if (source.getPackaging() != null) {
            copy.setPackaging(new ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging(
                    source.getPackaging().getPackagingType(),
                    source.getPackaging().getUnitCost(),
                    source.getPackaging().getQuantity()));
        }
        return copy;
    }
}
