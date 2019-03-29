package atlas.tdaq.elisa.model;

import java.io.InputStream;
import java.sql.Blob;

public class Image {
	   private int id;
	   private String filename;
	   //private String type;
	   private InputStream file;
	   private long size;
	public void setId(int id) {
		this.id = id;
	}
	public int getId() {
		return id;
	}
	public void setFilename(String filename) {
		this.filename = filename;
	}
	public String getFilename() {
		return filename;
	}
/*	public void setType(String type) {
		this.type = type;
	}
	public String getType() {
		return type;
	}*/
	public void setFile(InputStream file) {
		this.file = file;
	}
	public InputStream getFile() {
		return file;
	}
	public void setSize(long l) {
		this.size = l;
	}
	public long getSize() {
		return size;
	}
}
