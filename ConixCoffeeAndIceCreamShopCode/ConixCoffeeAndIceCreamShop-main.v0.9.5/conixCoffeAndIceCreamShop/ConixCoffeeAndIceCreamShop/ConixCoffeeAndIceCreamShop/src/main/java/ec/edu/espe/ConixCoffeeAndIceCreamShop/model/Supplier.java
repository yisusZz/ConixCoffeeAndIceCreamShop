/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class Supplier {

    private String name;
    private String phone;
    private String email;

    public Supplier(String name, String phone, String email) {
        setName(name);
        setPhone(phone);
        setEmail(email);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del proveedor no puede estar vacío."
            );
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("[0-9+() -]{7,20}")) {
            throw new IllegalArgumentException(
                    "El teléfono del proveedor no tiene un formato válido."
            );
        }
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null
                || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "El correo del proveedor no tiene un formato válido."
            );
        }
        this.email = email.trim();
    }
}
