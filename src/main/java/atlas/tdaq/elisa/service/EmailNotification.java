package atlas.tdaq.elisa.service;

import atlas.tdaq.elisa.model.Email;
import java.net.UnknownHostException;
import java.util.List;

public interface EmailNotification {
	void sendNotification(Email entry, boolean sendit) throws UnknownHostException;
    public List<String> MatchAddresses (String mail_to);
}
