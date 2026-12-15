/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Employee;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Ingredient;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Order;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OrderDetail;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Packaging;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Promotion;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Recipe;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Shift;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Supplier;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Tax;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.EmployeeMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.IngredientMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.OrderMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PackagingMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.PromotionMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.RecipeMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ShiftMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.SupplierMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.TaxMongoManager;
import java.time.LocalTime;
import java.util.List;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class DataSeeder {

    private final CustomerMongoManager customerManager;
    private final EmployeeMongoManager employeeManager;
    private final IngredientMongoManager ingredientManager;
    private final OrderMongoManager orderManager;
    private final PackagingMongoManager packagingManager;
    private final ProductMongoManager productManager;
    private final PromotionMongoManager promotionManager;
    private final RecipeMongoManager recipeManager;
    private final ShiftMongoManager shiftManager;
    private final SupplierMongoManager supplierManager;
    private final TaxMongoManager taxManager;
    private final OrderService orderService;

    public DataSeeder() {
        this(new CustomerMongoManager(), new EmployeeMongoManager(),
                new IngredientMongoManager(), new OrderMongoManager(),
                new PackagingMongoManager(), new ProductMongoManager(),
                new PromotionMongoManager(), new RecipeMongoManager(),
                new ShiftMongoManager(), new SupplierMongoManager(),
                new TaxMongoManager(), new OrderService());
    }

    public DataSeeder(CustomerMongoManager customerManager,
            EmployeeMongoManager employeeManager,
            IngredientMongoManager ingredientManager,
            OrderMongoManager orderManager,
            PackagingMongoManager packagingManager,
            ProductMongoManager productManager,
            PromotionMongoManager promotionManager,
            RecipeMongoManager recipeManager,
            ShiftMongoManager shiftManager,
            SupplierMongoManager supplierManager,
            TaxMongoManager taxManager,
            OrderService orderService) {
        this.customerManager = customerManager;
        this.employeeManager = employeeManager;
        this.ingredientManager = ingredientManager;
        this.orderManager = orderManager;
        this.packagingManager = packagingManager;
        this.productManager = productManager;
        this.promotionManager = promotionManager;
        this.recipeManager = recipeManager;
        this.shiftManager = shiftManager;
        this.supplierManager = supplierManager;
        this.taxManager = taxManager;
        this.orderService = orderService;
    }

    public void seedIfEmpty() {
        seedCustomers();
        seedEmployees();
        seedSuppliers();
        seedTaxes();
        seedPackaging();
        seedIngredients();
        seedRecipes();
        seedShifts();
        seedPromotions();
        seedOrders();
    }

    private void seedCustomers() {
        if (customerManager.countCustomers() > 0) {
            return;
        }

        customerManager.createCustomer(new Customer("Carlos Perez",
                "0991234567", "carlos.perez@gmail.com"));
        customerManager.createCustomer(new Customer("Maria Lopez",
                "0982345678", "maria.lopez@gmail.com"));
        customerManager.createCustomer(new Customer("Andres Gomez",
                "0973456789", "andres.gomez@gmail.com"));
    }

    private void seedEmployees() {
        if (employeeManager.countEmployees() > 0) {
            return;
        }

        employeeManager.createEmployee(
                new Employee("maria", "empleado123", false));
        employeeManager.createEmployee(
                new Employee("luis", "empleado123", true));
        employeeManager.createEmployee(
                new Employee("ana", "empleado123", false));
    }

    private void seedSuppliers() {
        if (supplierManager.countSuppliers() > 0) {
            return;
        }

        supplierManager.createSupplier(new Supplier("Lácteos Andinos",
                "022345678", "ventas@lacteosandinos.com"));
        supplierManager.createSupplier(new Supplier("Café de Altura",
                "0987654321", "contacto@cafedealtura.com"));
        supplierManager.createSupplier(new Supplier("Harinas del Valle",
                "023456789", "pedidos@harinasdelvalle.com"));
        supplierManager.createSupplier(new Supplier("Distribuidora Dulce",
                "0998765432", "info@distribuidoradulce.com"));
    }

    private void seedTaxes() {
        if (taxManager.countTaxes() > 0) {
            return;
        }

        taxManager.saveTax("IVA 15%", new Tax(15));
        taxManager.saveTax("IVA 12%", new Tax(12));
        taxManager.saveTax("IVA 0%", new Tax(0));
    }

    private void seedShifts() {
        if (shiftManager.countShifts() > 0) {
            return;
        }

        shiftManager.saveShift("Matutino",
                new Shift(LocalTime.of(7, 0), LocalTime.of(15, 0)));
        shiftManager.saveShift("Vespertino",
                new Shift(LocalTime.of(15, 0), LocalTime.of(22, 0)));
        shiftManager.saveShift("Fin de semana",
                new Shift(LocalTime.of(9, 0), LocalTime.of(17, 0)));
    }

    private void seedPromotions() {
        if (promotionManager.countPromotions() > 0) {
            return;
        }

        promotionManager.savePromotion("Bienvenida",
                new Promotion(true, 10));
        promotionManager.savePromotion("Happy hour",
                new Promotion(true, 15));
        promotionManager.savePromotion("Día del helado",
                new Promotion(true, 20));
        promotionManager.savePromotion("Temporada baja",
                new Promotion(false, 5));
    }

    private void seedPackaging() {
        if (packagingManager.countPackaging() > 0) {
            return;
        }

        packagingManager.savePackaging(
                new Packaging("Vaso de papel", 0.10, 100));
        packagingManager.savePackaging(
                new Packaging("Caja de cartón", 0.25, 50));
        packagingManager.savePackaging(
                new Packaging("Bolsa de papel", 0.05, 200));
        packagingManager.savePackaging(
                new Packaging("Envase para helado", 0.15, 80));
    }

    private void seedIngredients() {
        if (!ingredientManager.readIngredients().isEmpty()) {
            return;
        }

        ingredientManager.createIngredient(new Ingredient(1,
                "Café molido", "kg", 5, 1, 12.0));
        ingredientManager.createIngredient(new Ingredient(2,
                "Leche", "l", 20, 5, 0.9));
        ingredientManager.createIngredient(new Ingredient(3,
                "Azúcar", "kg", 10, 2, 1.1));
        ingredientManager.createIngredient(new Ingredient(4,
                "Harina", "kg", 15, 3, 0.8));
        ingredientManager.createIngredient(new Ingredient(5,
                "Chocolate", "kg", 4, 1, 9.5));
        ingredientManager.createIngredient(new Ingredient(6,
                "Mantequilla", "kg", 3, 1, 6.0));
        ingredientManager.createIngredient(new Ingredient(7,
                "Queso crema", "kg", 4, 1, 7.5));
        ingredientManager.createIngredient(new Ingredient(8,
                "Huevos", "unidad", 60, 12, 0.2));
    }

    private void seedRecipes() {
        if (!recipeManager.readRecipes().isEmpty()) {
            return;
        }

        saveRecipe(1, new int[]{1, 2, 3}, new double[]{0.02, 0.1, 0.01});
        saveRecipe(2, new int[]{4, 5, 3, 8, 6},
                new double[]{0.1, 0.05, 0.05, 1, 0.03});
        saveRecipe(3, new int[]{4, 6, 8}, new double[]{0.08, 0.05, 1});
        saveRecipe(4, new int[]{7, 3, 8, 4},
                new double[]{0.1, 0.03, 1, 0.02});
    }

    private void saveRecipe(int productId, int[] ingredientIds,
            double[] quantities) {
        if (productManager.findProductById(productId) == null) {
            return;
        }

        Recipe recipe = new Recipe(productId);

        for (int i = 0; i < ingredientIds.length; i++) {
            recipe.addIngredient(ingredientIds[i], quantities[i]);
        }

        recipeManager.saveRecipe(recipe);
    }

    private void seedOrders() {
        if (orderManager.countOrders() > 0) {
            return;
        }

        List<Product> products = productManager.readProducts();

        if (products.isEmpty()) {
            return;
        }

        Product product = products.get(0);
        Order order = new Order();
        orderService.addProduct(order, new OrderDetail(product, 2,
                product.calculateFinalPrice()));
        orderService.configureTax(order, 15);
        orderManager.saveOrder(order);
    }
}
