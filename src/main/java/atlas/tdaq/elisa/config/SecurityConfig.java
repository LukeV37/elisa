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
    //Configures allowed resources for embedding the application in an IFRAME
    @Value("${elisa.allow.frame.from:}")
    private String allowFrameFrom;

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
        //evaluate first the internal user before checking it against LDAP.
        auth.inMemoryAuthentication()
                .withUser("elisaAPI")
                .password(passwordEncoder().encode("elisaAPIp"))
                .roles("USER");
        auth
            .ldapAuthentication()
            .userDnPatterns(ldapUserDnPattern).userDetailsContextMapper(ldapUser)
            .groupSearchBase(ldapGroupSearchBase)
            .contextSource()
            .url(ldapUrls)
            .managerDn(ldapPrincipal)
            .managerPassword(ldapPrincipalPassword);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
    web.ignoring().antMatchers( "/css/**", "/js/**", "/themes/**", "/images/**","/webjars/**");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
	public LogoutSuccessHandler logoutSuccessHandler() {
	    return new CustomLogoutSuccessHandler();
	}

	@Override
    protected void configure(HttpSecurity http) throws Exception {

        http.addFilter(requestHeaderAuthenticationFilter());
        http.httpBasic().and().authorizeRequests()
//        .anyRequest().permitAll() //this is to test server without authentication; comment out anyRequest().authenticated()
         .antMatchers("/login").permitAll()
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

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }
    @Bean
    public GrantedAuthoritiesMapper grantedAuthoritiesMapper() {
        SimpleAuthorityMapper authorityMapper = new SimpleAuthorityMapper();
        authorityMapper.setConvertToUpperCase(true);
        authorityMapper.setDefaultAuthority("ROLE_USER");
        return authorityMapper;
    }
}
