/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.bson.Document;

/**
 *
 * @author Jesus Garcia, @ESPE
 */
public class MongoConnection {

    private static final Path LOCAL_URI_FILE = Paths.get(
            System.getProperty("user.home"),
            ".conix",
            "mongodb.uri"
    );
    private static final Path PROJECT_URI_FILE = Paths.get("mongodb.uri");
    private static final String DATABASE_NAME = "ConixCoffeeAndIceCreamShop";

    private static MongoClient client;

    private MongoConnection() {
    }

    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            client = MongoClients.create(readUri());
        }

        return client.getDatabase(DATABASE_NAME);
    }

    private static String readUri() {
        String uri = readFromFile(LOCAL_URI_FILE);

        if (uri == null) {
            uri = readFromFile(PROJECT_URI_FILE);
        }

        if (uri == null) {
            uri = readFromResource();
        }

        if (uri == null) {
            throw new IllegalStateException(
                    "Paste your MongoDB URI in the file mongodb.uri");
        }

        return uri;
    }

    private static String readFromFile(Path file) {
        if (!Files.exists(file)) {
            return null;
        }

        try {
            return clean(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return null;
        }
    }

    private static String readFromResource() {
        try (InputStream in = MongoConnection.class
                .getResourceAsStream("/mongodb.uri")) {
            if (in == null) {
                return null;
            }

            return clean(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return null;
        }
    }

    private static String clean(String uri) {
        String trimmed = uri.replace("\uFEFF", "").trim();

        if (!trimmed.startsWith("mongodb")) {
            return null;
        }

        return trimmed;
    }

    public static void main(String[] args) {
        getDatabase().runCommand(new Document("ping", 1));
        System.out.println("Connected to MongoDB");
        client.close();
    }
}
