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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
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
 * @author Jesus Garcia, @ESPE
 */
public class FrmRecipes extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmRecipes.class.getName());

    private static final Color COLOR_CREAM = new Color(255, 245, 240);
    private static final Color COLOR_PASTEL_PINK = new Color(250, 218, 221);
    private static final Color COLOR_ROSE_PINK = new Color(244, 166, 184);
    private static final Color COLOR_DEEP_ROSE = new Color(217, 119, 143);
    private static final Color COLOR_COFFEE = new Color(111, 78, 55);
    private static final Color COLOR_ESPRESSO = new Color(62, 36, 24);
    private static final Color COLOR_SUCCESS = new Color(46, 125, 50);
    private static final Color COLOR_WARNING = new Color(183, 110, 0);
    private static final Color COLOR_ERROR = new Color(176, 58, 72);

    private JTabbedPane tabMain;

    // Tab 1: Recetas y Rentabilidad
    private JComboBox<String> cmbProduct;
    private JButton btnRefresh;
    private JLabel lblSellingPriceVal;
    private JLabel lblCostComparisonVal;
    private JLabel lblProfitVal;
    private JLabel lblCapacityVal;
    private JTable tblRecipe;
    private JComboBox<String> cmbIngredient;
    private JTextField txtQuantity;
    private JButton btnAdd;
    private JButton btnRemove;
    private JButton btnClearRecipe;
    private JButton btnCalculate;
    private JButton btnRecalculateAll;
    private JButton btnSuggestPrice;

    // Tab 2: Inventario de Ingredientes
    private JTable tblIngredients;
    private JLabel lblSelectedIngName;
    private JTextField txtStockDelta;
    private JButton btnAddStock;
    private JTextField txtIngId;
    private JTextField txtIngName;
    private JTextField txtIngUnit;
    private JTextField txtIngStock;
    private JTextField txtIngMinStock;
    private JTextField txtIngUnitCost;
    private JButton btnNewIngredient;
    private JButton btnSaveIngredient;
    private JButton btnDeleteIngredient;

    // Footer
    private JLabel lblMessage;
    private JButton btnClose;

    /**
     * Creates new form FrmRecipes
     */
    public FrmRecipes() {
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
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JLabel lblTitle = new JLabel("Recetas, Costos e Inventario");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(COLOR_CREAM);

        JLabel lblSubtitle = new JLabel("Define ingredientes por producto, calcula costos y márgenes reales, y controla tu stock.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(COLOR_PASTEL_PINK);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSubtitle, BorderLayout.SOUTH);
        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        // Tabs
        tabMain = new JTabbedPane();
        tabMain.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabMain.setBackground(COLOR_CREAM);
        tabMain.setForeground(COLOR_ESPRESSO);
        tabMain.addTab("Recetas y Rentabilidad", buildRecipesTab());
        tabMain.addTab("Inventario de Ingredientes", buildIngredientsTab());

        JPanel pnlCenterWrap = new JPanel(new BorderLayout());
        pnlCenterWrap.setBackground(COLOR_CREAM);
        pnlCenterWrap.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        pnlCenterWrap.add(tabMain, BorderLayout.CENTER);
        getContentPane().add(pnlCenterWrap, BorderLayout.CENTER);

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

        btnClose = createSecondaryButton("Cerrar");
        btnClose.addActionListener(e -> dispose());

        pnlFooter.add(lblMessage, BorderLayout.CENTER);
        pnlFooter.add(btnClose, BorderLayout.EAST);
        getContentPane().add(pnlFooter, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(920, 650));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildRecipesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(COLOR_CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: selector + KPI cards
        JPanel pnlTop = new JPanel(new BorderLayout(0, 8));
        pnlTop.setOpaque(false);

        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pnlSelector.setBackground(COLOR_PASTEL_PINK);
        pnlSelector.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        JLabel lblProduct = new JLabel("Producto:");
        lblProduct.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblProduct.setForeground(COLOR_ESPRESSO);

        cmbProduct = new JComboBox<>();
        cmbProduct.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbProduct.setPreferredSize(new Dimension(320, 28));

        btnRefresh = createSecondaryButton("Recargar");

        pnlSelector.add(lblProduct);
        pnlSelector.add(cmbProduct);
        pnlSelector.add(btnRefresh);
        pnlTop.add(pnlSelector, BorderLayout.NORTH);

        JPanel pnlKpis = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlKpis.setOpaque(false);

        lblSellingPriceVal = new JLabel("$0.00");
        lblCostComparisonVal = new JLabel("Guardado: $0.00 | Receta: $0.00");
        lblProfitVal = new JLabel("$0.00 (0.0%)");
        lblCapacityVal = new JLabel("-");

        pnlKpis.add(createKpiCard("Precio de venta", lblSellingPriceVal));
        pnlKpis.add(createKpiCard("Costo guardado vs. Receta", lblCostComparisonVal));
        pnlKpis.add(createKpiCard("Ganancia y Margen", lblProfitVal));
        pnlKpis.add(createKpiCard("Capacidad con stock actual", lblCapacityVal));
        pnlTop.add(pnlKpis, BorderLayout.CENTER);

        panel.add(pnlTop, BorderLayout.NORTH);

        // Center: recipe table
        tblRecipe = new JTable();
        styleTable(tblRecipe);
        JScrollPane scrRecipe = new JScrollPane(tblRecipe);
        scrRecipe.getViewport().setBackground(Color.WHITE);
        scrRecipe.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));
        panel.add(scrRecipe, BorderLayout.CENTER);

        // Bottom: 2 clear action groups
        JPanel pnlActions = new JPanel(new GridLayout(2, 1, 0, 8));
        pnlActions.setOpaque(false);

        JPanel pnlEditRecipe = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlEditRecipe.setBackground(Color.WHITE);
        pnlEditRecipe.setBorder(createSectionBorder("1. Editar ingredientes de la receta (clic en una fila para editar)"));

        JLabel lblIng = new JLabel("Ingrediente:");
        lblIng.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIng.setForeground(COLOR_ESPRESSO);

        cmbIngredient = new JComboBox<>();
        cmbIngredient.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbIngredient.setPreferredSize(new Dimension(200, 26));

        JLabel lblQty = new JLabel("Cantidad:");
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblQty.setForeground(COLOR_ESPRESSO);

        txtQuantity = new JTextField(7);
        txtQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnAdd = createPrimaryButton("Agregar / Actualizar");
        btnRemove = createSecondaryButton("Quitar seleccionado");
        btnClearRecipe = createDangerButton("Limpiar receta");

        pnlEditRecipe.add(lblIng);
        pnlEditRecipe.add(cmbIngredient);
        pnlEditRecipe.add(lblQty);
        pnlEditRecipe.add(txtQuantity);
        pnlEditRecipe.add(btnAdd);
        pnlEditRecipe.add(btnRemove);
        pnlEditRecipe.add(btnClearRecipe);

        JPanel pnlCostActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        pnlCostActions.setBackground(Color.WHITE);
        pnlCostActions.setBorder(createSectionBorder("2. Costos y rentabilidad del producto"));

        btnCalculate = createPrimaryButton("Guardar costo en producto");
        btnRecalculateAll = createSecondaryButton("Recalcular todos los costos");
        btnSuggestPrice = createSecondaryButton("Sugerir precio (margen %)");

        pnlCostActions.add(btnCalculate);
        pnlCostActions.add(btnRecalculateAll);
        pnlCostActions.add(btnSuggestPrice);

        pnlActions.add(pnlEditRecipe);
        pnlActions.add(pnlCostActions);
        panel.add(pnlActions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildIngredientsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(COLOR_CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Center: ingredients table
        tblIngredients = new JTable();
        styleTable(tblIngredients);
        JScrollPane scrIngredients = new JScrollPane(tblIngredients);
        scrIngredients.getViewport().setBackground(Color.WHITE);
        scrIngredients.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));
        panel.add(scrIngredients, BorderLayout.CENTER);

        // Bottom: Quick stock + CRUD form
        JPanel pnlBottom = new JPanel(new BorderLayout(0, 8));
        pnlBottom.setOpaque(false);

        JPanel pnlQuickStock = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        pnlQuickStock.setBackground(COLOR_PASTEL_PINK);
        pnlQuickStock.setBorder(createSectionBorder("Movimiento rápido de stock (selecciona un ingrediente de la tabla)"));

        lblSelectedIngName = new JLabel("Ninguno seleccionado");
        lblSelectedIngName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSelectedIngName.setForeground(COLOR_COFFEE);

        JLabel lblDelta = new JLabel("Cantidad a sumar:");
        lblDelta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDelta.setForeground(COLOR_ESPRESSO);

        txtStockDelta = new JTextField(8);
        txtStockDelta.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnAddStock = createPrimaryButton("+ Agregar stock");

        pnlQuickStock.add(new JLabel("Seleccionado:"));
        pnlQuickStock.add(lblSelectedIngName);
        pnlQuickStock.add(lblDelta);
        pnlQuickStock.add(txtStockDelta);
        pnlQuickStock.add(btnAddStock);
        pnlBottom.add(pnlQuickStock, BorderLayout.NORTH);

        JPanel pnlCrud = new JPanel(new BorderLayout(0, 6));
        pnlCrud.setBackground(Color.WHITE);
        pnlCrud.setBorder(createSectionBorder("Crear o editar ingrediente"));

        JPanel pnlFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlFields.setOpaque(false);

        txtIngId = new JTextField(4);
        txtIngName = new JTextField(14);
        txtIngUnit = new JTextField(6);
        txtIngStock = new JTextField(6);
        txtIngMinStock = new JTextField(6);
        txtIngUnitCost = new JTextField(6);

        pnlFields.add(makeFieldLabel("ID:"));
        pnlFields.add(txtIngId);
        pnlFields.add(makeFieldLabel("Nombre:"));
        pnlFields.add(txtIngName);
        pnlFields.add(makeFieldLabel("Unidad:"));
        pnlFields.add(txtIngUnit);
        pnlFields.add(makeFieldLabel("Stock:"));
        pnlFields.add(txtIngStock);
        pnlFields.add(makeFieldLabel("Stock mín.:"));
        pnlFields.add(txtIngMinStock);
        pnlFields.add(makeFieldLabel("Costo unit. ($):"));
        pnlFields.add(txtIngUnitCost);

        JPanel pnlCrudBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlCrudBtns.setOpaque(false);

        btnNewIngredient = createSecondaryButton("Nuevo / Limpiar");
        btnSaveIngredient = createPrimaryButton("Guardar ingrediente");
        btnDeleteIngredient = createDangerButton("Eliminar seleccionado");

        pnlCrudBtns.add(btnNewIngredient);
        pnlCrudBtns.add(btnSaveIngredient);
        pnlCrudBtns.add(btnDeleteIngredient);

        pnlCrud.add(pnlFields, BorderLayout.CENTER);
        pnlCrud.add(pnlCrudBtns, BorderLayout.SOUTH);
        pnlBottom.add(pnlCrud, BorderLayout.CENTER);

        panel.add(pnlBottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTitle.setForeground(COLOR_DEEP_ROSE);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valueLabel.setForeground(COLOR_ESPRESSO);

        card.add(lblTitle);
        card.add(valueLabel);
        return card;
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

    private JLabel makeFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_ESPRESSO);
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

    // Listeners - Tab 1
    public void setProductListener(ActionListener listener) {
        cmbProduct.addActionListener(listener);
    }

    public void setRefreshListener(ActionListener listener) {
        btnRefresh.addActionListener(listener);
    }

    public void setRecipeSelectionListener(ListSelectionListener listener) {
        tblRecipe.getSelectionModel().addListSelectionListener(listener);
    }

    public void setAddListener(ActionListener listener) {
        btnAdd.addActionListener(listener);
    }

    public void setRemoveListener(ActionListener listener) {
        btnRemove.addActionListener(listener);
    }

    public void setClearRecipeListener(ActionListener listener) {
        btnClearRecipe.addActionListener(listener);
    }

    public void setCalculateListener(ActionListener listener) {
        btnCalculate.addActionListener(listener);
    }

    public void setRecalculateAllListener(ActionListener listener) {
        btnRecalculateAll.addActionListener(listener);
    }

    public void setSuggestPriceListener(ActionListener listener) {
        btnSuggestPrice.addActionListener(listener);
    }

    // Listeners - Tab 2
    public void setIngredientSelectionListener(ListSelectionListener listener) {
        tblIngredients.getSelectionModel().addListSelectionListener(listener);
    }

    public void setStockListener(ActionListener listener) {
        btnAddStock.addActionListener(listener);
    }

    public void setNewIngredientListener(ActionListener listener) {
        btnNewIngredient.addActionListener(listener);
    }

    public void setSaveIngredientListener(ActionListener listener) {
        btnSaveIngredient.addActionListener(listener);
    }

    public void setDeleteIngredientListener(ActionListener listener) {
        btnDeleteIngredient.addActionListener(listener);
    }

    // Data setters & getters - Tab 1
    public void setProductOptions(String[] options) {
        cmbProduct.setModel(new DefaultComboBoxModel<>(options));
    }

    public void setIngredientOptions(String[] options) {
        cmbIngredient.setModel(new DefaultComboBoxModel<>(options));
    }

    public int getSelectedProductIndex() {
        return cmbProduct.getSelectedIndex();
    }

    public void setSelectedProductIndex(int index) {
        if (index >= 0 && index < cmbProduct.getItemCount()) {
            cmbProduct.setSelectedIndex(index);
        }
    }

    public int getSelectedIngredientIndex() {
        return cmbIngredient.getSelectedIndex();
    }

    public void setSelectedIngredientIndex(int index) {
        if (index >= 0 && index < cmbIngredient.getItemCount()) {
            cmbIngredient.setSelectedIndex(index);
        }
    }

    public int getSelectedRecipeRow() {
        return tblRecipe.getSelectedRow();
    }

    public String getQuantityText() {
        return txtQuantity.getText();
    }

    public void setQuantityText(String text) {
        txtQuantity.setText(text);
    }

    public void clearQuantity() {
        txtQuantity.setText("");
    }

    public void setTableModel(TableModel model) {
        tblRecipe.setModel(model);
    }

    public void setSellingPriceText(String text) {
        lblSellingPriceVal.setText(text);
    }

    public void setCostComparisonText(String text, boolean needsSync) {
        lblCostComparisonVal.setText(text);
        lblCostComparisonVal.setForeground(needsSync ? COLOR_WARNING : COLOR_ESPRESSO);
    }

    public void setProfitText(String text, boolean profitable) {
        lblProfitVal.setText(text);
        lblProfitVal.setForeground(profitable ? COLOR_SUCCESS : COLOR_ERROR);
    }

    public void setCapacityText(String text, boolean hasStock) {
        lblCapacityVal.setText(text);
        lblCapacityVal.setForeground(hasStock ? COLOR_COFFEE : COLOR_ERROR);
    }

    // Data setters & getters - Tab 2
    public void setIngredientsTableModel(TableModel model) {
        tblIngredients.setModel(model);
        if (tblIngredients.getColumnCount() >= 7) {
            tblIngredients.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    String status = value != null ? value.toString() : "";
                    if ("Sin stock".equals(status)) {
                        c.setForeground(COLOR_ERROR);
                    } else if ("Stock bajo".equals(status)) {
                        c.setForeground(COLOR_WARNING);
                    } else {
                        c.setForeground(COLOR_SUCCESS);
                    }
                    return c;
                }
            });
        }
    }

    public int getSelectedIngredientTableRow() {
        return tblIngredients.getSelectedRow();
    }

    public void setSelectedIngredientLabel(String name) {
        lblSelectedIngName.setText(name);
    }

    public String getStockDeltaText() {
        return txtStockDelta.getText();
    }

    public void clearStockDelta() {
        txtStockDelta.setText("");
    }

    public String getIngredientIdText() {
        return txtIngId.getText();
    }

    public String getIngredientNameText() {
        return txtIngName.getText();
    }

    public String getIngredientUnitText() {
        return txtIngUnit.getText();
    }

    public String getIngredientStockText() {
        return txtIngStock.getText();
    }

    public String getIngredientMinStockText() {
        return txtIngMinStock.getText();
    }

    public String getIngredientUnitCostText() {
        return txtIngUnitCost.getText();
    }

    public void fillIngredientForm(String id, String name, String unit,
            String stock, String minStock, String unitCost, boolean lockId) {
        txtIngId.setText(id);
        txtIngId.setEditable(!lockId);
        txtIngName.setText(name);
        txtIngUnit.setText(unit);
        txtIngStock.setText(stock);
        txtIngMinStock.setText(minStock);
        txtIngUnitCost.setText(unitCost);
    }

    public void clearIngredientForm(String suggestedId) {
        tblIngredients.clearSelection();
        lblSelectedIngName.setText("Ninguno seleccionado");
        txtIngId.setText(suggestedId);
        txtIngId.setEditable(true);
        txtIngName.setText("");
        txtIngUnit.setText("");
        txtIngStock.setText("0");
        txtIngMinStock.setText("0");
        txtIngUnitCost.setText("0.00");
        txtIngName.requestFocusInWindow();
    }

    public boolean isIngredientIdLocked() {
        return !txtIngId.isEditable();
    }

    public void showMessage(String message) {
        showMessage(message, false);
    }

    public void showMessage(String message, boolean isError) {
        lblMessage.setForeground(isError ? COLOR_ERROR : COLOR_COFFEE);
        lblMessage.setText(message);
    }

    public String askDesiredMargin() {
        return JOptionPane.showInputDialog(this,
                "Ingresa el margen de ganancia deseado (%):",
                "Sugerir precio de venta", JOptionPane.PLAIN_MESSAGE);
    }

    public boolean confirmAction(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public void adjustSize() {
        // El tamaño ya está optimizado en buildCustomUi()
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
        setTitle("Recetas y costos");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FrmRecipes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
