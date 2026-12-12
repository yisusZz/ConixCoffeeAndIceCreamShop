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
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PackagingMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.TaxMongoManager;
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
    private final CustomerMongoManager customerManager;
    private final OrderMongoManager orderManager;
    private final TaxMongoManager taxManager;
    private final PackagingMongoManager packagingManager;
    private final OrderService orderService;

    private List<Product> products = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<TaxPreset> taxPresets = new ArrayList<>();
    private List<Packaging> packagingPresets = new ArrayList<>();
    private Order order = new Order();
    private boolean fillingPresets = false;

    private static class TaxPreset {
        final String name;
        final double rate;

        TaxPreset(String name, double rate) {
            this.name = name;
            this.rate = rate;
        }
    }

    public NewOrderController(FrmNewOrder view) {
        this.view = view;
        this.productManager = new ProductMongoManager();
        this.customerManager = new CustomerMongoManager();
        this.orderManager = new OrderMongoManager();
        this.taxManager = new TaxMongoManager();
        this.packagingManager = new PackagingMongoManager();
        this.orderService = new OrderService();

        this.view.setAddListener(event -> addProduct());
        this.view.setRemoveListener(event -> removeProduct());
        this.view.setIncrementQtyListener(event -> changeQuantity(1));
        this.view.setDecrementQtyListener(event -> changeQuantity(-1));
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
        this.view.setCalculateListener(event -> calculateTotals());
        this.view.setReceiptListener(event -> showReceipt());
        this.view.setSaveListener(event -> saveOrder());
        this.view.setNewOrderListener(event -> newOrder());
    }

    public void start() {
        view.setVisible(true);
        loadInitialData();
    }

    private void loadInitialData() {
        view.showMessage("Cargando...");

        new SwingWorker<Void, Void>() {
            private List<TaxPreset> loadedTaxes = new ArrayList<>();

            @Override
            protected Void doInBackground() {
                products = productManager.readProducts();
                customers = customerManager.readCustomers();
                packagingPresets = packagingManager.readPackaging();
                for (String name : taxManager.readTaxNames()) {
                    Tax t = taxManager.findTax(name);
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
                    fillOptions();
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información.", true);
                }
            }
        }.execute();
    }

    private void fillOptions() {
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

        if (products.isEmpty()) {
            view.showMessage("No hay productos registrados.", true);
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

    private void applyTaxPreset() {
        int idx = view.getSelectedTaxPresetIndex();
        if (idx > 0 && idx - 1 < taxPresets.size()) {
            view.setTaxText(String.format("%.2f", taxPresets.get(idx - 1).rate));
            calculateTotals();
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
            calculateTotals();
        }
    }

    private void addProduct() {
        Product product = selectedProduct();
        if (product == null) {
            view.showMessage("Seleccione un producto.", true);
            return;
        }

        int quantity;
        double itemDiscount;
        try {
            quantity = Integer.parseInt(view.getQuantityText().trim());
        } catch (NumberFormatException e) {
            view.showMessage("La cantidad debe ser un número entero.", true);
            return;
        }

        if (quantity <= 0) {
            view.showMessage("La cantidad debe ser mayor que cero.", true);
            return;
        }

        try {
            String discText = view.getItemDiscountText().trim().replace(',', '.');
            itemDiscount = discText.isEmpty() ? 0.0 : Double.parseDouble(discText);
        } catch (NumberFormatException e) {
            view.showMessage("El descuento debe ser un número.", true);
            return;
        }

        try {
            OrderDetail existing = findDetail(product, itemDiscount);
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                existing.calculateSubtotal();
            } else {
                orderService.addProduct(order, new OrderDetail(
                        product, quantity, product.calculateFinalPrice(), itemDiscount));
            }

            view.resetQuantity();
            if (refresh()) {
                view.showMessage("Producto agregado al pedido.");
            }
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage(), true);
        }
    }

    private void changeQuantity(int delta) {
        int row = view.getSelectedRow();
        List<OrderDetail> details = orderService.getOrderDetails(order);
        if (row < 0 || row >= details.size()) {
            view.showMessage("Seleccione un producto de la tabla.", true);
            return;
        }

        OrderDetail detail = details.get(row);
        int newQty = detail.getQuantity() + delta;
        if (newQty <= 0) {
            orderService.removeProduct(order, detail);
            if (order.getDiscount() > order.calculateOrderSubtotal()) {
                order.setDiscount(0.0);
                view.setGeneralDiscountText("0");
            }
            refresh();
            view.showMessage("Producto quitado del pedido.");
            return;
        }

        detail.setQuantity(newQty);
        detail.calculateSubtotal();
        if (order.getDiscount() > order.calculateOrderSubtotal()) {
            order.setDiscount(0.0);
            view.setGeneralDiscountText("0");
        }
        refresh();
        view.setSelectedRow(row);
        view.showMessage("Cantidad actualizada a " + newQty + ".");
    }

    private OrderDetail findDetail(Product product, double discountPct) {
        for (OrderDetail detail : orderService.getOrderDetails(order)) {
            if (detail.getProduct().getId() == product.getId()
                    && Double.compare(detail.getDiscountPercentage(), discountPct) == 0) {
                return detail;
            }
        }
        return null;
    }

    private void removeProduct() {
        int row = view.getSelectedRow();
        List<OrderDetail> details = orderService.getOrderDetails(order);

        if (row < 0 || row >= details.size()) {
            view.showMessage("Seleccione un producto de la tabla.", true);
            return;
        }

        orderService.removeProduct(order, details.get(row));
        if (order.getDiscount() > order.calculateOrderSubtotal()) {
            order.setDiscount(0.0);
            view.setGeneralDiscountText("0");
        }
        if (refresh()) {
            view.showMessage("Producto quitado del pedido.");
        }
    }

    private void calculateTotals() {
        if (refresh()) {
            view.showMessage("Total calculado.");
        }
    }

    private void showReceipt() {
        if (order.isEmpty()) {
            view.showMessage("Agregue al menos un producto.", true);
            return;
        }
        if (!refresh()) {
            return;
        }

        int customerIdx = view.getSelectedCustomerIndex();
        String customerName = "Consumidor final";
        if (customerIdx > 0 && customerIdx - 1 < customers.size()) {
            customerName = customers.get(customerIdx - 1).getName();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("     CONIX COFFEE & ICE CREAM SHOP\n");
        sb.append("=========================================\n");
        sb.append("Cliente: ").append(customerName).append("\n");
        sb.append("Estado:  ").append(view.getSelectedStatus()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-18s %4s %8s %8s\n", "Producto", "Cant", "P.Unit", "Total"));
        sb.append("-----------------------------------------\n");
        for (OrderDetail d : orderService.getOrderDetails(order)) {
            String prodName = d.getProduct().getName();
            if (prodName.length() > 18) {
                prodName = prodName.substring(0, 17) + ".";
            }
            sb.append(String.format("%-18s %4d %8.2f %8.2f\n",
                    prodName, d.getQuantity(), d.getUnitPrice(), d.calculateTotal()));
        }
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-28s $%8.2f\n", "Subtotal:", orderService.calculateSubtotal(order)));
        sb.append(String.format("%-28s-$%8.2f\n", "Descuento:", order.calculateDiscount()));
        sb.append(String.format("%-28s $%8.2f\n", "IVA:", order.addTaxTotal()));
        sb.append(String.format("%-28s $%8.2f\n", "Empaque:", order.addPackagingTotalCost()));
        sb.append("=========================================\n");
        sb.append(String.format("%-28s $%8.2f\n", "TOTAL A PAGAR:", orderService.calculateTotal(order)));
        sb.append("=========================================\n");

        view.showReceiptDialog("Comprobante", sb.toString());
    }

    private void saveOrder() {
        if (order.isEmpty()) {
            view.showMessage("Agregue al menos un producto al pedido.", true);
            return;
        }
        if (!refresh()) {
            return;
        }

        int customerIdx = view.getSelectedCustomerIndex();
        String customerName = "Consumidor final";
        String customerEmail = "";
        if (customerIdx > 0 && customerIdx - 1 < customers.size()) {
            Customer c = customers.get(customerIdx - 1);
            customerName = c.getName();
            customerEmail = c.getEmail();
        }

        final String finalName = customerName;
        final String finalEmail = customerEmail;
        final String status = view.getSelectedStatus();
        final Order orderToSave = order;

        view.showMessage("Guardando pedido...");

        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return orderManager.createOrder(finalName, finalEmail, status, orderToSave);
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    newOrder();
                    view.showMessage("Pedido #" + id + " guardado.");
                } catch (Exception e) {
                    view.showMessage("No se pudo guardar el pedido.", true);
                }
            }
        }.execute();
    }

    private void newOrder() {
        order = new Order();
        view.setSelectedCustomerIndex(0);
        view.setSelectedStatus("Pendiente");
        view.resetQuantity();
        view.setGeneralDiscountText("0");
        view.setTaxText("15");
        view.setPackagingTypeText("Estándar");
        view.setPackagingCostText("0");
        view.setPackagingQtyText("0");
        if (refresh()) {
            view.showMessage("Nuevo pedido iniciado.");
        }
    }

    private boolean refresh() {
        view.setTableModel(buildOrderModel());
        view.setItemCount(orderService.calculateTotalItems(order));

        try {
            String discText = view.getGeneralDiscountText().trim().replace(',', '.');
            double discount = discText.isEmpty() ? 0.0 : Double.parseDouble(discText);
            orderService.applyDiscount(order, discount);
        } catch (NumberFormatException e) {
            view.showMessage("El descuento general debe ser un número.", true);
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage("El descuento no puede ser negativo ni mayor al subtotal.", true);
            return false;
        }

        try {
            String text = view.getTaxText().trim().replace(',', '.');
            double taxRate = text.isEmpty() ? 0 : Double.parseDouble(text);
            orderService.configureTax(order, taxRate);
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
            orderService.configurePackaging(order, pkgType, pkgCost, pkgQty);
        } catch (NumberFormatException e) {
            view.showMessage("Costo y cantidad de empaque deben ser numéricos.", true);
            return false;
        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage(), true);
            return false;
        }

        double subtotal = orderService.calculateSubtotal(order);
        double discount = order.calculateDiscount();
        double tax = order.addTaxTotal();
        double packaging = order.addPackagingTotalCost();
        double total = orderService.calculateTotal(order);

        view.setTotals(
                String.format("Subtotal: $%.2f", subtotal),
                String.format("Descuento: $%.2f", discount),
                String.format("IVA: $%.2f", tax),
                String.format("Empaque: $%.2f", packaging),
                String.format("Total: $%.2f", total)
        );

        return true;
    }

    private DefaultTableModel buildOrderModel() {
        String[] columns = {"Producto", "Cantidad", "Precio unit.",
            "Desc. %", "Subtotal", "Total línea"};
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
                String.format("$%.2f", detail.getUnitPrice()),
                String.format("%.1f%%", detail.getDiscountPercentage()),
                String.format("$%.2f", detail.calculateSubtotal()),
                String.format("$%.2f", detail.calculateTotal())
            });
        }

        return model;
    }
}
