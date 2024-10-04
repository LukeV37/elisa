package atlas.tdaq.elisa.model;

import java.io.Serializable;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.text.SimpleDateFormat;
import java.util.List;

public class Entry implements Serializable{
	//this class should contain the displayed properties
	//should be configurable from the form menu on web interface
	
	private static final Log log = LogFactory.getLog(Entry.class);
   
    private long id;

    private Serializable dateTime;

    private int hasReplies;
    
    private long replyTo;
    
    private long threadHead;
 
    private boolean hasAttachments;

    private List<Attachment> attachmentData;
    
    private String body;
    
    private String messageType;
    
    private String systemAffected;
    private String[] saArr;
    
    private String subject;
    
    private String author;
    
    private String status;
    
    private String username;
    
    private String extraAttribute;
    
    private String host_ip;
    
    private String attachment_path;
    
    private List<String> optattrlist;
    private OptionList options;

    private String toRecipients;

    private Image image;

    private List<Image> imagelist;

	private String changedBy;

	private String relatedLogs;

    public void setId(long id) {
		this.id = id;
	}
	public long getId() {
		return id;
	}
	public void setDateTime(Serializable dateTime) {
		
		this.dateTime = timeformat(dateTime);
	}
	public static final String TIME_FORMAT = "yyyy-MM-dd HH:mm";

	public  static String timeformat(Serializable dateTime) {
	    SimpleDateFormat sdf = new SimpleDateFormat(TIME_FORMAT);
	    return sdf.format(dateTime);
	}

	public Serializable getDateTime() {
		return dateTime;
	}
	
	public void setThreadHead(long threadHead) {
		this.threadHead = threadHead;
	}
	public long getThreadHead() {
		return threadHead;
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
	public void setHasAttachments(boolean hasAttachments) {
		this.hasAttachments = hasAttachments;
	}
	public boolean getHasAttachments() {
		return hasAttachments;
	}

	public void setAttachmentData(List<Attachment> attach) {
		this.attachmentData = attach;
	}
	public List<Attachment> getAttachmentData() {
		return attachmentData;
	}
	
	public void setBody(String body) {
		this.body = body;
	}
	public String getBody() {
		return body;
	}
	public void setMessageType(String messageType) {
		this.messageType = messageType;
	}
	public String getMessageType() {
		return messageType;
	}
	public void setSystemAffected(String str) {
		// add a space to the comma delimiter, otherwise the
		// column in the table is too wide
		if(str!=null){
			String replaced=str.replaceAll(",",", ");
			this.systemAffected = replaced;
		}
		else{
			this.systemAffected = str;
		}
	}
	public String getSystemAffected() {
		return systemAffected;
	}
	public void setSaArr(String[] saArr) {
		this.saArr = saArr;
	}
	public String[] getSaArr() {
		return saArr;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getSubject() {
		return subject;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	public String getAuthor() {
		return author;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getStatus() {
		return status;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getUsername() {
		return username;
	}
	public void setExtraAttribute(String extraAttribute) {
		this.extraAttribute = extraAttribute;
	}
	public String getExtraAttribute() {
		return extraAttribute;
	}
	public void setHost_ip(String host_ip) {
		this.host_ip = host_ip;
	}
	public String getHost_ip() {
		return host_ip;
	}
	public void setAttachment_path(String attachment_path) {
		this.attachment_path = attachment_path;
			if((attachment_path.equals("") || attachment_path==null)==true) this.setHasAttachments(false);
			else this.setHasAttachments(true);		
	}

	public String getAttachment_path() {
		return attachment_path;
	}

	public void setToRecipients(String toRecipients) {
		this.toRecipients = toRecipients;
	}

	public String getToRecipients() {
		return toRecipients;
	}

	public void setOptattrlist(List<String> optattrlist) {
		this.optattrlist = optattrlist;
	}

	public List<String> getOptattrlist() {
		return optattrlist;
	}

	public OptionList getOptions() {
		return options;
	}

	public void setOptions(OptionList optattrlist) {
	    if(this.options==null)
	        this.options = new OptionList();
		this.options = optattrlist;
	}

	public void setImage(Image image) {
		this.image = image;
	}

	public Image getImage() {
		return image;
	}

	public void setImagelist(List<Image> imagelist) {
		this.imagelist = imagelist;
		if(imagelist.isEmpty()) this.setHasAttachments(false);
		else this.setHasAttachments(true);
	}

	public List<Image> getImagelist() {
		return imagelist;
	}

	public String getChangedBy() {
		return changedBy;
	}

	public void setChangedBy(String changedBy) {
		this.changedBy = changedBy;
	}

    public String getRelatedLogs() {
        return relatedLogs;
    }

    public void setRelatedLogs(String relatedLogs) {
        this.relatedLogs = relatedLogs;
    }
}