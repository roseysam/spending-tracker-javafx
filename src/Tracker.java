import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.time.LocalDate;

public class Tracker {
   private String name;
   private double amount;
   private String category;
   private LocalDate date;

   public Tracker(String name, double amount, String category, LocalDate date) {
      this.name = name;
      this.amount = amount;
      this.category = category;
      this.date = date;
   }

   public double getAmount() {
      return amount;
   }

   public LocalDate getDate() {
      return date;
   }

   public String toFile(){
      return name + "," + amount + "," + category + "," + date;
   }

   public static Tracker fromFile(String line) {
      String[] parts = line.split(",");
      return new Tracker(
              parts[0],
              Double.parseDouble(parts[1]),
              parts[2],
              LocalDate.parse(parts[3])
      );
   }

   @Override
   public String toString() {
      return name + " | $" + amount + " | " + category + " | " + date;
   }

}