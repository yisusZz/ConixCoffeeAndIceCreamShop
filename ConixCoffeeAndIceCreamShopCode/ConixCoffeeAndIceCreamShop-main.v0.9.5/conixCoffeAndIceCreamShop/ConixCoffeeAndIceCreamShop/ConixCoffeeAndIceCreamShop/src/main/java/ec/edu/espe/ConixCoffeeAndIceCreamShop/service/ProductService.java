
package ec.edu.espe.ConixCoffeeAndIceCreamShop.service;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Beverage;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.IceCream;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.OtherProduct;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Product;

public class ProductService {

    public Product buildProduct(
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

        validateGeneralInformation(id, name, sellingPrice, cost);

        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product type cannot be empty."
            );
        }

        return switch (type.trim().toUpperCase()) {
            case "ICECREAM" -> {
                validateIceCream(portion, extrasCost, flavour);

                yield new IceCream(
                        portion, extrasCost, flavour,
                        id, name.trim(), sellingPrice, cost
                );
            }

            case "BEVERAGE" -> {
                validateBeverage(size);

                yield new Beverage(
                        size, temperature,
                        id, name.trim(), sellingPrice, cost
                );
            }

            case "OTHER" -> new OtherProduct(
                    id, name.trim(), sellingPrice, cost
            );

            default -> throw new IllegalArgumentException(
                    "Invalid product type."
            );
        };
    }

    private void validateGeneralInformation(
            int id, String name, float sellingPrice, float cost) {

        if (id <= 0 || name == null || name.trim().isEmpty()
                || !Float.isFinite(sellingPrice)
                || sellingPrice < 0
                || !Float.isFinite(cost)
                || cost < 0) {

            throw new IllegalArgumentException(
                    "Invalid general product information."
            );
        }
    }

    private void validateIceCream(
            int portion, float extrasCost, String flavour) {

        if (portion <= 0
                || !Float.isFinite(extrasCost)
                || extrasCost < 0
                || flavour == null
                || flavour.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid ice cream information."
            );
        }
    }

    private void validateBeverage(char size) {
        if (size != 'S' && size != 'M' && size != 'L') {
            throw new IllegalArgumentException(
                    "Invalid beverage size."
            );
        }
    }
}
