package atlas.tdaq.elisa.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CustomLogoutSuccessHandler<AuditService> extends SimpleUrlLogoutSuccessHandler implements LogoutSuccessHandler {
    protected final Logger logger = LogManager.getLogger(getClass());

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        String refererUrl = request.getHeader("Referer");
        logger.trace("Logout referer "+refererUrl);

        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setPath(request.getContextPath());
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        String authType = (String) request.getParameter("auth");
        logger.debug(authType);
        response.sendRedirect("login?auth="+authType+"&logout=true");
    }
}
