/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Customer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Aleandro Fuel
 */
public class CustomerMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("customers");
    }

    public void createCustomer(Customer customer) {
        getCollection().insertOne(toDocument(customer));
    }

    public List<Customer> readCustomers() {
        seedFromJsonIfEmpty();
        List<Customer> customers = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("name"))) {
            customers.add(toCustomer(document));
        }

        return customers;
    }

    public Customer findCustomerByEmail(String email) {
        Document document = getCollection()
                .find(Filters.eq("email", email))
                .first();

        if (document == null) {
            return null;
        }

        return toCustomer(document);
    }

    public boolean updateCustomer(String originalEmail, Customer customer) {
        return getCollection()
                .updateOne(
                        Filters.eq("email", originalEmail),
                        new Document("$set", toDocument(customer)))
                .getMatchedCount() > 0;
    }

    public boolean deleteCustomer(String email) {
        return getCollection()
                .deleteOne(Filters.eq("email", email))
                .getDeletedCount() > 0;
    }

    public long countCustomers() {
        return getCollection().countDocuments();
    }

    private void seedFromJsonIfEmpty() {
        if (getCollection().countDocuments() > 0) {
            return;
        }

        try {
            List<Customer> jsonCustomers = new CustomerJsonManager().loadCustomers();
            for (Customer customer : jsonCustomers) {
                createCustomer(customer);
            }
        } catch (IOException ignored) {
        }
    }

    private Document toDocument(Customer customer) {
        return new Document("name", customer.getName())
                .append("phone", customer.getPhone())
                .append("email", customer.getEmail());
    }

    private Customer toCustomer(Document document) {
        return new Customer(
                document.getString("name"),
                document.getString("phone"),
                document.getString("email")
        );
    }
}
