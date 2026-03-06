package atlas.tdaq.elisa.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import atlas.tdaq.elisa.model.Attachment;
import atlas.tdaq.elisa.model.Email;
import atlas.tdaq.elisa.model.Option;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Component
public class EmailNotificationImpl implements EmailNotification {
	private static final Log log = LogFactory.getLog(EmailNotificationImpl.class.getName());
    private final static String DEFAULT_LOGBOOK_NAME ="ATLAS";
	
	@Autowired
    private JavaMailSender mailSender;

	@Value("${elisa.mail.sender}")
    private String elisa_mail_sender;
    @Value("${elisa.mail.replyto}")
    private String elisa_mail_replyto;
    @Value("${elisa.mail.delivery}")
    private String elisa_mail_delivery;
    @Value("${elisa.mail.replyFromMailClient}")
    private String elisa_mail_replyFromMailClient;
    @Value ("${elisa.mail.subject.logbookName}")
    private String subject_logbookName;
    @Value ("${elisa.test.mail.recipients:alina.radu@cern.ch}")
    private String[] elisa_test_mail_recipients;

    //MatchAddresses-algo taken from atlogd
    public List<String> MatchAddresses (String mail_to) {
        String[] addresses=mail_to.split(",");
        HashSet<String> send_to=new HashSet<String>();
        HashSet<String> do_not_send=new HashSet<String>();
        HashSet<String> explicitely_send=new HashSet<String>();
        List<String> send_to_list=new ArrayList<String>();
        // address -> how many times
        HashMap<String,Integer> repeated=new HashMap<String,Integer>();
 
        for (int i=0; i< addresses.length;i++)
        {
            //log.debug("!!"+addresses[i]+"!!");
            addresses[i]=addresses[i].trim();
            if (addresses[i].contains("NONE")) {
                send_to_list.clear();
                log.info("MAIL_IN: " + mail_to);
                log.info("MAIL_OUT: NONE");
                return send_to_list;
            }
            if (repeated.containsKey(addresses[i])) {
                // get number of occurrences for this address
                // increment it
                // and put back again
                repeated.put(addresses[i], repeated.get(addresses[i]) + 1);
            } else {
                // this is first time we see this address, set value '1'
                repeated.put(addresses[i], 1);
            }
        }

        for (java.util.Map.Entry<String, Integer> item : repeated.entrySet()) {
        	  String key = item.getKey();
        	  int times = item.getValue();
        	  log.trace("Key: " + key + " Value: " + times);
        	  String[] address = key.split("/");
        	  //check the format of the email for example  atlas-mm-dcs-developers@cern.ch/MMG+DCS/2
        	  switch (address.length) {
        	  case 0:
                //log.debug("not to send");
                break;
        	  case 1:
        		//log.debug("case 1, put to send_to");
                send_to.add (address[0].trim());
                break;
        	  default:
                String requested_times =  address[address.length - 1];
                //log.debug("requested_times "+requested_times);
                if (requested_times.length() != 1) {
                	//log.debug("bad digit: "+requested_times);
                    continue;
                }
                if (requested_times.equals("0")) {
                	log.debug("do_not_send"+address[0] );
                    do_not_send.add (address[0].trim());
                } 
                else if (requested_times.equals("2") && times>=Integer.parseInt(requested_times)) {
                	log.debug("send_to"+address[0] );
                	send_to.add (address[0].trim());
                }
                else if (requested_times.equals("1")) {
                	log.debug("explicitely_send"+address[0] );
                	explicitely_send.add (address[0].trim());
                }
              }
        }
        for(Iterator<String> it=do_not_send.iterator();it.hasNext();)  {
        	String elem=it.next();
        	log.debug("elem to remove "+elem);
        	send_to.remove(elem);
        }
        for(Iterator<String> it=explicitely_send.iterator();it.hasNext();)  {
        	String elem=it.next();
        	log.debug("elem to add explicitely "+elem);
        	send_to.add(elem);
        }
        for(Iterator<String> it=explicitely_send.iterator();it.hasNext();)  {
        	String elem=it.next();
        	log.debug("elem to add explicitely "+elem);
        	send_to.add(elem);
        }
        
        for(Iterator<String> it=send_to.iterator();it.hasNext();) {
        	String em=it.next();
        	//log.debug("final recipient:"+em+"!!");
        	if(em.isEmpty()==false && em.equals(" ")==false){
        	send_to_list.add(em);
        	}
        }
        log.info("MAIL_IN: "+mail_to);
        String mail_out="";
        for(Iterator<String> it=send_to_list.iterator();it.hasNext();) {
        	mail_out+=it.next()+", ";
        }
        log.info("MAIL_OUT: "+mail_out);
        
        return send_to_list;
    }

