package ducquyet.market.exception.handler;

import ducquyet.market.dto.response.ErrorResponse;
import ducquyet.market.exception.EmailNotFoundException;
import ducquyet.market.exception.ExistedEmailException;
import ducquyet.market.exception.UserHasBeenLockedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class UserExceptionHandler {
    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotFoundException(EmailNotFoundException exception) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(ExistedEmailException.class)
    public ResponseEntity<ErrorResponse> handleExistedEmailException(ExistedEmailException exception) {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(UserHasBeenLockedException.class)
    public ResponseEntity<ErrorResponse> handleUserHasBeenLookedException(UserHasBeenLockedException exception) {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException exception) {
        List<String> errors=exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .toList();
        ErrorResponse errorResponse=ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .errors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
