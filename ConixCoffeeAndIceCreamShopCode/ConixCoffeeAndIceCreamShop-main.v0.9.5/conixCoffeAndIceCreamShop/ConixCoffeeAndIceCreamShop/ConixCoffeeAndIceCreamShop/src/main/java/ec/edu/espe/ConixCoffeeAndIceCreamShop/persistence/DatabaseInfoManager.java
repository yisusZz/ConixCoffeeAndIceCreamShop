package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import java.util.Map;
import java.util.TreeMap;

public class DatabaseInfoManager {

    public Map<String, Long> countDocumentsByCollection() {
        Map<String, Long> counts = new TreeMap<>();

        for (String name : MongoConnection.getDatabase()
                .listCollectionNames()) {
            counts.put(name, MongoConnection.getDatabase()
                    .getCollection(name).countDocuments());
        }

        return counts;
    }
}
