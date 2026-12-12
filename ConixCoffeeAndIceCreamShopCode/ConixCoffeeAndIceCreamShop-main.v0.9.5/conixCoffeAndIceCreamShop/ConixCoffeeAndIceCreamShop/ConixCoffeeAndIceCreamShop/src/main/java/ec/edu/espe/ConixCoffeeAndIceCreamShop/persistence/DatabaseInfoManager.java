/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import java.util.Map;
import java.util.TreeMap;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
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
