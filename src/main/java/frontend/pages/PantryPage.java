package frontend.pages;

// Frontend Imports - wechseln zwichen Seiten
import frontend.Navigator;
import frontend.NavigationButton;

// Service Import - um an die Daten zu kommen
import services.MealPlannerService;

// Models Imports 
import models.PantryItem; // Datenmodell für Lebensmittel in der Speisekammer
import models.Route; // Adressen der Seiten

// JavaFX Imports
import javafx.geometry.Insets; //innenabstand
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView; //scrollbare liste
import javafx.scene.layout.BorderPane; // Layout 
import javafx.scene.layout.HBox; // horizonta box (nebeneinander)
import javafx.scene.layout.VBox;  // vertikale box (untereinander)
import javafx.geometry.Pos; // enum von positionen  

public class PantryPage extends Page {

    // GUI Elemente
    private Label nameLabel;
    private Label amountLabel;
    private Label categoryLabel;
    private Label brandLabel;
    private Label priceLabel;
    private Label boughtDateLabel;
    private Label expireDateLabel;
    
    private ListView<PantryItem> pantryList;

    // Referenz auf den Service speichern
    private final MealPlannerService mealPlannerService;

    // KONSTRUKTOR
    public PantryPage(Navigator navigator, MealPlannerService mealPlannerService) {
        super(navigator);
        this.mealPlannerService = mealPlannerService;
    }

    @Override
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // -------------------------
        // LINKE SEITE (Liste)
        // -------------------------
        VBox leftSide = new VBox(10);
        Label leftHeader = new Label("Speisekammer:");
        leftHeader.setStyle("-fx-font-weight: bold;");

        pantryList = new ListView<>();
        pantryList.setPrefHeight(400);
        pantryList.setPrefWidth(250);

        pantryList.setOnMouseClicked(event -> {
            PantryItem selected = pantryList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                updateDetails(selected);
            }
        });

        leftSide.getChildren().addAll(leftHeader, pantryList);

        // -------------------------
        // RECHTE SEITE (Details)
        // -------------------------
        VBox rightSide = new VBox(5);
        Label rightHeader = new Label("Lebensmitteldetails:");
        rightHeader.setStyle("-fx-font-weight: bold;");

        nameLabel = new Label("Name: -");
        amountLabel = new Label("Menge: -");
        categoryLabel = new Label("Kategorie: -");
        brandLabel = new Label("Marke: -");
        priceLabel = new Label("Preis: -");
        boughtDateLabel = new Label("Gekauft am: -");
        expireDateLabel = new Label("Verfällt am: -");

        rightSide.getChildren().addAll(
            rightHeader, nameLabel, amountLabel, categoryLabel, 
            brandLabel, priceLabel, boughtDateLabel, expireDateLabel
        );

        // -------------------------
        // MITTE
        // -------------------------
        HBox centerContent = new HBox(20);
        centerContent.getChildren().addAll(leftSide, rightSide);
        root.setCenter(centerContent);

        // -------------------------
        // UNTEN (Buttons)
        // -------------------------
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER); //mittig ausrichten

        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        NavigationButton addBtn = new NavigationButton(
            "Lebensmittel hinzufügen", 
            Route.ADD_GROCERY, 
            this.navigator
        );


        NavigationButton backBtn = new NavigationButton(
            "Zurück zum Hauptmenü", 
            Route.MAIN, 
            this.navigator
        );

        buttonBox.getChildren().addAll(addBtn, backBtn);
        root.setBottom(buttonBox);

        return root;
    }

    private void updateDetails(PantryItem item) {
        nameLabel.setText("Name: " + item.getName());
        
        // Einheit übersetzen falls möglich
        String unitString = "";
        if (item.getUnit() != null && localizedUnitMap != null) {
            unitString = localizedUnitMap.get(item.getUnit());
        }
        amountLabel.setText("Menge: " + item.getAmount() + " " + unitString);
        
        // Kategorie übersetzen falls möglich
        String categoryString = "";
        if (item.getCategory() != null && localizedCategoryMap != null) {
            categoryString = localizedCategoryMap.get(item.getCategory());
        }
        categoryLabel.setText("Kategorie: " + categoryString);
        
        // Optionale Werte
        String brand = (item.getBrand() == null || item.getBrand().isEmpty()) ? "-" : item.getBrand();
        brandLabel.setText("Marke: " + brand);
        
        priceLabel.setText("Preis: " + item.getPrice() + "€");
        boughtDateLabel.setText("Gekauft am: " + item.getPurchaseDate());
        expireDateLabel.setText("Verfällt am: " + item.getExpirationDate());
    }

    @Override
    public void onShow() {
        // Daten aus dem Service laden
        if (mealPlannerService != null) {
            pantryList.getItems().setAll(mealPlannerService.getPantry());
        }
    }
}