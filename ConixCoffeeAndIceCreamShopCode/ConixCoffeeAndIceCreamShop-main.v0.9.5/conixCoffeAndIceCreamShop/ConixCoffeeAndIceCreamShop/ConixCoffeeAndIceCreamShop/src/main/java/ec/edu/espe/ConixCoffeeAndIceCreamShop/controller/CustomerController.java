package ec.edu.espe.ConixCoffeeAndIceCreamShop.controller;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.CustomerJsonManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class CustomerController {

    private final CustomerJsonManager customerJsonManager;

    public CustomerController() {
        customerJsonManager = new CustomerJsonManager();
    }

    public List<Customer> getAllCustomers() throws IOException {
        return customerJsonManager.loadCustomers();
    }

    public Customer findByEmail(String email) throws IOException {
        for (Customer customer : getAllCustomers()) {
            if (sameEmail(customer.getEmail(), email)) {
                return customer;
            }
        }

        return null;
    }

    public Customer findByPhone(String phone) throws IOException {
        if (phone == null) {
            return null;
        }

        for (Customer customer : getAllCustomers()) {
            if (phone.trim().equals(customer.getPhone())) {
                return customer;
            }
        }

        return null;
    }

    public List<Customer> searchByName(String text) throws IOException {
        List<Customer> results = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            return results;
        }

        String filter = text.trim().toLowerCase();

        for (Customer customer : getAllCustomers()) {
            if (customer.getName().toLowerCase().contains(filter)) {
                results.add(customer);
            }
        }

        return results;
    }

    public Customer createCustomer(String name, String phone, String email)
            throws IOException {

        // The constructor validates name, phone and e-mail.
        Customer customer = new Customer(name, phone, email);

        List<Customer> customers = getAllCustomers();

        if (emailExists(customers, customer.getEmail(), null)) {
            throw new IllegalArgumentException(
                    "A customer with this email already exists.");
        }

        customers.add(customer);
        customerJsonManager.saveCustomers(customers);

        return customer;
    }

    /**
     * Updates the customer whose e-mail is originalEmail.
     *
     * @return false when no customer has that e-mail
     */
    public boolean updateCustomer(String originalEmail, String name,
            String phone, String email) throws IOException {

        // Validates the new data before touching anything.
        Customer validated = new Customer(name, phone, email);

        List<Customer> customers = getAllCustomers();
        Customer existing = null;

        for (Customer customer : customers) {
            if (sameEmail(customer.getEmail(), originalEmail)) {
                existing = customer;
                break;
            }
        }

        if (existing == null) {
            return false;
        }

        if (emailExists(customers, validated.getEmail(), existing)) {
            throw new IllegalArgumentException(
                    "Another customer already uses this email.");
        }

        // Setters are used (not a new object) so the customer's order is kept.
        existing.setName(validated.getName());
        existing.setPhone(validated.getPhone());
        existing.setEmail(validated.getEmail());

        customerJsonManager.saveCustomers(customers);

        return true;
    }

    public boolean deleteCustomer(String email) throws IOException {
        List<Customer> customers = getAllCustomers();

        boolean removed = customers.removeIf(
                customer -> sameEmail(customer.getEmail(), email));

        if (removed) {
            customerJsonManager.saveCustomers(customers);
        }

        return removed;
    }

    private boolean emailExists(List<Customer> customers, String email,
            Customer ignored) {

        for (Customer customer : customers) {
            if (customer != ignored
                    && sameEmail(customer.getEmail(), email)) {
                return true;
            }
        }

        return false;
    }

    private boolean sameEmail(String first, String second) {
        return first != null
                && second != null
                && first.trim().equalsIgnoreCase(second.trim());
    }
}
