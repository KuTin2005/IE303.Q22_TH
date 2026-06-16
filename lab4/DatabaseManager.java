import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String CONNECTION_STRING = "mongodb+srv://nicknaycuatien_db_user:TmxbKPF39YJg3WFz@cluster0.udezrew.mongodb.net/?appName=Cluster0";
    private static final String DATABASE_NAME = "AdidasStoreDB";
    private static final String COLLECTION_NAME = "products";

    public static void initializeDatabase() {
        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            if (collection.countDocuments() == 0) {
                List<Document> defaultProducts = new ArrayList<>();
                
                defaultProducts.add(new Document("title", "4DFWD PULSE SHOES").append("subTitle", "This product is excluded fr...").append("price", "$160.00").append("brand", "Adidas").append("imagePath", "img1.png"));
                defaultProducts.add(new Document("title", "FORUM MID SHOES").append("subTitle", "This product is excluded fr...").append("price", "$100.00").append("brand", "Adidas").append("imagePath", "img2.png"));
                defaultProducts.add(new Document("title", "SUPERNOVA SHOES").append("subTitle", "NMD City Stock 2").append("price", "$150.00").append("brand", "Adidas").append("imagePath", "img3.png"));
                defaultProducts.add(new Document("title", "ADIDAS RUNNING").append("subTitle", "NMD City Stock 2").append("price", "$160.00").append("brand", "Adidas").append("imagePath", "img4.png"));
                defaultProducts.add(new Document("title", "ADIDAS CLASSIC BLUE").append("subTitle", "NMD City Stock 2").append("price", "$120.00").append("brand", "Adidas").append("imagePath", "img5.png"));
                defaultProducts.add(new Document("title", "4DFWD PULSE ORANGE").append("subTitle", "This product is excluded fr...").append("price", "$160.00").append("brand", "Adidas").append("imagePath", "img6.png"));

                collection.insertMany(defaultProducts);
                System.out.println("-> Da khoi tao du lieu mau len MongoDB Atlas!");
            }
        } catch (Exception e) {
            System.err.println("Loi khoi tao MongoDB: " + e.getMessage());
        }
    }

    // Hàm truy vấn lấy toàn bộ danh sách sản phẩm từ MongoDB về dạng Object List
    public static List<ProductLayoutApp.Product> getAllProducts() {
        List<ProductLayoutApp.Product> list = new ArrayList<>();

        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);
            MongoCollection<Document> collection = database.getCollection(COLLECTION_NAME);

            for (Document doc : collection.find()) {
                list.add(new ProductLayoutApp.Product(
                    doc.getString("title"),
                    doc.getString("subTitle"),
                    doc.getString("price"),
                    doc.getString("brand"),
                    doc.getString("imagePath")
                ));
            }
        } catch (Exception e) {
            System.err.println("Loi truy van du lieu tu MongoDB: " + e.getMessage());
        }
        return list;
    }
}