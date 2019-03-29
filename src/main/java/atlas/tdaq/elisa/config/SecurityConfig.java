package atlas.tdaq.elisa.config;

import atlas.tdaq.elisa.service.LdapUser;
import atlas.tdaq.elisa.service.SSOUserDetailsService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsByNameServiceWrapper;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.security.web.authentication.preauth.RequestHeaderAuthenticationFilter;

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

    @Value("${ldap.base.dn}")
    private String ldapBaseDn;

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
            .url(ldapUrls+ldapBaseDn)
            .managerDn(ldapPrincipal)
            .managerPassword(ldapPrincipalPassword);
            //.and() //this does not work if I add
            //.passwordCompare()
            //.passwordEncoder(new BCryptPasswordEncoder());
            //.passwordAttribute("userPassword");

 }


    @Override
    protected void configure(HttpSecurity http) throws Exception {
     http.addFilter(requestHeaderAuthenticationFilter())
         .authorizeRequests()
         .antMatchers("/css/**").permitAll()
         .antMatchers("/js/**").permitAll()
         .antMatchers("/themes/**").permitAll()
         .antMatchers("/images/**").permitAll()
         .antMatchers("/login").permitAll()
         .anyRequest().fullyAuthenticated()
         .and()
         .formLogin()
            .loginPage("/login")
                .defaultSuccessUrl("/index", true)
                .failureUrl("/login?fail=true")
         .and()
         .logout()
                .logoutSuccessUrl("/login")
            	.invalidateHttpSession(true)
            	.deleteCookies("JSESSIONID")
            	.permitAll()
        .and().sessionManagement().invalidSessionUrl("/login?timeout=true");
        http.csrf().disable();

 }
}
