import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

public class PDFBruteForce {

    public static void main(String[] args) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a PDF file");
        int userSelection = fileChooser.showOpenDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            System.out.println("File selected: " + file.getAbsolutePath());

            // Try to open without password first
            try (PDDocument document = Loader.loadPDF(file)) {
                System.out.println("PDF opened successfully (no password).");
                return;
            } catch (InvalidPasswordException e) {
                System.out.println("Password required. Starting brute force...");
                bruteForcePassword(file);
            } catch (IOException e) {
                System.err.println("Error reading PDF: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void bruteForcePassword(File pdfFile) {
        // Keep charset small for testing; expand later if needed
        String charset = "abc123";
        int maxPasswordLength = 4;

        char[] chars = charset.toCharArray();
        for (int length = 1; length <= maxPasswordLength; length++) {
            if (bruteForceRecursive(pdfFile, chars, new char[length], 0)) {
                return;
            }
        }
        System.out.println("Password not found up to length " + maxPasswordLength);
    }

    private static boolean bruteForceRecursive(File pdfFile, char[] charset, char[] current, int position) {
        if (position == current.length) {
            String password = new String(current);
            if (tryPassword(pdfFile, password)) {
                System.out.println("Password found: " + password);
                return true;
            }
            return false;
        }
        for (char c : charset) {
            current[position] = c;
            if (bruteForceRecursive(pdfFile, charset, current, position + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean tryPassword(File pdfFile, String password) {
        try (PDDocument document = Loader.loadPDF(pdfFile, password)) {
            // If we got here, password was correct
            return true;
        } catch (InvalidPasswordException e) {
            // wrong password
        } catch (IOException e) {
            // other IO/parsing error (report if needed)
            System.err.println("I/O error while testing password '" + password + "': " + e.getMessage());
        }
        return false;
    }
}
