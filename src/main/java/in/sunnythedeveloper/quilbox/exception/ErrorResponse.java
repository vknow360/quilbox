package in.sunnythedeveloper.quilbox.exception;

import org.springframework.http.HttpStatus;

public record ErrorResponse(HttpStatus statusCode, String message) {
}
