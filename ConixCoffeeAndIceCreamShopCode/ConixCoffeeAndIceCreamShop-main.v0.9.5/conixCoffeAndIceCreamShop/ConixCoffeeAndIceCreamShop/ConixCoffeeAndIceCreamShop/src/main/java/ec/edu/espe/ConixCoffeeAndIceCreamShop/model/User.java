/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.model;

import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class User implements Authenticatable {

    public static final String OWNER = "OWNER";
    public static final String EMPLOYEE = "EMPLOYEE";

    private String username;
    private String passwordHash;
    private String role;

    public User(String username, String passwordHash, String role) {
        setUsername(username);
        setPasswordHash(passwordHash);
        setRole(role);
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "La contraseña no puede estar vacía."
            );
        }

        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    @Override
    public boolean login(String inputUser, String inputPassword) {
        if (inputUser == null || inputPassword == null) {
            return false;
        }

        try {
            return username.equals(inputUser)
                    && BCrypt.checkpw(inputPassword, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario no puede estar vacío."
            );
        }

        this.username = username.trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException(
                    "La contraseña cifrada no puede estar vacía."
            );
        }

        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (!OWNER.equals(role) && !EMPLOYEE.equals(role)) {
            throw new IllegalArgumentException(
                    "El rol debe ser OWNER o EMPLOYEE."
            );
        }

        this.role = role;
    }
}
