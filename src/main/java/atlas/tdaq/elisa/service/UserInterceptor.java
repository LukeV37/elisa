package atlas.tdaq.elisa.service;
/**
 * This interceptor handle principal information.
 * In particular, it retrieves username and full-name 
 * and append the two information as servlet request attibutes to be
 * available to controller for further processing.
 *  
 * @author lucamag
 *
 */
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.InetOrgPerson;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

public class UserInterceptor extends HandlerInterceptorAdapter {
    private static final Log log = LogFactory.getLog(UserInterceptor.class);
   
    //before the actual handler will be executed
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws Exception {

        logRequest(request);

        String username = getUserName();
        String displayname = getDisplayName(request);
        
        //Setting user information as HTTP request attribute to be available
        // to the Controller for further processing
        request.setAttribute("full-name",displayname);
        request.setAttribute("username",username);
        
        log.info("Username: "+username+", Full-name: "+displayname);

        return true;
    }
    
    /**
     * Return the full name of the user. "NOBODY" if there is no security context.
     * The logic depends on the auth mechanism, LDAP or SSO.
     * @param HTTPServletRequest request
     * @return the full user name
     */
    private String getDisplayName(HttpServletRequest request) { 

    	String displayName="NOBODY"  ;
        if(SecurityContextHolder.getContext()!=null&&SecurityContextHolder.getContext().getAuthentication()!=null){
            log.debug("getAuthentication is not null");
            Object principal=SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            log.debug("principal "+principal.toString());
            if(principal instanceof org.springframework.security.core.userdetails.User) {
                //SSO authentication
                if (request.getHeader("x-forwarded-fullname") != null && !request.getHeader("x-forwarded-fullname").contains("(null)")) {
                    log.debug("header found.");
                    if (principal instanceof UserDetails) {
                        displayName = request.getHeader("x-forwarded-fullname");
                        log.info("SSO authentication for: " + displayName);
                    }
                }
                //special API user authentication
                else {
                    displayName = "Generic API user";
                    log.info("API User authentication for: " + displayName);
                }
            }
            //LDAP authentication
            else if(principal instanceof InetOrgPerson) {
                displayName=((InetOrgPerson)principal).getDisplayName();
                log.info("LDAP authentication for: "+displayName);
            }
        }
        else {
            log.debug("get authentication is NULL");
        }
        
        return displayName;
    }


    /**
     * Return username, "NOBODY" if there is no security context
     * The logic depends on the auth mechanism, LDAP or SSO.
     * @return the username
     */
    private String getUserName() {
    	
        if(SecurityContextHolder.getContext()!=null&&SecurityContextHolder.getContext().getAuthentication()!=null){
            return SecurityContextHolder.getContext().getAuthentication().getName();
        }
        return "NOBODY";
    }

    private void logRequest(HttpServletRequest request) {

        log.debug(request.getMethod()+" Request received: "+request.getRequestURL());
        List<String> headers = Collections.list((Enumeration<String>)request.getHeaderNames());
        log.debug("|-- Headers : "+ headers.size()); 

        for (String headerName : headers){
            log.debug("|    |-- "+headerName+" : "+ request.getHeader(headerName));
        }

        List<String> requestParameterNames = Collections.list((Enumeration<String>)request.getParameterNames());
        log.debug("|-- Parameters  : " + requestParameterNames.size()); 

        for (String parameterName : requestParameterNames){
            log.debug("|    |-- "+parameterName + " : " + request.getParameter(parameterName));
        }
        //log.debug("|-- Body  : " + request.get); 

        

    }
    
}
