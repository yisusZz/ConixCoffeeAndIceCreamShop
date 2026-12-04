
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.service.ProductService;
import java.util.List;

public class ProductController {

    private final ProductMongoManager productMongoManager;
    private final ProductService productService;

    public ProductController() {
        productMongoManager = new ProductMongoManager();
        productService = new ProductService();
    }

    public Product createProduct(
            int id,
            String name,
            float sellingPrice,
            float cost,
            String type,
            int portion,
            float extrasCost,
            String flavour,
            char size,
            boolean temperature) {

        if (findProductById(id) != null) {
            throw new IllegalArgumentException(
                    "A product with this ID already exists."
            );
        }

        Product product = productService.buildProduct(
                id, name, sellingPrice, cost, type,
                portion, extrasCost, flavour, size, temperature
        );

        productMongoManager.createProduct(product);

        return product;
    }

    public void createProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null."
            );
        }

        if (findProductById(product.getId()) != null) {
            throw new IllegalArgumentException(
                    "A product with this ID already exists."
            );
        }

        productMongoManager.createProduct(product);
    }

    public List<Product> getAllProducts() {
        return productMongoManager.readProducts();
    }

    public Product findProductById(int id) {
        return productMongoManager.findProductById(id);
    }

    public boolean updateProduct(
            int id,
            String name,
            float sellingPrice,
            float cost,
            String type,
            int portion,
            float extrasCost,
            String flavour,
            char size,
            boolean temperature) {

        if (findProductById(id) == null) {
            return false;
        }

        Product updatedProduct = productService.buildProduct(
                id, name, sellingPrice, cost, type,
                portion, extrasCost, flavour, size, temperature
        );

        return productMongoManager.updateProduct(updatedProduct);
    }

    public boolean updateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null."
            );
        }

        return productMongoManager.updateProduct(product);
    }

    public boolean deleteProduct(int id) {
        return productMongoManager.deleteProduct(id);
    }
}
