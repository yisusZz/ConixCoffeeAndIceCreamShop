/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class FrmNewOrder extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmNewOrder.class.getName());

    private static final Color COLOR_CREAM = new Color(255, 245, 240);
    private static final Color COLOR_PASTEL_PINK = new Color(250, 218, 221);
    private static final Color COLOR_ROSE_PINK = new Color(244, 166, 184);
    private static final Color COLOR_COFFEE = new Color(111, 78, 55);
    private static final Color COLOR_ESPRESSO = new Color(62, 36, 24);
    private static final Color COLOR_ERROR = new Color(176, 58, 72);

    // Order header
    private JComboBox<String> cmbCustomer;
    private JComboBox<String> cmbStatus;
    private JLabel lblItemCount;

    // Product bar
    private JComboBox<String> cmbProduct;
    private JTextField txtQuantity;
    private JTextField txtItemDiscount;
    private JButton btnAdd;
    private JButton btnIncQty;
    private JButton btnDecQty;
    private JButton btnRemove;

    // Table
    private JTable tblOrder;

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
    private JButton btnReceipt;
    private JButton btnNewOrder;
    private JButton btnSave;
    private JButton btnClose;

    /**
     * Creates new form FrmNewOrder
     */
    public FrmNewOrder() {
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

        JLabel lblTitle = new JLabel("Nuevo Pedido");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_CREAM);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        lblItemCount = new JLabel("Ítems: 0");
        lblItemCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblItemCount.setForeground(COLOR_PASTEL_PINK);
        pnlHeader.add(lblItemCount, BorderLayout.EAST);

        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        // Body
        JPanel pnlBody = new JPanel(new BorderLayout(0, 8));
        pnlBody.setBackground(COLOR_CREAM);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));

        // Top: Customer & Status + Product bar
        JPanel pnlTopArea = new JPanel(new GridLayout(2, 1, 0, 6));
        pnlTopArea.setOpaque(false);

        JPanel pnlCustomerBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlCustomerBar.setBackground(COLOR_PASTEL_PINK);
        pnlCustomerBar.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));

        cmbCustomer = new JComboBox<>();
        cmbCustomer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCustomer.setPreferredSize(new Dimension(280, 26));

        cmbStatus = new JComboBox<>(new String[]{"Pendiente", "Completado"});
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        pnlCustomerBar.add(makeLabel("Cliente:"));
        pnlCustomerBar.add(cmbCustomer);
        pnlCustomerBar.add(makeLabel("Estado:"));
        pnlCustomerBar.add(cmbStatus);

        JPanel pnlProductBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        pnlProductBar.setBackground(Color.WHITE);
        pnlProductBar.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));

        cmbProduct = new JComboBox<>();
        cmbProduct.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbProduct.setPreferredSize(new Dimension(250, 26));

        txtQuantity = new JTextField("1", 4);
        txtItemDiscount = new JTextField("0", 4);
        btnAdd = createPrimaryButton("+ Agregar");
        btnIncQty = createSecondaryButton("+1");
        btnDecQty = createSecondaryButton("-1");
        btnRemove = createDangerButton("Quitar");

        pnlProductBar.add(makeLabel("Producto:"));
        pnlProductBar.add(cmbProduct);
        pnlProductBar.add(makeLabel("Cant.:"));
        pnlProductBar.add(txtQuantity);
        pnlProductBar.add(makeLabel("Desc. %:"));
        pnlProductBar.add(txtItemDiscount);
        pnlProductBar.add(btnAdd);
        pnlProductBar.add(btnIncQty);
        pnlProductBar.add(btnDecQty);
        pnlProductBar.add(btnRemove);

        pnlTopArea.add(pnlCustomerBar);
        pnlTopArea.add(pnlProductBar);
        pnlBody.add(pnlTopArea, BorderLayout.NORTH);

        // Center: Table
        tblOrder = new JTable();
        styleTable(tblOrder);
        JScrollPane scrOrder = new JScrollPane(tblOrder);
        scrOrder.getViewport().setBackground(Color.WHITE);
        scrOrder.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));
        pnlBody.add(scrOrder, BorderLayout.CENTER);

        // Bottom inside body: Config + Totals
        JPanel pnlBottomArea = new JPanel(new GridLayout(2, 1, 0, 6));
        pnlBottomArea.setOpaque(false);

        JPanel pnlConfigBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
        pnlConfigBar.setBackground(Color.WHITE);
        pnlConfigBar.setBorder(createSectionBorder("Descuento, IVA y Empaque"));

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

        JPanel pnlTotals = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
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

        pnlBottomArea.add(pnlConfigBar);
        pnlBottomArea.add(pnlTotals);
        pnlBody.add(pnlBottomArea, BorderLayout.SOUTH);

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

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlButtons.setOpaque(false);

        btnReceipt = createSecondaryButton("Comprobante");
        btnNewOrder = createSecondaryButton("Limpiar");
        btnSave = createPrimaryButton("Guardar pedido");
        btnClose = createSecondaryButton("Cerrar");
        btnClose.addActionListener(e -> dispose());

        pnlButtons.add(btnReceipt);
        pnlButtons.add(btnNewOrder);
        pnlButtons.add(btnSave);
        pnlButtons.add(btnClose);

        pnlFooter.add(lblMessage, BorderLayout.CENTER);
        pnlFooter.add(pnlButtons, BorderLayout.EAST);
        getContentPane().add(pnlFooter, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(960, 620));
        pack();
        setLocationRelativeTo(null);
    }

    private Border createSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 11),
                COLOR_COFFEE
        );
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_ESPRESSO);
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
    public void setAddListener(ActionListener listener) {
        btnAdd.addActionListener(listener);
    }

    public void setRemoveListener(ActionListener listener) {
        btnRemove.addActionListener(listener);
    }

    public void setIncrementQtyListener(ActionListener listener) {
        btnIncQty.addActionListener(listener);
    }

    public void setDecrementQtyListener(ActionListener listener) {
        btnDecQty.addActionListener(listener);
    }

    public void setTaxPresetListener(ActionListener listener) {
        cmbTaxPreset.addActionListener(listener);
    }

    public void setPackagingPresetListener(ActionListener listener) {
        cmbPackagingPreset.addActionListener(listener);
    }

    public void setCalculateListener(ActionListener listener) {
        btnCalculate.addActionListener(listener);
    }

    public void setReceiptListener(ActionListener listener) {
        btnReceipt.addActionListener(listener);
    }

    public void setSaveListener(ActionListener listener) {
        btnSave.addActionListener(listener);
    }

    public void setNewOrderListener(ActionListener listener) {
        btnNewOrder.addActionListener(listener);
    }

    // Options & Data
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

    public int getSelectedTaxPresetIndex() {
        return cmbTaxPreset.getSelectedIndex();
    }

    public int getSelectedPackagingPresetIndex() {
        return cmbPackagingPreset.getSelectedIndex();
    }

    public int getSelectedRow() {
        return tblOrder.getSelectedRow();
    }

    public void setSelectedRow(int row) {
        if (row >= 0 && row < tblOrder.getRowCount()) {
            tblOrder.setRowSelectionInterval(row, row);
        }
    }

    public String getQuantityText() {
        return txtQuantity.getText();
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

    public void resetQuantity() {
        txtQuantity.setText("1");
        txtItemDiscount.setText("0");
    }

    public void setTableModel(TableModel model) {
        tblOrder.setModel(model);
    }

    public void setItemCount(int count) {
        lblItemCount.setText("Ítems: " + count);
    }

    public void setTotals(String subtotal, String discount, String tax,
            String packaging, String total) {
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
        setTitle("Nuevo pedido");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FrmNewOrder().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