    public String simplifyURL(String text){
    	    //find and remove the first part [] of the URL in markdown [http:](http:)
    	    Pattern p = Pattern.compile("(\\[)(http[s]?://[a-zA-Z0-9+&@#/%?=~_|!:.;\\\\-]+)(\\])");
    		Matcher m = p.matcher(text);
    		StringBuffer sb = new StringBuffer();
    		boolean result = m.find();  		
    		while(result) {
        	  m.appendReplacement(sb, "");
        	  result=m.find();
    		}  
    		// Add the last segment of input to the new String
    		m.appendTail(sb);
    		//log.debug(sb.toString());
    		return sb.toString();
    }
    
    @Override
	public void sendNotification(Email em) throws UnknownHostException, MessagingException {
        // Create a thread safe "copy" of the template message and customize it
        log.debug("logbook "+em.getLogbookName());
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper msg_helper;
        msg_helper = new MimeMessageHelper(msg, false,"utf-8");
        //get mail sender from application.properties
        msg_helper.setFrom(elisa_mail_sender);

        final List<String> ToRecipients=MatchAddresses(em.getToRecipients());
        if(ToRecipients.size()!=0){
			InetAddress addr = InetAddress.getLocalHost();
			String serverip = addr.getHostAddress();
			String hostname = addr.getHostName();
			log.debug("hostname="+hostname);
			log.debug("server hostip="+serverip);
			String[] ToRecipientsArray = ToRecipients.toArray(new String[ToRecipients.size()]);

			//get mail replyto from application.properties
			msg_helper.setReplyTo(elisa_mail_replyto);

			//check if is a test instance or not for mail delivery
			if(elisa_mail_delivery.equals("off")){
			   //String[] recip= new String[] { "alina.radu@cern.ch"};
                String[] recip= elisa_test_mail_recipients;
                if(recip.length!=0 || !recip[0].equals("none")) {
			      msg_helper.setBcc(recip);
			      log.info("Test instance - email sent to: " + String.join(", ", recip));
                }
            }
			else if(elisa_mail_delivery.equals("on")) {
			    //ADC wants to see to whom the email notification has been sent
			    if(em.getLogbookName().equals("ADC") || em.getLogbookName().equals("ADCShiftReports") || em.getLogbookName().equals("ASD")) {
			        msg_helper.setTo(ToRecipientsArray);
                }
			    else {
                    msg_helper.setBcc(ToRecipientsArray);
                }
            }
			else {
			    log.error("Wrong configuration value for elisa.mail.delivery");
            }

		String subject="";
        //add logbook name to the subject
        // if value is none: no value is added
        // if value is on: logbook name is added
        // if any other value is defined: the string is added
        if(!subject_logbookName.equals("none")) {
            if (subject_logbookName.equals("on")) {
                subject = subject.concat("["+em.getLogbookName()+"]");
            }
            else if (!subject_logbookName.isEmpty()) {
                subject = subject.concat("["+subject_logbookName+"]");
            }
        }
        if(em.getAuthor()!=null){
        	subject=subject.concat("[").concat(em.getAuthor()).concat("]");
        }
        if(em.getMessageType()!=null){
        	if(em.getMessageType().equals("Data Quality")){
            	subject=subject.concat("[").concat(em.getMessageType()).concat("]");
    			/*for(Iterator<String> it= (em.getOptions()).iterator();it.hasNext();) {
  				  String nv=(String)it.next();
  				  String[] nvsplit=nv.split("=");
  				  //log.info(nvsplit[0]+" and the value "+nvsplit[1]);
  				  if(nvsplit[0].equals("DQ_Type")){
  					  subject=subject.concat("[").concat(nvsplit[1]).concat("] ");
  				  }
    			}*/
    			log.debug("get options"+em.getOptions());
    			for(Option o:em.getOptions().getList()) {
                                  if(o.getName().equals("DQ_Type")){
                                          subject=subject.concat("[").concat(o.getValue()).concat("] ");
                                  }
    			}
        	}
        	else {
            	subject=subject.concat("[").concat(em.getMessageType()).concat("] ");        		
        	}
        }  

        if(em.getSubject()!=null){
        	subject=subject.concat(em.getSubject());
        }
        		
        msg.setSubject(subject);
   
        String mail_link =em.getMailLink();
        log.debug("get config mail_link: "+mail_link);
        if(mail_link==null || mail_link=="") {
            if (hostname.contains("elisagpn")) {
                mail_link = "http://elisagpn.cern.ch/elisa/";
            } else if (hostname.contains("vmk-atd-elisa-1")) {
                mail_link = "https://pc-atd-elisa.cern.ch/elisa/";
            } else if (hostname.contains("pcatd")) {
                mail_link = "http://localhost:8090/elisa/";
            } else if (hostname.contains("vm-tdq-web-test")) {
                mail_link = "https://atlasop.cern.ch/elisa/";
            }
        }
        log.debug("mail_link: "+mail_link);
        //log.debug("email text in markdown:"+body);
        String body="";
        if(em.getBody()!=null) {
            body = em.getBody();
        }

        String text = "";
            if(elisa_mail_replyFromMailClient.equals("on")) {
                text += "------- WRITE YOUR REPLY ABOVE ------<br>";
            }
            if (em.getLogbookName().equals(DEFAULT_LOGBOOK_NAME)) {
                text +=
                        "Display: <a href=\"" + mail_link + "display/" + em.getMessageID() + "\">"+ mail_link + "display/" + em.getMessageID() +"</a><br>" +
                        "Reply: <a href=\"" + mail_link + "replyTo/" + em.getMessageID() + "\">"+ mail_link + "replyTo/" + em.getMessageID() +"</a><br>" +
                        "Edit: <a href=\"" + mail_link + "edit/" + em.getMessageID() + "\">"+ mail_link + "edit/" + em.getMessageID() +"</a><br>";
                if (em.getAttachments() != null) {
                    text += "Attachments: ";
                    for (Iterator<Attachment> it = em.getAttachments().getList().iterator(); it.hasNext(); ) {
                        Attachment a = (Attachment) it.next();
                        text += "<a href=\"" + mail_link + "api/messages/" + em.getMessageID() + "/attachments/" + a.getID() + "\">"+mail_link + "api/messages/" + em.getMessageID() + "/attachments/" + a.getID()+"</a><br>";
                    }
                }
            } else {
                text +=
                        "Display: <a href=\"" + mail_link + "display/" + em.getMessageID() + "?logbook=" + em.getLogbookName() + "\">"+ mail_link + "display/" + em.getMessageID() + "?logbook=" + em.getLogbookName() +"</a><br>" +
                        "Reply: <a href=\"" + mail_link + "replyTo/" + em.getMessageID() + "?logbook=" + em.getLogbookName() + "\">"+ mail_link + "replyTo/" + em.getMessageID() + "?logbook=" + em.getLogbookName() +"</a><br>" +
                        "Edit: <a href=\"" + mail_link + "edit/" + em.getMessageID() + "?logbook=" + em.getLogbookName() + "\">"+mail_link + "edit/" + em.getMessageID() + "?logbook=" + em.getLogbookName() +"</a><br>";
                if (em.getAttachments() != null) {
                    text += "Attachments: ";
                    for (Iterator<Attachment> it = em.getAttachments().getList().iterator(); it.hasNext(); ) {
                        Attachment a = (Attachment) it.next();
                        text += "<a href=\"" + mail_link + "api/" + em.getLogbookName() + "/messages/" + em.getMessageID() + "/attachments/" + a.getID() + "\">"+ mail_link + "api/" + em.getLogbookName() + "/messages/" + em.getMessageID() + "/attachments/" + a.getID() +"</a><br>";
                    }
                }
            }
            text += "----------------------------------<br>" +
                    body +
                    "<br>--------Metadata------------------<br>" +
                    "Author: " + em.getAuthor() + "<br>" +
                    "Status: " + em.getStatus() + "<br>" +
                    "System Affected: " + em.getSystemAffected() + "<br>" +
                    "Message type: " + em.getMessageType() + "<br>";
            if (em.getOptions() != null) {
                for (Option o : em.getOptions().getList()) {
                    text += o.getName() + ": " + o.getValue() + "<br>";
                }
            }
            text += "----------------------------------<br>" +
                    "This is an automatically generated email by ELisA electronic logbook.<br>" +
                    "To unsubscribe, check information here: https://twiki.cern.ch/twiki/bin/view/Sandbox/OnlineHelp#Notification_Configuration";
        
        msg_helper.setText(text, true);
        try{
        	mailSender.send(msg);
        }
        catch(MailException ex) {
            // simply log it and go on...
            log.error(ex.getMessage());
        }
        }
        else log.info("No sender specified.");

	}

}
