/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.DatabaseInfoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmAdministration;
import java.util.Map;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class AdministrationController {

    private final FrmAdministration view;
    private final DatabaseInfoManager infoManager;

    public AdministrationController(FrmAdministration view) {
        this.view = view;
        this.infoManager = new DatabaseInfoManager();
        this.view.setRefreshListener(event -> load());
    }

    public void start() {
        view.setVisible(true);
        load();
    }

    private void load() {
        view.showMessage("Consultando la base de datos...");

        new SwingWorker<Map<String, Long>, Void>() {
            @Override
            protected Map<String, Long> doInBackground() {
                return infoManager.countDocumentsByCollection();
            }

            @Override
            protected void done() {
                try {
                    showCollections(get());
                } catch (Exception e) {
                    view.showMessage("No se pudo consultar la base de datos.");
                }
            }
        }.execute();
    }

    private void showCollections(Map<String, Long> counts) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Colección", "Registros"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            model.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        view.setCollectionsModel(model);
        view.showMessage(counts.size() + " colecciones.");
    }
}
