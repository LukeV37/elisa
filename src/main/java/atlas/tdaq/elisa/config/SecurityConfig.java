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
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.authority.mapping.SimpleAuthorityMapper;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;
import org.springframework.security.web.authentication.preauth.RequestHeaderAuthenticationFilter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Security configuration class for authentication and authorization settings.
 * This class configures LDAP, JWT, OAuth2, and session management for the application.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    protected final Logger logger = LogManager.getLogger(getClass());

    //Manages users authentication via SSO
    @Autowired
    private SSOUserDetailsService ssoUserService;
    //Handles authentication via LDAP
    @Autowired
    private LdapUser ldapUser;
    //Custom handler for access denied scenarios
    @Autowired
    private AccessDeniedHandler accessDeniedHandler;
    //Fields storing LDAP configuration properties injected from application.properties file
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
    @Value("${ldap.group.search.filter:(uniqueMember={0})}")
    private String ldapGroupSearchFilter;
    //Configures allowed resources for embedding the application in an IFRAME
    @Value("${elisa.allow.frame.from:}")
    private String allowFrameFrom;
    @Value("${elisa.internal.user}")
    private String internalUser;
    @Value("${elisa.internal.password}")
    private String internalUserPassword;

    /**
     * Configures a provider that handles pre-authenticated users (SSO) using SSOUserDetailsService for user details retrieval
     * @return PreAuthenticatedAuthenticationProvider instance
     */
    @Bean
    public PreAuthenticatedAuthenticationProvider preAuthenticatedAuthenticationProvider(){
        logger.info("Configuring pre authentication provider");
        //UserDetailsByNameServiceWrapper<PreAuthenticatedAuthenticationToken> wrapper = new UserDetailsByNameServiceWrapper<PreAuthenticatedAuthenticationToken>(userDetailsService);
        PreAuthenticatedAuthenticationProvider it = new PreAuthenticatedAuthenticationProvider();
        //it.setPreAuthenticatedUserDetailsService(wrapper);
        it.setPreAuthenticatedUserDetailsService(ssoUserService);
        return it;
    }

    /**
     * Configures and intercepts authentication requests using a custom HTTP header for SSO authentication
     * @return RequestHeaderAuthenticationFilter instance
     * @throws Exception if authentication manager fails to initialize
     */
    @Bean
    public RequestHeaderAuthenticationFilter requestHeaderAuthenticationFilter() throws Exception{
        RequestHeaderAuthenticationFilter it = new RequestHeaderAuthenticationFilter();
        it.setAuthenticationManager(authenticationManager());
        it.setPrincipalRequestHeader("X-forwarded-login");
        it.setExceptionIfHeaderMissing(false);
        return it;
    }

    /**
     * Configures authentication using first the request header filter, in-memory user and LDAP
     * @param auth AuthenticationManagerBuilder
     * @throws Exception if an authenticaiton error occurs
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(preAuthenticatedAuthenticationProvider());
        //in-memory authentication for internal API user
        auth.inMemoryAuthentication()
                .withUser(internalUser)
                .password(passwordEncoder().encode(internalUserPassword))
                .roles("USER");
        //LDAP authentication
        auth
            .ldapAuthentication()
            .userDnPatterns(ldapUserDnPattern).userDetailsContextMapper(ldapUser)
            .groupSearchBase(ldapGroupSearchBase)
            .groupSearchFilter(ldapGroupSearchFilter)
            .contextSource()
            .url(ldapUrls)
            .managerDn(ldapPrincipal)
            .managerPassword(ldapPrincipalPassword);
    }

    /*
     * Configures password encoding mechanism using BCrypt to hash pwds securely
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*
     * Manages active user sessions
     */
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    /*
    Publishes session-related events for session tracking
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /*
    Defines custom logout handler
     */
    @Bean
	public LogoutSuccessHandler logoutSuccessHandler() {
	    return new CustomLogoutSuccessHandler();
	}

    /**
     * Configures HTTP security settings
     * @param http HttpSecurity instance
     * @throws Exception
     */
	@Override
    protected void configure(HttpSecurity http) throws Exception {
        //add filter for header-based authentication
        http.addFilter(requestHeaderAuthenticationFilter());
        //configure basic authentication and allow unrestricted access for some paths
        http.httpBasic().and().authorizeRequests()
//        .anyRequest().permitAll() //this is to test server without authentication; comment out anyRequest().authenticated()
         .antMatchers("/login").permitAll()
         .antMatchers("/webjars/**").permitAll().antMatchers("/js/**").permitAll().antMatchers("/images/**").permitAll().antMatchers("/css/**").permitAll().antMatchers("/themes/**").permitAll()
         .antMatchers("/actuator/health").permitAll()   //authorize only the health check.
         .antMatchers("/actuator/**").authenticated()
         .antMatchers("/api/mt").permitAll()
         .antMatchers("/api/sa").permitAll()
         .antMatchers("/api/**/mt").permitAll()
         .antMatchers("/api/**/sa").permitAll()
         .antMatchers("/api/mt/**").permitAll()
         .antMatchers("/api/**").hasRole("USER")
         .antMatchers("/api/**").authenticated()
         .antMatchers("/**").authenticated();

        http.formLogin().loginPage("/login")
                .defaultSuccessUrl("/index",false) //will not always redirect to the default entry page, but will use previous page before authentication
                .failureUrl("/login?fail=true");
        http
                .logout()
                .logoutSuccessHandler(logoutSuccessHandler())
            	.invalidateHttpSession(true)
            	.permitAll();
        http.oauth2Login()
                .loginPage("/login").defaultSuccessUrl("/index",false);
        http.oauth2ResourceServer(oauth2ResourceServer -> oauth2ResourceServer
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())));
        http.sessionManagement().maximumSessions(-1).sessionRegistry(sessionRegistry());
        http.csrf().disable();
        http.exceptionHandling().accessDeniedHandler(accessDeniedHandler);
        http.exceptionHandling().authenticationEntryPoint(new CustomAuthenticationEntryPoint());
        http.headers().frameOptions().disable().addHeaderWriter(new StaticHeadersWriter("Content-Security-Policy", "frame-ancestors self "+allowFrameFrom));
    }

    /*
    Configures JWT authentication converter, mapping roles from tokens
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }

    /*
    Configures authority mapping to uppercase role name and assigns a default role
     */
    @Bean
    public GrantedAuthoritiesMapper grantedAuthoritiesMapper() {
        SimpleAuthorityMapper authorityMapper = new SimpleAuthorityMapper();
        authorityMapper.setConvertToUpperCase(true);
        authorityMapper.setDefaultAuthority("ROLE_USER");
        return authorityMapper;
    }
}
