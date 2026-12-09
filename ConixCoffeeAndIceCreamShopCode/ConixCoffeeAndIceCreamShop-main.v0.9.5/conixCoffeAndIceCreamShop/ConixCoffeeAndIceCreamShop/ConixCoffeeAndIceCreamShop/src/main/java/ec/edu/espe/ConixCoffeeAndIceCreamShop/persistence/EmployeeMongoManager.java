/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Employee;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.User;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class EmployeeMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("employees");
    }

    public void createEmployee(Employee employee) {
        getCollection().insertOne(toDocument(employee));
    }

    public List<Employee> readEmployees() {
        List<Employee> employees = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            employees.add(toEmployee(document));
        }

        return employees;
    }

    public Employee findByUsername(String username) {
        Document document = getCollection()
                .find(Filters.eq("_id", username))
                .first();

        if (document == null) {
            return null;
        }

        return toEmployee(document);
    }

    public boolean updateClockedIn(String username, boolean clockedIn) {
        return getCollection()
                .updateOne(Filters.eq("_id", username),
                        Updates.set("clockedIn", clockedIn))
                .getMatchedCount() > 0;
    }

    public boolean deleteEmployee(String username) {
        return getCollection()
                .deleteOne(Filters.eq("_id", username))
                .getDeletedCount() > 0;
    }

    public long countEmployees() {
        return getCollection().countDocuments();
    }

    private Document toDocument(Employee employee) {
        return new Document("_id", employee.getUsername())
                .append("passwordHash",
                        User.hashPassword(employee.getPassword()))
                .append("clockedIn", employee.isClockedIn());
    }

    private Employee toEmployee(Document document) {
        return new Employee(document.getString("_id"),
                document.getString("passwordHash"),
                document.getBoolean("clockedIn", false));
    }
}
