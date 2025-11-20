package nl.tudelft.ewi.group19a.primeexambank.util;

/**
 * Helper class for returning whether operation was successful
 *
 * @param <T> type of return data. Can be void
 */
public class OperationResult<T> {
    private final boolean success;
    private final T data;
    private final String errorMessage;

    private OperationResult(boolean success, T data, String errorMessage) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> OperationResult<T> success(T data) {
        return new OperationResult<>(true, data, null);
    }

    public static <T> OperationResult<T> failure(String errorMessage) {
        return new OperationResult<>(false, null, errorMessage);
    }

    public static OperationResult<Void> success() {
        return new OperationResult<>(true, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

}

