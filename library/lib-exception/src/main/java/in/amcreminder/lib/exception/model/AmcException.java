package in.amcreminder.lib.exception.model;

import lombok.Getter;

@Getter
public class AmcException extends RuntimeException {

    private final AmcErrorType errorType;

    public AmcException(String message) {
        this(AmcErrorType.AMC_500, message);
    }

    public AmcException(AmcErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    public static AmcException notFound(String message) {
        return new AmcException(AmcErrorType.AMC_404, message);
    }

    public static AmcException badRequest(String message) {
        return new AmcException(AmcErrorType.AMC_400, message);
    }

    public static AmcException unauthorized(String message) {
        return new AmcException(AmcErrorType.AMC_401, message);
    }

    public static AmcException forbidden(String message) {
        return new AmcException(AmcErrorType.AMC_403, message);
    }

    public static AmcException conflict(String message) {
        return new AmcException(AmcErrorType.AMC_409, message);
    }

    public static AmcException internalServerError(String message) {
        return new AmcException(AmcErrorType.AMC_500, message);
    }
}
