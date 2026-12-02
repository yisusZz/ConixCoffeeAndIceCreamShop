
package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;
import java.util.List;

public class ProductController {

    private final ProductMongoManager productMongoManager;

    public ProductController() {
        productMongoManager = new ProductMongoManager();
    }

    public void createProduct(Product product) {
        productMongoManager.createProduct(product);
    }

    public List<Product> getAllProducts() {
        return productMongoManager.readProducts();
    }

    public Product findProductById(int id) {
        return productMongoManager.findProductById(id);
    }

    public boolean updateProduct(Product product) {
        return productMongoManager.updateProduct(product);
    }

    public boolean deleteProduct(int id) {
        return productMongoManager.deleteProduct(id);
    }
}
