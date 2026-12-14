package com.ecommerce.controller;

import com.ecommerce.dao.MissingRecordException;
import com.ecommerce.dao.PersistenceFailure;
import com.ecommerce.service.InvalidInput;
import java.sql.SQLException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class FailureHandler {
    private ModelAndView error(HttpStatus status, String message) {
        ModelAndView view = new ModelAndView("failure", status);
        return view.addObject("message", message);
    }

    @ExceptionHandler(InvalidInput.class)
    public ModelAndView invalid(InvalidInput e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public ModelAndView binding() {
        return error(HttpStatus.BAD_REQUEST, "Check the numbers and dates in your form.");
    }

    @ExceptionHandler(MissingRecordException.class)
    public ModelAndView missing() {
        return error(HttpStatus.NOT_FOUND, "This record no longer exists.");
    }

    @ExceptionHandler(PersistenceFailure.class)
    public ModelAndView database(PersistenceFailure failure) {
        SQLException sql = (SQLException) failure.getCause();
        if (sql.getErrorCode() == 1062 || "23505".equals(sql.getSQLState())) {
            return error(HttpStatus.CONFLICT, "A record with those unique details already exists.");
        }
        System.getLogger(getClass().getName()).log(System.Logger.Level.ERROR,
                "Database operation failed. SQL state {0}, vendor code {1}", sql.getSQLState(), sql.getErrorCode());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "The database request failed. Please try again later.");
    }
}
