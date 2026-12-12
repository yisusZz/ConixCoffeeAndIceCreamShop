/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager.OrderRecord;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPrint;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.util.List;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class PrintController {

    private static final String PRODUCTS = "Productos";
    private static final String ORDERS = "Pedidos";

    private final FrmPrint view;
    private final ProductMongoManager productManager;
    private final IngredientMongoManager ingredientManager;
    private final OrderMongoManager orderManager;

    public PrintController(FrmPrint view) {
        this.view = view;
        this.productManager = new ProductMongoManager();
        this.ingredientManager = new IngredientMongoManager();
        this.orderManager = new OrderMongoManager();
        this.view.setReportListener(event -> loadReport());
        this.view.setPrintListener(event -> print());
    }

    public void start() {
        view.setVisible(true);
        loadReport();
    }

    private void loadReport() {
        String report = view.getSelectedReport();

        view.showMessage("Cargando...");

        new SwingWorker<DefaultTableModel, Void>() {
            @Override
            protected DefaultTableModel doInBackground() {
                if (PRODUCTS.equals(report)) {
                    return buildProductsModel();
                }
                if (ORDERS.equals(report)) {
                    return buildOrdersModel();
                }

                return buildIngredientsModel();
            }

            @Override
            protected void done() {
                try {
                    DefaultTableModel model = get();

                    if (!report.equals(view.getSelectedReport())) {
                        return;
                    }

                    view.setTableModel(model);
                    view.showMessage(model.getRowCount() + " registros.");
                } catch (Exception e) {
                    view.showMessage("No se pudo cargar la información.");
                }
            }
        }.execute();
    }

    private DefaultTableModel buildProductsModel() {
        String[] columns = {"Id", "Nombre", "Precio de venta", "Costo",
            "Utilidad"};
        DefaultTableModel model = createModel(columns);

        for (Product product : productManager.readProducts()) {
            model.addRow(new Object[]{
                product.getId(),
                product.getName(),
                String.format("%.2f", product.getSellingPrice()),
                String.format("%.2f", product.getCost()),
                String.format("%.2f", product.calculateProfit())
            });
        }

        return model;
    }

    private DefaultTableModel buildOrdersModel() {
        String[] columns = {"Id", "Fecha", "Cliente", "Estado", "Artículos",
            "Subtotal", "IVA", "Total"};
        DefaultTableModel model = createModel(columns);
        List<OrderRecord> records = orderManager.readOrders();
        double grandTotal = 0;
        int totalItems = 0;

        for (int index = records.size() - 1; index >= 0; index--) {
            OrderRecord record = records.get(index);
            Order order = record.getOrder();
            double total = order.calculateOrderTotal();
            int items = order.calculateTotalItemsSold();
            grandTotal += total;
            totalItems += items;

            model.addRow(new Object[]{
                record.getId(),
                record.getCreatedAt(),
                record.getCustomerName(),
                record.getStatus(),
                items,
                String.format("%.2f", order.calculateOrderSubtotal()),
                String.format("%.2f", order.addTaxTotal()),
                String.format("%.2f", total)
            });
        }

        if (!records.isEmpty()) {
            model.addRow(new Object[]{"", "", "TOTAL GENERAL", "", totalItems,
                "", "", String.format("%.2f", grandTotal)});
        }

        return model;
    }

    private DefaultTableModel buildIngredientsModel() {
        String[] columns = {"Id", "Nombre", "Unidad", "Stock",
            "Stock mínimo", "Costo unitario"};
        DefaultTableModel model = createModel(columns);

        for (Ingredient ingredient : ingredientManager.readIngredients()) {
            model.addRow(new Object[]{
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit(),
                String.format("%.2f", ingredient.getStock()),
                String.format("%.2f", ingredient.getMinimumStock()),
                String.format("%.3f", ingredient.getUnitCost())
            });
        }

        return model;
    }

    private DefaultTableModel createModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void print() {
        JTable table = view.getTable();

        if (table.getRowCount() == 0) {
            view.showMessage("No hay datos para imprimir.");
            return;
        }

        MessageFormat header = new MessageFormat(
                "Reporte de " + view.getSelectedReport().toLowerCase()
        );
        MessageFormat footer = new MessageFormat(
                "Conix Coffee and Ice Cream Shop - Página {0}"
        );

        try {
            PrintService pdfPrinter = findPdfPrinter();
            boolean printed;

            if (pdfPrinter != null) {
                printed = table.print(JTable.PrintMode.FIT_WIDTH, header,
                        footer, false, null, true, pdfPrinter);
            } else {
                printed = table.print(JTable.PrintMode.FIT_WIDTH, header,
                        footer);
            }

            view.showMessage(printed
                    ? "Reporte enviado a imprimir."
                    : "Impresión cancelada.");
        } catch (PrinterException e) {
            view.showMessage("No se pudo imprimir el reporte.");
        }
    }

    private PrintService findPdfPrinter() {
        PrintService[] services =
                PrintServiceLookup.lookupPrintServices(null, null);

        for (PrintService service : services) {
            if (service.getName().toLowerCase().contains("pdf")) {
                return service;
            }
        }

        return null;
    }
}
