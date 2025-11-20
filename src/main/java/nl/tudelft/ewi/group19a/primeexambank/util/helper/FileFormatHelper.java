package nl.tudelft.ewi.group19a.primeexambank.util.helper;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.LinkedList;
import java.util.List;

public class FileFormatHelper {

    protected FileFormatHelper() {
        // Utility Class
    }

    public static OperationResult<List<String[]>> parseCSV(MultipartFile file) {
        CSVParser parser = new CSVParserBuilder()
                .withSeparator(';')
                .withIgnoreQuotations(true)
                .build();

        List<String[]> rows;
        try (Reader reader = new InputStreamReader(file.getInputStream()); CSVReader csvReader =
                new CSVReaderBuilder(reader).withCSVParser(parser).build()) {
            rows = csvReader.readAll();
        } catch (IOException | CsvException e) {
            if (e instanceof CsvException) {
                return OperationResult.failure("File could not be parsed");
            } else {
                return OperationResult.failure("File could not be read");
            }
        }
        return OperationResult.success(rows);
    }

    public static OperationResult<List<String[]>> parseXLSX(MultipartFile file) {
        List<String[]> rows = new LinkedList<>();
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0); // Reads the first sheet

            // Determine amount of columns in sheet
            int maxCols = 0;
            for (Row row : sheet) {
                if (row.getLastCellNum() > maxCols) {
                    maxCols = row.getLastCellNum();
                }
            }

            // Row-by-row check for
            for (Row row : sheet) {
                int lastCell = row.getLastCellNum();
                String[] rowData = new String[lastCell];
                for (int i = 0; i < lastCell; i++) {
                    Cell cell = row.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData[i] = getCellAsString(cell);
                }
                rows.add(rowData);
            }
        } catch (IOException e) {
            return OperationResult.failure("File could not be read");
        }
        return OperationResult.success(rows);
    }

    private static String getCellAsString(Cell cell) {
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            case BLANK: return "";
            default: return "";
        }
    }
}
