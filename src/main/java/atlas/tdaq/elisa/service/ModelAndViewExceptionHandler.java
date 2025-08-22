package atlas.tdaq.elisa.service;

import org.apache.logging.log4j.core.config.Order;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ModelAndViewExceptionHandler {
    @ExceptionHandler(UnsanitizedRequestException.class)
    public ModelAndView handleBadParameterException(UnsanitizedRequestException ex) {
        ModelAndView model = new ModelAndView("errorModelAndView");
        model.setStatus(HttpStatus.BAD_REQUEST);
        model.addObject("errorMessage", ex.getMessage());
        return model;
    }
}
