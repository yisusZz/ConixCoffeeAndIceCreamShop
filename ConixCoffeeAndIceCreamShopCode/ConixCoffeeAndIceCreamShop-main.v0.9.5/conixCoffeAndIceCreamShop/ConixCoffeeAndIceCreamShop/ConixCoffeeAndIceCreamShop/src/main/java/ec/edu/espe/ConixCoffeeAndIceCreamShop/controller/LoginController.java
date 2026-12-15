/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.User;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.UserMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.DataSeeder;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmLogin;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmMain;
import javax.swing.SwingWorker;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class LoginController {

    private final FrmLogin view;
    private final UserMongoManager userManager;
    private final DataSeeder dataSeeder;

    public LoginController(FrmLogin view) {
        this.view = view;
        this.userManager = new UserMongoManager();
        this.dataSeeder = new DataSeeder();
        this.view.setLoginListener(event -> login());
    }

    public void start() {
        view.setVisible(true);
    }

    private void login() {
        String username = view.getUsername();
        String password = view.getPassword();

        view.showMessage("Verificando...");

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                userManager.createDefaultUsersIfEmpty();
                try {
                    dataSeeder.seedIfEmpty();
                } catch (RuntimeException e) {
                    System.err.println("No se pudieron crear los datos iniciales: "
                            + e.getMessage());
                }

                User user = userManager.findByUsername(username);

                if (user != null && user.login(username, password)) {
                    return user;
                }

                return null;
            }

            @Override
            protected void done() {
                try {
                    User user = get();

                    if (user == null) {
                        view.showMessage("Usuario o contraseña incorrectos.");
                        view.clearPassword();
                    } else {
                        openMain(user);
                    }
                } catch (Exception e) {
                    view.showMessage("No se pudo conectar con la base de datos.");
                }
            }
        }.execute();
    }

    private void openMain(User user) {
        view.dispose();
        new MainController(new FrmMain(), user).start();
    }
}
