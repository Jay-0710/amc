package in.amcreminder.lib.exception.model;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum AmcErrorType {
    AMC_400(HttpStatus.BAD_REQUEST),
    AMC_401(HttpStatus.UNAUTHORIZED),
    AMC_403(HttpStatus.FORBIDDEN),
    AMC_404(HttpStatus.NOT_FOUND),
    AMC_409(HttpStatus.CONFLICT),
    AMC_500(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus httpStatus;

    AmcErrorType(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
    }
}
