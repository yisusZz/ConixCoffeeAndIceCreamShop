/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.border.Border;

/**
 *
 * @author Aleandro Fuel
 */
public class FrmMain extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmMain.class.getName());

    private static final Color COLOR_CREAM = new Color(255, 245, 240);
    private static final Color COLOR_PASTEL_PINK = new Color(250, 218, 221);
    private static final Color COLOR_ROSE_PINK = new Color(244, 166, 184);
    private static final Color COLOR_DEEP_ROSE = new Color(217, 119, 143);
    private static final Color COLOR_COFFEE = new Color(111, 78, 55);
    private static final Color COLOR_ESPRESSO = new Color(62, 36, 24);

    /**
     * Creates new form FrmMain
     */
    public FrmMain() {
        initComponents();
        applyTheme();
    }

    private void applyTheme() {
        Font menuFont = new Font("Segoe UI", Font.BOLD, 14);
        Font itemFont = new Font("Segoe UI", Font.PLAIN, 13);

        menuBar.setOpaque(true);
        menuBar.setBackground(COLOR_COFFEE);
        menuBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, COLOR_ROSE_PINK),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        styleTopMenu(mnuFile, menuFont);
        styleTopMenu(mnuManage, menuFont);
        styleTopMenu(mnuInventory, menuFont);
        styleTopMenu(mnuReports, menuFont);
        styleTopMenu(mnuHelp, menuFont);

        sepFile.setForeground(COLOR_ROSE_PINK);
        sepFile.setBackground(COLOR_CREAM);

        JMenuItem[] items = {
            mniPrint, mniLogout, mniExit,
            mniProducts, mniRecipes, mniNewOrder, mniOrders,
            mniCustomers, mniEmployees, mniAdministration,
            mniPromotions, mniShifts, mniTaxes,
            mniIngredients, mniSuppliers, mniPackaging,
            mniCustomersReport, mniProductsReport, mniAbout
        };
        for (JMenuItem item : items) {
            styleMenuItem(item, itemFont);
        }
    }

    private void styleTopMenu(JMenu menu, Font font) {
        menu.setFont(font);
        menu.setForeground(COLOR_CREAM);
        menu.setBackground(COLOR_COFFEE);
        menu.setOpaque(true);
        menu.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPopupMenu popup = menu.getPopupMenu();
        popup.setBackground(COLOR_CREAM);
        popup.setBorder(BorderFactory.createLineBorder(COLOR_ROSE_PINK, 1));

        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                menu.setBackground(COLOR_ESPRESSO);
                menu.setForeground(COLOR_PASTEL_PINK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!menu.isPopupMenuVisible()) {
                    menu.setBackground(COLOR_COFFEE);
                    menu.setForeground(COLOR_CREAM);
                }
            }
        });
    }

    private void styleMenuItem(JMenuItem item, Font font) {
        Border padding = BorderFactory.createEmptyBorder(6, 14, 6, 18);
        item.setFont(font);
        item.setOpaque(true);
        item.setBackground(COLOR_CREAM);
        item.setForeground(COLOR_ESPRESSO);
        item.setBorder(padding);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        item.addChangeListener(e -> {
            if (item.isArmed()) {
                item.setBackground(COLOR_PASTEL_PINK);
                item.setForeground(COLOR_COFFEE);
            } else {
                item.setBackground(COLOR_CREAM);
                item.setForeground(COLOR_ESPRESSO);
            }
        });
    }

    public javax.swing.JMenuItem getMniPrint() {
        return mniPrint;
    }

    public javax.swing.JMenuItem getMniLogout() {
        return mniLogout;
    }

    public javax.swing.JMenuItem getMniExit() {
        return mniExit;
    }

    public javax.swing.JMenuItem getMniProducts() {
        return mniProducts;
    }

    public javax.swing.JMenuItem getMniRecipes() {
        return mniRecipes;
    }

    public javax.swing.JMenuItem getMniNewOrder() {
        return mniNewOrder;
    }

    public javax.swing.JMenuItem getMniOrders() {
        return mniOrders;
    }

    public javax.swing.JMenuItem getMniCustomers() {
        return mniCustomers;
    }

    public javax.swing.JMenuItem getMniEmployees() {
        return mniEmployees;
    }

    public javax.swing.JMenuItem getMniAdministration() {
        return mniAdministration;
    }

    public javax.swing.JMenuItem getMniPromotions() {
        return mniPromotions;
    }

    public javax.swing.JMenuItem getMniShifts() {
        return mniShifts;
    }

    public javax.swing.JMenuItem getMniTaxes() {
        return mniTaxes;
    }

    public javax.swing.JMenuItem getMniIngredients() {
        return mniIngredients;
    }

    public javax.swing.JMenuItem getMniSuppliers() {
        return mniSuppliers;
    }

    public javax.swing.JMenuItem getMniPackaging() {
        return mniPackaging;
    }

    public javax.swing.JMenuItem getMniCustomersReport() {
        return mniCustomersReport;
    }

    public javax.swing.JMenuItem getMniProductsReport() {
        return mniProductsReport;
    }

    public javax.swing.JMenuItem getMniAbout() {
        return mniAbout;
    }

    public void setOwnerOptionsVisible(boolean visible) {
        mniProducts.setVisible(visible);
        mniRecipes.setVisible(visible);
        mniEmployees.setVisible(visible);
        mniAdministration.setVisible(visible);
        mniPromotions.setVisible(visible);
        mniTaxes.setVisible(visible);
        mnuInventory.setVisible(visible);
        mnuReports.setVisible(visible);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Conix Coffee and Ice Cream Shop",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        menuBar = new javax.swing.JMenuBar() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(COLOR_COFFEE);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mnuFile = new javax.swing.JMenu();
        mniPrint = new javax.swing.JMenuItem();
        sepFile = new javax.swing.JPopupMenu.Separator();
        mniLogout = new javax.swing.JMenuItem();
        mniExit = new javax.swing.JMenuItem();
        mnuManage = new javax.swing.JMenu();
        mniProducts = new javax.swing.JMenuItem();
        mniRecipes = new javax.swing.JMenuItem();
        mniNewOrder = new javax.swing.JMenuItem();
        mniOrders = new javax.swing.JMenuItem();
        mniCustomers = new javax.swing.JMenuItem();
        mniEmployees = new javax.swing.JMenuItem();
        mniAdministration = new javax.swing.JMenuItem();
        mniPromotions = new javax.swing.JMenuItem();
        mniShifts = new javax.swing.JMenuItem();
        mniTaxes = new javax.swing.JMenuItem();
        mnuInventory = new javax.swing.JMenu();
        mniIngredients = new javax.swing.JMenuItem();
        mniSuppliers = new javax.swing.JMenuItem();
        mniPackaging = new javax.swing.JMenuItem();
        mnuReports = new javax.swing.JMenu();
        mniCustomersReport = new javax.swing.JMenuItem();
        mniProductsReport = new javax.swing.JMenuItem();
        mnuHelp = new javax.swing.JMenu();
        mniAbout = new javax.swing.JMenuItem();
        pnlMain = new javax.swing.JPanel();
        pnlCenter = new javax.swing.JPanel();
        pnlCard = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        lblHint = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        lblCopyright = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Conix Coffee and Ice Cream Shop - Menú principal");

        mnuFile.setText("Archivo");

        mniPrint.setText("Imprimir...");
        mnuFile.add(mniPrint);
        mnuFile.add(sepFile);

        mniLogout.setText("Cerrar sesión");
        mnuFile.add(mniLogout);

        mniExit.setText("Salir");
        mnuFile.add(mniExit);

        menuBar.add(mnuFile);

        mnuManage.setText("Gestión");

        mniProducts.setText("Productos");
        mnuManage.add(mniProducts);

        mniRecipes.setText("Recetas y costos");
        mnuManage.add(mniRecipes);

        mniNewOrder.setText("Nuevo pedido");
        mnuManage.add(mniNewOrder);

        mniOrders.setText("Pedidos");
        mnuManage.add(mniOrders);

        mniCustomers.setText("Clientes");
        mnuManage.add(mniCustomers);

        mniEmployees.setText("Empleados");
        mnuManage.add(mniEmployees);

        mniAdministration.setText("Administración");
        mnuManage.add(mniAdministration);

        mniPromotions.setText("Promociones");
        mnuManage.add(mniPromotions);

        mniShifts.setText("Turnos");
        mnuManage.add(mniShifts);

        mniTaxes.setText("Impuestos");
        mnuManage.add(mniTaxes);

        menuBar.add(mnuManage);

        mnuInventory.setText("Inventario");

        mniIngredients.setText("Ingredientes");
        mnuInventory.add(mniIngredients);

        mniSuppliers.setText("Proveedores");
        mnuInventory.add(mniSuppliers);

        mniPackaging.setText("Empaques");
        mnuInventory.add(mniPackaging);

        menuBar.add(mnuInventory);

        mnuReports.setText("Reportes");

        mniCustomersReport.setText("Clientes (CSV)");
        mnuReports.add(mniCustomersReport);

        mniProductsReport.setText("Productos (CSV)");
        mnuReports.add(mniProductsReport);

        menuBar.add(mnuReports);

        mnuHelp.setText("Ayuda");

        mniAbout.setText("Acerca de");
        mnuHelp.add(mniAbout);

        menuBar.add(mnuHelp);

        setJMenuBar(menuBar);

        pnlMain.setBackground(new java.awt.Color(255, 245, 240));
        pnlMain.setPreferredSize(new java.awt.Dimension(760, 480));
        pnlMain.setLayout(new java.awt.BorderLayout());

        pnlCenter.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 16, 40));
        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.GridBagLayout());

        pnlCard.setBackground(new java.awt.Color(250, 218, 221));
        pnlCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(244, 166, 184), 2),
            javax.swing.BorderFactory.createEmptyBorder(24, 44, 24, 44)
        ));
        pnlCard.setLayout(new java.awt.GridBagLayout());

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png"))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlCard.add(lblLogo, gridBagConstraints);

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(111, 78, 55));
        lblWelcome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblWelcome.setText("Bienvenido a Conix Coffee and Ice Cream Shop");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlCard.add(lblWelcome, gridBagConstraints);

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(217, 119, 143));
        lblSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitle.setText("Sistema de Gestión de Cafetería y Heladería");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlCard.add(lblSubtitle, gridBagConstraints);

        lblHint.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblHint.setForeground(new java.awt.Color(62, 36, 24));
        lblHint.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHint.setText("Selecciona una opción en «Gestión» o «Archivo» para comenzar.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        pnlCard.add(lblHint, gridBagConstraints);

        pnlCenter.add(pnlCard, new java.awt.GridBagConstraints());

        pnlMain.add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 14, 20));
        pnlFooter.setOpaque(false);
        pnlFooter.setLayout(new java.awt.BorderLayout());

        lblCopyright.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblCopyright.setForeground(new java.awt.Color(111, 78, 55));
        lblCopyright.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCopyright.setText("© 2026 Conix Coffee and Ice Cream Shop. Todos los derechos reservados.");
        pnlFooter.add(lblCopyright, java.awt.BorderLayout.CENTER);

        pnlMain.add(pnlFooter, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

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
        java.awt.EventQueue.invokeLater(() -> new FrmMain().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenuItem mniAbout;
    private javax.swing.JMenuItem mniAdministration;
    private javax.swing.JMenuItem mniCustomers;
    private javax.swing.JMenuItem mniCustomersReport;
    private javax.swing.JMenuItem mniEmployees;
    private javax.swing.JMenuItem mniExit;
    private javax.swing.JMenuItem mniIngredients;
    private javax.swing.JMenuItem mniLogout;
    private javax.swing.JMenuItem mniNewOrder;
    private javax.swing.JMenuItem mniOrders;
    private javax.swing.JMenuItem mniPackaging;
    private javax.swing.JMenuItem mniPrint;
    private javax.swing.JMenuItem mniProducts;
    private javax.swing.JMenuItem mniProductsReport;
    private javax.swing.JMenuItem mniPromotions;
    private javax.swing.JMenuItem mniRecipes;
    private javax.swing.JMenuItem mniShifts;
    private javax.swing.JMenuItem mniSuppliers;
    private javax.swing.JMenuItem mniTaxes;
    private javax.swing.JMenu mnuFile;
    private javax.swing.JMenu mnuHelp;
    private javax.swing.JMenu mnuInventory;
    private javax.swing.JMenu mnuManage;
    private javax.swing.JMenu mnuReports;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPopupMenu.Separator sepFile;
    // End of variables declaration//GEN-END:variables
}
