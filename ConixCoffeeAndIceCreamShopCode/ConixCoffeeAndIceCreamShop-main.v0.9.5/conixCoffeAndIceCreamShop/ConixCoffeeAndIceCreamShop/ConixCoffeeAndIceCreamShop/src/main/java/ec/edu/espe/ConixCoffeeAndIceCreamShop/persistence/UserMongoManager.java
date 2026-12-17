package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.User;
import org.bson.Document;

public class UserMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("users");
    }

    public void createUser(User user) {
        getCollection().insertOne(toDocument(user));
    }

    public User findByUsername(String username) {
        Document document = getCollection()
                .find(Filters.eq("_id", username))
                .first();

        if (document == null) {
            return null;
        }

        return toUser(document);
    }

    public long countUsers() {
        return getCollection().countDocuments();
    }

    public void createDefaultUsersIfEmpty() {
        if (countUsers() > 0) {
            return;
        }

        createUser(new User("admin", User.hashPassword("admin123"),
                User.OWNER));
        createUser(new User("empleado", User.hashPassword("empleado123"),
                User.EMPLOYEE));
    }

    private Document toDocument(User user) {
        return new Document("_id", user.getUsername())
                .append("passwordHash", user.getPasswordHash())
                .append("role", user.getRole());
    }

    private User toUser(Document document) {
        return new User(document.getString("_id"),
                document.getString("passwordHash"),
                document.getString("role"));
    }
}
