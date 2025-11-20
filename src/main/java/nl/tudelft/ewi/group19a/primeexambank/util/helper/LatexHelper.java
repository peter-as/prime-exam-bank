package nl.tudelft.ewi.group19a.primeexambank.util.helper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

public class LatexHelper {

    /**
     * Takes a String in latex format and returns a pdf.
     *
     * @param latex the input latex String that will be converted.
     * @param dir the path to the directory where the .tex files will be written to.
     * @param filename the name of the latex AND the pdf file we're creating.
     *
     * @return the pdf file in a Base64 String.
     * @throws IOException in case the file cannot be read or written to.
     * @throws InterruptedException in case the process gets interrupted in the timeout (line 31).
     */
    public static String compileLatexToBase64Pdf(String latex, Path dir, String filename)
            throws IOException, InterruptedException {

        boolean lualatex = latex.contains("\\begin{markdown}");
        Path texFile = dir.resolve(filename + ".tex");
        Files.write(texFile, latex.getBytes());

        // Define the pdflatex command
        String os = System.getProperty("os.name").toLowerCase();

        // Path to TinyTeX installation, default to windows
        String relativePath = "\\tools\\TinyTeX\\bin\\windows\\pdflatex";
        if (lualatex) relativePath = "\\tools\\TinyTeX\\bin\\windows\\lualatex";


        if (os.contains("mac")) {
            // macOS
            relativePath = "/tools/TinyTeX/bin/universal-darwin/pdflatex";
            if (lualatex) relativePath = "/tools/TinyTeX/bin/universal-darwin/lualatex";
        } else if (os.contains("nix") || os.contains("nux") || os.contains("aix")) {
            // Linux/Unix
            relativePath = "/tools/.TinyTeX/bin/x86_64-linux/pdflatex";
            if (lualatex) relativePath = "/tools/.TinyTeX/bin/x86_64-linux/lualatex";
        }

        String binaryPath = System.getProperty("user.dir") + relativePath;

        String[] command = {binaryPath, "-interaction=batchmode", texFile.getFileName().toString()};

        if (lualatex) command = new String[] {
            binaryPath,
            "--shell-escape",
            "-interaction=batchmode",
            texFile.getFileName().toString()
        };

        // The pdf gets generated twice, as to ensure that the page numbers are correctly rendered.
        // (By default page numbers are rendered as placeholder "??" when we recompile the placeholder
        // gets replaced by the correct page value).

        // First pass
        ProcessBuilder pb1 = new ProcessBuilder(command);
        pb1.directory(dir.toFile());
        pb1.redirectErrorStream(true);
        Process process1 = pb1.start();
        process1.waitFor(10, TimeUnit.SECONDS);

        // Second pass
        ProcessBuilder pb2 = new ProcessBuilder(command);
        pb2.directory(dir.toFile());
        pb2.redirectErrorStream(true);
        Process process2 = pb2.start();
        process2.waitFor(10, TimeUnit.SECONDS);

        Path pdfPath = dir.resolve(filename + ".pdf");
        if (!Files.exists(pdfPath)) return null; 

        byte[] pdfBytes = Files.readAllBytes(pdfPath);
        return Base64.getEncoder().encodeToString(pdfBytes);
    }
}
