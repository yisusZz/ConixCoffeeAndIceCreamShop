/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

/**
 *
 * @author Aleandro Fuel
 */
public class FrmOrders extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmOrders.class.getName());

    private static final Color COLOR_CREAM = new Color(255, 245, 240);
    private static final Color COLOR_PASTEL_PINK = new Color(250, 218, 221);
    private static final Color COLOR_ROSE_PINK = new Color(244, 166, 184);
    private static final Color COLOR_DEEP_ROSE = new Color(217, 119, 143);
    private static final Color COLOR_COFFEE = new Color(111, 78, 55);
    private static final Color COLOR_ESPRESSO = new Color(62, 36, 24);
    private static final Color COLOR_SUCCESS = new Color(46, 125, 50);
    private static final Color COLOR_WARNING = new Color(183, 110, 0);
    private static final Color COLOR_ERROR = new Color(176, 58, 72);

    // Filter & KPIs
    private JComboBox<String> cmbFilter;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnClearFilter;
    private JButton btnRefresh;
    private JLabel lblKpiCount;
    private JLabel lblKpiPending;
    private JLabel lblKpiTotal;

    // Orders list & quick actions
    private JTable tblOrders;
    private JButton btnNew;
    private JButton btnDuplicate;
    private JButton btnMarkCompleted;
    private JButton btnReceipt;
    private JButton btnDelete;

    // Current order editor
    private JLabel lblEditingOrder;
    private JComboBox<String> cmbCustomer;
    private JComboBox<String> cmbStatus;
    private JTable tblDetails;

    // Product detail controls
    private JComboBox<String> cmbProduct;
    private JTextField txtQuantity;
    private JTextField txtItemDiscount;
    private JButton btnAddDetail;
    private JButton btnRemoveDetail;
    private JButton btnIncQty;
    private JButton btnDecQty;

    // Config & presets
    private JTextField txtDiscount;
    private JComboBox<String> cmbTaxPreset;
    private JTextField txtTax;
    private JComboBox<String> cmbPackagingPreset;
    private JTextField txtPackagingType;
    private JTextField txtPackagingCost;
    private JTextField txtPackagingQty;
    private JButton btnCalculate;

    // Totals
    private JLabel lblSubtotal;
    private JLabel lblDiscountTotal;
    private JLabel lblTaxTotal;
    private JLabel lblPackagingTotal;
    private JLabel lblTotal;

    // Footer
    private JLabel lblMessage;
    private JButton btnSave;
    private JButton btnClose;

    /**
     * Creates new form FrmOrders
     */
    public FrmOrders() {
        initComponents();
        buildCustomUi();
    }

    private void buildCustomUi() {
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_CREAM);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(COLOR_COFFEE);
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, COLOR_ROSE_PINK),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));

        JLabel lblTitle = new JLabel("Gestión de Pedidos");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_CREAM);

        JLabel lblSubtitle = new JLabel("Filtra pedidos, edita productos, aplica impuestos/empaques y actualiza estados en un clic.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(COLOR_PASTEL_PINK);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSubtitle, BorderLayout.SOUTH);
        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        // Main Body
        JPanel pnlBody = new JPanel(new BorderLayout(0, 8));
        pnlBody.setBackground(COLOR_CREAM);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));

        // Top Filter + KPI bar
        pnlBody.add(buildTopToolbar(), BorderLayout.NORTH);

        // Center SplitPane: Orders Table (top) + Order Editor (bottom)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildOrdersListPanel(), buildOrderEditorPanel());
        splitPane.setResizeWeight(0.36);
        splitPane.setDividerSize(7);
        splitPane.setBorder(null);
        splitPane.setBackground(COLOR_CREAM);
        pnlBody.add(splitPane, BorderLayout.CENTER);

        getContentPane().add(pnlBody, BorderLayout.CENTER);

        // Footer
        JPanel pnlFooter = new JPanel(new BorderLayout(10, 0));
        pnlFooter.setBackground(COLOR_CREAM);
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_ROSE_PINK),
                BorderFactory.createEmptyBorder(8, 16, 10, 16)
        ));

        lblMessage = new JLabel(" ");
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMessage.setForeground(COLOR_COFFEE);

        JPanel pnlFooterBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlFooterBtns.setOpaque(false);
        btnSave = createPrimaryButton("Guardar pedido");
        btnClose = createSecondaryButton("Cerrar");
        btnClose.addActionListener(e -> dispose());
        pnlFooterBtns.add(btnSave);
        pnlFooterBtns.add(btnClose);

        pnlFooter.add(lblMessage, BorderLayout.CENTER);
        pnlFooter.add(pnlFooterBtns, BorderLayout.EAST);
        getContentPane().add(pnlFooter, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(1060, 740));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildTopToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(10, 0));
        wrapper.setBackground(COLOR_PASTEL_PINK);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        left.setOpaque(false);

        cmbFilter = new JComboBox<>(new String[]{"Todos", "Pendiente", "Completado", "Cancelado"});
        cmbFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtSearch = new JTextField(14);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnSearch = createPrimaryButton("Buscar");
        btnClearFilter = createSecondaryButton("Limpiar");
        btnRefresh = createSecondaryButton("Recargar");

        left.add(makeLabel("Estado:"));
        left.add(cmbFilter);
        left.add(makeLabel("Buscar (ID / cliente):"));
        left.add(txtSearch);
        left.add(btnSearch);
        left.add(btnClearFilter);
        left.add(btnRefresh);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        right.setOpaque(false);

        lblKpiCount = makeKpiPill("Pedidos: 0");
        lblKpiPending = makeKpiPill("Pendientes: 0");
        lblKpiTotal = makeKpiPill("Total: $0.00");

        right.add(lblKpiCount);
        right.add(lblKpiPending);
        right.add(lblKpiTotal);

        wrapper.add(left, BorderLayout.WEST);
        wrapper.add(right, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel buildOrdersListPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder("1. Lista de pedidos (haz clic en una fila para ver o editar)"));

        tblOrders = new JTable();
        styleTable(tblOrders);
        JScrollPane scrOrders = new JScrollPane(tblOrders);
        scrOrders.getViewport().setBackground(Color.WHITE);
        scrOrders.setBorder(BorderFactory.createLineBorder(new Color(240, 220, 224), 1));
        panel.add(scrOrders, BorderLayout.CENTER);

        JPanel pnlOrderActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlOrderActions.setOpaque(false);

        btnNew = createPrimaryButton("+ Nuevo pedido");
        btnDuplicate = createSecondaryButton("Duplicar seleccionado");
        btnMarkCompleted = createSuccessButton("Marcar Completado");
        btnReceipt = createSecondaryButton("Ver comprobante");
        btnDelete = createDangerButton("Eliminar");

        pnlOrderActions.add(btnNew);
        pnlOrderActions.add(btnDuplicate);
        pnlOrderActions.add(btnMarkCompleted);
        pnlOrderActions.add(btnReceipt);
        pnlOrderActions.add(btnDelete);

        panel.add(pnlOrderActions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrderEditorPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createSectionBorder("2. Detalle del pedido actual"));

        // Header info of current order
        JPanel pnlOrderHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pnlOrderHeader.setBackground(COLOR_CREAM);
        pnlOrderHeader.setBorder(BorderFactory.createLineBorder(new Color(240, 220, 224), 1));

        lblEditingOrder = new JLabel("Nuevo pedido");
        lblEditingOrder.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEditingOrder.setForeground(COLOR_COFFEE);

        cmbCustomer = new JComboBox<>();
        cmbCustomer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCustomer.setPreferredSize(new Dimension(260, 26));

        cmbStatus = new JComboBox<>(new String[]{"Pendiente", "Completado", "Cancelado"});
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        pnlOrderHeader.add(lblEditingOrder);
        pnlOrderHeader.add(new JLabel("   |   "));
        pnlOrderHeader.add(makeLabel("Cliente:"));
        pnlOrderHeader.add(cmbCustomer);
        pnlOrderHeader.add(makeLabel("Estado:"));
        pnlOrderHeader.add(cmbStatus);

        panel.add(pnlOrderHeader, BorderLayout.NORTH);

        // Details table
        tblDetails = new JTable();
        styleTable(tblDetails);
        JScrollPane scrDetails = new JScrollPane(tblDetails);
        scrDetails.getViewport().setBackground(Color.WHITE);
        scrDetails.setBorder(BorderFactory.createLineBorder(new Color(240, 220, 224), 1));
        panel.add(scrDetails, BorderLayout.CENTER);

        // Bottom controls inside editor
        JPanel pnlEditorBottom = new JPanel(new GridLayout(3, 1, 0, 4));
        pnlEditorBottom.setOpaque(false);

        // Row 1: Product bar
        JPanel pnlProductBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        pnlProductBar.setOpaque(false);

        cmbProduct = new JComboBox<>();
        cmbProduct.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbProduct.setPreferredSize(new Dimension(240, 26));

        txtQuantity = new JTextField("1", 4);
        txtItemDiscount = new JTextField("0", 4);
        btnAddDetail = createPrimaryButton("+ Agregar");
        btnRemoveDetail = createDangerButton("Quitar");
        btnIncQty = createSecondaryButton("+1");
        btnDecQty = createSecondaryButton("-1");

        pnlProductBar.add(makeLabel("Producto:"));
        pnlProductBar.add(cmbProduct);
        pnlProductBar.add(makeLabel("Cant.:"));
        pnlProductBar.add(txtQuantity);
        pnlProductBar.add(makeLabel("Desc. %:"));
        pnlProductBar.add(txtItemDiscount);
        pnlProductBar.add(btnAddDetail);
        pnlProductBar.add(btnIncQty);
        pnlProductBar.add(btnDecQty);
        pnlProductBar.add(btnRemoveDetail);

        // Row 2: Config bar (discount, tax preset, packaging preset)
        JPanel pnlConfigBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        pnlConfigBar.setOpaque(false);

        txtDiscount = new JTextField("0", 5);
        cmbTaxPreset = new JComboBox<>();
        cmbTaxPreset.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtTax = new JTextField("15", 4);
        cmbPackagingPreset = new JComboBox<>();
        cmbPackagingPreset.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPackagingType = new JTextField("Estándar", 8);
        txtPackagingCost = new JTextField("0", 4);
        txtPackagingQty = new JTextField("0", 3);
        btnCalculate = createSecondaryButton("Recalcular");

        pnlConfigBar.add(makeLabel("Desc. ($):"));
        pnlConfigBar.add(txtDiscount);
        pnlConfigBar.add(makeLabel("IVA:"));
        pnlConfigBar.add(cmbTaxPreset);
        pnlConfigBar.add(txtTax);
        pnlConfigBar.add(makeLabel("Empaque:"));
        pnlConfigBar.add(cmbPackagingPreset);
        pnlConfigBar.add(txtPackagingType);
        pnlConfigBar.add(makeLabel("Costo $:"));
        pnlConfigBar.add(txtPackagingCost);
        pnlConfigBar.add(makeLabel("Cant.:"));
        pnlConfigBar.add(txtPackagingQty);
        pnlConfigBar.add(btnCalculate);

        // Row 3: Totals summary strip
        JPanel pnlTotals = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 5));
        pnlTotals.setBackground(COLOR_PASTEL_PINK);
        pnlTotals.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));

        lblSubtotal = makeTotalLabel("Subtotal: $0.00", false);
        lblDiscountTotal = makeTotalLabel("Descuento: $0.00", false);
        lblTaxTotal = makeTotalLabel("IVA: $0.00", false);
        lblPackagingTotal = makeTotalLabel("Empaque: $0.00", false);
        lblTotal = makeTotalLabel("Total: $0.00", true);

        pnlTotals.add(lblSubtotal);
        pnlTotals.add(lblDiscountTotal);
        pnlTotals.add(lblTaxTotal);
        pnlTotals.add(lblPackagingTotal);
        pnlTotals.add(lblTotal);

        pnlEditorBottom.add(pnlProductBar);
        pnlEditorBottom.add(pnlConfigBar);
        pnlEditorBottom.add(pnlTotals);
        panel.add(pnlEditorBottom, BorderLayout.SOUTH);

        return panel;
    }

    private Border createSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                        BorderFactory.createEmptyBorder(4, 8, 6, 8)
                ),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                COLOR_COFFEE
        );
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_ESPRESSO);
        return label;
    }

    private JLabel makeKpiPill(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_COFFEE);
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        return label;
    }

    private JLabel makeTotalLabel(String text, boolean highlight) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, highlight ? 15 : 12));
        label.setForeground(highlight ? COLOR_COFFEE : COLOR_ESPRESSO);
        return label;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(COLOR_COFFEE);
        btn.setForeground(COLOR_CREAM);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(COLOR_PASTEL_PINK);
        btn.setForeground(COLOR_ESPRESSO);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(new Color(232, 245, 233));
        btn.setForeground(COLOR_SUCCESS);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(new Color(253, 232, 234));
        btn.setForeground(COLOR_ERROR);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(COLOR_PASTEL_PINK);
        table.setSelectionForeground(COLOR_ESPRESSO);
        table.setGridColor(new Color(240, 225, 225));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(COLOR_COFFEE);
        header.setForeground(COLOR_CREAM);
        header.setReorderingAllowed(false);
    }

    // Listeners
    public void setFilterListener(ActionListener listener) {
        cmbFilter.addActionListener(listener);
    }

    public void setSearchListener(ActionListener listener) {
        btnSearch.addActionListener(listener);
        txtSearch.addActionListener(listener);
    }

    public void setClearFilterListener(ActionListener listener) {
        btnClearFilter.addActionListener(listener);
    }

    public void setRefreshListener(ActionListener listener) {
        btnRefresh.addActionListener(listener);
    }

    public void setAddDetailListener(ActionListener listener) {
        btnAddDetail.addActionListener(listener);
    }

    public void setRemoveDetailListener(ActionListener listener) {
        btnRemoveDetail.addActionListener(listener);
    }

    public void setIncrementQtyListener(ActionListener listener) {
        btnIncQty.addActionListener(listener);
    }

    public void setDecrementQtyListener(ActionListener listener) {
        btnDecQty.addActionListener(listener);
    }

    public void setCalculateListener(ActionListener listener) {
        btnCalculate.addActionListener(listener);
    }

    public void setTaxPresetListener(ActionListener listener) {
        cmbTaxPreset.addActionListener(listener);
    }

    public void setPackagingPresetListener(ActionListener listener) {
        cmbPackagingPreset.addActionListener(listener);
    }

    public void setNewListener(ActionListener listener) {
        btnNew.addActionListener(listener);
    }

    public void setDuplicateListener(ActionListener listener) {
        btnDuplicate.addActionListener(listener);
    }

    public void setMarkCompletedListener(ActionListener listener) {
        btnMarkCompleted.addActionListener(listener);
    }

    public void setReceiptListener(ActionListener listener) {
        btnReceipt.addActionListener(listener);
    }

    public void setSaveListener(ActionListener listener) {
        btnSave.addActionListener(listener);
    }

    public void setDeleteListener(ActionListener listener) {
        btnDelete.addActionListener(listener);
    }

    public void setOrderSelectionListener(ListSelectionListener listener) {
        tblOrders.getSelectionModel().addListSelectionListener(listener);
    }

    // Options & table models
    public void setCustomerOptions(String[] options) {
        cmbCustomer.setModel(new DefaultComboBoxModel<>(options));
    }

    public void setProductOptions(String[] options) {
        cmbProduct.setModel(new DefaultComboBoxModel<>(options));
    }

    public void setTaxPresetOptions(String[] options) {
        cmbTaxPreset.setModel(new DefaultComboBoxModel<>(options));
    }

    public void setPackagingPresetOptions(String[] options) {
        cmbPackagingPreset.setModel(new DefaultComboBoxModel<>(options));
    }

    public int getSelectedTaxPresetIndex() {
        return cmbTaxPreset.getSelectedIndex();
    }

    public int getSelectedPackagingPresetIndex() {
        return cmbPackagingPreset.getSelectedIndex();
    }

    public void setOrdersTableModel(TableModel model) {
        tblOrders.setModel(model);
        if (tblOrders.getColumnCount() >= 10) {
            tblOrders.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    String status = value != null ? value.toString() : "";
                    if ("Completado".equalsIgnoreCase(status)) {
                        c.setForeground(COLOR_SUCCESS);
                    } else if ("Cancelado".equalsIgnoreCase(status)) {
                        c.setForeground(COLOR_ERROR);
                    } else {
                        c.setForeground(COLOR_WARNING);
                    }
                    return c;
                }
            });
        }
    }

    public void setDetailsTableModel(TableModel model) {
        tblDetails.setModel(model);
    }

    public int getSelectedOrderRow() {
        return tblOrders.getSelectedRow();
    }

    public int getSelectedDetailRow() {
        return tblDetails.getSelectedRow();
    }

    public void setSelectedDetailRow(int row) {
        if (row >= 0 && row < tblDetails.getRowCount()) {
            tblDetails.setRowSelectionInterval(row, row);
        }
    }

    public void clearOrderSelection() {
        tblOrders.clearSelection();
    }

    public void setEditingOrderLabel(String text) {
        lblEditingOrder.setText(text);
    }

    public void setFilterStatus(String status) {
        cmbFilter.setSelectedItem(status);
    }

    public String getFilterStatus() {
        return (String) cmbFilter.getSelectedItem();
    }

    public void setSearchText(String text) {
        txtSearch.setText(text);
    }

    public String getSearchText() {
        return txtSearch.getText();
    }

    public void setKpis(int count, int pending, double totalAmount) {
        lblKpiCount.setText("Pedidos: " + count);
        lblKpiPending.setText("Pendientes: " + pending);
        lblKpiTotal.setText(String.format("Total: $%.2f", totalAmount));
    }

    public int getSelectedCustomerIndex() {
        return cmbCustomer.getSelectedIndex();
    }

    public void setSelectedCustomerIndex(int index) {
        if (index >= 0 && index < cmbCustomer.getItemCount()) {
            cmbCustomer.setSelectedIndex(index);
        }
    }

    public String getSelectedStatus() {
        return (String) cmbStatus.getSelectedItem();
    }

    public void setSelectedStatus(String status) {
        cmbStatus.setSelectedItem(status);
    }

    public int getSelectedProductIndex() {
        return cmbProduct.getSelectedIndex();
    }

    public String getQuantityText() {
        return txtQuantity.getText();
    }

    public void resetQuantity() {
        txtQuantity.setText("1");
        txtItemDiscount.setText("0");
    }

    public String getItemDiscountText() {
        return txtItemDiscount.getText();
    }

    public String getGeneralDiscountText() {
        return txtDiscount.getText();
    }

    public void setGeneralDiscountText(String text) {
        txtDiscount.setText(text);
    }

    public String getTaxText() {
        return txtTax.getText();
    }

    public void setTaxText(String text) {
        txtTax.setText(text);
    }

    public String getPackagingTypeText() {
        return txtPackagingType.getText();
    }

    public void setPackagingTypeText(String text) {
        txtPackagingType.setText(text);
    }

    public String getPackagingCostText() {
        return txtPackagingCost.getText();
    }

    public void setPackagingCostText(String text) {
        txtPackagingCost.setText(text);
    }

    public String getPackagingQtyText() {
        return txtPackagingQty.getText();
    }

    public void setPackagingQtyText(String text) {
        txtPackagingQty.setText(text);
    }

    public void setTotals(
            String subtotal,
            String discount,
            String tax,
            String packaging,
            String total) {
        lblSubtotal.setText(subtotal);
        lblDiscountTotal.setText(discount);
        lblTaxTotal.setText(tax);
        lblPackagingTotal.setText(packaging);
        lblTotal.setText(total);
    }

    public void showMessage(String message) {
        showMessage(message, false);
    }

    public void showMessage(String message, boolean isError) {
        lblMessage.setForeground(isError ? COLOR_ERROR : COLOR_COFFEE);
        lblMessage.setText(message);
    }

    public boolean confirmAction(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public void showReceiptDialog(String title, String receiptText) {
        JTextArea area = new JTextArea(receiptText);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(COLOR_CREAM);
        area.setForeground(COLOR_ESPRESSO);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(430, 360));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    public void adjustSize() {
        // Tamaño optimizado en buildCustomUi()
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de pedidos");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FrmOrders().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
