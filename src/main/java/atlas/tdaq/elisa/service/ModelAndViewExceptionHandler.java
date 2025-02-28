package atlas.tdaq.elisa.service;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class ModelAndViewExceptionHandler {
    @ExceptionHandler(UnsanitizedRequestException.class)
    public ModelAndView handleBadParameterException(UnsanitizedRequestException ex) {
        ModelAndView model = new ModelAndView("errorModelAndView");
        model.addObject("errorMessage", ex.getMessage());
        return model;
    }
}
