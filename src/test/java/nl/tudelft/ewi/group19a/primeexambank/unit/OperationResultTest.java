package nl.tudelft.ewi.group19a.primeexambank.unit;

import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OperationResultTest {

    @Test
    void testSuccessWithData() {
        String testData = "test data";

        OperationResult<String> result = OperationResult.success(testData);

        assertTrue(result.isSuccess());
        assertEquals(testData, result.getData());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testSuccessWithoutData() {
        OperationResult<Void> result = OperationResult.success();

        assertTrue(result.isSuccess());
        assertNull(result.getData());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testFailure() {
        String errorMessage = "Something went wrong";

        OperationResult<String> result = OperationResult.failure(errorMessage);

        assertFalse(result.isSuccess());
        assertNull(result.getData());
        assertEquals(errorMessage, result.getErrorMessage());
    }

    @Test
    void testSuccessWithNullData() {
        OperationResult<String> result = OperationResult.success(null);

        assertTrue(result.isSuccess());
        assertNull(result.getData());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testFailureWithNullErrorMessage() {
        OperationResult<String> result = OperationResult.failure(null);

        assertFalse(result.isSuccess());
        assertNull(result.getData());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testSuccessWithDifferentDataTypes() {
        OperationResult<Integer> intResult = OperationResult.success(42);
        assertTrue(intResult.isSuccess());
        assertEquals(42, intResult.getData());

        OperationResult<Boolean> boolResult = OperationResult.success(true);
        assertTrue(boolResult.isSuccess());
        assertEquals(true, boolResult.getData());
    }

    @Test
    void testWithVoidData() {
        OperationResult<Void> voidResult = OperationResult.success();
        assertTrue(voidResult.isSuccess());
        assertNull(voidResult.getData());
    }

    @Test
    void testNoErrorMessage() {
        OperationResult<Void> voidResult = OperationResult.success(null);
        assertNull(voidResult.getErrorMessage());
    }

}
