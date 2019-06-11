package atlas.tdaq.elisa.model;

import java.util.List;

import javax.validation.constraints.NotNull;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import atlas.tdaq.elisa.model.Image;

public class NewEntry {

	/**
	 * Class to map an entry given the user fields in the web interface
	 * 
	 * user fields are annotated using JSR-303 for data validation 
	 * 
	 */
    protected final Log logger = LogFactory.getLog(getClass());

    @NotNull
    private String mt_type;
    private String sa;
    //don't do the validation here because the member is not set via jsp form:select
    private String[] saArr;
    private String valid;
    private String user;
    @NotNull
    private String author;
    private String host_ip;
    @NotNull
    private String status;
    private String prefilled;
    @NotNull
    private String subject;
    private String body;
    private String optAttr;
    private String[] optArr;
    private int hasReplies;
    private long replyTo;
    private boolean hasAttach;
    private String attachment_path;
    private List<String> optattrlist;
    private Image image;
    private List<Image> imagelist;
    //private String[] toRecipients;
    private String toRecipients;
    private String sendEmailNotification;
    
	public void setMt_type(String mt_type) {
		this.mt_type = mt_type;
	}

	public String getMt_type() {
		return mt_type;
	}

	public void setSa(String sa) {
		this.sa = sa;
	}

	public String getSa() {
		return sa;
	}

	public void setSaArr(String[] saArr) {
		for (int i=0; i<saArr.length;i++){
		if(saArr[i].startsWith("[")) {
		  saArr[i]=saArr[i].substring(1, saArr[i].length()-1);
		}
		}
		this.saArr = saArr;
	}

	public String[] getSaArr() {
		return saArr;
	}

	public void setValid(String valid) {
		this.valid = valid;
	}

	public String getValid() {
		return valid;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getAuthor() {
		return author;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getUser() {
		return user;
	}

	public void setHost_ip(String host_ip) {
		this.host_ip = host_ip;
	}

	public String getHost_ip() {
		return host_ip;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStatus() {
		return status;
	}

	public void setPrefilled(String prefilled) {
		this.prefilled = prefilled;
	}

	public String getPrefilled() {
		return prefilled;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getSubject() {
		return subject;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getBody() {
		return body;
	}

	public void setOptAttr(String optAttr) {
		this.optAttr = optAttr;
	}

	public String getOptAttr() {
		return optAttr;
	}

	public void setHasReplies(int hasReplies) {
		this.hasReplies = hasReplies;
	}

	public int getHasReplies() {
		return hasReplies;
	}

	public void setReplyTo(long replyTo) {
		this.replyTo = replyTo;
	}

	public long getReplyTo() {
		return replyTo;
	}

	public void setHasAttach(boolean hasAttach) {
		this.hasAttach = hasAttach;
	}

	public boolean getHasAttach() {
		return hasAttach;
	}

	public void setAttachment_path(String attachment_path) {
		this.attachment_path = attachment_path;
		if((attachment_path.equals("") || attachment_path==null)==true) this.setHasAttach(false);
		else this.setHasAttach(true);
	}

	public String getAttachment_path() {
		return attachment_path;
	}

	public void setOptArr(String[] optArr) {
		this.optArr = optArr;
	}

	public String[] getOptArr() {
		return optArr;
	}

	public void setOptattrlist(List<String> optattrlist) {
		this.optattrlist = optattrlist;
	}

	public List<String> getOptattrlist() {
		return optattrlist;
	}

	public void setImage(Image image) {
		this.image = image;
	}

	public Image getImage() {
		return image;
	}

	public void setImagelist(List<Image> imagelist) {
		this.imagelist = imagelist;
		if(imagelist.isEmpty()) this.setHasAttach(false);
		else this.setHasAttach(true);
	}

	public List<Image> getImagelist() {
		return imagelist;
	}

	public void setToRecipients(String toRecipients) {
		this.toRecipients = toRecipients;
	}

	public String getToRecipients() {
		return toRecipients;
	}

	public void setSendEmailNotification(String sendEmailNotification) {
		this.sendEmailNotification = sendEmailNotification;
	}

	public String getSendEmailNotification() {
		return sendEmailNotification;
	}
}
