import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.*;

import javafx.animation.*;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.temporal.WeekFields;

public class BudgetApp extends Application {

    private ObservableList<Tracker> expenses = Data.load();

    @Override
    public void start(Stage stage) {

        //Title
        Label title = new Label("🌸 My Spending Tracker");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #6a5acd;");

        //  Totals
        Label weeklyLabel = new Label();
        Label monthlyLabel = new Label();
        styleTotal(weeklyLabel);
        styleTotal(monthlyLabel);

        // Inputs
        TextField name = new TextField();
        name.setPromptText("Expense name");
        styleInput(name);

        TextField amount = new TextField();
        amount.setPromptText("Amount");
        styleInput(amount);

        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll(
                " Food", " Shopping", "Transport",
                "Bills", " Fun", " Rent"
        );
        category.setPromptText("Category");
        styleInput(category);

        DatePicker date = new DatePicker();
        styleInput(date);

        //  List
        ListView<Tracker> listView = new ListView<>(expenses);
        listView.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        //  Animated colored cells
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Tracker item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());

                    //Color by category
                    if (item.toString().contains("Food"))
                        setStyle("-fx-background-color: #ffe5b4;");
                    else if (item.toString().contains("Shopping"))
                        setStyle("-fx-background-color: #ffd6e0;");
                    else
                        setStyle("-fx-background-color: white;");

                    // Slide + Fade animation
                    setTranslateX(-40);
                    setOpacity(0);

                    TranslateTransition slide = new TranslateTransition(Duration.millis(250), this);
                    slide.setToX(0);

                    FadeTransition fade = new FadeTransition(Duration.millis(250), this);
                    fade.setToValue(1);

                    slide.play();
                    fade.play();
                }
            }
        });

        // Delete on double click
        listView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Tracker selected = listView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    expenses.remove(selected);
                    Data.save(expenses);
                    updateTotals(weeklyLabel, monthlyLabel);
                }
            }
        });

        // Button
        Button addButton = new Button("Add Expense 💖");
        styleButton(addButton);

        //Button bounce animation
        addButton.setOnAction(e -> {
            animateButton(addButton);

            try {
                String names = name.getText();
                double amounts = Double.parseDouble(amount.getText());
                String categorys = category.getValue();
                LocalDate dates = date.getValue();

                // FIXED validation
                if (names.isEmpty() || category.getValue() == null || date.getValue() == null) {
                    showAlert("Fill all fields!");
                    return;
                }

                expenses.add(new Tracker(names, amounts, categorys, dates));
                Data.save(expenses);

                updateTotals(weeklyLabel, monthlyLabel);

                name.clear();
                amount.clear();
                category.setValue(null);
                date.setValue(null);

            } catch (Exception ex) {
                showAlert("Invalid input!");
            }
        });

        //Clear button
        Button clear = new Button("Clear All ");
        styleButton(clear);

        clear.setOnAction(e -> {
            expenses.clear();
            Data.save(expenses);
            updateTotals(weeklyLabel, monthlyLabel);
        });

        //Layout
        VBox layout = new VBox(15,
                title,
                name,
                amount,
                category,
                date,
                addButton,
                weeklyLabel,
                monthlyLabel,
                listView,
                clear
        );

        layout.setStyle("-fx-padding: 25; -fx-background-color: #fdf6ff;");

        // Fade-in animation
        FadeTransition fade = new FadeTransition(Duration.seconds(1), layout);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        //Initial totals
        updateTotals(weeklyLabel, monthlyLabel);

        Scene scene = new Scene(layout, 400, 600);
        stage.setTitle("💰 Cute Spending Tracker");
        stage.setScene(scene);
        stage.show();
    }

    //Weekly + Monthly totals
    private void updateTotals(Label weekly, Label monthly) {
        double weekTotal = 0;
        double monthTotal = 0;

        LocalDate now = LocalDate.now();
        WeekFields wf = WeekFields.ISO;

        for (Tracker e : expenses) {
            LocalDate d = e.getDate();

            if (now.get(wf.weekOfWeekBasedYear()) == d.get(wf.weekOfWeekBasedYear())
                    && now.getYear() == d.getYear()) {
                weekTotal += e.getAmount();
            }

            if (now.getMonthValue() == d.getMonthValue()
                    && now.getYear() == d.getYear()) {
                monthTotal += e.getAmount();
            }
        }

        weekly.setText("📅 Weekly: $" + weekTotal);
        monthly.setText("📆 Monthly: $" + monthTotal);
    }

    // Styling helpers
    private void styleInput(Control input) {
        input.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #d8b4f8;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 8;"
        );
    }

    private void styleButton(Button b) {
        b.setStyle(
                "-fx-background-color: #ffb6c1;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 10;"
        );
    }

    private void styleTotal(Label l) {
        l.setStyle("-fx-font-size: 16px; -fx-text-fill: #ff69b4;");
    }

    private void animateButton(Button b) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), b);
        st.setFromX(1);
        st.setToX(1.1);
        st.setFromY(1);
        st.setToY(1.1);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).show();
    }

    public static void main(String[] args) {
        launch();
    }
}