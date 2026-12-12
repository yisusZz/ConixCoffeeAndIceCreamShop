/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmAdministration;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmCustomers;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmEmployees;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmLogin;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmMain;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmNewOrder;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmOrders;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPrint;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmProduct;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmRecipes;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class MainController {

    private final FrmMain view;

    public MainController(FrmMain view) {
        this.view = view;
        this.view.getMniPrint().addActionListener(event -> openPrint());
        this.view.getMniLogout().addActionListener(event -> logout());
        this.view.getMniExit().addActionListener(event -> System.exit(0));
        this.view.getMniProducts().addActionListener(
                event -> new FrmProduct().setVisible(true));
        this.view.getMniRecipes().addActionListener(event -> openRecipes());
        this.view.getMniNewOrder().addActionListener(event -> openNewOrder());
        this.view.getMniOrders().addActionListener(event -> openOrders());
        this.view.getMniCustomers().addActionListener(event -> openCustomers());
        this.view.getMniEmployees().addActionListener(
                event -> openEmployees());
        this.view.getMniAdministration().addActionListener(
                event -> openAdministration());
    }

    public void start() {
        view.setVisible(true);
    }

    private void openPrint() {
        new PrintController(new FrmPrint()).start();
    }

    private void openNewOrder() {
        new NewOrderController(new FrmNewOrder()).start();
    }

    private void openRecipes() {
        new RecipesController(new FrmRecipes()).start();
    }

    private void openOrders() {
        new OrdersController(new FrmOrders()).start();
    }

    private void openCustomers() {
        new CustomersController(new FrmCustomers()).start();
    }

    private void openEmployees() {
        new EmployeesController(new FrmEmployees()).start();
    }

    private void openAdministration() {
        new AdministrationController(new FrmAdministration()).start();
    }

    private void logout() {
        view.dispose();
        new LoginController(new FrmLogin()).start();
    }
}
