package kz.com.caravan.exceptions.handler;


import kz.com.caravan.exceptions.BadRequestException;
import kz.com.caravan.exceptions.DbNotFoundException;
import kz.com.caravan.exceptions.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;


@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    @ExceptionHandler(DbNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDbNotFoundException(DbNotFoundException ex) {
        log.error("DbNotFoundException exception: ", ex);

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), ex.getDescription());
        return ResponseEntity.status(ex.getStatus()).body(errorResponse);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex) {
        log.error("BadRequestException exception: ", ex);

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), ex.getDescription());
        return ResponseEntity.status(ex.getStatus()).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(MethodArgumentNotValidException ex) {
        log.error("MethodArgumentNotValidException exception: ", ex);

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), ex.getDetailMessageCode());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    private static String getStackTrace(Throwable ex) {
        filterStackTracesByProjectPackage(ex);



        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);

        return sw.toString();
    }

    private static void filterStackTracesByProjectPackage(Throwable ex) {
        if (ex == null) return;

        StackTraceElement[] stackTraces = Arrays.stream(ex.getStackTrace())
                .filter(se -> se.getClassName().startsWith("com."))
                .toArray(StackTraceElement[]::new);

        ex.setStackTrace(stackTraces);
    }
}
