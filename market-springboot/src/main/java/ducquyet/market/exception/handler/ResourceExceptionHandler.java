package ducquyet.market.exception.handler;

import ducquyet.market.dto.response.ErrorResponse;
import ducquyet.market.exception.EmailNotFoundException;
import ducquyet.market.exception.ExistedEmailException;
import ducquyet.market.exception.FileResourceNotFoundException;
import ducquyet.market.exception.UserHasBeenLockedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.nio.file.NoSuchFileException;
import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class ResourceExceptionHandler {
    @ExceptionHandler({FileResourceNotFoundException.class, NoSuchFileException.class} )
    public ResponseEntity<ErrorResponse> handleFileNotFoundException(FileResourceNotFoundException exception) {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        List<String> errors = exception.getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage).toList();
        ErrorResponse errorResponse = ErrorResponse.builder()
                .businessDescription(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(exception.getMessage())
                .errors(errors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler(NoHandlerFoundException.class)
    public ProblemDetail handleNoHandlerFoundException(NoHandlerFoundException exception) {
        ProblemDetail detail=ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                "The requested resource not found"
        );
        detail.setProperty("timestamp", LocalDateTime.now());
        detail.setTitle("Not found");
        detail.setProperty("message",exception.getMessage());
        detail.setProperty("path",exception.getRequestURL());
        return detail;
    }
}
