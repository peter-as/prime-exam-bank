package nl.tudelft.ewi.group19a.primeexambank.unit.helper;

import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.FileFormatHelper;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class FileFormatHelperTest {

    @Test
    void parseCSVSuccess() throws IOException {
        String csvContent = "1;2;3\n3;2;3\n4;1;2";
        MultipartFile mockFile = createMockFile(csvContent, "test.csv");

        OperationResult<List<String[]>> result = FileFormatHelper.parseCSV(mockFile);

        assertTrue(result.isSuccess());
        List<String[]> rows = result.getData();
        assertEquals(3, rows.size());
        assertArrayEquals(new String[]{"1", "2", "3"}, rows.get(0));
        assertArrayEquals(new String[]{"3", "2", "3"}, rows.get(1));
        assertArrayEquals(new String[]{"4", "1", "2"}, rows.get(2));
    }

    @Test
    void parseCSVIOException() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getInputStream()).thenThrow(new IOException("File read error"));

        OperationResult<List<String[]>> result = FileFormatHelper.parseCSV(mockFile);

        assertFalse(result.isSuccess());
        assertEquals("File could not be read", result.getErrorMessage());
    }

    @Test
    void parseXLSXSuccess() throws IOException {
        MultipartFile mockFile = createMockXLSXFile();

        OperationResult<List<String[]>> result = FileFormatHelper.parseXLSX(mockFile);

        assertTrue(result.isSuccess());
        List<String[]> rows = result.getData();
        assertEquals(3, rows.size());
        assertArrayEquals(new String[]{"1", "2", "3"}, rows.get(0));
        assertArrayEquals(new String[]{"3.0", "2.0", "3.0"}, rows.get(1));
        assertArrayEquals(new String[]{"4.0", "1.0", "2.0"}, rows.get(2));
    }

    @Test
    void parseXLSXIOException() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getInputStream()).thenThrow(new IOException("File read error"));

        OperationResult<List<String[]>> result = FileFormatHelper.parseXLSX(mockFile);

        assertFalse(result.isSuccess());
        assertEquals("File could not be read", result.getErrorMessage());
    }

    // Helper methods

    private MultipartFile createMockFile(String content, String filename) throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream(content.getBytes()));
        when(mockFile.getOriginalFilename()).thenReturn(filename);
        return mockFile;
    }

    private MultipartFile createMockXLSXFile() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test Sheet");

        // Create header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("1");
        headerRow.createCell(1).setCellValue("2");
        headerRow.createCell(2).setCellValue("3");

        // Create data rows
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue(3);
        row1.createCell(1).setCellValue(2);
        row1.createCell(2).setCellValue(3);

        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue(4);
        row2.createCell(1).setCellValue(1);
        row2.createCell(2).setCellValue(2);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getInputStream()).thenReturn(new ByteArrayInputStream(outputStream.toByteArray()));
        when(mockFile.getOriginalFilename()).thenReturn("test.xlsx");
        return mockFile;
    }


}
