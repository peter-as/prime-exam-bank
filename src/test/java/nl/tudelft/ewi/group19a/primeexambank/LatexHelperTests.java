package nl.tudelft.ewi.group19a.primeexambank;

import static org.junit.jupiter.api.Assertions.*;

import nl.tudelft.ewi.group19a.primeexambank.util.helper.LatexHelper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class LatexHelperTests {

    @Test
    public void testCompileLatexToBase64Pdf() throws IOException, InterruptedException {
        String latexInput = "\\documentclass{article}\\begin{document}Hello\\end{document}";

        Path path = Files.createTempDirectory("latex-forms");
        String pdfBytes = LatexHelper.compileLatexToBase64Pdf(latexInput, path, "test-document");

        byte[] expectedBytes = Files.readAllBytes(Path.of("src/test/resources/documents/test_exam.pdf"));
        String expected = Base64.getEncoder().encodeToString(expectedBytes);

        assertNotNull(pdfBytes);
        assertEquals(expected.length(), pdfBytes.length());
        assertEquals(expected.substring(0, 1000), pdfBytes.substring(0, 1000));
    }
}


