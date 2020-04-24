package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.service.LdapUser;
import atlas.tdaq.elisa.service.SSOUserDetailsService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;
import org.springframework.security.web.authentication.preauth.RequestHeaderAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
//@ImportResource({ "classpath:applicationContext-security.xml" })
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    protected final Logger logger = LogManager.getLogger(getClass());

    @Autowired
    private SSOUserDetailsService ssoUserService;

    @Autowired
    private LdapUser ldapUser;

    @Value("${ldap.urls}")
    private String ldapUrls;

    @Value("${ldap.username}")
    private String ldapPrincipal;

    @Value("${ldap.password}")
    private String ldapPrincipalPassword;

    @Value("${ldap.user.dn.pattern}")
    private String ldapUserDnPattern;

    @Value("${ldap.group.search.base}")
    private String ldapGroupSearchBase;

    @Bean
    public PreAuthenticatedAuthenticationProvider preAuthenticatedAuthenticationProvider(){
        logger.info("Configuring pre authentication provider");
        //UserDetailsByNameServiceWrapper<PreAuthenticatedAuthenticationToken> wrapper = new UserDetailsByNameServiceWrapper<PreAuthenticatedAuthenticationToken>(userDetailsService);
        PreAuthenticatedAuthenticationProvider it = new PreAuthenticatedAuthenticationProvider();
        //it.setPreAuthenticatedUserDetailsService(wrapper);
        it.setPreAuthenticatedUserDetailsService(ssoUserService);
        return it;
    }

    @Bean
    public RequestHeaderAuthenticationFilter requestHeaderAuthenticationFilter() throws Exception{
        RequestHeaderAuthenticationFilter it = new RequestHeaderAuthenticationFilter();
        it.setAuthenticationManager(authenticationManager());
        it.setPrincipalRequestHeader("X-forwarded-login");
        it.setExceptionIfHeaderMissing(false);
        return it;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(preAuthenticatedAuthenticationProvider());
        auth
            .ldapAuthentication()
            .userDnPatterns(ldapUserDnPattern).userDetailsContextMapper(ldapUser)
            .groupSearchBase(ldapGroupSearchBase)
            .contextSource()
            .url(ldapUrls)
            .managerDn(ldapPrincipal)
            .managerPassword(ldapPrincipalPassword);
         auth.inMemoryAuthentication()
            .withUser("elisaAPI")
            .password(passwordEncoder().encode("elisaAPIp"))
            .roles("API_USER");
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
    web.ignoring().antMatchers( "/css/**", "/js/**", "/themes/**", "/images/**", "/webjars/**", "/actuator/loggers/**");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Override
    protected void configure(HttpSecurity http) throws Exception {

        http.addFilter(requestHeaderAuthenticationFilter());
        http.httpBasic().and().authorizeRequests()
//        .anyRequest().permitAll() //this is to test server without authentication; comment out anyRequest().authenticated()
         .antMatchers("/actuator/loggers").permitAll()
         .antMatchers("/login").permitAll()
         .antMatchers("/api/mt").permitAll()
         .antMatchers("/api/sa").permitAll()
         .antMatchers("/api/**/mt").permitAll()
         .antMatchers("/api/**/sa").permitAll()
         .antMatchers("/api/mt/**").permitAll()
         .antMatchers("/api/**").hasRole("API_USER")
         .antMatchers("/api/**").authenticated()
         .antMatchers("/**").authenticated();
        // http.exceptionHandling().authenticationEntryPoint(authenticationEntryPoint);

         //http.formLogin().successHandler(authenticationSuccessHandler);
         //http.formLogin().failureHandler(authenticationFailureHandler);
         http.formLogin().loginPage("/login")
                .defaultSuccessUrl("/index", true)
                .failureUrl("/login?fail=true");
         http.logout()
                .logoutSuccessUrl("/login")
            	.invalidateHttpSession(true)
            	.deleteCookies("JSESSIONID")
            	.permitAll();
        http.sessionManagement().invalidSessionUrl("/login?timeout=true");
        http.csrf().disable();//.requestCache().disable(); // do not preserve original request before redirecting to login page as we will return status code instead of redirect to login page (this is important to disable otherwise session will be created on every request (not containing sessionId/authToken) to non existing endpoint aka curl -i -X GET 'http://localhost:8080/unknown')
        http.exceptionHandling()
                    //Actually Spring already configures default AuthenticationEntryPoint - LoginUrlAuthenticationEntryPoint
                    //This one is REST-specific addition to default one, that is based on PathRequest
                   // .defaultAuthenticationEntryPointFor(getRestAuthenticationEntryPoint(), new AntPathRequestMatcher("/api/**"));
                   // .defaultAuthenticationEntryPointFor(authenticationEntryPoint, new AntPathRequestMatcher("/api/**"));
                    .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), new AntPathRequestMatcher("/api/**"));
       /* private AuthenticationEntryPoint getRestAuthenticationEntryPoint() {
            return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        }
        /*http.exceptionHandling()
            .accessDeniedHandler((req, resp, ex) -> resp.setStatus(HttpServletResponse.SC_FORBIDDEN)) // if someone tries to access protected resource but doesn't have enough permissions
            //.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")) ;*/
        /*.authenticationEntryPoint((request, response, e) ->    // if someone tries to access protected resource without being authenticated (LoginUrlAuthenticationEntryPoint used by default)
                {
                    logger.info("request content_type:"+request.getContentType()+" accept "+request.getAttribute("Accept"));
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    //elisa_client_api python do not have a request content_type set, in this case we return xml
                if(request.getContentType()==null ) {
                    response.setContentType("application/xml");
                    response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                            "<error_report><error>" +
                            "<entry key=\"status\">"+HttpStatus.UNAUTHORIZED.value()+"</entry>" +
                            "<entry key=\"code\">"+HttpStatus.UNAUTHORIZED+"</entry>" +
                            "<entry key=\"message\">"+e.getMessage()+"</entry>" +
                            "<entry key=\"developerMessage\">"+e.getMessage()+"</entry>" +
                            "<entry key=\"moreInfoUrl\">mailto:atlas-tdaq-cc-wg@cern.ch</entry>" +
                            "</error></error_report>");
                }
                else {
                    if (request.getContentType().contains("application/json")) {
                        response.setContentType("application/json");
                        //response.getWriter().write(
                        //new RestError.Builder().setStatus(HttpStatus.UNAUTHORIZED.value()).setCode(404).setMessage("Access denied: check credentials.").toString()
                        //);
                        response.getWriter().write(new JSONObject()
                                .put("status", HttpStatus.UNAUTHORIZED.value())
                                .put("code", HttpStatus.UNAUTHORIZED)
                                .put("message", "Access denied: check credentials.")
                                .put("developerMessage", "Access denied: check credentials.")
                                .put("moreInfoUrl", "mailto:atlas-tdaq-cc-wg@cern.ch")
                                .toString());
                    } else if (request.getContentType().contains("application/xml")) {
                        response.setContentType("application/xml");
                        response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                            "<error_report><error>" +
                            "<entry key=\"status\">"+HttpStatus.UNAUTHORIZED.value()+"</entry>" +
                            "<entry key=\"code\">"+HttpStatus.UNAUTHORIZED+"</entry>" +
                            "<entry key=\"message\">"+e.getMessage()+"</entry>" +
                            "<entry key=\"developerMessage\">"+e.getMessage()+"</entry>" +
                            "<entry key=\"moreInfoUrl\">mailto:atlas-tdaq-cc-wg@cern.ch</entry>" +
                            "</error></error_report>");
                    }
                }
                });*/

        }
}
