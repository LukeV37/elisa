package atlas.tdaq.elisa.service;

import atlas.tdaq.elisa.model.Email;

import javax.mail.MessagingException;
import java.net.UnknownHostException;
import java.util.List;

public interface EmailNotification {
	void sendNotification(Email entry) throws UnknownHostException, MessagingException;
    public List<String> MatchAddresses (String mail_to);
}
