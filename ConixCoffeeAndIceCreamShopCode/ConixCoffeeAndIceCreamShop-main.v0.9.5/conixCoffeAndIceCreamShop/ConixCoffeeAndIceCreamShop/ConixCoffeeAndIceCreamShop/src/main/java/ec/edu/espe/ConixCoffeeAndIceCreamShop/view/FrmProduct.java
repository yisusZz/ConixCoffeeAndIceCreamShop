/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.controller.ProductController;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.IceCream;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Beverage;

/**
 *
 * @author Aleandro Fuel
 */

public class FrmProduct extends javax.swing.JFrame {
    
    private final ProductController productController = new ProductController();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmProduct.class.getName());

    /**
     * Creates new form FrmProduct
     */
    public FrmProduct() {
    initComponents();
    configureProductTable();
    applyTheme();
    loadProducts();
    cmbProductType.addActionListener(e -> configureTypeFields());
    configureTypeFields();
    }
    private void clearFields() {
        txtProductId.setText("");
        txtProductName.setText("");
        txtSellingPrice.setText("");
        txtCost.setText("");

        txtPortion.setText("");
        txtExtrasCost.setText("");
        txtFlavour.setText("");

        cmbProductType.setSelectedIndex(0);
        cmbSize.setSelectedIndex(0);
        cmbTemperature.setSelectedIndex(0);

        tblProducts.clearSelection();
    }

    private void createProduct() {
        try {
            int id = Integer.parseInt(txtProductId.getText().trim());
            String name = txtProductName.getText().trim();
            float sellingPrice = Float.parseFloat(txtSellingPrice.getText().trim());
            float cost = Float.parseFloat(txtCost.getText().trim());

            String type = cmbProductType.getSelectedItem().toString();

            int portion = 0;
            float extrasCost = 0;
            String flavour = "";
            char size = 'S';
            boolean temperature = false;

            if (type.equals("ICECREAM")) {
                portion = Integer.parseInt(txtPortion.getText().trim());
                extrasCost = Float.parseFloat(txtExtrasCost.getText().trim());
                flavour = txtFlavour.getText().trim();
            }

            if (type.equals("BEVERAGE")) {
                size = cmbSize.getSelectedItem().toString().charAt(0);
                temperature = cmbTemperature.getSelectedItem()
                        .toString().equals("Hot");
            }

            productController.createProduct(
                    id, name, sellingPrice, cost, type,
                    portion, extrasCost, flavour, size, temperature
            );

            JOptionPane.showMessageDialog(this,
                    "Product created successfully!");

            loadProducts();
            clearFields();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error creating product: " + e.getMessage());
        }
    }
    
    private void searchProduct() {
        try {
            int id = Integer.parseInt(txtProductId.getText().trim());

            Product product = productController.findProductById(id);

            if (product == null) {
                JOptionPane.showMessageDialog(this, "Product not found.");
                return;
            }

            displayProduct(product);

            JOptionPane.showMessageDialog(this,
                    "Product found successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Product ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error searching product: " + e.getMessage());
        }
    }
    
    private void displayProduct(Product product) {
        txtProductName.setText(product.getName());
        txtSellingPrice.setText(String.valueOf(product.getSellingPrice()));
        txtCost.setText(String.valueOf(product.getCost()));

        if (product instanceof IceCream iceCream) {
            cmbProductType.setSelectedItem("ICECREAM");

            txtPortion.setText(String.valueOf(iceCream.getPortion()));
            txtExtrasCost.setText(String.valueOf(iceCream.getExtrasCost()));
            txtFlavour.setText(iceCream.getFlavour());

        } else if (product instanceof Beverage beverage) {
            cmbProductType.setSelectedItem("BEVERAGE");

            cmbSize.setSelectedItem(String.valueOf(beverage.getSize()));

            cmbTemperature.setSelectedItem(
                    beverage.isTemperature() ? "Hot" : "Cold"
            );

        } else {
            cmbProductType.setSelectedItem("OTHER");
        }

        configureTypeFields();
    }
    private void updateProduct() {
    try {
        int id = Integer.parseInt(txtProductId.getText().trim());
        String name = txtProductName.getText().trim();
        float sellingPrice = Float.parseFloat(txtSellingPrice.getText().trim());
        float cost = Float.parseFloat(txtCost.getText().trim());

        String type = cmbProductType.getSelectedItem().toString();

        int portion = 0;
        float extrasCost = 0;
        String flavour = "";
        char size = 'S';
        boolean temperature = false;

        if (type.equals("ICECREAM")) {
            portion = Integer.parseInt(txtPortion.getText().trim());
            extrasCost = Float.parseFloat(txtExtrasCost.getText().trim());
            flavour = txtFlavour.getText().trim();
        }

        if (type.equals("BEVERAGE")) {
            size = cmbSize.getSelectedItem().toString().charAt(0);
            temperature = cmbTemperature.getSelectedItem()
                    .toString().equals("Hot");
        }

        boolean updated = productController.updateProduct(
                id, name, sellingPrice, cost, type,
                portion, extrasCost, flavour, size, temperature
        );

        if (updated) {
            JOptionPane.showMessageDialog(this,
                    "Product updated successfully!");
            loadProducts();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Product not found or could not be updated.");
        }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error updating product: " + e.getMessage());
        }
    }
    private void deleteProduct() {
    try {
        int id = Integer.parseInt(txtProductId.getText().trim());

        Product product = productController.findProductById(id);

        if (product == null) {
            JOptionPane.showMessageDialog(this,
                    "Product not found.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this product?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {
            boolean deleted = productController.deleteProduct(id);

            if (deleted) {
                JOptionPane.showMessageDialog(this,
                        "Product deleted successfully!");

                loadProducts();
                clearFields();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Product could not be deleted.");
            }
        }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid Product ID.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error deleting product: " + e.getMessage());
        }
    }
    private void showAllProducts() {
    try {
        loadProducts();

        JOptionPane.showMessageDialog(this,
                "Products loaded successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading products: " + e.getMessage());
        }
    }
    private void configureTypeFields() {
        
        String type = cmbProductType.getSelectedItem().toString();

        boolean isIceCream = type.equals("ICECREAM");
        boolean isBeverage = type.equals("BEVERAGE");

        lblPortion.setVisible(isIceCream);
        txtPortion.setVisible(isIceCream);

        lblExtrasCost.setVisible(isIceCream);
        txtExtrasCost.setVisible(isIceCream);

        lblFlavour.setVisible(isIceCream);
        txtFlavour.setVisible(isIceCream);

        lblSize.setVisible(isBeverage);
        cmbSize.setVisible(isBeverage);

        lblTemperature.setVisible(isBeverage);
        cmbTemperature.setVisible(isBeverage);
    }
    private void configureProductTable() {
    DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Selling Price", "Cost", "Type"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    tblProducts.setModel(model);
    }
    private void loadProducts() {
    DefaultTableModel model = (DefaultTableModel) tblProducts.getModel();

    model.setRowCount(0);

    List<Product> products = productController.getAllProducts();

    for (Product product : products) {
        model.addRow(new Object[]{
            product.getId(),
            product.getName(),
            product.getSellingPrice(),
            product.getCost(),
            product.getClass().getSimpleName()
            });
        }
    }
    

    // ------------------------------------------------------------------
    // Paleta de colores (misma familia que FrmLogin / FrmSplash)
    // ------------------------------------------------------------------
    private static final java.awt.Color COLOR_BG        = new java.awt.Color(255, 245, 240); // crema
    private static final java.awt.Color COLOR_PANEL     = new java.awt.Color(250, 218, 221); // rosa claro
    private static final java.awt.Color COLOR_ACCENT    = new java.awt.Color(244, 166, 184); // rosa
    private static final java.awt.Color COLOR_ACCENT_DK = new java.awt.Color(217, 119, 143); // rosa fuerte
    private static final java.awt.Color COLOR_COFFEE    = new java.awt.Color(111, 78, 55);   // cafe
    private static final java.awt.Color COLOR_COFFEE_DK = new java.awt.Color(62, 36, 24);    // cafe oscuro
    private static final java.awt.Color COLOR_DANGER    = new java.awt.Color(176, 58, 72);   // rojo frambuesa
    private static final java.awt.Color COLOR_TEXT_LIGHT = new java.awt.Color(255, 245, 240);

    private void applyTheme() {
        getContentPane().setBackground(COLOR_BG);

        // Encabezado
        jPanel1.setBackground(COLOR_COFFEE);
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        jLabel1.setForeground(COLOR_TEXT_LIGHT);
        jLabel2.setForeground(COLOR_PANEL);

        // Paneles de contenido
        javax.swing.JPanel[] panels = {jPanel2, jPanel3, jPanel4, jPanel6};
        for (javax.swing.JPanel p : panels) {
            p.setOpaque(true);
            p.setBackground(COLOR_PANEL);
            p.setBorder(javax.swing.BorderFactory.createLineBorder(COLOR_ACCENT_DK, 1));
        }

        // Titulos de seccion
        javax.swing.JLabel[] titles = {jLabel3, jLabel5, jLabel6, jLabel4, jLabel7};
        for (javax.swing.JLabel l : titles) {
            l.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
            l.setForeground(COLOR_COFFEE);
        }

        // Etiquetas de campos
        javax.swing.JLabel[] labels = {lblProductId, lblProductName, lblSellingPrice, lblCost,
            lblProductType, lblPortion, lblExtrasCost, lblFlavour, lblSize, lblTemperature};
        for (javax.swing.JLabel l : labels) {
            l.setForeground(COLOR_COFFEE_DK);
        }

        // Campos de texto
        javax.swing.JTextField[] fields = {txtProductId, txtProductName, txtSellingPrice, txtCost,
            txtPortion, txtExtrasCost, txtFlavour};
        for (javax.swing.JTextField f : fields) {
            f.setBackground(java.awt.Color.WHITE);
            f.setForeground(COLOR_COFFEE_DK);
            f.setCaretColor(COLOR_COFFEE);
            f.setSelectionColor(COLOR_ACCENT);
            f.setSelectedTextColor(COLOR_COFFEE_DK);
            f.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(COLOR_ACCENT_DK, 1),
                    javax.swing.BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        }

        // Listas desplegables
        javax.swing.JComboBox<?>[] combos = {cmbProductType, cmbSize, cmbTemperature};
        for (javax.swing.JComboBox<?> c : combos) {
            c.setBackground(java.awt.Color.WHITE);
            c.setForeground(COLOR_COFFEE_DK);
        }

        // Botones (cada uno con su color)
        styleButton(btnCreateProduct,   COLOR_COFFEE,    COLOR_TEXT_LIGHT);
        styleButton(btnSearchProduct,   COLOR_ACCENT,    COLOR_COFFEE_DK);
        styleButton(btnUpdateProduct,   COLOR_ACCENT_DK, COLOR_TEXT_LIGHT);
        styleButton(btnDeleteProduct,   COLOR_DANGER,    COLOR_TEXT_LIGHT);
        styleButton(btnShowAllProducts, COLOR_COFFEE_DK, COLOR_TEXT_LIGHT);
        styleButton(btnClearFields,     COLOR_PANEL,     COLOR_COFFEE_DK);

        styleTable();
    }

    /** Pinta un boton con color plano y efecto hover (funciona igual con Nimbus). */
    private void styleButton(javax.swing.JButton button, java.awt.Color bg, java.awt.Color fg) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(COLOR_COFFEE, 1),
                javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        final java.awt.Color hover = bg.darker();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    /** Colores de la tabla: encabezado cafe, filas alternadas y seleccion rosa. */
    private void styleTable() {
        tblProducts.setRowHeight(24);
        tblProducts.setShowGrid(true);
        tblProducts.setGridColor(COLOR_PANEL);
        tblProducts.setSelectionBackground(COLOR_ACCENT);
        tblProducts.setSelectionForeground(COLOR_COFFEE_DK);
        tblProducts.setForeground(COLOR_COFFEE_DK);
        tblProducts.setBackground(COLOR_BG);
        jScrollPane1.getViewport().setBackground(COLOR_BG);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(COLOR_ACCENT_DK, 1));

        javax.swing.table.DefaultTableCellRenderer rowRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    setBackground(COLOR_ACCENT);
                    setForeground(COLOR_COFFEE_DK);
                } else {
                    setBackground(row % 2 == 0 ? COLOR_BG : COLOR_PANEL);
                    setForeground(COLOR_COFFEE_DK);
                }
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        tblProducts.setDefaultRenderer(Object.class, rowRenderer);
        tblProducts.setDefaultRenderer(Number.class, rowRenderer);

        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(COLOR_COFFEE);
                setForeground(COLOR_TEXT_LIGHT);
                setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, COLOR_ACCENT_DK));
                return this;
            }
        };
        tblProducts.getTableHeader().setDefaultRenderer(headerRenderer);
        tblProducts.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblProductId = new javax.swing.JLabel();
        txtProductId = new javax.swing.JTextField();
        lblProductName = new javax.swing.JLabel();
        txtProductName = new javax.swing.JTextField();
        lblSellingPrice = new javax.swing.JLabel();
        txtSellingPrice = new javax.swing.JTextField();
        lblCost = new javax.swing.JLabel();
        txtCost = new javax.swing.JTextField();
        lblProductType = new javax.swing.JLabel();
        cmbProductType = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnCreateProduct = new javax.swing.JButton();
        btnSearchProduct = new javax.swing.JButton();
        btnUpdateProduct = new javax.swing.JButton();
        btnDeleteProduct = new javax.swing.JButton();
        btnShowAllProducts = new javax.swing.JButton();
        btnClearFields = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblPortion = new javax.swing.JLabel();
        lblExtrasCost = new javax.swing.JLabel();
        lblFlavour = new javax.swing.JLabel();
        lblSize = new javax.swing.JLabel();
        lblTemperature = new javax.swing.JLabel();
        txtPortion = new javax.swing.JTextField();
        txtExtrasCost = new javax.swing.JTextField();
        txtFlavour = new javax.swing.JTextField();
        cmbSize = new javax.swing.JComboBox<>();
        cmbTemperature = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(255, 245, 240));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setText("Product Management");

        jLabel2.setText("CONIX COFFEE AND ICE CREAM SHOP");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(248, 248, 248)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addContainerGap(28, Short.MAX_VALUE))
        );

        jLabel3.setText("Product Information");

        lblProductId.setText("Product ID");

        txtProductId.addActionListener(this::txtProductIdActionPerformed);

        lblProductName.setText("Product Name");

        lblSellingPrice.setText("Selling Price");

        txtSellingPrice.addActionListener(this::txtSellingPriceActionPerformed);

        lblCost.setText("Cost");

        lblProductType.setText("Product Type");

        cmbProductType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ICECREAM", "BEVERAGE", "OTHER" }));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                    .addComponent(lblSellingPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblProductName, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblProductId)
                                        .addComponent(lblCost, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(27, 27, 27)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(lblProductType, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(25, 25, 25)))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbProductType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCost, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtSellingPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtProductId, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtProductName, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProductId)
                    .addComponent(txtProductId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProductName)
                    .addComponent(txtProductName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSellingPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSellingPrice))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCost))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProductType)
                    .addComponent(cmbProductType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel5.setText("Actions");

        btnCreateProduct.setText("Create");
        btnCreateProduct.addActionListener(this::btnCreateProductActionPerformed);

        btnSearchProduct.setText("Search");
        btnSearchProduct.addActionListener(this::btnSearchProductActionPerformed);

        btnUpdateProduct.setText("Update");
        btnUpdateProduct.addActionListener(this::btnUpdateProductActionPerformed);

        btnDeleteProduct.setText("Delete");
        btnDeleteProduct.addActionListener(this::btnDeleteProductActionPerformed);

        btnShowAllProducts.setText("Show All");
        btnShowAllProducts.addActionListener(this::btnShowAllProductsActionPerformed);

        btnClearFields.setText("Clear");
        btnClearFields.addActionListener(this::btnClearFieldsActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnCreateProduct, javax.swing.GroupLayout.DEFAULT_SIZE, 81, Short.MAX_VALUE)
                            .addComponent(btnSearchProduct, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(45, 45, 45)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnDeleteProduct, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                            .addComponent(btnUpdateProduct, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnShowAllProducts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnClearFields, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(55, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCreateProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnUpdateProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnShowAllProducts, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 52, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSearchProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDeleteProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClearFields, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(65, 65, 65))
        );

        jLabel6.setText("Products list ");

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Price", "Cost", "Type"
            }
        ));
        jScrollPane1.setViewportView(tblProducts);

        btnBack.setText("Cerrar");
        btnBack.addActionListener(this::btnBackActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnBack, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE))
        );

        jLabel7.setText("Beverage");

        jLabel4.setText("Ice Cream");

        lblPortion.setText("Portion");

        lblExtrasCost.setText("Extras Cost");

        lblFlavour.setText("Flavour");

        lblSize.setText("Size");

        lblTemperature.setText("Temperature");

        cmbSize.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "S ", "M ", "L" }));

        cmbTemperature.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hot", "Cold" }));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblFlavour, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPortion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblExtrasCost, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE))
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 53, Short.MAX_VALUE)
                        .addComponent(lblSize, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(lblTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSize, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtPortion, javax.swing.GroupLayout.DEFAULT_SIZE, 91, Short.MAX_VALUE)
                        .addComponent(txtExtrasCost)
                        .addComponent(txtFlavour)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPortion)
                    .addComponent(txtPortion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblExtrasCost)
                    .addComponent(txtExtrasCost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFlavour)
                    .addComponent(txtFlavour, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSize)
                    .addComponent(cmbSize, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTemperature)
                    .addComponent(cmbTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(48, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtSellingPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSellingPriceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSellingPriceActionPerformed
    
    private void btnCreateProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateProductActionPerformed
        createProduct();
    }//GEN-LAST:event_btnCreateProductActionPerformed

    private void btnSearchProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchProductActionPerformed
        searchProduct();
    }//GEN-LAST:event_btnSearchProductActionPerformed

    private void btnUpdateProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateProductActionPerformed
        updateProduct();
    }//GEN-LAST:event_btnUpdateProductActionPerformed

    private void btnDeleteProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteProductActionPerformed
         deleteProduct();
    }//GEN-LAST:event_btnDeleteProductActionPerformed

    private void btnShowAllProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllProductsActionPerformed
        showAllProducts();
    }//GEN-LAST:event_btnShowAllProductsActionPerformed

    private void btnClearFieldsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearFieldsActionPerformed
        // TODO add your handling code here:
        clearFields();
    }//GEN-LAST:event_btnClearFieldsActionPerformed

    private void txtProductIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtProductIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtProductIdActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        dispose();
    }//GEN-LAST:event_btnBackActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> {
    FrmProduct form = new FrmProduct();
    form.setLocationRelativeTo(null);
    form.setVisible(true);
    });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClearFields;
    private javax.swing.JButton btnCreateProduct;
    private javax.swing.JButton btnDeleteProduct;
    private javax.swing.JButton btnSearchProduct;
    private javax.swing.JButton btnShowAllProducts;
    private javax.swing.JButton btnUpdateProduct;
    private javax.swing.JComboBox<String> cmbProductType;
    private javax.swing.JComboBox<String> cmbSize;
    private javax.swing.JComboBox<String> cmbTemperature;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCost;
    private javax.swing.JLabel lblExtrasCost;
    private javax.swing.JLabel lblFlavour;
    private javax.swing.JLabel lblPortion;
    private javax.swing.JLabel lblProductId;
    private javax.swing.JLabel lblProductName;
    private javax.swing.JLabel lblProductType;
    private javax.swing.JLabel lblSellingPrice;
    private javax.swing.JLabel lblSize;
    private javax.swing.JLabel lblTemperature;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtCost;
    private javax.swing.JTextField txtExtrasCost;
    private javax.swing.JTextField txtFlavour;
    private javax.swing.JTextField txtPortion;
    private javax.swing.JTextField txtProductId;
    private javax.swing.JTextField txtProductName;
    private javax.swing.JTextField txtSellingPrice;
    // End of variables declaration//GEN-END:variables
}
