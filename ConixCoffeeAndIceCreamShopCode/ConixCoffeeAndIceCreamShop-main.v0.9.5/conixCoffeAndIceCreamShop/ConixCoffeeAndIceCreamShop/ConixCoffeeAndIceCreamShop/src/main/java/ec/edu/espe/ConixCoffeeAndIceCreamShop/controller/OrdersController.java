/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager.OrderRecord;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PackagingMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.TaxMongoManager;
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
    private final TaxMongoManager taxMongoManager;
    private final PackagingMongoManager packagingMongoManager;
    private final OrderService orderService;

    private List<Product> products = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<OrderRecord> allOrders = new ArrayList<>();
    private List<OrderRecord> filteredOrders = new ArrayList<>();
    private List<TaxPreset> taxPresets = new ArrayList<>();
    private List<Packaging> packagingPresets = new ArrayList<>();

    private Order currentOrder = new Order();
    private OrderRecord selectedRecord = null;
    private boolean fillingPresets = false;

    private static class TaxPreset {
        final String name;
        final double rate;

        TaxPreset(String name, double rate) {
            this.name = name;
            this.rate = rate;
        }
    }

    public OrdersController(FrmOrders view) {
        this.view = view;
        this.orderMongoManager = new OrderMongoManager();
        this.productMongoManager = new ProductMongoManager();
        this.customerMongoManager = new CustomerMongoManager();
        this.taxMongoManager = new TaxMongoManager();
        this.packagingMongoManager = new PackagingMongoManager();
        this.orderService = new OrderService();

        this.view.setFilterListener(event -> applyFilter());
        this.view.setSearchListener(event -> applyFilter());
        this.view.setClearFilterListener(event -> clearFilter());
        this.view.setRefreshListener(event -> loadInitialData());

        this.view.setAddDetailListener(event -> addDetail());
        this.view.setRemoveDetailListener(event -> removeDetail());
        this.view.setIncrementQtyListener(event -> changeDetailQuantity(1));
        this.view.setDecrementQtyListener(event -> changeDetailQuantity(-1));

        this.view.setTaxPresetListener(event -> {
            if (!fillingPresets) {
                applyTaxPreset();
            }
        });
        this.view.setPackagingPresetListener(event -> {
            if (!fillingPresets) {
                applyPackagingPreset();
            }
        });
        this.view.setCalculateListener(event -> recalculate());

        this.view.setNewListener(event -> newOrder());
        this.view.setDuplicateListener(event -> duplicateOrder());
        this.view.setMarkCompletedListener(event -> markSelectedCompleted());
        this.view.setReceiptListener(event -> showReceipt());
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
        view.showMessage("Cargando pedidos, clientes, productos y configuraciones...");

        new SwingWorker<Void, Void>() {
            private List<TaxPreset> loadedTaxes = new ArrayList<>();

            @Override
            protected Void doInBackground() {
                products = productMongoManager.readProducts();
                customers = customerMongoManager.readCustomers();
                allOrders = orderMongoManager.readOrders();
                packagingPresets = packagingMongoManager.readPackaging();
                for (String name : taxMongoManager.readTaxNames()) {
                    Tax t = taxMongoManager.findTax(name);
                    if (t != null) {
                        loadedTaxes.add(new TaxPreset(name, t.getTaxRate()));
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    taxPresets = loadedTaxes;
                    fillCombos();
                    applyFilter();
                    refreshDetails();
                    view.showMessage(allOrders.size() + " pedido(s) cargado(s).");
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información de MongoDB.", true);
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
                    view.showMessage("No se pudo actualizar la lista de pedidos.", true);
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
                    + String.format("%.2f", products.get(i).calculateFinalPrice());
        }
        view.setProductOptions(productOptions);

        fillingPresets = true;
        String[] taxOptions = new String[taxPresets.size() + 1];
        taxOptions[0] = "Personalizado";
        for (int i = 0; i < taxPresets.size(); i++) {
            taxOptions[i + 1] = taxPresets.get(i).name;
        }
        view.setTaxPresetOptions(taxOptions);

        String[] pkgOptions = new String[packagingPresets.size() + 1];
        pkgOptions[0] = "Personalizado";
        for (int i = 0; i < packagingPresets.size(); i++) {
            Packaging p = packagingPresets.get(i);
            pkgOptions[i + 1] = String.format("%s ($%.2f)", p.getPackagingType(), p.getUnitCost());
        }
        view.setPackagingPresetOptions(pkgOptions);
        fillingPresets = false;
    }

    private void clearFilter() {
        view.setFilterStatus("Todos");
        view.setSearchText("");
        applyFilter();
    }

    private void applyFilter() {
        String statusFilter = view.getFilterStatus();
        String query = view.getSearchText().trim().toLowerCase();

        filteredOrders = new ArrayList<>();
        int pendingCount = 0;
        double sumTotal = 0.0;

        for (OrderRecord record : allOrders) {
            boolean matchesStatus = "Todos".equals(statusFilter)
                    || record.getStatus().equalsIgnoreCase(statusFilter);
            boolean matchesQuery = query.isEmpty()
                    || String.valueOf(record.getId()).contains(query)
                    || record.getCustomerName().toLowerCase().contains(query)
                    || record.getCustomerEmail().toLowerCase().contains(query);

            if (matchesStatus && matchesQuery) {
                filteredOrders.add(record);
                if ("Pendiente".equalsIgnoreCase(record.getStatus())) {
                    pendingCount++;
                }
                if (!"Cancelado".equalsIgnoreCase(record.getStatus())) {
                    sumTotal += record.getOrder().calculateOrderTotal();
                }
            }
        }

        view.setOrdersTableModel(buildOrdersModel());
        view.setKpis(filteredOrders.size(), pendingCount, sumTotal);
    }

    private void loadSelectedOrder() {
        int row = view.getSelectedOrderRow();
        if (row < 0 || row >= filteredOrders.size()) {
            return;
        }

        selectedRecord = filteredOrders.get(row);
        currentOrder = cloneOrder(selectedRecord.getOrder());
        view.setEditingOrderLabel("Editando pedido #" + selectedRecord.getId());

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
        view.showMessage("Pedido #" + selectedRecord.getId() + " cargado para edición.");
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

    private void applyTaxPreset() {
        int idx = view.getSelectedTaxPresetIndex();
        if (idx > 0 && idx - 1 < taxPresets.size()) {
            TaxPreset preset = taxPresets.get(idx - 1);
            view.setTaxText(String.format("%.2f", preset.rate));
            recalculate();
        }
    }

    private void applyPackagingPreset() {
        int idx = view.getSelectedPackagingPresetIndex();
        if (idx > 0 && idx - 1 < packagingPresets.size()) {
            Packaging pkg = packagingPresets.get(idx - 1);
            view.setPackagingTypeText(pkg.getPackagingType());
            view.setPackagingCostText(String.format("%.2f", pkg.getUnitCost()));
            if ("0".equals(view.getPackagingQtyText().trim()) || view.getPackagingQtyText().trim().isEmpty()) {
                view.setPackagingQtyText("1");
            }
            recalculate();
        }
    }

    private void addDetail() {
        int productIndex = view.getSelectedProductIndex();
        if (productIndex < 0 || productIndex >= products.size()) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }

        Product product = products.get(productIndex);
        int quantity;
        double itemDiscount;

        try {
            quantity = Integer.parseInt(view.getQuantityText().trim());
        } catch (NumberFormatException e) {
            view.showMessage("La cantidad debe ser un número entero.", true);
            return;
        }

        try {
            String discText = view.getItemDiscountText().trim().replace(',', '.');
            itemDiscount = discText.isEmpty() ? 0.0 : Double.parseDouble(discText);
        } catch (NumberFormatException e) {
            view.showMessage("El descuento del producto debe ser un número.", true);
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
            view.showMessage(e.getMessage(), true);
        }
    }

    private void changeDetailQuantity(int delta) {
        int row = view.getSelectedDetailRow();
        List<OrderDetail> details = orderService.getOrderDetails(currentOrder);
        if (row < 0 || row >= details.size()) {
            view.showMessage("Selecciona una fila en el detalle del pedido.", true);
            return;
        }

        OrderDetail detail = details.get(row);
        int newQty = detail.getQuantity() + delta;
        if (newQty <= 0) {
            orderService.removeProduct(currentOrder, detail);
            if (currentOrder.getDiscount() > currentOrder.calculateOrderSubtotal()) {
                currentOrder.setDiscount(0.0);
                view.setGeneralDiscountText("0");
            }
            refreshDetails();
            view.showMessage("Producto quitado del pedido.");
            return;
        }

        detail.setQuantity(newQty);
        detail.calculateSubtotal();
        if (currentOrder.getDiscount() > currentOrder.calculateOrderSubtotal()) {
            currentOrder.setDiscount(0.0);
            view.setGeneralDiscountText("0");
        }
        refreshDetails();
        view.setSelectedDetailRow(row);
        view.showMessage("Cantidad actualizada a " + newQty + ".");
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
            view.showMessage("Seleccione un producto del detalle.", true);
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
        view.setEditingOrderLabel("Nuevo pedido");
        view.setSelectedCustomerIndex(0);
        view.setSelectedStatus("Pendiente");
        view.resetQuantity();
        view.setGeneralDiscountText("0");
        view.setTaxText("15");
        view.setPackagingTypeText("Estándar");
        view.setPackagingCostText("0");
        view.setPackagingQtyText("0");
        refreshDetails();
        view.showMessage("Nuevo pedido listo para ingresar productos.");
    }

    private void duplicateOrder() {
        if (selectedRecord == null) {
            view.showMessage("Selecciona un pedido de la lista superior para duplicar.", true);
            return;
        }
        Order cloned = cloneOrder(selectedRecord.getOrder());
        String email = selectedRecord.getCustomerEmail();
        selectedRecord = null;
        currentOrder = cloned;
        view.clearOrderSelection();
        view.setEditingOrderLabel("Nuevo pedido (duplicado)");
        selectCustomerInCombo(email);
        view.setSelectedStatus("Pendiente");
        refreshDetails();
        view.showMessage("Pedido duplicado como borrador nuevo. Presiona 'Guardar pedido' para registrarlo.");
    }

    private void markSelectedCompleted() {
        if (selectedRecord == null) {
            view.showMessage("Selecciona un pedido de la lista superior.", true);
            return;
        }
        if ("Completado".equalsIgnoreCase(selectedRecord.getStatus())) {
            view.showMessage("El pedido #" + selectedRecord.getId() + " ya está completado.");
            return;
        }

        final int id = selectedRecord.getId();
        final String name = selectedRecord.getCustomerName();
        final String email = selectedRecord.getCustomerEmail();
        final String createdAt = selectedRecord.getCreatedAt();
        final Order orderSnapshot = cloneOrder(selectedRecord.getOrder());

        view.showMessage("Actualizando estado del pedido #" + id + "...");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return orderMongoManager.updateOrder(
                        id, name, email, "Completado", createdAt, orderSnapshot);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        view.setSelectedStatus("Completado");
                        reloadOrders("Pedido #" + id + " marcado como Completado.");
                    } else {
                        view.showMessage("No se encontró el pedido en MongoDB.", true);
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo actualizar el estado del pedido.", true);
                }
            }
        }.execute();
    }

    private void showReceipt() {
        if (currentOrder.isEmpty()) {
            view.showMessage("Agrega al menos un producto o selecciona un pedido para ver el comprobante.", true);
            return;
        }
        if (!applyOrderConfiguration()) {
            return;
        }

        String headerId = selectedRecord != null ? "#" + selectedRecord.getId() : "Borrador nuevo";
        String date = selectedRecord != null ? selectedRecord.getCreatedAt() : "Actual";
        int customerIdx = view.getSelectedCustomerIndex();
        String customerName = "Consumidor final";
        if (customerIdx > 0 && customerIdx - 1 < customers.size()) {
            customerName = customers.get(customerIdx - 1).getName();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("     CONIX COFFEE & ICE CREAM SHOP\n");
        sb.append("=========================================\n");
        sb.append("Pedido:  ").append(headerId).append("\n");
        sb.append("Fecha:   ").append(date).append("\n");
        sb.append("Cliente: ").append(customerName).append("\n");
        sb.append("Estado:  ").append(view.getSelectedStatus()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-18s %4s %8s %8s\n", "Producto", "Cant", "P.Unit", "Total"));
        sb.append("-----------------------------------------\n");
        for (OrderDetail d : orderService.getOrderDetails(currentOrder)) {
            String prodName = d.getProduct().getName();
            if (prodName.length() > 18) {
                prodName = prodName.substring(0, 17) + ".";
            }
            sb.append(String.format("%-18s %4d %8.2f %8.2f\n",
                    prodName, d.getQuantity(), d.getUnitPrice(), d.calculateTotal()));
        }
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-28s $%8.2f\n", "Subtotal:", orderService.calculateSubtotal(currentOrder)));
        sb.append(String.format("%-28s-$%8.2f\n", "Descuento:", currentOrder.calculateDiscount()));
        sb.append(String.format("%-28s $%8.2f\n", "IVA:", currentOrder.addTaxTotal()));
        sb.append(String.format("%-28s $%8.2f\n", "Empaque:", currentOrder.addPackagingTotalCost()));
        sb.append("=========================================\n");
        sb.append(String.format("%-28s $%8.2f\n", "TOTAL A PAGAR:", orderService.calculateTotal(currentOrder)));
        sb.append("=========================================\n");

        view.showReceiptDialog("Comprobante de pedido " + headerId, sb.toString());
    }

    private void saveOrder() {
        if (currentOrder.isEmpty()) {
            view.showMessage("Agregue al menos un producto al pedido.", true);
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
                        view.showMessage("No se pudo guardar el pedido en MongoDB.", true);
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
                            view.showMessage("No se encontró el pedido en MongoDB.", true);
                        }
                    } catch (Exception e) {
                        view.showMessage("No se pudo actualizar el pedido en MongoDB.", true);
                    }
                }
            }.execute();
        }
    }

    private void deleteOrder() {
        if (selectedRecord == null) {
            view.showMessage("Seleccione un pedido de la tabla superior.", true);
            return;
        }

        int id = selectedRecord.getId();
        if (!view.confirmAction("Eliminar pedido",
                "¿Seguro que deseas eliminar el pedido #" + id + " de forma permanente?")) {
            return;
        }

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
                        view.showMessage("No se encontró el pedido en MongoDB.", true);
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo eliminar el pedido.", true);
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
            view.showMessage("El descuento general debe ser un número.", true);
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El descuento no puede ser negativo ni mayor al subtotal.", true);
            return false;
        }

        try {
            String taxText = view.getTaxText().trim().replace(',', '.');
            double taxRate = taxText.isEmpty() ? 0.0 : Double.parseDouble(taxText);
            orderService.configureTax(currentOrder, taxRate);
        } catch (NumberFormatException e) {
            view.showMessage("El IVA debe ser un número.", true);
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El IVA debe estar entre 0 y 100.", true);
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
            view.showMessage("Costo y cantidad de empaque deben ser numéricos.", true);
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage(), true);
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
            copy.setTax(new Tax(source.getTax().getTaxRate()));
        }
        if (source.getPackaging() != null) {
            copy.setPackaging(new Packaging(
                    source.getPackaging().getPackagingType(),
                    source.getPackaging().getUnitCost(),
                    source.getPackaging().getQuantity()));
        }
        return copy;
    }
}
