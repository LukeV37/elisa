package atlas.tdaq.elisa.model;

import java.util.List;

import javax.validation.constraints.NotNull;

import atlas.tdaq.elisa.service.InputSanitizer;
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
    @NotNull
    private String subject;
    private String body;
    private long replyTo;
    private boolean hasAttach;
    private List<String> optattrlist;
    private OptionList options;
    private Image image;
    private List<Image> imagelist;
    private String logbook;

	public String getLogbook() {
		return logbook;
	}

	public void setLogbook(String logbook) {
		this.logbook = logbook;
	}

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
		this.author = InputSanitizer.sanitize(author);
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

	public void setSubject(String subject) {
		this.subject = InputSanitizer.sanitize(subject);
	}

	public String getSubject() {
		return subject;
	}
    //body is sanitized via tinyMCE editor
	public void setBody(String body) {
		this.body = body;
	}

	public String getBody() {
		return body;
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
		if(imagelist.isEmpty()) this.setHasAttach(false);
		else this.setHasAttach(true);
	}

	public List<Image> getImagelist() {
		return imagelist;
	}
	@Override
	public String toString() {
	    StringBuilder sb = new StringBuilder();
	    sb.append("subject: "+subject+" -- ");
	    sb.append("author: "+author+" -- ");
	    sb.append("body: "+body+" -- ");
	    sb.append("message_type: "+mt_type+" -- ");
	    //sb.append("systems_affected: "+systemsAffected.getListString()+" -- ");
	    if(options!=null&&!options.getList().isEmpty()){
	        sb.append("options: ");
	        for(Option o:options.getList()) {
	            sb.append("[ ");
	            sb.append(o);
	            sb.append( "] ");
	        }
	    }

	    return sb.toString();

	}

}
