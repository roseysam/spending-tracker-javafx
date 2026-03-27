import java.io.*;
import javafx.collections.*;

public class Data {

    private static final String FILE_NAME = "expenses.txt";

    public static void save(ObservableList<Tracker> expenses) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Tracker e : expenses) {
                writer.println(e.toFile());
            }
        } catch (Exception e) {
            System.out.println("Error saving data");
        }
    }

    public static ObservableList<Tracker> load() {
        ObservableList<Tracker> list = javafx.collections.FXCollections.observableArrayList();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(Tracker.fromFile(line));
            }
        } catch (Exception e) {
            System.out.println("No saved data yet.");
        }

        return list;
    }
}