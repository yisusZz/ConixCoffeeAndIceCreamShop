/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class Ingredient {

    private int id;
    private String name;
    private String unit;
    private double stock;
    private double minimumStock;
    private double unitCost;

    public Ingredient(int id, String name, String unit, double stock,
            double minimumStock, double unitCost) {
        setId(id);
        setName(name);
        setUnit(unit);
        setStock(stock);
        setMinimumStock(minimumStock);
        setUnitCost(unitCost);
    }

    public void addStock(double quantity) {
        if (!isFinite(quantity) || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a agregar debe ser mayor que cero."
            );
        }

        this.stock += quantity;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El id del ingrediente debe ser mayor que cero."
            );
        }

        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del ingrediente no puede estar vacío."
            );
        }

        this.name = name.trim();
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La unidad del ingrediente no puede estar vacía."
            );
        }

        this.unit = unit.trim();
    }

    public double getStock() {
        return stock;
    }

    public void setStock(double stock) {
        if (!isFinite(stock) || stock < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo."
            );
        }

        this.stock = stock;
    }

    public double getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(double minimumStock) {
        if (!isFinite(minimumStock) || minimumStock < 0) {
            throw new IllegalArgumentException(
                    "El stock mínimo no puede ser negativo."
            );
        }

        this.minimumStock = minimumStock;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(double unitCost) {
        if (!isFinite(unitCost) || unitCost < 0) {
            throw new IllegalArgumentException(
                    "El costo unitario no puede ser negativo."
            );
        }

        this.unitCost = unitCost;
    }
}
