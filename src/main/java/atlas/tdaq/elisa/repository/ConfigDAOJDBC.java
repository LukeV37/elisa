package atlas.tdaq.elisa.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import atlas.tdaq.elisa.model.OptionMetadata;
import atlas.tdaq.elisa.service.NoSuchLogbookException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


@SuppressWarnings("serial")
@Repository
@Profile({"test","prod","atlr","int8r","pddp","pdsp","epdtdi","t2k","epdtdi-gral","epdtdi-piquet","dune-ilaser","oracle"})
public class ConfigDAOJDBC implements ConfigDAO{
	private static final Log log = LogFactory.getLog(ConfigDAOJDBC.class);

	@Autowired
	private JdbcTemplate jdbcTemplateConfig;
	
	@Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplateConfig;

    /**
	 * @uml.property  name="logbookname"
	 */
    private String logbookname;
    private final static String DEFAULT_LOGBOOK_NAME ="ATLAS";

	/*
	* optional property to define a custom SA display order; default is blank string
	*/
	@Value("${elisa.config.definedOrder.SA:}")
	private String order_SA;

	/*
	 * optional property to define a custom MT display order; default is blank string
	 */
	@Value("${elisa.config.definedOrder.MT:}")
	private String order_MT;

    /*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getMT()
	 * Method to get a list of all the message types defined in the configuration
	 */		
	public List<String> getMT() {
    	log.debug("logbook defined? "+logbookname);
		return getMT4LgName(logbookname);
	}
	
	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getMT()
	 * Method to get a list of the message types for each logbook 
	 */
    public List<String> getMT4LgName(String logname) {
    	final String sql = "select MT_NAME from LOGBOOK2MT_VIEW WHERE LOGBOOKNAME=:LOGNAME ORDER BY MT_ID ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("LOGNAME", logname);
		try {
			//List mts = getSimpleJdbcTemplate().queryForList(sql);
			List mts = namedParameterJdbcTemplateConfig.query(sql,namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(mts);
			Collections.sort(clean_list, new MTCustomComparator());
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }	
	}
	
    /*
     * Method to get a list of all System_Affected defined in the configuration.
     * To be used to fill the multiselect box
     * 
     */
	public List<String> getSA() {
    	log.debug("logbook defined? "+logbookname);
		return getSA4LgName(logbookname);
	}
	
    /*
     * Method to get a list of all System_Affected defined per logbook name.
     * To be used to fill the multiselect box
     * 
     */
	public List<String> getSA4LgName(String logname) {
		final String sql = "select SA_NAME from LOGBOOK2SA_VIEW WHERE LOGBOOKNAME=:LOGNAME ORDER BY SA_ID ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("LOGNAME", logname);
		try {
			List sas = namedParameterJdbcTemplateConfig.query(sql,namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(sas);
			Collections.sort(clean_list, new SACustomComparator());
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	/*
	 *  Need a custom order for MT list just for display purpose. Otherwise need to change the objects ID in the database.
	 */
	class MTCustomComparator implements Comparator<String>
	{
		//alphabetical order
    	/*public int compare(String c1, String c2)
        {
            return c1.compareTo(c2);
        }*/
		List<String> definedOrder = // define your custom order
				Stream.of(order_MT.split(","))
						.collect(Collectors.toList());
		public int compare(final String o1, final String o2){
			return Integer.valueOf(
							definedOrder.indexOf(o1))
					.compareTo(
							Integer.valueOf(
									definedOrder.indexOf(o2)));
		}
	}

	/*
	 *  Need a custom order for SA list just for display purpose. Otherwise need to change the objects ID in the database. 
    */
	class SACustomComparator implements Comparator<String>
    {
        //alphabetical order
    	/*public int compare(String c1, String c2)
        {
            return c1.compareTo(c2);
        }*/
		List<String> definedOrder = // define your custom order
				Stream.of(order_SA.split(","))
						.collect(Collectors.toList());
        public int compare(final String o1, final String o2){
            return Integer.valueOf(
                definedOrder.indexOf(o1))
                .compareTo(
                    Integer.valueOf(
                        definedOrder.indexOf(o2)));
        }    	
    }

    //this list has to match exactly the elements in the unordered list
   	 /*statc ist<String> definedOrder = // define your custom order
	    Arrays.asList(
	    		"Pixel",
	    		"SCT",
	    		"TRT",
	    		"ID Gen. (IC)",
	    		"BCM",
	    		"Lumi/Beam Conditions",
	    		"HGTD",
	    		"LAr",
	    		"Tile",
	    		"Lucid",
	    		"ZDC",
	    		"ALFA (RPO)",
	    		"AFP",
	    		"MDT",
	    		"RPC",
	    		"TGC",
	    		"CSC",
	    		"MMG",
	    		"sTGC",
	    		"NSW Trigger",
	    		"DAQ",
	    		"Central DAQ",
	    		"HLT",
	    		"LVL1",
	    		"Monitoring",
	    		"DataQuality",
	    		"Event Displays",
	    		"Network",
	    		"SysAdmins",
	    		"Magnets",
	    		"Cryo",
	    		"DCS",
	    		"Central DCS",
	    		"DSS",
	    		"Counting Room",
	    		"GAS",
	    		"Radioprotection",
	    		"Tech. Infra",
	    		"Safety",
	    		"Tier0",
	    		"RunCoord Info",
	    		"OnlineDB",
	    		"Other"
	    		);
*/
   				
	/*
	 * Method to get the list of preset SA for a given MT=mt_type
	 * 
	 */
	public List<String> getSA4MT(String mt_type) {
		log.info("Get Preset SA for MT= "+mt_type);
		final String sql = 
			 "SELECT SA_NAME FROM   MT2SA_VIEW "+
			 "WHERE MT_NAME=:MT_NAME "+
			 "ORDER BY SA_ID ";
			 		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("MT_NAME", mt_type);
		try {
			List sa4mtlist = namedParameterJdbcTemplateConfig.query(sql,namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(sa4mtlist);
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }		
	}
	
	/*
	 * Row Mapper class to build up the list of obj
	 */
	public class OneObjRowMapper implements RowMapper<List<String>>
	{
		public List<String> mapRow(ResultSet rs, int rowNum) throws SQLException {
			List<String> sa_list= new ArrayList<String>();
			String sa=rs.getString(1);
			//System.out.println(sa);
			sa_list.add(sa);
			return sa_list;
		}
    }  

	/*
	 * Method used at insert or search
	 * Get an Option name (OPTIONS.OPT_NAME) given one of its values and 
	 * the MT name and the option parent name (can be null) 
	 */
	public String getOptionAttrName(String mt_type, String opt_value, String parent_name) {
		log.info("mt "+mt_type+" opt value "+opt_value+" parent "+parent_name);
		String asql="";
		String opt_value_ext="%"+opt_value+"%";
		//first try query with mt_type and opt_value
		//if it returns more than one result use as well the parent_name argument
		asql = 
			"SELECT OPT_NAME from   OPTIONS "+
			"WHERE OPT_VALUES LIKE :OPT_VALUE AND ( "+
			"(OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
			"OR "+
			"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME) ) ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
		.addValue("MT_NAME", mt_type)
		.addValue("OPT_VALUE",opt_value_ext);
	   try{
		   List opt_attr_name_list = namedParameterJdbcTemplateConfig.query(asql,namedParameters,new OneObjRowMapper());
		   log.info("How many otions with this value? "+opt_attr_name_list.size());
		   if(opt_attr_name_list.size()==0) {
			   return "";
		   }
		   else if(opt_attr_name_list.size()==1){
	    		String attrib_name_value1=opt_attr_name_list.get(0).toString().substring(1,opt_attr_name_list.get(0).toString().length()-1);
	     		//log.info("attrib_name_value1="+attrib_name_value1);
	    		return attrib_name_value1;
	    	}
	    	else {
	    		//IF the returned result contained more than one result (case for Slimos-TI and option 'Other')
	    		//and if the parent_name is null (case for L1 type options) check only L1 options
	    		if(parent_name!=null){
		    		asql = 
		    			"SELECT OPT_NAME from   OPTIONS "+
		    			"WHERE OPT_VALUES LIKE :OPT_VALUE AND OPTION_PARENT_NAME=:OPT_PARENT AND ( "+
		    			"(OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
		    			"OR "+
		    			"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME) ) ";
		    		namedParameters = new MapSqlParameterSource()
		    			.addValue("MT_NAME", mt_type)
		    			.addValue("OPT_VALUE",opt_value_ext )
		    			.addValue("OPT_PARENT",parent_name );
	    		}
	    		else{
		    		asql = 
			    			"SELECT OPT_NAME from   OPTIONS "+
			    			"WHERE OPT_VALUES LIKE :OPT_VALUE AND "+
			    			"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME) ";
			    		namedParameters = new MapSqlParameterSource()
			    			.addValue("MT_NAME", mt_type)
			    			.addValue("OPT_VALUE",opt_value_ext );	    			
	    		}
	    		   try{
	    				String opt_attr_name = namedParameterJdbcTemplateConfig.queryForObject(asql, namedParameters,java.lang.String.class);
	    				return opt_attr_name;
	    			}catch(EmptyResultDataAccessException erDAE){
	    		    	log.error(erDAE.getMessage());
	    		    	throw erDAE;
	    		    }catch(DataAccessException eDAE){
	    		    	log.error(eDAE.getMessage());	    	
	    		    	throw eDAE;
	    		    }
	    	}	    
		}catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }				    
	}
	
	/*
	 * Method to get additional options (with level=L2) for a given top level option (L1)
	 * 
	 * Need to verify that L2 option found belongs to the good parent
	 * 26 "SCT_Topic" "L1 "radio" "General, Commissioning, TX failure" "" "SCT"
	 * 42 "DSS_General" "L2" "multiple" "Safety, Alarm L3, Matrix, Advisory board" 41 "General"
	 * 
	 */
	public List<String> getAdditionalOptions(String parent, String mt_type) {
		String sql = 
			"SELECT OPT_NAME FROM   OPTIONS "+
			"WHERE OPT_LEVEL='L2' AND OPTION_PARENT_NAME=:OPT_PARENT "+
			"AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )";
			//SqlParameterSource namedParameters = new MapSqlParameterSource("OPT_PARENT", parent);
			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("MT_NAME", mt_type)
			.addValue("OPT_PARENT",parent);
    try{
		List opt_attr_name = namedParameterJdbcTemplateConfig.query(sql, namedParameters, new OneObjRowMapper());
		//remove the additional square brackets []
		List<String> clean_list=removeBrackets(opt_attr_name);
    	if(mt_type.equals("LAr") || mt_type.equals("LArg")) {
    		// define your custom order
    	   	final List<String> LArOrder = Arrays.asList("LAr_Templates","LAr_System","LAr_Partition");
    		Collections.sort(clean_list, new Comparator<String>() {
    		    @Override
    	        public int compare(final String o1, final String o2){
    	            return Integer.valueOf(LArOrder.indexOf(o1)).compareTo(Integer.valueOf(LArOrder.indexOf(o2)));
    	        }
    		});
    	}
		return clean_list;
	}catch(EmptyResultDataAccessException erDAE){
    	log.error(erDAE.getMessage());
    	throw erDAE;
    }catch(DataAccessException eDAE){
    	log.error(eDAE.getMessage());	    	
    	throw eDAE;
    }
	}	
	
	/*
	 * get the list of options (first level - L1) for a given MT
	 * they are in the MT2OPTIONS table
	 */
	public List<String> getL1OptionsByMT(String mt_type) {
		String sql = 
			 "SELECT OPT_NAME FROM   MT2OPTIONS_VIEW "+
			 "WHERE MT_NAME=:MTNAME ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("MTNAME", mt_type);
    try{
		List attrib = namedParameterJdbcTemplateConfig.query(sql, namedParameters, new OneObjRowMapper());
		//remove the additional square brackets []
		List<String> clean_list=removeBrackets(attrib);
		return clean_list;
	}catch(EmptyResultDataAccessException erDAE){
    	log.error(erDAE.getMessage());
    	throw erDAE;
    }catch(DataAccessException eDAE){
    	log.error(eDAE.getMessage());	    	
    	throw eDAE;
    }
	}
	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getAllOptionsByMT(java.lang.String)
	 * Get all options for a given MT: L1+L2
	 */
	public List<String> getAllOptionsByMT(String mt_type) {
		String sql=
			"SELECT OPT_NAME from   OPTIONS "+
			"WHERE "+
			"(OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
			"OR "+
			"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME) ";
		
		SqlParameterSource namedParameters = new MapSqlParameterSource("MT_NAME", mt_type);
	    try{
			List attrib = namedParameterJdbcTemplateConfig.query(sql, namedParameters, new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(attrib);
			return clean_list;
		}catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	//from OneObjRowMapper get the list element with [] around. 
	//ex: in COnfigImpl: [LArg_EntryType]
	//remove the additional square brackets []
    private List<String> removeBrackets(List alist) {
    	List<String> blist=new ArrayList<String>();
    	for(Iterator it= (alist).iterator();it.hasNext();) {
	        String sa=it.next().toString();
	        //log.debug("before removeBrackets::alist "+sa);
  			if(sa.startsWith("[")) {
				sa=sa.substring(1, sa.length()-1);
			}
  			blist.add(sa);
	    }
    	return blist;
    }
    			
	/*
	 * Method to get Options values to be displayed
	 * attrib_name: OPTIONS.OPT_NAME
	 * mt_name:  MESSAGE_TYPE.MT_NAME
	 * opt_parent: OPTIONS.OPT_PARENT_NAME 
	 * 		-can be null
	 * 		-used in case there are several options with the same name for a given MT (example: 'Combined Performance') 
	 * return: String with comma separated values
	 */	
	public String getOptionValues(String attrib_name, String mt_name, String opt_parent) {
	    log.info("Get Option values for option :"+attrib_name+" and mt_name: "+mt_name);
	    String vals;
		try{	
	    	if(opt_parent==null){
			String sql = 
	    		"SELECT OPT_VALUES from   OPTIONS "+
	    		"WHERE OPT_NAME=:OPT_NAME AND ( "+
	    		"(OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
	    		"OR "+
	    		"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME)) ";
				
			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPT_NAME",attrib_name )
				.addValue("MT_NAME",mt_name);
			
			vals = namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters,java.lang.String.class);
			}
	    	else{
				String sql = 
		    		"SELECT OPT_VALUES from   OPTIONS "+
		    		"WHERE OPT_NAME=:OPT_NAME AND OPTION_PARENT_NAME=:OPT_PARENT AND ( "+
		    		"(OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
		    		"OR "+
		    		"(OPT_LEVEL='L1' AND OPTION_PARENT_NAME=:MT_NAME)) ";
					
				MapSqlParameterSource namedParameters = new MapSqlParameterSource()
					.addValue("OPT_NAME",attrib_name )
					.addValue("MT_NAME",mt_name)
					.addValue("OPT_PARENT",opt_parent);
				
				vals = namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters,java.lang.String.class);
	    	}
			return vals;
		}catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }		
	}
		
	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getOptionType(java.lang.String, java.lang.String, java.lang.String)
	 * Method to get the option element type 
	 * attrib_name: OPTIONS.OPT_NAME (the name of the option)
	 * option_parent_name: OPTIONS.OPTION_PARENT_NAME (the displayed value of the parent)
	 */
	public String getOptionType(String attrib_name,String option_parent_name) {
	    try{	
	    	String sql = 
	    		"SELECT OPT_TYPE FROM   OPTIONS "+
	    		"WHERE OPT_TYPE!='preset' AND OPT_NAME=:OPT_NAME AND OPTION_PARENT_NAME=:OPTION_PARENT_NAME";
				
			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPT_NAME",attrib_name )
				.addValue("OPTION_PARENT_NAME",option_parent_name);
				
			return namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
		}catch(EmptyResultDataAccessException erDAE){
	    	//log.error(erDAE.getMessage());
	    	//throw erDAE;
			return "";
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}	
	
	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getEmailrecipientsByMTName(java.lang.String)
	 * get String with comma separated emails per MT
	 */
	public String getEmailrecipientsByMTName(String mt_type) {
		String sql =
			  "SELECT EMAIL FROM   MESSAGE_TYPE "+
			  "WHERE MT_NAME=:MT_NAME ";

		SqlParameterSource namedParameters = new MapSqlParameterSource("MT_NAME",mt_type );
		try{
			return namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
		}catch(EmptyResultDataAccessException erDAE){
			return "";
		}catch(DataAccessException eDAE){
			throw eDAE;
		}
	}	

	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getEmailrecipientsBySAName(java.lang.String)
	 * get a String with comma separated list of emails per SA name
	 */
	public String getEmailrecipientsBySAName(String sa_name) {
		//System.out.println("SA "+sa_name);
		String sql =  
			 "SELECT EMAIL FROM   SYSTEM_AFFECTED "+
			  "WHERE SA_NAME=:SA_NAME ";

		SqlParameterSource namedParameters = new MapSqlParameterSource("SA_NAME",sa_name );
		try{
			return namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
		}catch(EmptyResultDataAccessException erDAE){
			return "";
		}catch(DataAccessException eDAE){
			throw eDAE;
		}
	}			

	//
	public String getPresetEmailrecipients(String option_name, String option_value, String mt_name) {
		log.debug("getPresetEmailrecipients for: "+ option_name +" "+ option_value);
		String presetEmail;
		String sql =
			"SELECT PRESET_EMAIL from   OPTIONS, PRESET_OPTION "+
			"where  OPT_LEVEL='L3' "+
			"AND ((OPTION_PARENT_ID IN (SELECt ID from   OPTIONS "+
			"      WHERE (OPT_LEVEL='L2' AND OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )))) "+
			"OR "+
			" (OPTION_PARENT_ID IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME ))) "+
			"AND ID=OPTION_ID "+
			"AND OPTION_NAME=:OPTION_NAME ";
				
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("OPTION_NAME", option_value)
			.addValue("MT_NAME", mt_name);
			
		try{
		presetEmail = namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
		if (presetEmail==null) {presetEmail ="";}
		}catch(EmptyResultDataAccessException erDAE){
			return "";
		}catch(DataAccessException eDAE){
			throw eDAE;
		}
		return presetEmail;
	}			
	
	/*
	 * (non-Javadoc)
	 * @see elisa.config.ConfigDAO#getPresetOptSA(java.lang.String, java.lang.String, java.lang.String)
	 * MEthod to get the list of preset SA for a given OPTION
	 * 
	 */
	public List<String> getPresetOptSA (String option_name, String option_parent) {
		log.info("Get preset opt SA for option_name:"+option_name+"; option_parent: "+option_parent);
		final String sql = 
			 "SELECT SA_NAME FROM   PRESET_OPTION2SA_VIEW "+
			 "WHERE OPT_NAME=:OPTION_NAME /*AND OPTION_PARENT_NAME= :OPTION_PARENT*/ "+
			 "ORDER BY SA_ID ";
			 		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name)
				.addValue("OPTION_PARENT", option_parent);
		try {
			List salist = namedParameterJdbcTemplateConfig.query(sql, namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(salist);
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	
    /*
     * Method to retrieve the preset subject for a given preset_option
     */
	public String getPresetSubject (String option_name, String option_parent) {
		log.info("Get preset subject for: "+option_name+"; "+option_parent);
		final String sql = 
			 "SELECT PRESET_SUBJECT "+
			 "FROM   PRESET_OPTION,   OPTIONS "+
			 "WHERE PRESET_OPTION.OPTION_NAME=OPTIONS.OPT_NAME AND PRESET_OPTION.OPTION_ID=OPTIONS.ID "+
			 "AND PRESET_OPTION.OPTION_NAME=:OPTION_NAME ";//+
			// "AND  OPTIONS.OPTION_PARENT_NAME=:OPTION_PARENT ";
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
				//.addValue("OPTION_PARENT", option_parent);
		
		try {			
			return namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
	    }catch(EmptyResultDataAccessException erDAE){
	    	//don't report if there is no preset subject
	    	//log.info(erDAE.getMessage());
	    	//throw erDAE;
	    	return "";
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}

    /*
     * Method to retrieve the preset text for a given preset_option (for the LAr templates the PRESET_TEXT is used to store the file location 
     */
	public String getPresetText (String option_name) {
		log.debug("Get preset text for: "+option_name);
		final String sql = 
			 "SELECT PRESET_TEXT "+
			 "FROM   PRESET_OPTION,   OPTIONS "+
			 "WHERE PRESET_OPTION.OPTION_NAME=OPTIONS.OPT_NAME AND PRESET_OPTION.OPTION_ID=OPTIONS.ID "+
			 "AND PRESET_OPTION.OPTION_NAME=:OPTION_NAME ";
			// "AND  OPTIONS.OPTION_PARENT_NAME=:OPTION_PARENT ";
		
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
				//.addValue("OPTION_PARENT", option_parent);
		
		try {			
			return namedParameterJdbcTemplateConfig.queryForObject(sql, namedParameters, java.lang.String.class);
	    }catch(EmptyResultDataAccessException erDAE){
	    	//don't report if there is no preset subject
	    	//log.info(erDAE.getMessage());
	    	//throw erDAE;
	    	return "";
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}

    /*
     * Method to retrieve the preset sub-option for a given preset_option (an option value can have preselected values for sub-options)
     */
	public List<String> getPresetSubOption (String option_name) {
		log.debug("Get preset suboption for: "+option_name);
		final String sql =		
		"select PRESET_SUBOPTION from PRESET_OPTION where OPTION_NAME=:OPTION_NAME ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
		
		try {
			List presetlist = namedParameterJdbcTemplateConfig.query(sql, namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(presetlist);
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	//don't report if there is no preset subject
	    	return Collections.EMPTY_LIST;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
    /*
     * Method to retrieve the preset sub-option for a given preset_option (an option value can have preselected values for sub-options)
     */
	public String getOptionDefaultValue (String option_name) {
		log.debug("Get option default value if any for: "+option_name);
		final String sql =
		"select OPT_DEFAULT_VALUE from OPTIONS where OPT_NAME=:OPTION_NAME ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
		
		try {
			List presetlist = namedParameterJdbcTemplateConfig.query(sql, namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(presetlist);
			//take only the first element, there can be the same, several time. TO FIX configuration
			if(clean_list.get(0).equals("null")){
				return "";
			}
			return clean_list.get(0);
	    }catch(EmptyResultDataAccessException erDAE){
	    	//don't report if there is no default value
	    	return "";
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}

	@Override
	public List<String> getMessageTypes() {
		return getMT();
	}
	@Override
	public List<String> getMessageTypes(int logbookID) {
		log.debug("lid = "+logbookID);
		String lname=getLogbookName(logbookID);
		log.debug("lname = "+lname);
		return getMT4LgName(lname);
	}
	@Override
	public List<String> getSystemAffected(String messageType) {
		return getSA4MT(messageType);
	}

    /**
     * Retrieve list of optional attributes metadata for the specified
     * message type from EliSA configuration.
     * <p/>
     * The method returns both first level and inner levels attributes metadata,
     * as defined by configuration
     *
     * @param messageType
     * @return List<OptionMetaData>
     */
    @Override
    public List<OptionMetadata> getOptionsMetadata(String messageType) {
        log.trace("Retrieving from DB the list of additional attributes metadata per message type: "+messageType);
        List<OptionMetadata> options = namedParameterJdbcTemplateConfig.query("SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                "FROM OPTIONS JOIN MT2OPTIONS_VIEW ON MT2OPTIONS_VIEW.OPT_ID = OPTIONS.ID "+
                "WHERE MT2OPTIONS_VIEW.MT_NAME=:mt_name",
                new MapSqlParameterSource().addValue("mt_name", messageType),
                new OptionMetadataMapper());

        for(OptionMetadata option: options) {
            List<OptionMetadata> inneropts = this.getInnerOptionsMetadata(option.getID());
            if(!inneropts.isEmpty())
                option.setChildOptions(inneropts);
        }
        return options;

    }

    /**
     * Retrieve the optional attribute metadata for a
     * option identified by the name and the message type
     * @param messageType the message type the option belong
     * @param optionName the name of the option to be retrieved
     *
     * @return OptionMetadata attributes metadata
     */
    @Override
    public OptionMetadata getOptionMetadata(String messageType, String optionName) {
        log.trace("Retrieving from DB the metadata for the attribute: "+optionName+" for the per message type: "+messageType);
        //Option op = jdbcTemplate.query(sql, namedParameters, new OptionMapper());
        OptionMetadata op = namedParameterJdbcTemplateConfig.queryForObject( "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                "FROM OPTIONS JOIN MT2OPTIONS_VIEW ON MT2OPTIONS_VIEW.OPT_ID = OPTIONS.ID "+
                "WHERE MT2OPTIONS_VIEW.MT_NAME=:mt_name AND OPTIONS.OPT_NAME=:opt_name",
                new MapSqlParameterSource().addValue("mt_name", messageType).addValue("opt_name", optionName),
                new OptionMetadataMapper());

        op.setChildOptions(this.getInnerOptionsMetadata(op.getID()));
        return op;
    }

    /**
     * Retrieve the list of attribute metadata for a inner option by ID
     *
     * @param ID
     * @return List<OptionMetadata> list of options metadata
     */
    private List<OptionMetadata> getInnerOptionsMetadata(Long ID) {
        return namedParameterJdbcTemplateConfig.query( "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                    "FROM OPTIONS WHERE OPTIONS.OPTION_PARENT_ID = :opt_id AND OPTIONS.OPT_TYPE != 'preset'",
                    new MapSqlParameterSource().addValue("opt_id", ID),
                    new OptionMetadataMapper());

    }

     /**
     * Retrieve the optional attribute metadata for a
     * second level option identified by the name, the value of the
     * parent option and the message type
     * @param messageType the message type the option belong
     * @param parentOptionName
     * @param parentOptionValue the name of the option to be retrieved
     *
     * @return OptionMetadata attributes metadata
     */
    @Override
    public List<OptionMetadata> getSecondLevelOptionMetadata(String messageType, String parentOptionName, String parentOptionValue) {
        log.debug("Retrieving from DB the metadata for the inner attribute: "+parentOptionName+", parent value: "+parentOptionValue+", " +
                " for the per message type: "+messageType);

        return namedParameterJdbcTemplateConfig.query(
                "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                        "FROM OPTIONS WHERE OPTIONS.OPTION_PARENT_ID IN " +
                        "(SELECT OPTIONS.ID FROM OPTIONS JOIN MT2OPTIONS_VIEW ON MT2OPTIONS_VIEW.OPT_ID = OPTIONS.ID "+
                        " WHERE MT2OPTIONS_VIEW.MT_NAME=:mt_name AND OPTIONS.OPT_NAME=:opt_name) "+
                        " AND OPTIONS.OPTION_PARENT_NAME=:opt_value",
                        new MapSqlParameterSource().addValue("mt_name", messageType).
                        addValue("opt_name", parentOptionName).
                        addValue("opt_value", parentOptionValue),
                        new OptionMetadataMapper());
    }

    @Override
    public List<OptionMetadata> getSecondLevelOptionsMetadata(String messageType, String optionName) {

        String sql=
                "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                        "FROM OPTIONS WHERE OPTIONS.OPT_LEVEL != 'L3' and OPTIONS.OPTION_PARENT_ID IN" +
                        " (SELECT OPTIONS.ID FROM OPTIONS WHERE upper(OPTIONS.OPT_NAME)=:optName AND OPTIONS.OPTION_PARENT_NAME=:messType)";

        MapSqlParameterSource namedParameters = new MapSqlParameterSource("messType", messageType).addValue("optName", optionName);

        log.trace("Looking for inner option for option name: "+optionName+", message type: "+messageType);

        try{
            List<OptionMetadata> result = namedParameterJdbcTemplateConfig.query(sql, namedParameters, new OptionMetadataMapper());
            log.trace("how many inner options:"+result.size());
            return result;

        }catch(EmptyResultDataAccessException erDAE){
            log.error(erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());
            throw eDAE;
        }
    }

    /**
    * OptionMetadata mapper
    * <p/>
    * Expected value and order: OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID
    * @author lucamag
    *
    */
    private static class OptionMetadataMapper implements RowMapper<OptionMetadata> {

        public OptionMetadata mapRow(ResultSet rs, int rowNum) throws SQLException {
            OptionMetadata option = new OptionMetadata();
            option.setName(rs.getString(1));               //Option name
            option.setPossibleValues(rs.getString(2));              //Value
            option.setType(rs.getString(3));
            option.setID(rs.getLong(4));
            return option;
        }
    }

	@Override
	public List<String> getSystemAffected(int logbookID) {
		return getSA4LgName(getLogbookName(logbookID));
	}
	@Override
	public List<String> getSystemAffected() {
		return getSA();
	}

	@Override
	public int getLogbookID(String logbookname) {
    	final String sql = "select logbookid from LOGBOOK_CONFIG where LOGBOOKNAME = ? ";
    	try {
			return jdbcTemplateConfig.queryForObject(sql, Integer.class, logbookname);
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error("No such logbook defined in the db.");
	    	throw new NoSuchLogbookException("There is no such a logbook ("+logbookname+") defined in the database.");
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());
	    	throw eDAE;
	    }
	}

	@Override
	public String getLogbookName(int logbookid) {
    	log.trace("and again lid:"+logbookid);
    	final String sql = "select logbookname from LOGBOOK_CONFIG where LOGBOOKID = ? ";
    	try {
    		String lname=jdbcTemplateConfig.queryForObject(sql, String.class, logbookid);
    		return lname;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error("No such logbook defined in the db.");
	    	throw new NoSuchLogbookException("There is no such a logbook ("+logbookid+") defined in the database.");
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());
	    	throw eDAE;
	    }
	}

	public void setInputLogbookname(String logbookname) {
		this.logbookname = logbookname;
	}

	public String getInputLogbookname() {
		return logbookname;
	}
	//used by WebController where logbookname is set.
	public int getInputLogbookID() {
		log.debug("get logbookid for:"+logbookname);
    	final String sql = "select logbookid from LOGBOOK_CONFIG where LOGBOOKNAME = ? ";

		try {
			return jdbcTemplateConfig.queryForObject(sql, Integer.class, logbookname);
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error("No such logbook defined in the db.");
	    	throw new NoSuchLogbookException("There is no such a logbook ("+logbookname+") defined in the database.");
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	
	public List<String> getAllLogbooks() {
		//log.debug("get all logbook");
		final String sql = "select LOGBOOKNAME from LOGBOOK_CONFIG ";
		try {
			List logids = jdbcTemplateConfig.query(sql,new OneObjRowMapper());
	    	//log.debug(logids);
	    	List<String> clean_list=removeBrackets(logids);
	    	log.trace(clean_list);
	    	return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}

	@Override
	public int getMTbyID(String mt_type) {
		return 0;
	}

	@Override
	public int getSAbyID(String string) {
		return 0;
	}

	@Override
	public String getMailLink(int logbookid) {
    	final String sql = "select MAIL_LINK from LOGBOOK_CONFIG where LOGBOOKID = ? ";
    	try {
    		return jdbcTemplateConfig.queryForObject(sql, String.class, logbookid);
	    }catch(EmptyResultDataAccessException erDAE){
	    	return "";
	    }catch(DataAccessException eDAE){
	    	return "";
	    	//log.error(eDAE.getMessage());
	    	//throw eDAE;
	    }
	}
	@Override
	public List<String> getAllMailLink() {
		final String sql = "select MAIL_LINK from LOGBOOK_CONFIG";
		try {
			List ml = jdbcTemplateConfig.query(sql,new OneObjRowMapper());
			List<String> clean_list=removeBrackets(ml);
			return clean_list;
		}catch(EmptyResultDataAccessException erDAE){
			//don't report if there is no mail_links
	    	return Collections.EMPTY_LIST;
		}catch(DataAccessException eDAE){
			//log.error(eDAE.getMessage());
			//don't report if there is no column MAIL_LINK in the table LOBBOOK_CONFIG
			return Collections.EMPTY_LIST;
		}
	}

	@Override
	public String getLogbookNamePerHost(String maillink) {
		final String sql = "select logbookname from LOGBOOK_CONFIG where mail_link=:MAIL_LINK ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource().addValue("MAIL_LINK", maillink);
		try {
			List ml = namedParameterJdbcTemplateConfig.query(sql, namedParameters,new ConfigDAOJDBC.OneObjRowMapper());
			log.trace("how many logbooks defined for the same host: "+ ml.size());
			List<String> clean_list=removeBrackets(ml);
			//when in configuration there are several logbooks running on the same host, for the default LG is will return the first defined in the db
			log.trace(clean_list.get(0));
			return clean_list.get(0);
		}catch(EmptyResultDataAccessException erDAE){
			return "";
		}catch(DataAccessException eDAE){
			log.error(eDAE.getMessage());
			return "";
		}

	}


}
