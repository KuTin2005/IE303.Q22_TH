import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

public class ProductLayoutApp extends Application {

    private ImageView leftImageView;
    private Label leftTitleLabel;
    private Label leftPriceLabel;
    private Label leftBrandLabel;
    private Label leftDescLabel;
    private VBox leftDetailBox;

    public static class Product {
        String title;
        String subTitle;
        String price;
        String brand;
        String imagePath;

        public Product(String title, String subTitle, String price, String brand, String imagePath) {
            this.title = title;
            this.subTitle = subTitle;
            this.price = price;
            this.brand = brand;
            this.imagePath = imagePath;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.initializeDatabase();
        List<Product> products = DatabaseManager.getAllProducts();

        HBox mainRoot = new HBox();
        mainRoot.setPadding(new Insets(25));
        mainRoot.setSpacing(25);
        mainRoot.setStyle("-fx-background-color: #ffffff;");

        // Left Panel: Product Detail
        leftDetailBox = new VBox();
        leftDetailBox.setSpacing(12);
        leftDetailBox.setPrefWidth(350);
        leftDetailBox.setMinWidth(300);
        leftDetailBox.setAlignment(Pos.TOP_LEFT);

        leftImageView = new ImageView();
        leftImageView.setFitWidth(320);
        leftImageView.setFitHeight(220);
        leftImageView.setPreserveRatio(true);

        leftTitleLabel = new Label();
        leftTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        leftTitleLabel.setTextFill(Color.web("#222222"));
        leftTitleLabel.setWrapText(true);

        leftPriceLabel = new Label();
        leftPriceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        leftPriceLabel.setTextFill(Color.web("#111111"));

        leftBrandLabel = new Label();
        leftBrandLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        leftBrandLabel.setTextFill(Color.GRAY);

        leftDescLabel = new Label();
        leftDescLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        leftDescLabel.setTextFill(Color.DARKGRAY);
        leftDescLabel.setWrapText(true);
        leftDescLabel.setPrefWidth(290);

        leftDetailBox.getChildren().addAll(leftImageView, leftTitleLabel, leftPriceLabel, leftBrandLabel, leftDescLabel);

        if (products != null && !products.isEmpty()) {
            updateLeftPanel(products.get(0));
        }

        // Right Panel: Product Grid
        GridPane gridPane = new GridPane();
        gridPane.setHgap(15);
        gridPane.setVgap(15);
        gridPane.setPadding(new Insets(5));

        int columns = 4;
        if (products != null) {
            for (int i = 0; i < products.size(); i++) {
                Product prod = products.get(i);
                VBox card = createProductCard(prod);

                card.setOnMouseClicked(e -> applyTransitionEffect(prod));

                int row = i / columns;
                int col = i % columns;
                gridPane.add(card, col, row);
            }
        }

        ScrollPane scrollPane = new ScrollPane(gridPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-background: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        HBox.setHgrow(scrollPane, Priority.ALWAYS);

        mainRoot.getChildren().addAll(leftDetailBox, scrollPane);

        Scene scene = new Scene(mainRoot, 1250, 650);
        primaryStage.setTitle("Adidas Store - MongoDB Cloud Edition");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox();
        card.setSpacing(5);
        card.setPadding(new Insets(15));
        card.setPrefWidth(200);
        card.setPrefHeight(250);
        card.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 10; -fx-cursor: hand;");

        Label title = new Label(product.title);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        title.setTextFill(Color.web("#333333"));

        Label subTitle = new Label(product.subTitle);
        subTitle.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        subTitle.setTextFill(Color.GRAY);

        ImageView imgView = new ImageView();
        loadImageSafely(imgView, product.imagePath);
        imgView.setFitWidth(160);
        imgView.setFitHeight(110);
        imgView.setPreserveRatio(true);

        HBox imgContainer = new HBox(imgView);
        imgContainer.setAlignment(Pos.CENTER);
        imgContainer.setPadding(new Insets(10, 0, 10, 0));

        HBox bottomBox = new HBox();
        Label brand = new Label(product.brand);
        brand.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        brand.setTextFill(Color.GRAY);

        Label price = new Label(product.price);
        price.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        price.setTextFill(Color.web("#222222"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        bottomBox.getChildren().addAll(brand, spacer, price);
        bottomBox.setAlignment(Pos.BOTTOM_CENTER);

        card.getChildren().addAll(title, subTitle, imgContainer, bottomBox);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #eaeaea; -fx-background-radius: 10; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4);"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 10;"));

        return card;
    }

    private void updateLeftPanel(Product product) {
        loadImageSafely(leftImageView, product.imagePath);
        leftTitleLabel.setText(product.title);
        leftPriceLabel.setText(product.price);
        leftBrandLabel.setText(product.brand);
        leftDescLabel.setText(product.subTitle.contains("excluded") 
            ? "This product is excluded from all promotional discounts and offers." 
            : "Premium quality standard limited edition sneakers.");
    }

    private void loadImageSafely(ImageView imageView, String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
        }
    }

    private void applyTransitionEffect(Product newProduct) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), leftDetailBox);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.1);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), leftDetailBox);
        scaleDown.setFromX(1.0); scaleDown.setFromY(1.0);
        scaleDown.setToX(0.96); scaleDown.setToY(0.96);

        fadeOut.setOnFinished(event -> {
            updateLeftPanel(newProduct);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), leftDetailBox);
            fadeIn.setFromValue(0.1);
            fadeIn.setToValue(1.0);

            ScaleTransition scaleUp = new ScaleTransition(Duration.millis(200), leftDetailBox);
            scaleUp.setFromX(0.96); scaleUp.setFromY(0.96);
            scaleUp.setToX(1.0); scaleUp.setToY(1.0);

            fadeIn.play();
            scaleUp.play();
        });

        fadeOut.play();
        scaleDown.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}