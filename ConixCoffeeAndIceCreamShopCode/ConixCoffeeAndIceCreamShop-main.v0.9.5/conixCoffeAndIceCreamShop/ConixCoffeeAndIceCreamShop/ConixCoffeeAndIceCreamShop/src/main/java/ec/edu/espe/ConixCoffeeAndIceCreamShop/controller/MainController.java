/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.User;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerReportManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductReportManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmAdministration;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmCustomers;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmEmployees;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmIngredients;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmLogin;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmMain;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmNewOrder;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmOrders;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPackaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPrint;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmProduct;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmPromotions;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmRecipes;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmShifts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmSuppliers;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.view.FrmTaxes;
import java.io.IOException;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class MainController {

    private final FrmMain view;

    public MainController(FrmMain view, User user) {
        this.view = view;
        this.view.setOwnerOptionsVisible(User.OWNER.equals(user.getRole()));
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
        this.view.getMniPromotions().addActionListener(
                event -> openPromotions());
        this.view.getMniShifts().addActionListener(event -> openShifts());
        this.view.getMniTaxes().addActionListener(event -> openTaxes());
        this.view.getMniIngredients().addActionListener(
                event -> openIngredients());
        this.view.getMniSuppliers().addActionListener(
                event -> openSuppliers());
        this.view.getMniPackaging().addActionListener(
                event -> openPackaging());
        this.view.getMniCustomersReport().addActionListener(
                event -> generateCustomersReport());
        this.view.getMniProductsReport().addActionListener(
                event -> generateProductsReport());
        this.view.getMniAbout().addActionListener(event -> showAbout());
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

    private void openPromotions() {
        new PromotionsController(new FrmPromotions()).start();
    }

    private void openShifts() {
        new ShiftsController(new FrmShifts()).start();
    }

    private void openTaxes() {
        new TaxesController(new FrmTaxes()).start();
    }

    private void openIngredients() {
        new IngredientsController(new FrmIngredients()).start();
    }

    private void openSuppliers() {
        new SuppliersController(new FrmSuppliers()).start();
    }

    private void openPackaging() {
        new PackagingController(new FrmPackaging()).start();
    }

    private void generateCustomersReport() {
        try {
            new CustomerReportManager().generateReport(
                    new CustomerMongoManager().readCustomers());
            view.showMessage("Reporte de clientes generado en la carpeta reports.");
        } catch (IOException | RuntimeException e) {
            view.showMessage("No se pudo generar el reporte de clientes.");
        }
    }

    private void generateProductsReport() {
        try {
            new ProductReportManager().generateReport(
                    new ProductMongoManager().readProducts());
            view.showMessage("Reporte de productos generado en la carpeta reports.");
        } catch (IOException | RuntimeException e) {
            view.showMessage("No se pudo generar el reporte de productos.");
        }
    }

    private void showAbout() {
        view.showMessage("Conix Coffee and Ice Cream Shop\n"
                + "Sistema de gestión para cafetería y heladería\n"
                + "Proyecto universitario - ESPE");
    }

    private void logout() {
        view.dispose();
        new LoginController(new FrmLogin()).start();
    }
}
