package atlas.tdaq.elisa.service;

import javax.naming.*;
import javax.naming.directory.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collection;
import java.util.Hashtable;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.ldap.userdetails.InetOrgPersonContextMapper;

@Configuration
public class LdapUser extends InetOrgPersonContextMapper {
    private static final Logger log = LogManager.getLogger(LdapUser.class);

	@Value("${elisa.ldapuser.url}")
    private String elisa_ldapuser_url;
	@Value("${elisa.ldapuser.query}")
    private String elisa_ldapuser_query;
	@Value("${elisa.ldapuser.url.P1}")
	private String elisa_ldapuser_P1_url;
	@Value("${elisa.ldapuser.query.P1}")
	private String elisa_ldapuser_P1_query;


	@Override
    public UserDetails mapUserFromContext(DirContextOperations ctx,String username, Collection<? extends GrantedAuthority> authorities)
		throws UsernameNotFoundException {
		
		//log.trace("mapUser From Context is called ");
		String serverip = null;
		try{
		InetAddress addr = InetAddress.getLocalHost();
		serverip = addr.getHostAddress();
		log.trace("server hostip="+serverip);
		  } catch (UnknownHostException e) {
			  log.error("can't get server host name");
		  }
	    String query;
		if(serverip.startsWith("10.")){
		//P1
		query=elisa_ldapuser_P1_query+"=" + username;
	    }
	    else{
		//GPN
		query=elisa_ldapuser_query+"=" + username;
	    }
		String attribute="sn";
		StringBuffer output = new StringBuffer();

		try {
			String url;
			if(serverip.startsWith("10.")){
			//P1
			url = elisa_ldapuser_P1_url;
		    }
		    else {
			//GPN
			url = elisa_ldapuser_url;
		    }
			log.trace("userLDAP context search: "+url+" and query: "+query);
			Hashtable env = new Hashtable();
			env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
			//env.put(Context.INITIAL_CONTEXT_FACTORY, "org.");
			env.put(Context.PROVIDER_URL, url);
			//set the connection timeout to 5sec 
			env.put("com.sun.jndi.ldap.connect.timeout", "5000");
			DirContext newContext = new InitialDirContext(env);

			SearchControls ctrl = new SearchControls();
			ctrl.setSearchScope(SearchControls.SUBTREE_SCOPE);
			//NamingEnumeration results = newContext.search(searchBase, searchFilter, ctrl);
			NamingEnumeration enumeration = newContext.search("", query, ctrl);
			while (enumeration.hasMore()) {
				SearchResult result = (SearchResult) enumeration.next();
				Attributes attribs = result.getAttributes();
				NamingEnumeration values = ((BasicAttribute) attribs.get(attribute)).getAll();
				while (values.hasMore()) {
					if (output.length() > 0) {
						output.append("|");
					}
					output.append(values.next().toString());
				}
			}

			/*while (results != null && results.hasMoreElements()) {
    		System.out.println(">>> here….");
    		SearchResult sr = (SearchResult)results.next();
    		//print out the name
    		System.out.println("name: " + sr.getName());
    		}*/
			} catch (Exception e) {
				e.printStackTrace();
				throw new UsernameNotFoundException(e.toString()+e.getMessage());
			}
			if(output.length()==0){
				throw new UsernameNotFoundException("Invalid login credentials");
			} 
			else {
				log.trace("login "+output.toString());
			    return super.mapUserFromContext(ctx, username, authorities);
			}
	}
    
}
