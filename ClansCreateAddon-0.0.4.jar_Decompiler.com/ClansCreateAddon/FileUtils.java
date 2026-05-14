package ClansCreateAddon;

import java.io.File;
import org.bukkit.configuration.file.FileConfiguration;

public class FileUtils {
   public static void save(File file, FileConfiguration configuration) {
      try {
         configuration.save(file);
         configuration.load(file);
      } catch (Exception e) {
         e.printStackTrace();
      }

   }
}
