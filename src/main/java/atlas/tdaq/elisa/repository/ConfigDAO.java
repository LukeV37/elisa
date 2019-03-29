package atlas.tdaq.elisa.repository;

import java.io.Serializable;
import java.util.List;


/**
 * @author  alina
 */
public interface ConfigDAO extends Serializable {
	/**
	 * @param logbookname
	 * @uml.property  name="inputLogbookname"
	 */
	public void setInputLogbookname(String logbookname);
	/**
	 * @uml.property  name="inputLogbookname"
	 */
	String getInputLogbookname();
	int getInputLogbookID();
	List<String> getMT();
	List<String> getSA();
	List<String> getSA4LgName(String lgname);
	List<String> getSA4MT(String mt_type);
	List<String> getMT4LgName(String lgname);
	List<String> getPresetOptSA (String option_name, String option_parent);
	String getPresetSubject (String option_name, String option_parent);
	List<String> getL1OptionsByMT(String mt_type);
	String getOptionType(String attrib_name,String option_name);
	String getOptionValues(String attrib_name, String mt_name,String opt_parent);
	List<String> getAdditionalOptions(String parent, String mt_type);
	List<String> getAllOptionsByMT(String mt_type);
	String getOptionAttrName(String mt_type, String opt_value, String parent);
	String getEmailrecipientsBySAName(String sa_name);	
	String getEmailrecipientsByMTName(String mt_type);
	String getPresetEmailrecipients(String option_name, String option_value, String option_parent);
	List<String> getAllLogbooks();
	String getPresetText (String option_name);
	List<String> getPresetSubOption (String option_name);
	String getOptionDefaultValue(String option_name);
}