/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.Shift;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class ShiftMongoManager {

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection("shifts");
    }

    public void saveShift(String name, Shift shift) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del turno no puede estar vacío."
            );
        }

        getCollection().replaceOne(
                Filters.eq("_id", name.trim()),
                toDocument(name.trim(), shift),
                new ReplaceOptions().upsert(true)
        );
    }

    public Shift findShift(String name) {
        Document document = getCollection()
                .find(Filters.eq("_id", name))
                .first();

        if (document == null) {
            return null;
        }

        return toShift(document);
    }

    public List<String> readShiftNames() {
        List<String> names = new ArrayList<>();

        for (Document document : getCollection().find()
                .sort(Sorts.ascending("_id"))) {
            names.add(document.getString("_id"));
        }

        return names;
    }

    public boolean deleteShift(String name) {
        return getCollection()
                .deleteOne(Filters.eq("_id", name))
                .getDeletedCount() > 0;
    }

    public long countShifts() {
        return getCollection().countDocuments();
    }

    private Document toDocument(String name, Shift shift) {
        return new Document("_id", name)
                .append("startTime", shift.getStartTime().toString())
                .append("endTime", shift.getEndTime().toString());
    }

    private Shift toShift(Document document) {
        return new Shift(LocalTime.parse(document.getString("startTime")),
                LocalTime.parse(document.getString("endTime")));
    }
}
