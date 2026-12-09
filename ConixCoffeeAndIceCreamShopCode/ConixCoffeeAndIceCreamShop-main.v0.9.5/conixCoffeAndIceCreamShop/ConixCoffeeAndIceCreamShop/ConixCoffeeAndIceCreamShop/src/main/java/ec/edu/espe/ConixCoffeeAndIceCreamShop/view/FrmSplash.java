/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.controller.LoginController;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class FrmSplash extends javax.swing.JFrame {

    private static final int DELAY_MS = 50;
    private static final int MAX_PROGRESS = 100;

    private final Runnable onFinish;
    private final Timer timer;
    private int progress;

    public FrmSplash() {
        this(null);
    }

    public FrmSplash(Runnable onFinish) {
        this.onFinish = onFinish;
        initComponents();
        this.timer = new Timer(DELAY_MS, event -> advance());
    }

    public void start() {
        setVisible(true);
    }

    private void advance() {
        progress++;
        progressBar.setValue(progress);
        lblStatus.setText(statusFor(progress));

        if (progress >= MAX_PROGRESS) {
            timer.stop();
            dispose();

            if (onFinish != null) {
                onFinish.run();
            }
        }
    }

    private String statusFor(int value) {
        if (value < 35) {
            return "Cargando recursos...";
        }

        if (value < 70) {
            return "Preparando la interfaz...";
        }

        if (value < MAX_PROGRESS) {
            return "Casi listo...";
        }

        return "¡Bienvenido!";
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMain = new javax.swing.JPanel();
        pnlTop = new javax.swing.JPanel();
        pnlCenter = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        pnlBar = new javax.swing.JPanel();
        progressBar = new javax.swing.JProgressBar();
        lblCopyright = new javax.swing.JLabel();
        lblVersion = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Conix Coffee and Ice Cream Shop");
        setUndecorated(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        pnlMain.setBackground(new java.awt.Color(255, 245, 240));
        pnlMain.setPreferredSize(new java.awt.Dimension(640, 400));
        pnlMain.setLayout(new java.awt.BorderLayout());

        pnlTop.setBackground(new java.awt.Color(244, 166, 184));
        pnlTop.setPreferredSize(new java.awt.Dimension(0, 8));
        pnlMain.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlCenter.setLayout(new java.awt.GridLayout(1, 1));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png"))); // NOI18N
        pnlCenter.add(lblLogo);

        pnlMain.add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlFooter.setOpaque(false);
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 50, 20, 50));
        pnlFooter.setPreferredSize(new java.awt.Dimension(0, 130));
        pnlFooter.setLayout(new java.awt.GridLayout(4, 1));

        lblStatus.setText("Cargando recursos...");
        lblStatus.setForeground(new java.awt.Color(111, 78, 55));
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFooter.add(lblStatus);

        pnlBar.setOpaque(false);
        pnlBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 0, 9, 0));
        pnlBar.setLayout(new java.awt.BorderLayout());

        progressBar.setBackground(new java.awt.Color(250, 218, 221));
        progressBar.setForeground(new java.awt.Color(111, 78, 55));
        progressBar.setBorderPainted(false);
        pnlBar.add(progressBar, java.awt.BorderLayout.CENTER);

        pnlFooter.add(pnlBar);

        lblCopyright.setText("© 2026 Conix Coffee and Ice Cream Shop. Todos los derechos reservados.");
        lblCopyright.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblCopyright.setForeground(new java.awt.Color(111, 78, 55));
        lblCopyright.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFooter.add(lblCopyright);

        lblVersion.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblVersion.setForeground(new java.awt.Color(217, 119, 143));
        lblVersion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVersion.setText("Versión 9.5");
        pnlFooter.add(lblVersion);

        pnlMain.add(pnlFooter, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        timer.start();
    }//GEN-LAST:event_formWindowOpened

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmSplash(() -> new LoginController(new FrmLogin()).start()).start());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblVersion;
    private javax.swing.JPanel pnlBar;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JProgressBar progressBar;
    // End of variables declaration//GEN-END:variables
}
