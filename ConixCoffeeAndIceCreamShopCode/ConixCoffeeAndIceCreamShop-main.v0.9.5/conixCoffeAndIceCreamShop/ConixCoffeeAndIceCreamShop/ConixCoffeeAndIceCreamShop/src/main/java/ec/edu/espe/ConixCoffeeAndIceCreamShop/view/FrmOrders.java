/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import java.awt.event.ActionListener;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;

/**
 *
 * @author Aleandro Fuel
 */
public class FrmOrders extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmOrders.class.getName());

    /**
     * Creates new form FrmOrders
     */
    public FrmOrders() {
        initComponents();
    }

    public void setFilterListener(ActionListener listener) {
        cmbFilter.addActionListener(listener);
    }

    public void setSearchListener(ActionListener listener) {
        btnSearch.addActionListener(listener);
        txtSearch.addActionListener(listener);
    }

    public void setAddDetailListener(ActionListener listener) {
        btnAddDetail.addActionListener(listener);
    }

    public void setRemoveDetailListener(ActionListener listener) {
        btnRemoveDetail.addActionListener(listener);
    }

    public void setCalculateListener(ActionListener listener) {
        btnCalculate.addActionListener(listener);
    }

    public void setNewListener(ActionListener listener) {
        btnNew.addActionListener(listener);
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

    public void setCustomerOptions(String[] options) {
        cmbCustomer.setModel(new javax.swing.DefaultComboBoxModel<>(options));
    }

    public void setProductOptions(String[] options) {
        cmbProduct.setModel(new javax.swing.DefaultComboBoxModel<>(options));
    }

    public void setOrdersTableModel(TableModel model) {
        tblOrders.setModel(model);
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

    public void clearOrderSelection() {
        tblOrders.clearSelection();
    }

    public String getFilterStatus() {
        return (String) cmbFilter.getSelectedItem();
    }

    public String getSearchText() {
        return txtSearch.getText();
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
        lblMessage.setText(message);
    }

    public void adjustSize() {
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblFilter = new javax.swing.JLabel();
        cmbFilter = new javax.swing.JComboBox<>();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        lblCustomer = new javax.swing.JLabel();
        cmbCustomer = new javax.swing.JComboBox<>();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        pnlCenter = new javax.swing.JPanel();
        scrOrders = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        scrDetails = new javax.swing.JScrollPane();
        tblDetails = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        pnlProductBar = new javax.swing.JPanel();
        lblProduct = new javax.swing.JLabel();
        cmbProduct = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblItemDiscount = new javax.swing.JLabel();
        txtItemDiscount = new javax.swing.JTextField();
        btnAddDetail = new javax.swing.JButton();
        btnRemoveDetail = new javax.swing.JButton();
        pnlConfigBar = new javax.swing.JPanel();
        lblDiscount = new javax.swing.JLabel();
        txtDiscount = new javax.swing.JTextField();
        lblTax = new javax.swing.JLabel();
        txtTax = new javax.swing.JTextField();
        lblPackagingType = new javax.swing.JLabel();
        txtPackagingType = new javax.swing.JTextField();
        lblPackagingCost = new javax.swing.JLabel();
        txtPackagingCost = new javax.swing.JTextField();
        lblPackagingQty = new javax.swing.JLabel();
        txtPackagingQty = new javax.swing.JTextField();
        btnCalculate = new javax.swing.JButton();
        pnlTotals = new javax.swing.JPanel();
        lblSubtotal = new javax.swing.JLabel();
        lblDiscountTotal = new javax.swing.JLabel();
        lblTaxTotal = new javax.swing.JLabel();
        lblPackagingTotal = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        lblMessage = new javax.swing.JLabel();
        pnlButtons = new javax.swing.JPanel();
        btnNew = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de pedidos");

        pnlTop.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblFilter.setText("Filtrar:");
        pnlTop.add(lblFilter);

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Pendiente", "Completado", "Cancelado" }));
        pnlTop.add(cmbFilter);

        lblSearch.setText("Buscar:");
        pnlTop.add(lblSearch);

        txtSearch.setColumns(12);
        pnlTop.add(txtSearch);

        btnSearch.setText("Buscar");
        pnlTop.add(btnSearch);

        lblCustomer.setText("Cliente:");
        pnlTop.add(lblCustomer);

        cmbCustomer.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { }));
        pnlTop.add(cmbCustomer);

        lblStatus.setText("Estado:");
        pnlTop.add(lblStatus);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "Completado", "Cancelado" }));
        pnlTop.add(cmbStatus);

        getContentPane().add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlCenter.setLayout(new java.awt.GridLayout(2, 1, 0, 6));

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblOrders.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrOrders.setPreferredSize(new java.awt.Dimension(820, 160));
        scrOrders.setViewportView(tblOrders);

        pnlCenter.add(scrOrders);

        tblDetails.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblDetails.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrDetails.setPreferredSize(new java.awt.Dimension(820, 160));
        scrDetails.setViewportView(tblDetails);

        pnlCenter.add(scrDetails);

        getContentPane().add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlBottom.setLayout(new java.awt.GridLayout(4, 1));

        pnlProductBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblProduct.setText("Producto:");
        pnlProductBar.add(lblProduct);

        cmbProduct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { }));
        pnlProductBar.add(cmbProduct);

        lblQuantity.setText("Cantidad:");
        pnlProductBar.add(lblQuantity);

        txtQuantity.setColumns(4);
        txtQuantity.setText("1");
        pnlProductBar.add(txtQuantity);

        lblItemDiscount.setText("Desc. %:");
        pnlProductBar.add(lblItemDiscount);

        txtItemDiscount.setColumns(4);
        txtItemDiscount.setText("0");
        pnlProductBar.add(txtItemDiscount);

        btnAddDetail.setText("Agregar producto");
        pnlProductBar.add(btnAddDetail);

        btnRemoveDetail.setText("Quitar producto");
        pnlProductBar.add(btnRemoveDetail);

        pnlBottom.add(pnlProductBar);

        pnlConfigBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblDiscount.setText("Desc. general ($):");
        pnlConfigBar.add(lblDiscount);

        txtDiscount.setColumns(5);
        txtDiscount.setText("0");
        pnlConfigBar.add(txtDiscount);

        lblTax.setText("IVA (%):");
        pnlConfigBar.add(lblTax);

        txtTax.setColumns(4);
        txtTax.setText("15");
        pnlConfigBar.add(txtTax);

        lblPackagingType.setText("Empaque:");
        pnlConfigBar.add(lblPackagingType);

        txtPackagingType.setColumns(8);
        txtPackagingType.setText("Estándar");
        pnlConfigBar.add(txtPackagingType);

        lblPackagingCost.setText("Costo emp. ($):");
        pnlConfigBar.add(lblPackagingCost);

        txtPackagingCost.setColumns(4);
        txtPackagingCost.setText("0");
        pnlConfigBar.add(txtPackagingCost);

        lblPackagingQty.setText("Cant. emp.:");
        pnlConfigBar.add(lblPackagingQty);

        txtPackagingQty.setColumns(3);
        txtPackagingQty.setText("0");
        pnlConfigBar.add(txtPackagingQty);

        btnCalculate.setText("Recalcular");
        pnlConfigBar.add(btnCalculate);

        pnlBottom.add(pnlConfigBar);

        pnlTotals.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        lblSubtotal.setText("Subtotal: $0.00");
        pnlTotals.add(lblSubtotal);

        lblDiscountTotal.setText("Descuento: $0.00");
        pnlTotals.add(lblDiscountTotal);

        lblTaxTotal.setText("IVA: $0.00");
        pnlTotals.add(lblTaxTotal);

        lblPackagingTotal.setText("Empaque: $0.00");
        pnlTotals.add(lblPackagingTotal);

        lblTotal.setText("Total: $0.00");
        pnlTotals.add(lblTotal);

        pnlBottom.add(pnlTotals);

        pnlFooter.setLayout(new java.awt.BorderLayout());

        lblMessage.setText(" ");
        pnlFooter.add(lblMessage, java.awt.BorderLayout.CENTER);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnNew.setText("Nuevo");
        pnlButtons.add(btnNew);

        btnSave.setText("Guardar pedido");
        pnlButtons.add(btnSave);

        btnDelete.setText("Eliminar");
        pnlButtons.add(btnDelete);

        btnClose.setText("Cerrar");
        btnClose.addActionListener(this::btnCloseActionPerformed);
        pnlButtons.add(btnClose);

        pnlFooter.add(pnlButtons, java.awt.BorderLayout.EAST);

        pnlBottom.add(pnlFooter);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmOrders().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddDetail;
    private javax.swing.JButton btnCalculate;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnNew;
    private javax.swing.JButton btnRemoveDetail;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbCustomer;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JComboBox<String> cmbProduct;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblDiscountTotal;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblItemDiscount;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblPackagingCost;
    private javax.swing.JLabel lblPackagingQty;
    private javax.swing.JLabel lblPackagingTotal;
    private javax.swing.JLabel lblPackagingType;
    private javax.swing.JLabel lblProduct;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtotal;
    private javax.swing.JLabel lblTax;
    private javax.swing.JLabel lblTaxTotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlConfigBar;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlProductBar;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlTotals;
    private javax.swing.JScrollPane scrDetails;
    private javax.swing.JScrollPane scrOrders;
    private javax.swing.JTable tblDetails;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTextField txtDiscount;
    private javax.swing.JTextField txtItemDiscount;
    private javax.swing.JTextField txtPackagingCost;
    private javax.swing.JTextField txtPackagingQty;
    private javax.swing.JTextField txtPackagingType;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTax;
    // End of variables declaration//GEN-END:variables
}
