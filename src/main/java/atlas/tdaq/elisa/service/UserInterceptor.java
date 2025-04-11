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
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.InetOrgPerson;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.util.ContentCachingRequestWrapper;

@Component
public class UserInterceptor implements HandlerInterceptor {
    private static final Log log = LogFactory.getLog(UserInterceptor.class);
    @Autowired
    OAuth2AuthorizedClientService authclientService;

    //before the actual handler will be executed
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws Exception {

        logRequest(request);
        //for any unsanitized parameter throw an exception
        //except from tinyMCE editors text and user input fields that are sanitized on form submission
        //do not sanitize for message parameter from elisa_insert with attachments, else all xml tags for the input_message are gone
        List<String> requestParameterNames = Collections.list((Enumeration<String>) request.getParameterNames());
        for (String parameterName : requestParameterNames) {
            if (parameterName.equals("message") || parameterName.equals("body") || parameterName.equals("replyToBody") || parameterName.equals("editBody")
                || parameterName.equals("subject") || parameterName.equals("author")
                || parameterName.equals("replyToSubject") || parameterName.equals("replyToAuthor")) {
                continue;
            }
            if (!request.getParameter(parameterName).trim().equals(InputSanitizer.sanitize(request.getParameter(parameterName)))) {
                log.debug("Param " + parameterName + "---getParam: " + request.getParameter(parameterName) + "---InputSanitizer: " + InputSanitizer.sanitize(request.getParameter(parameterName)));
                throw new UnsanitizedRequestException("Unsanitized request parameter: " + parameterName);
            }
        }
        //need to sanitize the request URL as well
        if (!request.getRequestURL().toString().equals(InputSanitizer.sanitize(request.getRequestURL().toString()))) {
            log.debug("Initial request URL: "+request.getRequestURL().toString() +"-----Sanitized request URL: "+InputSanitizer.sanitize(request.getRequestURL().toString()));
            throw new UnsanitizedRequestException("Unsanitized request URL: " + request.getRequestURL());
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth!=null && !auth.isAuthenticated()) {
            log.error("No authenticated user.");
            return false;
        }
        String username = getUserName();
        String displayname = getDisplayName(request);
        String email = getUserEmail(request);

        //Setting user information as HTTP request attribute to be available
        // to the Controller for further processing
        request.setAttribute("full-name",displayname);
        request.setAttribute("username",username);
        request.setAttribute("useremail",email);

        log.info(request.getAttribute("authenticationType")+" authentication for username: "+username+", full-name: "+displayname +", email: "+email);

        return true;
    }

        /**
         * Return the full name of the user. "NOBODY" if there is no security context.
         * The logic depends on the auth mechanism, LDAP or SSO.
         * @param HttpServletRequest request
         * @return the full user name
         */
    private String getDisplayName(HttpServletRequest request) {

    	String displayName="NOBODY"  ;
        request.setAttribute("authenticationType","NONE");

        if(SecurityContextHolder.getContext()!=null && SecurityContextHolder.getContext().getAuthentication()!=null){
            log.trace("getAuthentication is not null");
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Object principal=SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            log.trace("principal "+principal.toString());
            if(principal instanceof org.springframework.security.core.userdetails.User) {
                //SSO authentication
                if (request.getHeader("x-forwarded-fullname") != null && !request.getHeader("x-forwarded-fullname").contains("(null)")) {
                    log.trace("header found.");
                    if (principal instanceof UserDetails) {
                        displayName = request.getHeader("x-forwarded-fullname");
                        request.setAttribute("authenticationType","SSO");
                        log.trace("SSO authentication for: " + displayName);
                    }
                }
                else if (request.getHeader("x-forwarded-fullname") != null && request.getHeader("x-forwarded-fullname").contains("(null)")) {
                    log.trace("Wrong SSO authentication: " + displayName);
                }
                //special API user authentication
                else {
                    displayName = "Generic API user";
                    request.setAttribute("authenticationType","API");
                    log.trace("API User authentication for: " + displayName);
                }
            }
            //LDAP authentication
            else if(principal instanceof InetOrgPerson) {
                displayName=((InetOrgPerson)principal).getDisplayName();
                request.setAttribute("authenticationType","LDAP");
                log.trace("LDAP authentication for: "+displayName);
            }
            //OAuth2 token
            else if (auth instanceof OAuth2AuthenticationToken) {
                OAuth2AuthenticationToken authenticationToken = (OAuth2AuthenticationToken) auth;
                OAuth2User user = authenticationToken.getPrincipal();
                displayName = (String) user.getAttributes().get("name");
                request.setAttribute("authenticationType",authenticationToken.getAuthorizedClientRegistrationId());
                log.trace("OAuth2 ("+authenticationToken.getAuthorizedClientRegistrationId()+") authentication for: "+displayName);
            }
            //JWT (json web token)
            else if(principal instanceof org.springframework.security.oauth2.jwt.Jwt) {
                displayName=((org.springframework.security.oauth2.jwt.Jwt)principal).getClaimAsString("name");
                request.setAttribute("authenticationType","JWT");
                log.trace("JWT authentication for: "+displayName);
            }
        }
        else {
            log.trace("get authentication is NULL");
        }
        return displayName;
    }


