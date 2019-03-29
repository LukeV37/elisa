package atlas.tdaq.elisa.model;

import java.io.Serializable;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class Attachments implements Serializable{
	//this class should contain the displayed properties
	//should be configurable from the form menu
	
	private static final Log log = LogFactory.getLog(Attachments.class);
	private int mess_ID;
	private int attach_ID;
	private String filename;
	//private int file_size;
	//private byte[] attach_Data;

	public void setMess_ID(int mess_ID) {
		this.mess_ID = mess_ID;
	}
	public int getMess_ID() {
		return mess_ID;
	}
	public void setAttach_ID(int attach_ID) {
		this.attach_ID = attach_ID;
	}
	public int getAttach_ID() {
		return attach_ID;
	}
	public void setFilename(String filename) {
		this.filename = filename;
	}
	public String getFilename() {
		return filename;
	}
	/*public void setAttach_Data(byte[] attach_Data) {
		this.attach_Data = attach_Data;
	}
	public byte[] getAttach_Data() {
		return attach_Data;
	}
	public void setFile_size(int file_size) {
		this.file_size = file_size;
	}
	public int getFile_size() {
		return file_size;
	}
	*/
}		