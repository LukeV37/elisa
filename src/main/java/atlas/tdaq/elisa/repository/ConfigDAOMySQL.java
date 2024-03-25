package atlas.tdaq.elisa.repository;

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
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@SuppressWarnings("serial")
@Repository
@Profile({"mysql-local","mysql-dbod"})
public class ConfigDAOMySQL implements ConfigDAO{
	private static final Log log = LogFactory.getLog(ConfigDAOMySQL.class);

	@Autowired
	private JdbcTemplate jdbcTemplateMsg;

	@Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplateMsg;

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
			List mts = namedParameterJdbcTemplateMsg.query(sql,namedParameters,new OneObjRowMapper());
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
     * Method to get the message_type ID given its name
     */
    public int getMTbyID(String name) {
    	final String sql = "select id from MESSAGE_TYPE where mt_name = ?";
            try {
                        int mt_id = jdbcTemplateMsg.queryForObject(sql, Integer.class, name);
                        return mt_id;
            }catch(EmptyResultDataAccessException erDAE){
                log.error("No such message_type id defined in the db.");
                throw new RuntimeException("There is no such a message_type id defined in the database.");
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
			List sas = namedParameterJdbcTemplateMsg.query(sql,namedParameters,new OneObjRowMapper());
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
     * Method to get the system_affected ID given its name
     */
    public int getSAbyID(String name) {
                final String sql = "select id from SYSTEM_AFFECTED where sa_name = ?";

                try {
                        int sa_id = jdbcTemplateMsg.queryForObject(sql, Integer.class, name);
                        return sa_id;
            }catch(EmptyResultDataAccessException erDAE){
                log.error("No such system_affected id defined in the db.");
                throw new RuntimeException("There is no such system_affected id defined in the database.");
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
			List sa4mtlist = namedParameterJdbcTemplateMsg.query(sql,namedParameters,new OneObjRowMapper());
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
		MapSqlParameterSource namedParameters;
		try{
			if(parent_name!=null){
		    		asql = "SELECT OPTIONS.OPT_NAME from OPTIONS, MT2OPTIONS_VIEW " +
							"WHERE BINARY OPTIONS.OPT_VALUES LIKE :OPT_VALUE AND MT2OPTIONS_VIEW.MT_NAME=:MT_NAME AND MT2OPTIONS_VIEW.OPT_ID=OPTIONS.ID AND opt_parent_value=:OPT_PARENT " +
							"AND OPT_LEVEL!='L3' ";
		    		 namedParameters = new MapSqlParameterSource()
		    			.addValue("MT_NAME", mt_type)
		    			.addValue("OPT_VALUE",opt_value_ext )
		    			.addValue("OPT_PARENT",parent_name );
			}
	    	else{
		    		asql = "SELECT OPTIONS.OPT_NAME from OPTIONS, MT2OPTIONS_VIEW "+
						"WHERE BINARY OPTIONS.OPT_VALUES LIKE :OPT_VALUE AND MT2OPTIONS_VIEW.MT_NAME=:MT_NAME "+
						"AND MT2OPTIONS_VIEW.OPT_ID=OPTIONS.ID AND OPT_LEVEL!='L3' ";
		    		 namedParameters = new MapSqlParameterSource()
			    			.addValue("MT_NAME", mt_type)
			    			.addValue("OPT_VALUE",opt_value_ext );
	    	}
		    List opt_attr_name_list = namedParameterJdbcTemplateMsg.query(asql,namedParameters,new OneObjRowMapper());
		    log.info("How many options with this value? "+opt_attr_name_list.size());
		    if(opt_attr_name_list.size()==0) {
		    	return "";
			}
		    else if(opt_attr_name_list.size()==1){
	    		String attrib_name_value1=opt_attr_name_list.get(0).toString().substring(1,opt_attr_name_list.get(0).toString().length()-1);
	     		//log.info("attrib_name_value1="+attrib_name_value1);
	    		return attrib_name_value1;
	    	}
		    else {
                   asql = "SELECT OPTIONS.OPT_NAME from OPTIONS, MT2OPTIONS_VIEW " +
						   "WHERE BINARY OPTIONS.OPT_VALUES LIKE :OPT_VALUE AND MT2OPTIONS_VIEW.MT_NAME=:MT_NAME AND MT2OPTIONS_VIEW.OPT_ID=OPTIONS.ID AND OPT_LEVEL='L1' ";
			    		namedParameters = new MapSqlParameterSource()
			    			.addValue("MT_NAME", mt_type)
			    			.addValue("OPT_VALUE",opt_value_ext );
	    		   try{
	    				String opt_attr_name = namedParameterJdbcTemplateMsg.queryForObject(asql, namedParameters, String.class);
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
		    "select OPTIONS.opt_name from OPTIONS,MT2OPTIONS_VIEW where OPTIONS.opt_level='L2' "+
			"and OPTIONS.opt_parent_id=MT2OPTIONS_VIEW.opt_id and MT2OPTIONS_VIEW.mt_name=:MT_NAME and OPTIONS.opt_parent_value=:OPT_PARENT_VALUE ";

			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("MT_NAME", mt_type)
			.addValue("OPT_PARENT_VALUE",parent);
    try{
		List opt_attr_name = namedParameterJdbcTemplateMsg.query(sql, namedParameters, new OneObjRowMapper());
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
	//		 "SELECT OPT_NAME FROM   MT2OPTIONS_VIEW "+
	//		 "WHERE MT_NAME=:MTNAME ";
		"SELECT MT2OPTIONS_VIEW.OPT_NAME FROM MT2OPTIONS_VIEW, OPTIONS WHERE MT_NAME=:MTNAME AND OPTIONS.id=MT2OPTIONS_VIEW.opt_id AND OPTIONS.opt_level='L1' order by OPTIONS.id asc";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("MTNAME", mt_type);
    try{
		List attrib = namedParameterJdbcTemplateMsg.query(sql, namedParameters, new OneObjRowMapper());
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
		//	"SELECT OPT_NAME from   OPTIONS "+
		//	"WHERE "+
		//	"(OPT_LEVEL='L2' AND opt_parent_id IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
		//	"OR "+
		//	"(OPT_LEVEL='L1' AND opt_parent_value=:MT_NAME) ";
    	"SELECT MT2OPTIONS_VIEW.OPT_NAME FROM MT2OPTIONS_VIEW, OPTIONS WHERE MT_NAME=:MTNAME AND OPTIONS.id=MT2OPTIONS_VIEW.opt_id ";

		SqlParameterSource namedParameters = new MapSqlParameterSource("MTNAME", mt_type);
	    try{
			List attrib = namedParameterJdbcTemplateMsg.query(sql, namedParameters, new OneObjRowMapper());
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
	    		//"SELECT OPT_VALUES from   OPTIONS "+
	    		//"WHERE OPT_NAME=:OPT_NAME AND ( "+
	    		//"(OPT_LEVEL='L2' AND opt_parent_id IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
	    		//"OR "+
	    		//"(OPT_LEVEL='L1' AND opt_parent_value=:MT_NAME)) ";
                "select opt_values from OPTIONS where opt_name=:OPT_NAME ";
			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPT_NAME",attrib_name )
				.addValue("MT_NAME",mt_name);

			vals = namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
			}
	    	else{
				String sql =
		    		//"SELECT OPT_VALUES from   OPTIONS "+
		    		//"WHERE OPT_NAME=:OPT_NAME AND opt_parent_value=:OPT_PARENT AND ( "+
		    		//"(OPT_LEVEL='L2' AND opt_parent_id IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )) "+
		    		//"OR "+
		    		//"(OPT_LEVEL='L1' AND opt_parent_value=:MT_NAME)) ";
                "select opt_values from OPTIONS where opt_name=:OPT_NAME AND opt_parent_value=:OPT_PARENT ";

				MapSqlParameterSource namedParameters = new MapSqlParameterSource()
					.addValue("OPT_NAME",attrib_name )
					.addValue("MT_NAME",mt_name)
					.addValue("OPT_PARENT",opt_parent);

				vals = namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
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
	 * opt_parent_value: not used
	 */
	public String getOptionType(String attrib_name,String opt_parent_value) {
	    try{
	    	String sql =
	    		"SELECT OPT_TYPE FROM   OPTIONS "+
	    		"WHERE OPT_TYPE!='preset' AND OPT_NAME=:OPT_NAME AND (opt_parent_value is null OR opt_parent_value=:opt_parent_value) ";
	    		//"WHERE OPT_TYPE!='preset' AND OPT_NAME=:OPT_NAME ";

			MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPT_NAME",attrib_name)
				.addValue("opt_parent_value",opt_parent_value);

			return namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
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
			return namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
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
			return namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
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
			"AND ((opt_parent_id IN (SELECt ID from   OPTIONS "+
			"      WHERE (OPT_LEVEL='L2' AND opt_parent_id IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME )))) "+
			"OR "+
			" (opt_parent_id IN (SELECT OPT_ID FROM   MT2OPTIONS_VIEW WHERE MT_NAME=:MT_NAME ))) "+
			"AND ID=OPTION_ID "+
			"AND OPT_NAME=:OPTION_VALUE ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
			.addValue("OPTION_VALUE", option_value)
			.addValue("MT_NAME", mt_name);

		try{
		presetEmail = namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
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
			 "WHERE OPT_NAME=:OPTION_NAME /*AND opt_parent_value= :OPTION_PARENT*/ "+
			 "ORDER BY SA_ID ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
				//.addValue("OPTION_PARENT", option_parent);
		try {
			List salist = namedParameterJdbcTemplateMsg.query(sql, namedParameters,new OneObjRowMapper());
			//remove the additional square brackets []
			List<String> clean_list=removeBrackets(salist);
			return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	//do not report empty preset
			return Collections.EMPTY_LIST;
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
			 //"SELECT PRESET_SUBJECT "+
			 //"FROM   PRESET_OPTION,   OPTIONS "+
			//"WHERE PRESET_OPTION.OPTION_ID=OPTIONS.ID "+
		    //"AND OPTIONS.OPT_NAME=:OPTION_NAME AND OPTIONS.opt_parent_value=:OPTION_PARENT";
			"select preset_subject from PRESET_OPTION where option_id in (select id from OPTIONS where OPTIONS.opt_name=:OPTION_NAME) ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
				//.addValue("OPTION_PARENT", option_parent);
		try {
			String res=	namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
			if (res==null) {res ="";}
			return res;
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
		//"SELECT PRESET_TEXT FROM   PRESET_OPTION,   OPTIONS "+
		//"WHERE PRESET_OPTION.OPTION_ID=OPTIONS.ID "+
  		//"AND OPTIONS.OPT_NAME=:OPTION_NAME ";
		"select preset_text from PRESET_OPTION where option_id in (select id from OPTIONS where OPTIONS.opt_name=:OPTION_NAME) ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);

		try {
			String res = namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, String.class);
			if (res==null) {res ="";}
			return res;
	    }catch(EmptyResultDataAccessException erDAE){
	    	//don't report if there is no preset subject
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
		//"SELECT PRESET_SUBOPTION FROM PRESET_OPTION, OPTIONS "+
		//"WHERE PRESET_OPTION.OPTION_ID=OPTIONS.ID "+
  		//"AND OPTIONS.OPT_NAME=:OPTION_NAME ";
		"select preset_suboption from PRESET_OPTION where option_id in (select id from OPTIONS where OPTIONS.opt_name=:OPTION_NAME) ";

		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
		
		try {
			List presetlist = namedParameterJdbcTemplateMsg.query(sql, namedParameters,new OneObjRowMapper());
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
		log.trace("Get option default value if any for: "+option_name);
		final String sql =
		"select OPT_DEFAULT_VALUE from OPTIONS where OPT_NAME=:OPTION_NAME ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource()
				.addValue("OPTION_NAME", option_name);
		
		try {
			List presetlist = namedParameterJdbcTemplateMsg.query(sql, namedParameters,new OneObjRowMapper());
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
        List<OptionMetadata> options = namedParameterJdbcTemplateMsg.query("SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                "FROM OPTIONS JOIN MT2OPTIONS_VIEW ON MT2OPTIONS_VIEW.OPT_ID = OPTIONS.ID "+
                "WHERE MT2OPTIONS_VIEW.MT_NAME=:mt_name and OPTIONS.opt_level='L1' order by OPTIONS.id asc",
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
        OptionMetadata op = namedParameterJdbcTemplateMsg.queryForObject( "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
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
        return namedParameterJdbcTemplateMsg.query( "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                    "FROM OPTIONS WHERE OPTIONS.opt_parent_id = :opt_id AND OPTIONS.OPT_TYPE != 'preset'",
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

        return namedParameterJdbcTemplateMsg.query(
                "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID " +
                        "FROM OPTIONS WHERE OPTIONS.opt_parent_id IN " +
                        "(SELECT OPTIONS.ID FROM OPTIONS JOIN MT2OPTIONS_VIEW ON MT2OPTIONS_VIEW.OPT_ID = OPTIONS.ID "+
                        " WHERE MT2OPTIONS_VIEW.MT_NAME=:mt_name AND OPTIONS.OPT_NAME=:opt_name) "+
                        " AND OPTIONS.opt_parent_value=:opt_value order by OPTIONS.id asc",
                        new MapSqlParameterSource().addValue("mt_name", messageType).
                        addValue("opt_name", parentOptionName).
                        addValue("opt_value", parentOptionValue),
                        new OptionMetadataMapper());
    }

    @Override
    public List<OptionMetadata> getSecondLevelOptionsMetadata(String messageType, String optionName) {

        String sql=
        "SELECT OPTIONS.OPT_NAME, OPTIONS.OPT_VALUES, OPTIONS.OPT_TYPE, OPTIONS.ID FROM OPTIONS,MT2OPTIONS_VIEW  " +
		"WHERE OPTIONS.opt_parent_id IN (select id from OPTIONS where opt_name=:optName) AND OPTIONS.OPT_LEVEL='L2' and MT2OPTIONS_VIEW.MT_NAME=:messType group by id ";

        MapSqlParameterSource namedParameters = new MapSqlParameterSource("messType", messageType).addValue("optName", optionName);

        log.trace("Looking for inner option for option name: "+optionName+", message type: "+messageType);

        try{
            List<OptionMetadata> result = namedParameterJdbcTemplateMsg.query(sql, namedParameters, new OptionMetadataMapper());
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
    	final String sql = "select logbookid from LOGBOOK where LOGBOOKNAME = ? ";
    	try {
			return jdbcTemplateMsg.queryForObject(sql, Integer.class, logbookname);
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
    	final String sql = "select logbookname from LOGBOOK where LOGBOOKID = ? ";
    	try {
    		String lname=jdbcTemplateMsg.queryForObject(sql, String.class, logbookid);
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
		log.trace("LOGBOOK "+logbookname);
    	final String sql = "select logbookid from LOGBOOK where LOGBOOKNAME = ? ";

		try {
			return jdbcTemplateMsg.queryForObject(sql, Integer.class, logbookname);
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
		final String sql = "select LOGBOOKNAME from LOGBOOK ";
		try {
			List logids = jdbcTemplateMsg.query(sql,new OneObjRowMapper());
	    	//log.debug(logids);
	    	List<String> clean_list=removeBrackets(logids);
	    	log.debug(clean_list);
	    	return clean_list;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}

	public String getMailLink(int logbookid) {
    	final String sql = "select mail_link from LOGBOOK where LOGBOOKID = ? ";
    	try {
    		return jdbcTemplateMsg.queryForObject(sql, String.class, logbookid);
	    }catch(EmptyResultDataAccessException erDAE){
	    	return "";
	    }catch(DataAccessException eDAE){
	    	return "";
	    	//log.error(eDAE.getMessage());
	    	//throw eDAE;
	    }
	}

	public List<String> getAllMailLink() {
		final String sql = "select mail_link from LOGBOOK ";
		try {
			List ml = jdbcTemplateMsg.query(sql,new OneObjRowMapper());
	    	List<String> clean_list=removeBrackets(ml);
	    	return clean_list;
		}catch(EmptyResultDataAccessException erDAE){
			//don't report if there is no mail_links
	    	return Collections.EMPTY_LIST;
		}catch(DataAccessException eDAE){
			//don't report if there is no column MAIL_LINK in the table LOBBOOK_CONFIG
			return Collections.EMPTY_LIST;
			//log.error(eDAE.getMessage());
			//throw eDAE;
		}
	}

	public String getLogbookNamePerHost(String maillink) {
		final String sql = "select logbookname from LOGBOOK where mail_link=:MAIL_LINK ";
		MapSqlParameterSource namedParameters = new MapSqlParameterSource().addValue("MAIL_LINK", maillink);
		try {
			List ml = namedParameterJdbcTemplateMsg.query(sql, namedParameters,new OneObjRowMapper());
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

	/*
	 * Method to get a list of all entry status values.
	 */
	@Override
	public List<String> getStatusList() {
		String query = "SELECT count(*) FROM information_schema.tables WHERE table_name = 'STATUS' LIMIT 1 ";
		Integer result = jdbcTemplateMsg.queryForObject(query, Integer.class);
		if(result==1) {
			final String sql = "select STATUS from STATUS ORDER BY ID ";
			try {
				List sas = jdbcTemplateMsg.query(sql, new OneObjRowMapper());
				//remove the additional square brackets []
				List<String> clean_list = removeBrackets(sas);
				return clean_list;
			} catch (EmptyResultDataAccessException erDAE) {
				log.error(erDAE.getMessage());
				throw erDAE;
			} catch (DataAccessException eDAE) {
				log.error(eDAE.getMessage());
				throw eDAE;
			}
		}
		else {
			log.error("No STATUS table exists. Use default open/closed values.");
			return null;
		}
	}

}