    /**
     * Return username, "NOBODY" if there is no security context
     * @return the username
     */
    private String getUserName() {
        String username = "NOBODY";
        if(SecurityContextHolder.getContext()!=null&&SecurityContextHolder.getContext().getAuthentication()!=null){
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof OAuth2AuthenticationToken) {
                log.trace("getUsername from OAuth2AuthenticationToken");
                OAuth2AuthenticationToken authenticationToken = (OAuth2AuthenticationToken) auth;
                OAuth2User user = authenticationToken.getPrincipal();
                username = (String) user.getAttributes().get("name");
            }
            else {
                log.trace("getUsername from UserDetails");
                username = SecurityContextHolder.getContext().getAuthentication().getName();
            }
        }
        return username;
    }

    private String getUserEmail(HttpServletRequest request) {
        String email = "NOEMAIL";
        if(SecurityContextHolder.getContext()!=null&&SecurityContextHolder.getContext().getAuthentication()!=null){
            Object principal=SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            //log.debug("principal "+principal.toString());
            if(principal instanceof org.springframework.security.core.userdetails.User) {
                //get email from SSO
                if (request.getHeader("x-forwarded-email") != null && !request.getHeader("x-forwarded-email").contains("(null)")) {
                    log.trace("header found.");
                    if (principal instanceof UserDetails) {
                        email = request.getHeader("x-forwarded-email");
                    }
                }
            }
            //get email from LDAP
            else if(principal instanceof InetOrgPerson) {
                email=((InetOrgPerson)principal).getMail();
            }
            //get email from OAuth2 token
            else if (auth instanceof OAuth2AuthenticationToken) {
                OAuth2AuthenticationToken authenticationToken = (OAuth2AuthenticationToken) auth;
                OAuth2User user = authenticationToken.getPrincipal();
                email = (String) user.getAttributes().get("email");
            }
            //JWT (json web token)
            else if(principal instanceof org.springframework.security.oauth2.jwt.Jwt) {
                email=((org.springframework.security.oauth2.jwt.Jwt)principal).getClaimAsString("email");
            }
        }
        else {
            log.trace("get authentication is NULL");
        }
        return email;
    }

    private void logRequest(HttpServletRequest request) {
        //do not log GET all_list request
        if(request.getMethod().equals("GET") && request.getRequestURL().toString().contains("entries2json")) {
            log.trace(request.getMethod() + " Request received: " + request.getRequestURL());
        }
        else {
            log.info(request.getMethod() + " Request received: " + request.getRequestURL());
            List<String> headers = Collections.list((Enumeration<String>) request.getHeaderNames());
            log.trace("|-- Headers : " + headers.size());

            for (String headerName : headers) {
                if (headerName.equals("user-agent") || headerName.equals("referer")) {
                    log.debug("|    |-- " + headerName + " : " + request.getHeader(headerName));
                } else {
                    log.trace("|    |-- " + headerName + " : " + request.getHeader(headerName));
                }
            }
            List<String> requestParameterNames = Collections.list((Enumeration<String>) request.getParameterNames());
            log.debug("|-- Parameters  : " + requestParameterNames.size());
            for (String parameterName : requestParameterNames) {
                log.debug("|    |-- " + parameterName + " : " + request.getParameter(parameterName));
            }
            /*try {
                HttpServletRequest req = (HttpServletRequest) request;
                String body = req.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
                log.trace("|-- Body  : " + body);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }*/
        }
    }

}
