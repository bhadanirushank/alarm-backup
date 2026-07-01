import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Migrate {
    public static void main(String[] args) throws Exception {
        File desktopDir = new File("C:/Users/rushank/Desktop/alarm ringtone");
        File rawDir = new File("c:/Users/rushank/.gemini/antigravity-ide/scratch/MathAlarm/app/src/main/res/raw");
        
        System.out.println("    val categories = listOf(\"Animal\", \"Funny\", \"Morning\", \"Nature\", \"War\", \"Device\")\n");
        System.out.println("    val ringtoneData = mapOf(");
        
        File[] categories = desktopDir.listFiles(File::isDirectory);
        if (categories == null) return;
        
        for (int i = 0; i < categories.length; i++) {
            File catDir = categories[i];
            String catName = catDir.getName();
            System.out.println("        \"" + catName + "\" to listOf(");
            
            File[] files = catDir.listFiles((d, name) -> name.endsWith(".wav") || name.endsWith(".mp3"));
            if (files != null) {
                for (int j = 0; j < files.length; j++) {
                    File file = files[j];
                    String originalName = file.getName();
                    String nameWithoutExt = originalName.substring(0, originalName.lastIndexOf('.'));
                    
                    // Generate clean title
                    String title = nameWithoutExt.replace("mixkit-", "").replaceAll("-[0-9]+$", "").replace("-", " ");
                    String[] words = title.split(" ");
                    StringBuilder titleCase = new StringBuilder();
                    for (String word : words) {
                        if (word.length() > 0) {
                            titleCase.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
                        }
                    }
                    title = titleCase.toString().trim();
                    
                    // Generate resource name
                    String resName = catName.toLowerCase() + "_" + title.toLowerCase().replace(" ", "_");
                    String newFileName = resName + originalName.substring(originalName.lastIndexOf('.'));
                    
                    // Copy file
                    Files.copy(file.toPath(), new File(rawDir, newFileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    
                    // Generate code
                    System.out.print("            Pair(\"" + title + "\", \"android.resource://${context.packageName}/raw/" + resName + "\")");
                    if (j < files.length - 1) {
                        System.out.println(",");
                    } else {
                        System.out.println();
                    }
                }
            }
            if (i < categories.length - 1) {
                System.out.println("        ),");
            } else {
                System.out.println("        )");
            }
        }
        System.out.println("    )");
    }
}
