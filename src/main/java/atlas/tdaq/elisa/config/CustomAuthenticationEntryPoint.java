package atlas.tdaq.elisa.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.ELRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    protected final Logger logger = LogManager.getLogger(getClass());
    private static final RequestMatcher requestMatcher = new ELRequestMatcher("!hasHeader('Accept','text/html')");

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        logger.trace("request getServletPath:" + request.getServletPath() + " Content_type:" + request.getContentType() + "; Accept " + request.getHeader("Accept"));

        if (isPreflight(request)) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else if (isRestRequest(request) ) {
            logger.debug("REST Request: "+request.getServletPath()+ " - Response code: "+HttpStatus.UNAUTHORIZED + " - "+authException.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            if (request.getContentType() == null) {
                response.setContentType("application/xml");
                response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                        "<error_report><error>" +
                        "<entry key=\"status\">" + HttpStatus.UNAUTHORIZED.value() + "</entry>" +
                        "<entry key=\"code\">" + HttpStatus.UNAUTHORIZED + "</entry>" +
                        "<entry key=\"message\">" + authException.getMessage() + "</entry>" +
                        "<entry key=\"developerMessage\">" + authException.getMessage() + ". Check credentials."+"</entry>" +
                        "<entry key=\"moreInfoUrl\">mailto:atlas-tdaq-cc-wg@cern.ch</entry>" +
                        "</error></error_report>");
            } else if (request.getContentType().contains("application/json")) {
                response.setContentType("application/json");
                response.getWriter().write(new JSONObject()
                        .put("status", HttpStatus.UNAUTHORIZED.value())
                        .put("code", HttpStatus.UNAUTHORIZED)
                        .put("message", authException.getMessage())
                        .put("developerMessage", authException.getMessage()+". Check credentials.")
                        .put("moreInfoUrl", "mailto:atlas-tdaq-cc-wg@cern.ch")
                        .toString());
            } else if (request.getContentType().contains("application/xml")) {
                response.setContentType("application/xml");
                response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                        "<error_report><error>" +
                        "<entry key=\"status\">" + HttpStatus.UNAUTHORIZED.value() + "</entry>" +
                        "<entry key=\"code\">" + HttpStatus.UNAUTHORIZED + "</entry>" +
                        "<entry key=\"message\">" + authException.getMessage() + "</entry>" +
                        "<entry key=\"developerMessage\">" + authException.getMessage() + ". Check credentials."+"</entry>" +
                        "<entry key=\"moreInfoUrl\">mailto:atlas-tdaq-cc-wg@cern.ch</entry>" +
                        "</error></error_report>");
            }
        } else {
            logger.debug("Not REST Request: "+request.getServletPath()+ " - "+authException.getMessage());
            response.sendRedirect("/elisa/login");
        }
    }

    /**
     * Checks if this is a X-domain pre-flight request.
     *
     * @param request
     * @return
     */
    private boolean isPreflight(HttpServletRequest request) {
        return "OPTIONS".equals(request.getMethod());
    }

    /**
     * Checks if it is a rest request, whatever is not matching Accept header with text/html
     *
     * @param request
     * @return
     */
    protected boolean isRestRequest(HttpServletRequest request) {
        return requestMatcher.matches(request);
    }
}