package atlas.tdaq.elisa.repository;

// Generated Sep 10, 2010 5:00:38 PM by Hibernate Tools 3.2.4.GA

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;

//import javax.ejb.Stateless;

import atlas.tdaq.elisa.service.Utils;
import net.sf.jmimemagic.Magic;
import net.sf.jmimemagic.MagicException;
import net.sf.jmimemagic.MagicMatchNotFoundException;
import net.sf.jmimemagic.MagicParseException;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import atlas.tdaq.elisa.model.Atl2Metadata;
import atlas.tdaq.elisa.model.Image;
import atlas.tdaq.elisa.model.Attachments;
import atlas.tdaq.elisa.model.Entry;
import atlas.tdaq.elisa.model.NewEntry;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import org.springframework.jdbc.LobRetrievalFailureException;
import org.springframework.jdbc.core.support.AbstractLobStreamingResultSetExtractor;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileCopyUtils;

@Repository
public class Atl2MetadataDAOJDBCImpl implements MetadataDAO,ImageDatabase{
	private static final Log log = LogFactory.getLog(Atl2MetadataDAOJDBCImpl.class);

	@Autowired
	private JdbcTemplate jdbcTemplateMsg;

	@Autowired
	private NamedParameterJdbcTemplate namedParameterJdbcTemplateMsg;

	@Autowired
    private Utils utils;

	private static List<String> priv_extra_cols=new ArrayList<String>();
	private static long priv_logbookID;
	private long idavailable;
/**
 * Main query with filters that have to be split up 
 * 
 *q0 			  SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, 
				ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, 
				MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY, 

//add username and optattr columns			
				ATTRIBUTES.USERNAME, ATTRIBUTES.SHIFTSUMMARY_DESK

q1				FROM  
				(SELECT  ATL2_METADATA.MESS_ID, 
					ATL2_METADATA.DATE_TIME, 
					ATL2_METADATA.THREAD_HEAD, 
					ATL2_METADATA.HAS_REPLIES, 
					ATL2_METADATA.REPLY_TO, 
					ATL2_METADATA.HAS_ATTACHMENTS, 
				    ATL2_METADATA.BODY 
				FROM 	   ATL2_METADATA ATL2_METADATA
				WHERE  ATL2_METADATA.LOGBOOK = 70
//add time interval
			  	AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -1) 
				
q21				ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE 
				INNER JOIN 
				(SELECT M.MESS_ID,
				        max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR, 
						max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, 
				        max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, 
				        LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') 
				        WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, 
				        max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE,

//add username and optattr filters				        
				        max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERNAME,
				        wm_concat(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'SHIFTSUMMARY_DESK',ATL2_STRING2ID_ATTR_OPT.STR, NULL )) AS SHIFTSUMMARY_DESK
				 
q22				 FROM 		
				      (SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK 
				      FROM   ATL2_METADATA ATL2_METADATA 
				      WHERE ATL2_METADATA.LOGBOOK = 70
//add time interval
                      AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -1) 

q3				      ORDER by ATL2_METADATA.MESS_ID DESC)  m, 
				  ATL2_ATTRIBUTES, 
				  ATL2_STRING2ID_ATTR_OPT,
//add table for optattr
				  ATL2_ATTRIBUTES_VERBOSE

q31				WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK 
				AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID 
				AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID 
//add conditions for optattr 				
				AND ATL2_ATTRIBUTES_VERBOSE.MESS_ID=ATL2_ATTRIBUTES.MESS_ID 
				AND ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME=ATL2_ATTRIBUTES.ATTR_NAME 
				AND ATL2_ATTRIBUTES_VERBOSE.LOGBOOK=ATL2_ATTRIBUTES.LOGBOOK 
				AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID
				
q4				GROUP BY M.MESS_ID 
				ORDER by M.MESS_ID DESC) ATTRIBUTES 
				ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID
//add conditions
				WHERE ATTRIBUTES.SYSTEM_AFFECTED NOT LIKE '%Pix%'
				AND upper(ATTRIBUTES.AUTHOR) LIKE upper('%ali%')
				AND upper(ATTRIBUTES.USERNAME) NOT LIKE upper('%lma%')
				AND ATTRIBUTES.STATUS='open'
				AND lower(ATTRIBUTES.SUBJECT) LIKE lower('%From%')
				AND lower(MESSAGE.BODY) LIKE lower('%this%')
				AND upper(ATTRIBUTES.SHIFTSUMMARY_DESK) LIKE upper('%SLIMOS%') 
 **/
	
	private String mainQuery="";
	private static String query0 = 
	"SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, " +
		"ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES," +
		"MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY ";
		//"ATTRIBUTES.USERNAME, ATTRIBUTES.SHIFTSUMMARY_DESK

	private static String query1 = 
		"FROM  "+
		"(SELECT  ATL2_METADATA.MESS_ID, "+
			"ATL2_METADATA.DATE_TIME, "+
			"ATL2_METADATA.THREAD_HEAD, "+
			"ATL2_METADATA.HAS_REPLIES, "+
			"ATL2_METADATA.REPLY_TO, "+
			"ATL2_METADATA.HAS_ATTACHMENTS, "+
		    "ATL2_METADATA.BODY "+
		"FROM 	   ATL2_METADATA ATL2_METADATA "+
		"WHERE  ATL2_METADATA.LOGBOOK = :LOGBOOK ";
	
	private static String query21 =
		"ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
		"INNER JOIN (SELECT M.MESS_ID, "+
		        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR, "+
				"max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, "+
		        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, "+
		        "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') "+
		        "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, "+
		        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE ";
	
	private static String query22 =
		"FROM 	"+	
	      "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
	      "FROM   ATL2_METADATA ATL2_METADATA "+
	      "WHERE ATL2_METADATA.LOGBOOK = :LOGBOOK ";

	private static String query3=
	      "ORDER by ATL2_METADATA.MESS_ID DESC)  m, "+
			"  ATL2_ATTRIBUTES, "+
			"  ATL2_STRING2ID_ATTR_OPT ";

	private static String query31=
		  "WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
			"AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+
			"AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID ";

	private static String query4=	  
		"GROUP BY M.MESS_ID "+
		"ORDER by M.MESS_ID DESC) ATTRIBUTES "+
		"ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID ";

	String query0_tmp=query0;	
	String query1_tmp=query1;
	String query21_tmp=query21;
	String query22_tmp=query22;
	String query3_tmp=query3;
	String query31_tmp=query31;
	String query4_tmp=query4;
	boolean firstFilter=true;

	private String buildQuery(){
		mainQuery=query0_tmp.concat(query1_tmp).concat(query21_tmp).concat(query22_tmp).concat(query3_tmp).concat(query31_tmp).concat(query4_tmp);
		query0_tmp=query0;query1_tmp=query1;query21_tmp=query21;query22_tmp=query22;query3_tmp=query3;query31_tmp=query31;query4_tmp=query4;
		firstFilter=true;
		return mainQuery;
	}

	public void addFilter(String filter_type,int interval){
		log.info("Add int filter "+filter_type+" = "+interval);    	
        query1_tmp=query1.concat("AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") ");        
        query22_tmp=query22.concat("AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") ");
    }

	public void addFilter(String filter_type,String[] valarray){
		if(valarray.length==1){
			if(firstFilter==true) {//first occurence of final WHERE key
				query4_tmp=query4_tmp.concat("WHERE ");
			}
			else {
				query4_tmp=query4_tmp.concat("AND ");
			}
			firstFilter=false;	
		}
		else{
			if(firstFilter==true) {//first occurence of final WHERE key
				query4_tmp=query4_tmp.concat("WHERE ( ");
			}
			else {
				query4_tmp=query4_tmp.concat("AND ( ");
			}
			firstFilter=false;					
		}
		if(filter_type.equals("messType"))	{				
			for (int i = 0; i < valarray.length; i++) {
		        log.info("Add MT filter "+filter_type+" = "+valarray[i]);        	    
				query4_tmp=query4_tmp.concat("ATTRIBUTES.MESSAGE_TYPE = '"+valarray[i]+"' ");
				if(i<valarray.length-1) query4_tmp=query4_tmp.concat(" OR ");			
		    }
		}
		else if(filter_type.equals("sysAff")){
			for (int i = 0; i < valarray.length; i++) {
				//valarray[i]=valarray[i].substring(1, valarray[i].length()-1);
		        
				log.info("Add SA filter "+filter_type+" = "+valarray[i]);        	    
				query4_tmp=query4_tmp.concat("ATTRIBUTES.SYSTEM_AFFECTED LIKE '%"+valarray[i]+"%' ");
				if(i<valarray.length-1) query4_tmp=query4_tmp.concat(" OR ");			
		    }			
		}		
		if(valarray.length>1){
				query4_tmp=query4_tmp.concat(" )");
		}
	}

	public void addFilter(String filter_type,String filter){
		log.info("Add string filter "+filter_type+" = "+filter);
		
		if(filter_type.equals("author")){
	        if(firstFilter==true) {//first occurence of final WHERE key
	         	query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES.AUTHOR) LIKE upper('%"+filter+"%') ");
	        }
	        else {
	        	query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES.AUTHOR) LIKE upper('%"+filter+"%') ");
	        }
	        firstFilter=false;
	        //log.info(query4_tmp);			
		}
		else if(filter_type.equals("user")){
			query0_tmp = query0_tmp.concat( ", ATTRIBUTES.USERNAME ");
			query21_tmp = query21_tmp.concat( ", max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERNAME ");
	        if(firstFilter==true) {//first occurence of final WHERE key
	        	if(filter.compareTo("*")==0){
	        		query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES.USERNAME) IS NOT NULL ");	
	        	}
	        	else {
	        		query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES.USERNAME) LIKE upper('%"+filter+"%') ");
	        	}
	        }
	        else {
	        	if(filter.compareTo("*")==0){
	        		query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES.USERNAME) IS NOT NULL ");	
	        	}
	        	else {
	        		query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES.USERNAME) LIKE upper('%"+filter+"%') ");
	        	}
	        }
	        firstFilter=false;
	        //log.info(query1_tmp);
	        //log.info(query4_tmp);			
		}
		//if filter type is status, add corresponding condition to the query 
		else if(filter_type.equals("status")){
	        if(firstFilter==true) {//first occurence of final WHERE key
	         	query4_tmp=query4_tmp.concat("WHERE ATTRIBUTES.STATUS ='"+filter+"' ");
	        }
	        else {
	        	query4_tmp=query4_tmp.concat("AND ATTRIBUTES.STATUS = '"+filter+"' ");
	        }
	        firstFilter=false;
	        //log.info(query1_tmp);
	        //log.info(query4_tmp);			
		}
		//if filter type is subject, add corresponding filter to the query
		else if(filter_type.equals("subject")){
	        if(firstFilter==true) {//first occurence of final WHERE key
	 	        query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES.SUBJECT) LIKE upper('%"+filter+"%') ");
	        }
	        else {
	        	query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES.SUBJECT) LIKE upper('%"+filter+"%') ");
	        }
	        firstFilter=false;
	        //log.info(query4_tmp);			
		}
		//if filter type is free text search, add condition 
		else if(filter_type.equals("filterbody")){
	        if(firstFilter==true) {//first occurence of final WHERE key
	         	query4_tmp=query4_tmp.concat("WHERE lower(MESSAGE.BODY) LIKE lower('%"+filter+"%') ");
	        }
	        else {
	        	query4_tmp=query4_tmp.concat("AND lower(MESSAGE.BODY) LIKE lower('%"+filter+"%') ");
	        }
			firstFilter=false;
	        //log.info(query4_tmp);			
		}

		else if(filter_type.equals("opt_attr")){
		String[] splitting=filter.split("=");
		log.info(splitting[0].toUpperCase()+" and the value "+splitting[1]);

		if(!query0_tmp.contains(splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_"))){
			query0_tmp = query0_tmp.concat(", ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" ");
			//query21_tmp = query21_tmp.concat(", wm_concat(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'"+splitting[0].toUpperCase()+"',ATL2_STRING2ID_ATTR_OPT.STR, NULL )) AS "+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" ");
			query21_tmp = query21_tmp.concat(", LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'"+splitting[0].toUpperCase()+"',ATL2_STRING2ID_ATTR_OPT.STR, NULL) , ', ') WITHIN GROUP (ORDER BY M.MESS_ID) AS "+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" ");		
		}
		if(!query3_tmp.contains("  ATL2_ATTRIBUTES_VERBOSE")) {
			query3_tmp = query3_tmp.concat(",   ATL2_ATTRIBUTES_VERBOSE ");
 		    query31_tmp = query31_tmp.concat("AND ATL2_ATTRIBUTES_VERBOSE.MESS_ID=ATL2_ATTRIBUTES.MESS_ID AND ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME=ATL2_ATTRIBUTES.ATTR_NAME AND ATL2_ATTRIBUTES_VERBOSE.LOGBOOK=ATL2_ATTRIBUTES.LOGBOOK AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID ");
		}
		if(firstFilter==true) {//first occurence of final WHERE key
        	if(splitting[1].compareTo("*")==0){
        		query4_tmp=query4_tmp.concat("WHERE ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL ");	
        	}
        	else {
        		query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");
        	}
        }
        else {
        	if(splitting[1].compareTo("*")==0){
        		query4_tmp=query4_tmp.concat("AND ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL ");	
        	}
        	else {
        		if(!query4_tmp.contains(splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_"))){
        			query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");
        		}
        		else
        			query4_tmp=query4_tmp.concat("OR upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");        			
        	}
        }
        firstFilter=false;
		}
		else if(filter_type.equals("opt_attr_txt")){
		String[] splitting=filter.split("=");
		log.info(splitting[0].toUpperCase()+" and the value "+splitting[1]);

		if(!query0_tmp.contains(splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_"))){
			query0_tmp = query0_tmp.concat(", ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" ");
			query21_tmp = query21_tmp.concat(", LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'"+splitting[0].toUpperCase()+"',ATL2_ATTRIBUTES_VERBOSE.ATTR_VALUE, NULL) , ', ') WITHIN GROUP (ORDER BY M.MESS_ID) AS "+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" ");		
		}
		if(!query3_tmp.contains("  ATL2_ATTRIBUTES_VERBOSE")) {
			query3_tmp = query3_tmp.concat(",   ATL2_ATTRIBUTES_VERBOSE ");
 		    query31_tmp = query31_tmp.concat("AND ATL2_ATTRIBUTES_VERBOSE.MESS_ID=ATL2_ATTRIBUTES.MESS_ID AND ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME=ATL2_ATTRIBUTES.ATTR_NAME AND ATL2_ATTRIBUTES_VERBOSE.LOGBOOK=ATL2_ATTRIBUTES.LOGBOOK AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID ");
		}
		if(firstFilter==true) {//first occurence of final WHERE key
        	if(splitting[1].compareTo("*")==0){
        		query4_tmp=query4_tmp.concat("WHERE ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL ");	
        	}
        	else {
        		query4_tmp=query4_tmp.concat("WHERE upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");
        	}
        }
        else {
        	if(splitting[1].compareTo("*")==0){
        		query4_tmp=query4_tmp.concat("AND ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL ");	
        	}
        	else {
        		if(!query4_tmp.contains(splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_"))){
        			query4_tmp=query4_tmp.concat("AND upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");
        		}
        		else
        			query4_tmp=query4_tmp.concat("OR upper(ATTRIBUTES."+splitting[0].toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+") LIKE upper('%"+splitting[1]+"%') ");        			
        	}
        }
        firstFilter=false;
		}
		else {
			String from =filter_type;
			String to=filter;
			log.info("Add time limits filter "+from+" "+to);    	
	        // the query is done between DATE1 00:00:00 and DATE2 00:00:00, therefore the last day is actually not included
			// to include the DATE2 as well we add 1 day.
	        query1_tmp=query1_tmp.concat("AND ATL2_METADATA.DATE_TIME BETWEEN TO_DATE('"+from+"','yyyy-mm-dd HH:mi:ss') AND TO_DATE('"+to+"','yyyy-mm-dd HH:mi:ss')+1 ");        			
			query22_tmp=query22_tmp.concat("AND ATL2_METADATA.DATE_TIME BETWEEN TO_DATE('"+from+"','yyyy-mm-dd HH:mi:ss') AND TO_DATE('"+to+"','yyyy-mm-dd HH:mi:ss')+1 ");
		}
    }
   
    public List<Entry> getEntriesWithFilter(int logbookid, List<String> extra_cols){
    	mainQuery=buildQuery();
    	log.info("mainQuery= "+mainQuery);
    	if(mainQuery.contains("AND ATL2_METADATA.DATE_TIME")==false){
    		log.error("No time filter in the query. Stop it.");
    		throw new EmptyResultDataAccessException("No time filter in this query. Specify correctly the time interval.",1);
    	}
		priv_logbookID=logbookid;
		priv_extra_cols=extra_cols;
		//log.info("size of extra cols"+extra_cols.size());
		log.debug("size of priv_extra cols "+priv_extra_cols.size());
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		try {
			//this.getJdbcTemplate().setQueryTimeout(10); //in sec. 5 minutes; does not work
			long start=System.currentTimeMillis();
			List<Entry> atls=namedParameterJdbcTemplateMsg.query(mainQuery, namedParameters,new EntryMapper());
			log.info("getEntriesWithFilter-query DB: "+(double)((System.currentTimeMillis()-start)/1000)+" sec; Rows: "+atls.size());
		    return atls;
		}catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }	       	
    }

	private static class EntryMapper implements RowMapper<Entry> {

        public Entry mapRow(ResultSet rs, int rowNum) throws SQLException {
        	Entry atr=new Entry();
        	atr.setId(rs.getLong(1));					//MESS_ID
        	atr.setDateTime(rs.getTimestamp(2));		//DATE_TIME
        	atr.setAuthor(rs.getString(3));				//AUTHOR
        	atr.setSubject(rs.getString(4));			//SUBJECT
            atr.setSystemAffected(rs.getString(5));		//SYSTEM_AFFECTEd
            atr.setMessageType(rs.getString(6));		//MESSAGE_TYPE
            atr.setThreadHead(rs.getLong(7)); 			//THREAD_HEAD
            atr.setHasReplies(rs.getInt(8));			//HAS_REPLIES
            atr.setReplyTo(rs.getLong(9));				//REPLY_TO
            atr.setHasAttachments(rs.getBoolean(10));	//HAS_ATTACHMENTS
            atr.setStatus(rs.getString(11));			//STATUS
            Atl2Metadata meta = new Atl2Metadata();
            try {
				meta.setBodystr(rs.getClob(12));		//BODY
				atr.setBody(meta.getBodystr());
			} catch (IOException e) {
				e.printStackTrace();
			}
			if(priv_extra_cols.size()!=0){            
			for(String col : priv_extra_cols){
				//log.info("extra col "+col);
				if (col.compareTo("username")==0){
					atr.setUsername(rs.getString("USERNAME"));	//USERNAME
				}
				else {
					//remove first spaces and - from column name
					atr.setExtraAttribute(rs.getString(col.replaceAll(" ", "_").replaceAll("-", "_")));
					//log.info("Extra col:"+rs.getString(col.replaceAll(" ", "_").replaceAll("-", "_")));
				}
			}
			}
            return atr;
        }
    }

	@Override
	public List<Entry> getAllList(int logbookid, int interval, int rowlimit) {
		//log.info("Getting all entries short format");
		priv_logbookID=logbookid;
		String metadataSql="";
		if(interval!=0 && rowlimit!=0){
		  metadataSql =			
			  "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, "+
				"ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
				"MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY "+
				"FROM  "+
				"(SELECT  ATL2_METADATA.MESS_ID, "+
					"ATL2_METADATA.DATE_TIME, "+
					"ATL2_METADATA.THREAD_HEAD, "+
					"ATL2_METADATA.HAS_REPLIES, "+
					"ATL2_METADATA.REPLY_TO, "+
					"ATL2_METADATA.HAS_ATTACHMENTS, "+
				    "ATL2_METADATA.BODY "+
				"FROM 	   ATL2_METADATA ATL2_METADATA "+ 
				"WHERE  ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			  	"AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") "+
				"ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
				"INNER JOIN "+
				"(SELECT M.MESS_ID, "+
				        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR, "+
						"max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, "+
				        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, "+
				        "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') "+
				        "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, "+
				        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE "+
				 "FROM 		"+
				      "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
				       "FROM   ATL2_METADATA ATL2_METADATA "+
				       "WHERE ATL2_METADATA.LOGBOOK = :LOGBOOK "+
                     "AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") "+
				      "ORDER by ATL2_METADATA.MESS_ID DESC)  m, "+
				"  ATL2_ATTRIBUTES, "+
				"  ATL2_STRING2ID_ATTR_OPT "+
				"WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
				"AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+
				"AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+ 
				"GROUP BY M.MESS_ID "+
				"ORDER by M.MESS_ID DESC) ATTRIBUTES "+
				"ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID "+
			    "WHERE rownum < "+rowlimit;
		}
		if(rowlimit==0){
			  metadataSql =			
				  "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, "+
					"ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
					"MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY "+
					"FROM  "+
					"(SELECT  ATL2_METADATA.MESS_ID, "+
						"ATL2_METADATA.DATE_TIME, "+
						"ATL2_METADATA.THREAD_HEAD, "+
						"ATL2_METADATA.HAS_REPLIES, "+
						"ATL2_METADATA.REPLY_TO, "+
						"ATL2_METADATA.HAS_ATTACHMENTS, "+
					    "ATL2_METADATA.BODY "+
					"FROM 	   ATL2_METADATA ATL2_METADATA "+ 
					"WHERE  ATL2_METADATA.LOGBOOK = :LOGBOOK "+
				  	"AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") "+
					"ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
					"INNER JOIN "+
					"(SELECT M.MESS_ID, "+
					        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR, "+
							"max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, "+
					        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, "+
					        "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') "+
					        "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, "+
					        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE "+
					 "FROM 		"+
					      "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
					       "FROM   ATL2_METADATA ATL2_METADATA "+
					       "WHERE ATL2_METADATA.LOGBOOK = :LOGBOOK "+
	                       "AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+interval+") "+
					      "ORDER by ATL2_METADATA.MESS_ID DESC)  m, "+
					"  ATL2_ATTRIBUTES, "+
					"  ATL2_STRING2ID_ATTR_OPT "+
					"WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
					"AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+
					"AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+ 
					"GROUP BY M.MESS_ID "+
					"ORDER by M.MESS_ID DESC) ATTRIBUTES "+
					"ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID";

		}
		
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		priv_extra_cols.clear();
		try {		    
			long start=System.currentTimeMillis();
			List<Entry> atls=namedParameterJdbcTemplateMsg.query(metadataSql,namedParameters,new EntryMapper());
			log.info("getAllList-query DB: "+(double)(System.currentTimeMillis()-start)/1000+" sec; Rows: "+atls.size());
		    return atls;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }	    
	}

    private LobHandler lobHandler = new DefaultLobHandler();

	@SuppressWarnings("unchecked")
	@Transactional(readOnly=true)
	public void streamImage(final String fileID, final OutputStream contentStream) throws DataAccessException {
		jdbcTemplateMsg.query(
                 "SELECT ATL2_BLOB.DATA FROM   ATL2_BLOB ATL2_BLOB WHERE ATL2_BLOB.ATTACH_ID="+fileID,
				new AbstractLobStreamingResultSetExtractor() {
                   protected void streamData(ResultSet rs) throws SQLException, IOException {
                        FileCopyUtils.copy(lobHandler.getBlobAsBinaryStream(rs, 1), contentStream);
                   }
                 });
	}

	@SuppressWarnings("unchecked")
	@Transactional(readOnly=true)
	public String getAttachMimeType(final String fileID) throws DataAccessException {
		final List<String> Lmimetype=new ArrayList<String>();
        jdbcTemplateMsg.query(
				"SELECT ATL2_BLOB.DATA FROM   ATL2_BLOB ATL2_BLOB WHERE ATL2_BLOB.ATTACH_ID=?", new Object[] {fileID},
				new AbstractLobStreamingResultSetExtractor() {
					protected void handleNoRowFound() throws LobRetrievalFailureException {
						throw new EmptyResultDataAccessException(
						    "Image with name '" + fileID + "' not found in database", 1);
					}
					public void streamData(ResultSet rs) throws SQLException, IOException {
			    		try {
							String type = Magic.getMagicMatch(lobHandler.getBlobAsBytes(rs, 1), false).getMimeType();
			    			log.debug("Content type (JavaMagic) "+type);
			    			Lmimetype.add(type);
						} catch (MagicParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (MagicMatchNotFoundException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (MagicException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						
					}
				}
		);
		return Lmimetype.get(0);
	}

	public void createSequence(){
	      Statement stmt;
		try {
			stmt = jdbcTemplateMsg.getDataSource().getConnection().createStatement();
			stmt.executeUpdate(
			    "CREATE SEQUENCE   ATTACH_ID_SEQUENCE " +
			    "START WITH 36000 " +
			    "INCREMENT BY 1 ");
			stmt.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}		
	}
	
	public void printSequence() {
	  			PreparedStatement pstmt;
				try {
					pstmt = jdbcTemplateMsg.getDataSource().getConnection().prepareStatement(
					   // "SELECT ATTACH_ID FROM  ATL2_BLOB where rownum < 11 ORDER BY attach_id desc ");
						"select   ATTACH_ID_SEQUENCE.nextval from dual ");
	    	    ResultSet rs = pstmt.executeQuery();

	    	    while (rs.next())
	    	    {
	    	        long empNo = rs.getLong(1);
	    	        //System.out.println("    "+empNo);
	    	      }
	    	      rs.close();
	    	      pstmt.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	}
	long attach_id;	
	public long retrieveLastAttachId() {
		log.info("Getting last attach_id");
		
		//need to block the Oracle table when getting the last id.
		String lastattachID = 
			"SELECT MAX(ATTACH_ID) "+
		    "FROM   ATL2_BLOB ";
		try{
     	   attach_id = (long)jdbcTemplateMsg.queryForObject(lastattachID, Long.class);
		   //System.out.println("From the query last attach_id="+attach_id);
		   //return attach_id;
		}catch(EmptyResultDataAccessException erDAE){
		   log.error(erDAE.getMessage());
		   throw erDAE;
		}catch(DataAccessException eDAE){
		   log.error(eDAE.getMessage());
		   throw eDAE;
		}catch (RuntimeException re) {
			log.error("retrieve last attach_ID failed", re);
			attach_id=1;
			//throw re;
		}
		return attach_id;
	}
	@Transactional
	public long storeImage(final Image image)
	throws DataAccessException, IOException {

		try {
			attach_id=retrieveLastAttachId()+1;
			log.info("attach_id to use:"+attach_id);
			String sql=	"INSERT INTO   ATL2_BLOB ( ATTACH_ID,DATA ) VALUES (?, ?) ";
			//String generatedColumns[] = {"ATTACH_ID"};
			PreparedStatement stmt = jdbcTemplateMsg.getDataSource().getConnection().prepareStatement(sql );
			stmt.setLong(1, attach_id);
			stmt.setBlob(2, image.getFile());
			stmt.executeUpdate();
			//ResultSet rs = stmt.getGeneratedKeys();
			//if (rs.next()) {
				// The generated id
				//System.out.println("Generated key: " + rs.getLong(1));
				//attach_id=rs.getLong(1);
			//}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    try{      
		String sql_update =
		          "UPDATE   ATL2_SEQUENCE SET NEXT_ID = ? ";
		   	  
		   		  
		   		  int count = jdbcTemplateMsg.update(sql_update, attach_id+1);
			  }catch(EmptyResultDataAccessException erDAE){
			      log.info(erDAE.getMessage());
			      throw erDAE;
			  }catch(DataAccessException eDAE){
			      log.info(eDAE.getMessage());
			      throw eDAE;
			  }


		//System.out.println("inserted key is "+attach_id);
		return attach_id;
	}

	public void checkImages() {
		// Could implement consistency check here...
		log.info("Checking images: not implemented but invoked by scheduling");
	}

	@Transactional
	public void clearDatabase() throws DataAccessException {
        jdbcTemplateMsg.update("DELETE FROM imagedb");
	}

	public int checkEncoding(int logbookid,long id) {
		String sql=
			"SELECT ENCODING FROM   ATL2_METADATA "+
			"WHERE   ATL2_METADATA.LOGBOOK=:LOGBOOK AND MESS_ID= "+id;
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		int code = (int)namedParameterJdbcTemplateMsg.queryForObject(sql,namedParameters, Integer.class);
		return code;
	}

	public String getEntryMT(int logbookid,long id){
	    String sql=
			"select ATL2_STRING2ID_ATTR_OPT.STR MESSAGE_TYPE "+
			"from   ATL2_ATTRIBUTES ATL2_ATTRIBUTES, "+
			     "  ATL2_STRING2ID_ATTR_NAME ATL2_STRING2ID_ATTR_NAME, "+
			     "  ATL2_STRING2ID_ATTR_OPT ATL2_STRING2ID_ATTR_OPT "+
			"where ATL2_ATTRIBUTES.LOGBOOK = :LOGBOOK "+
			  "AND ATL2_ATTRIBUTES.ATTR_NAME = ATL2_STRING2ID_ATTR_NAME.ID "+      
			  "AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+   
			  "AND ATL2_ATTRIBUTES.ATTR_NAME=772 "+
			  "AND MESS_ID = "+id;

	    SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);	
		String mt = namedParameterJdbcTemplateMsg.queryForObject(sql,namedParameters,java.lang.String.class);
		//System.out.println(mt);
		return mt;
	}

	/**
	 * method to retrieve the THREAD_HEAD of an entry
	 * @param logbookid = 70 for ATLAS_ATLOG
	 * @param id = entryID
	 * 
	 * From email link: used to display an entry in the threaded display
	 *    
	 */
	public long getEntryThID(int logbookid,long id){
	    String sql=
			"select ATL2_METADATA.THREAD_HEAD THREAD_HEAD "+
			"from   ATL2_METADATA ATL2_METADATA "+
			"where ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			  "AND MESS_ID = "+id;

	    SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);	
		long thid= (long)namedParameterJdbcTemplateMsg.queryForObject(sql,namedParameters, Long.class);
		return thid;
	}

	/**
	 * method to retrieve a list of entries that have the same THREAD_HEAD=id
	 * @param logbookid = 70 for ATLAS_ATLOG
	 * @param id = threadID
	 * @param attrib = List of attributes that message type can have
	 *    
	 * this list of entries is displayed in a specific tab "Display Thread ID" or as a separate browser page.  
	 * 
	 */
	public List<Entry> getThreadID(int logbookid,long id,List<String> attrib){
	    //log.info("get thread "+id);
	    priv_extra_cols.add("username");
	    String sql=
		  "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, "+
			"ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
			"MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY, ATTRIBUTES.USERNAME "+
			"FROM  "+
			"(SELECT  ATL2_METADATA.MESS_ID, "+
				"ATL2_METADATA.DATE_TIME, "+
				"ATL2_METADATA.THREAD_HEAD, "+
				"ATL2_METADATA.HAS_REPLIES, "+
				"ATL2_METADATA.REPLY_TO, "+
				"ATL2_METADATA.HAS_ATTACHMENTS, "+
			    "ATL2_METADATA.BODY "+
			"FROM 	   ATL2_METADATA ATL2_METADATA "+
			"WHERE  ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			"ORDER by ATL2_METADATA.MESS_ID ASC) MESSAGE "+
			"INNER JOIN "+
			"(SELECT M.MESS_ID, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR,  "+
					"max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, "+
			        "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') "+
			        "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERNAME "+
			 "FROM 	"+	
			      "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
			      "FROM   ATL2_METADATA ATL2_METADATA "+
			      "WHERE ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			      "ORDER by ATL2_METADATA.MESS_ID ASC)  m, "+
			"  ATL2_ATTRIBUTES, "+
			"  ATL2_STRING2ID_ATTR_OPT "+
			"WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
			"AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+
			"AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID 	"+					
			"GROUP BY M.MESS_ID "+
			"ORDER by M.MESS_ID ASC) ATTRIBUTES "+
			"ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID "+
			"WHERE MESSAGE.THREAD_HEAD = "+id;
	    
	    SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);	
		long start1=System.currentTimeMillis();    
	    List<Entry> thread_list=namedParameterJdbcTemplateMsg.query(sql,namedParameters, new EntryMapper());
		log.info("getThreadID-query DB: "+(double)(System.currentTimeMillis()-start1)/1000+" sec");
		    //iterate over the entries in a thread and return all with attributes and attachments
		long start2=System.currentTimeMillis();
		for(Iterator<Entry> thit= (thread_list).iterator();thit.hasNext();) {
		    	Entry thit_obj=thit.next();

		    	List<Attachments> attach=getAttachmentsIDForEntry(logbookid,thit_obj.getId()); 
		    	thit_obj.setAttachmentData(attach);

		    	if(attrib!=null) {
		  		  List<String> attrib_name_value = new ArrayList<String>();
			      for(Iterator it= (attrib).iterator();it.hasNext();) {
			        String it_next=it.next().toString();
					/* query to get all opt attrib (including the user input type)
					SELECT t1.DQ_TYPE
					FROM 
					( SELECT 
					ATL2_ATTRIBUTES_VERBOSE.MESS_ID, 
					LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'DQ_TYPE',decode(ATL2_STRING2ID_ATTR_OPT.ID,0,ATL2_ATTRIBUTES_VERBOSE.ATTR_VALUE,ATL2_STRING2ID_ATTR_OPT.STR),NULL), ', ') WITHIN GROUP (ORDER BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID) AS DQ_TYPE
					FROM 
					  ATL2_STRING2ID_ATTR_OPT ATL2_STRING2ID_ATTR_OPT, 
					  ATL2_ATTRIBUTES_VERBOSE  
					WHERE  
					ATL2_ATTRIBUTES_VERBOSE.LOGBOOK =70
					AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID 
					GROUP BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID  ) t1 
					WHERE t1.MESS_ID = 132634  AND t1.DQ_TYPE IS NOT NULL*/
		    			//System.out.println("1--"+it_next);
			        	String attrib_name=it_next;
		    			String bsql="SELECT t1."+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" "+ 
		    			"FROM "+
		    			"( SELECT "+ 
		    			"ATL2_ATTRIBUTES_VERBOSE.MESS_ID, "+
		    			"LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'"+attrib_name.toUpperCase()+"',decode(ATL2_STRING2ID_ATTR_OPT.ID,0,ATL2_ATTRIBUTES_VERBOSE.ATTR_VALUE,ATL2_STRING2ID_ATTR_OPT.STR),NULL), ', ') WITHIN GROUP (ORDER BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID) AS "+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" "+	
		    			"FROM  "+
		    			"  ATL2_STRING2ID_ATTR_OPT ATL2_STRING2ID_ATTR_OPT,  "+
		    			"  ATL2_ATTRIBUTES_VERBOSE  "+
		    			"WHERE  "+
		    			"ATL2_ATTRIBUTES_VERBOSE.LOGBOOK =:LOGBOOK  "+
		    			"AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+
		    			"GROUP BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID ) t1 "+
		    			"WHERE t1.MESS_ID = "+thit_obj.getId()+" AND t1."+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL" ;
		    			
		    			String attrib_value="";
		    			try {
		    				//System.out.println(bsql);
		    				//attrib_value=getSimpleJdbcTemplate().queryForObject(bsql, java.lang.String.class,namedParameters);
		    				List attrib_values=namedParameterJdbcTemplateMsg.queryForList(bsql,namedParameters);
		    				for(Iterator itt= (attrib_values).iterator();itt.hasNext();) {
		    					attrib_value=itt.next().toString(); 
		    					String attrib_name_value1=attrib_value.substring(1,attrib_value.length()-1);
		    					String attrib_value2=attrib_name_value1.substring(attrib_value.indexOf("="));
		    					attrib_name_value.add(attrib_name+"="+attrib_value2);			    
		    					log.info("Get Additional Attrib name_value pair: "+attrib_name_value);
		    					thit_obj.setOptattrlist(attrib_name_value);          
		    				}
		    			}catch(EmptyResultDataAccessException erDAE){
		    				log.info("No additional attributes filled for this entry.");
		    			}catch(DataAccessException eDAE){
		    				log.error(eDAE.getMessage());
		    			}	  
		    		}
		    	}
		    }
			log.info("getThreadID-build objects: "+(double)(System.currentTimeMillis()-start2)/1000+" sec");

			return thread_list;
		}

	
	public Entry getEntry(int logbookid,long id, List<String> attrib){
    log.info("get entry");
    priv_extra_cols.add("username");
    String sql=
		  "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, "+
			"ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
			"MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, MESSAGE.BODY, ATTRIBUTES.USERNAME "+
			"FROM  "+
			"(SELECT  ATL2_METADATA.MESS_ID, "+
				"ATL2_METADATA.DATE_TIME, "+
				"ATL2_METADATA.THREAD_HEAD, "+
				"ATL2_METADATA.HAS_REPLIES, "+
				"ATL2_METADATA.REPLY_TO, "+
				"ATL2_METADATA.HAS_ATTACHMENTS, "+
			    "ATL2_METADATA.BODY "+
			"FROM 	   ATL2_METADATA ATL2_METADATA "+
			"WHERE  ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			"ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
			"INNER JOIN "+
			"(SELECT M.MESS_ID, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR,  "+
					"max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS, "+
			        "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , ', ') "+
			        "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE, "+
			        "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERNAME "+
			 "FROM 	"+	
			      "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
			      "FROM   ATL2_METADATA ATL2_METADATA "+
			      "WHERE ATL2_METADATA.LOGBOOK = :LOGBOOK "+
			      "ORDER by ATL2_METADATA.MESS_ID DESC)  m, "+
			"  ATL2_ATTRIBUTES, "+
			"  ATL2_STRING2ID_ATTR_OPT "+
			"WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
			"AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+
			"AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID 	"+					
			"GROUP BY M.MESS_ID "+
			"ORDER by M.MESS_ID DESC) ATTRIBUTES "+
			"ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID "+
			"WHERE MESSAGE.MESS_ID = "+id;
    	
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);	
		Entry entry = (Entry) namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters,new EntryMapper());

		List<Attachments> attach=getAttachmentsIDForEntry(logbookid,id); 
		entry.setAttachmentData(attach);
		if(attrib!=null) {
		  List<String> attrib_name_value = new ArrayList<String>();
	      for(Iterator it= (attrib).iterator();it.hasNext();) {
	        String it_next=it.next().toString();        
	        String attrib_name=it_next;
			String bsql="SELECT t1."+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" "+ 
			"FROM "+
			"( SELECT "+ 
			"ATL2_ATTRIBUTES_VERBOSE.MESS_ID, "+
			"LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'"+attrib_name.toUpperCase()+"',decode(ATL2_STRING2ID_ATTR_OPT.ID,0,ATL2_ATTRIBUTES_VERBOSE.ATTR_VALUE,ATL2_STRING2ID_ATTR_OPT.STR),NULL), ', ') WITHIN GROUP (ORDER BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID) AS "+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" "+	
			"FROM  "+
			"  ATL2_STRING2ID_ATTR_OPT ATL2_STRING2ID_ATTR_OPT,  "+
			"  ATL2_ATTRIBUTES_VERBOSE  "+
			"WHERE  "+
			"ATL2_ATTRIBUTES_VERBOSE.LOGBOOK =:LOGBOOK  "+
			"AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+
			"GROUP BY ATL2_ATTRIBUTES_VERBOSE.MESS_ID ) t1 "+
			"WHERE t1.MESS_ID = "+id+" AND t1."+attrib_name.toUpperCase().replaceAll(" ", "_").replaceAll("-", "_")+" IS NOT NULL" ;
		   	String attrib_value="";
			try {
			  //System.out.println(bsql);
				//attrib_value=getSimpleJdbcTemplate().queryForObject(bsql, java.lang.String.class,namedParameters);
			  List attrib_values=namedParameterJdbcTemplateMsg.queryForList(bsql,namedParameters);
		      for(Iterator itt= (attrib_values).iterator();itt.hasNext();) {
		    		attrib_value=itt.next().toString(); 
			        String attrib_name_value1=attrib_value.substring(1,attrib_value.length()-1);
			        String attrib_value2=attrib_name_value1.substring(attrib_value.indexOf("="));
			        
			        attrib_name_value.add(attrib_name+"="+attrib_value2);			    
			        log.info("Get Additional Attrib name_value pair: "+attrib_name_value);
			        entry.setOptattrlist(attrib_name_value);          
			  }
			  }catch(EmptyResultDataAccessException erDAE){
			    	log.info("No additional attributes filled for this entry.");
			  }catch(DataAccessException eDAE){
			    	log.error(eDAE.getMessage());
			  }	  
	    	}
	    	}
		
		return entry;
	}
	
	public Entry getDetailedEntry(int logbookid,long id){
		Entry entr=(Entry)getBodyForEntry(logbookid,id);
		List<Attachments> attach=getAttachmentsIDForEntry(logbookid,id); 
		entr.setAttachmentData(attach);
		//System.out.println(entr.getAttachmentData().size());
		return entr;
	}
	
	private Entry getBodyForEntry(int logbookid,long id) {
		log.info("Run the query here for message ID="+id);
		String detailSql=
		"SELECT "+ 
				"ATL2_METADATA.MESS_ID, "+
                "ATL2_METADATA.BODY "+
        "FROM "+
                "  ATL2_METADATA ATL2_METADATA " +
        "WHERE "+
                "ATL2_METADATA.LOGBOOK =:LOGBOOK "+
                "AND ATL2_METADATA.MESS_ID= "+id;				
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		try {
		    Entry entry=namedParameterJdbcTemplateMsg.queryForObject(detailSql,namedParameters, new BodyEntryMapper());
		    return entry;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	private static class BodyEntryMapper implements RowMapper<Entry> {

        public Entry mapRow(ResultSet rs, int rowNum) throws SQLException {
        	Entry atr=new Entry();
        	atr.setId(rs.getLong(1));//MESS_ID
            Atl2Metadata meta = new Atl2Metadata();
            try {
				meta.setBodystr(rs.getClob(2));//BODY
				atr.setBody(meta.getBodystr());				
				//here I get correct formatting.
				//System.out.println(atr.getBody());
			} catch (IOException e) {
				e.printStackTrace();
			}
	        return atr;
	        }
    }
	public List<Attachments> getAttachmentsIDForEntry(int logbookid,long id) {
		log.info("Get attachments for message ID="+id);
		String detailSql=
		"SELECT "+ 
				"ATL2_ATTCHMENTS_BLOB.MESS_ID, "+
                "DECODE(ATL2_METADATA.HAS_ATTACHMENTS,0,NULL,ATL2_ATTCHMENTS_BLOB.ATTACH_ID), "+
        	    "DECODE(ATL2_METADATA.HAS_ATTACHMENTS,0,NULL,ATL2_ATTCHMENTS_BLOB.FILENAME) " +
        "FROM "+
                "  ATL2_ATTCHMENTS_BLOB ATL2_ATTCHMENTS_BLOB, "+
                "  ATL2_METADATA ATL2_METADATA " +
        "WHERE "+
                "ATL2_ATTCHMENTS_BLOB.LOGBOOK =:LOGBOOK "+
                "AND ATL2_METADATA.LOGBOOK = ATL2_ATTCHMENTS_BLOB.LOGBOOK "+
                "AND ATL2_METADATA.MESS_ID = ATL2_ATTCHMENTS_BLOB.MESS_ID "+
                "AND ATL2_ATTCHMENTS_BLOB.MESS_ID= "+id;
		
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		try {
		    List<Attachments> attach=namedParameterJdbcTemplateMsg.query(detailSql,namedParameters, new AttachmentMapper());
		    return attach;
	    }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	throw erDAE;
	    }catch(DataAccessException eDAE){
	    	log.error(eDAE.getMessage());	    	
	    	throw eDAE;
	    }
	}
	private static class AttachmentMapper implements RowMapper<Attachments> {

        public Attachments mapRow(ResultSet rs, int rowNum) throws SQLException {
        	Attachments att=new Attachments();
        	att.setMess_ID(rs.getInt(1)); //MESS_ID
        	att.setAttach_ID(rs.getInt(2)); //ATTACH_ID
			att.setFilename(rs.getString(3)); //FILENAME
			/*byte[] attachmentData = new byte[rs.getInt(4)] ;
			Blob attachment = null;
			attachment = rs.getBlob(5);
			attachmentData = attachment.getBytes(5,(int)attachment.length());
			att.setAttach_Data(attachmentData);*/
	        return att;
	        }
    }

  @Override
	public boolean saveEntry(int logbookid,long nextid, NewEntry ne) {
	  boolean return_value=false;
	  Atl2Metadata at = new Atl2Metadata();
	  at.setDateTime(now());
	  
	  
      
	  String insert_metadata =
      "INSERT INTO "+
       	    "  ATL2_METADATA ( LOGBOOK, MESS_ID, DATE_TIME, HAS_REPLIES, REPLY_TO, THREAD_HEAD, HAS_ATTACHMENTS, ENCODING, BODY )"+
          	"VALUES (:LOGBOOK, :MESS_ID, :DATE_TIME, :HAS_REPLIES, :REPLY_TO, :THREAD_HEAD, :HAS_ATTACHMENTS, :ENCODING, :BODY)";
   	  try {
	     int count = namedParameterJdbcTemplateMsg.update(insert_metadata, new MapSqlParameterSource()
	  		.addValue("LOGBOOK",logbookid)
	  		.addValue("MESS_ID",nextid)
			.addValue("DATE_TIME",at.getDateTime(),Types.TIMESTAMP)
	        .addValue("HAS_REPLIES",0)
	        .addValue("REPLY_TO",0)
	        .addValue("THREAD_HEAD",nextid)
	        .addValue("HAS_ATTACHMENTS",(ne.getHasAttach()) ? 1 : 0)
	        .addValue("ENCODING",3)
	        .addValue("BODY",ne.getBody(),Types.CLOB));

         return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
	    	log.error(erDAE.getMessage());
	    	//throw erDAE;
	  }catch(DataAccessException eDAE){
	    	log.info(eDAE.getMessage());
	    	//throw eDAE;
	  }	  
	  //need to separate the query because of the escapeSql. can't have two in the same query.
	  String insert_mandat_attributes_author =
		  "INSERT "+
			  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
            //deprecated method escapeSql
                  //	"VALUES(:LOGBOOK, :MESS_ID, 7, "+0+", '"+StringEscapeUtils.escapeSql(ne.getAuthor())+"') ";
            "VALUES(:LOGBOOK, :MESS_ID, 7, "+0+", '"+ StringUtils.replace(ne.getAuthor(), "'", "''")   +"') ";

		  try {
			  int count = namedParameterJdbcTemplateMsg.update(insert_mandat_attributes_author, new MapSqlParameterSource()
			  .addValue("LOGBOOK",logbookid)
			  .addValue("MESS_ID",nextid));

			  return_value=true;
		  }catch(EmptyResultDataAccessException erDAE){
			  log.error(erDAE.getMessage());//throw erDAE;
		  }catch(DataAccessException eDAE){
			  log.error(eDAE.getMessage());	//throw eDAE;    	
		  }	 
      
	  String insert_mandat_attributes =
	  "INSERT FIRST "+
		  "WHEN attr_id=5 THEN "	+
		  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
		  "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+ne.getUser()+"') "+

		  "WHEN attr_id=6 THEN "	+
		  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
		  "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+ne.getHost_ip()+"') "+

		  "WHEN attr_id=23 THEN "	+
		  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
		  //"VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+StringEscapeUtils.escapeSql(ne.getSubject())+"') "+
          "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+ StringUtils.replace(ne.getSubject(), "'", "''") +"') "+

		  "SELECT ATL2_STRING2ID_ATTR_NAME.ID  attr_id "+
		  "FROM   ATL2_STRING2ID_ATTR_NAME ATL2_STRING2ID_ATTR_NAME "+
		  "WHERE ATL2_STRING2ID_ATTR_NAME.STR = 'USER' "+
		  "OR ATL2_STRING2ID_ATTR_NAME.STR = 'REM_IP' "+
		  "OR ATL2_STRING2ID_ATTR_NAME.STR = 'SUBJECT' ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(insert_mandat_attributes, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",nextid));

		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());//throw erDAE;
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());	//throw eDAE;    	
	  }	 

	  String insert_mt =
		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
		  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
		  "FROM   ATL2_STRING2ID_ATTR_NAME,   ATL2_STRING2ID_ATTR_OPT "+
		  "WHERE (ATL2_STRING2ID_ATTR_NAME.STR='MESSAGE TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+ne.getMt_type()+"') "+ 
		  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'STATUS' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+ne.getStatus()+"') "+
		  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'VALID' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+ne.getValid()+"') "+
	  	  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'AGENT_TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= 'web') ";
		  	  
       	  try {
    	     int count = namedParameterJdbcTemplateMsg.update(insert_mt, new MapSqlParameterSource()
    	  		.addValue("LOGBOOK",logbookid)
    	  		.addValue("MESS_ID",nextid));
    	  		//.addValue("ATTR_OPT_STR",ne.getMt_type()));
          
             return_value=true;
    	  }catch(EmptyResultDataAccessException erDAE){
    	    	log.error(erDAE.getMessage());//throw erDAE;
    	  }catch(DataAccessException eDAE){
    	    	log.error(eDAE.getMessage());//throw eDAE;	    	
    	  }	  

    	  for (int i=0; i<ne.getSaArr().length;i++){
  			  
        	  if(ne.getSaArr()[i].startsWith("[")) {
    		  ne.getSaArr()[i]=ne.getSaArr()[i].substring(1, ne.getSaArr()[i].length()-1);
        	  }
		      log.info("SA insert "+ne.getSaArr()[i]);        	    

        	  String insert_sa =
    		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
    		  "SELECT :LOGBOOK, :MESS_ID, 14, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
    		  "FROM   ATL2_STRING2ID_ATTR_OPT "+
    		  "WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR ";
    	      
           	  try {
        	     int count = namedParameterJdbcTemplateMsg.update(insert_sa, new MapSqlParameterSource()
        	  		.addValue("LOGBOOK",logbookid)
        	  		.addValue("MESS_ID",nextid)
        	  		.addValue("ATTR_OPT_STR",ne.getSaArr()[i]));
              
                 return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        	    	log.error(erDAE.getMessage());//throw erDAE;
        	  }catch(DataAccessException eDAE){
        	    	log.error(eDAE.getMessage());//throw eDAE;	    	
        	  }	
          }
 
    	  for (Iterator<String> i=ne.getOptattrlist().iterator();i.hasNext();){
    		  String optnameval=(String)i.next();
    		  //System.out.println("each opt in collection "+optnameval);
      		  String[] optsplit=optnameval.split("=");
			  log.info(optsplit[0].toUpperCase()+" and the value "+optsplit[1]);
		        /*SELECT 70, 132810, ATL2_STRING2ID_ATTR_NAME.ID, 
		        decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR='Muon Run Summary'),0,0, ATL2_STRING2ID_ATTR_OPT.ID), 
		        decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR='Muon Run Summary'),0,'Muon Run Summary',NULL)
		        FROM  ATL2_STRING2ID_ATTR_OPT,  ATL2_STRING2ID_ATTR_NAME    		  
		        WHERE ATL2_STRING2ID_ATTR_NAME.STR='DQ_TYPE' AND (ATL2_STRING2ID_ATTR_OPT.STR='Muon Run Summary' OR NOT EXISTS(SELECT * from ATL2_STRING2ID_ATTR_OPT where ATL2_STRING2ID_ATTR_OPT.STR='Muon Run Summary'))
		        AND ROWNUM=1

		        SELECT 70, 132810, ATL2_STRING2ID_ATTR_NAME.ID, 
		        decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR='1234'),0,0, ATL2_STRING2ID_ATTR_OPT.ID), 
		        decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR='1234'),0,'1234',NULL)
		        FROM  ATL2_STRING2ID_ATTR_OPT,  ATL2_STRING2ID_ATTR_NAME    		  
		        WHERE ATL2_STRING2ID_ATTR_NAME.STR='RS_RUNNUMBER' AND (ATL2_STRING2ID_ATTR_OPT.STR='1234' OR NOT EXISTS(SELECT * from ATL2_STRING2ID_ATTR_OPT where ATL2_STRING2ID_ATTR_OPT.STR='1234'))
		        AND ROWNUM=1
				*/

        	  String insert_optattr =
    		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
    		  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, "+
		      "decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR),0,0, ATL2_STRING2ID_ATTR_OPT.ID), "+ 
		      "decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR),0,:ATTR_OPT_STR,NULL) "+
		      "FROM   ATL2_STRING2ID_ATTR_OPT,  ATL2_STRING2ID_ATTR_NAME "+
		      "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:ATTR_NAME_STR " +
		      "AND (ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR OR NOT EXISTS(SELECT * from ATL2_STRING2ID_ATTR_OPT where ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR)) "+
		      "AND ROWNUM=1 ";
    		      	      
           	  try {
        	     int count = namedParameterJdbcTemplateMsg.update(insert_optattr, new MapSqlParameterSource()
        	  		.addValue("LOGBOOK",logbookid)
        	  		.addValue("MESS_ID",nextid)
        	  		.addValue("ATTR_NAME_STR",optsplit[0].toUpperCase())
        	  		.addValue("ATTR_OPT_STR",optsplit[1]));
              
                  return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        	    	log.error(erDAE.getMessage());//throw erDAE;
        	  }catch(DataAccessException eDAE){
        	    	log.error(eDAE.getMessage());//throw eDAE;
        	  }  	
          }

          if(ne.getImagelist().isEmpty()==false){
          for (Iterator<Image> i=ne.getImagelist().iterator();i.hasNext();){
          Image img=(Image)i.next();
          log.debug(img.getFilename());
          if(img.getFilename()!=""){  
        	  try {
        		  //attach_id=storeImage(ne.getAttachment_path());
        		  attach_id=storeImage(img);
        		  return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        		  log.info(erDAE.getMessage());
        	  }catch(DataAccessException eDAE){
        		  log.info(eDAE.getMessage());	    	
        	  } catch (FileNotFoundException e) {
        		  // TODO Auto-generated catch block
        		  e.printStackTrace();
        	  } catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			  }	
      		//System.out.println("returned attach_id = "+attach_id);
        	if(attach_id!=0){
        	  String filename_unique=nowTrimmed().concat(img.getFilename());
        	  String insert_attach=
        		  "INSERT INTO "+ 
        		  "  ATL2_ATTACHMENTS (LOGBOOK, MESS_ID, ATTACH_ID, FILENAME, \"SIZE\" ) "+
        		  "VALUES (:LOGBOOK, :MESS_ID, :ATTACH_ID, :FILENAME, :SIZE ) ";
           	  try {
         	     int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
         	  		.addValue("LOGBOOK",logbookid)
         	  		.addValue("MESS_ID",nextid)
         	  		.addValue("ATTACH_ID",attach_id)
         	  		.addValue("FILENAME",filename_unique)
         	  		.addValue("SIZE", img.getSize()));
               
                  return_value=true;
         	  }catch(EmptyResultDataAccessException erDAE){
         	    	log.error(erDAE.getMessage());
         	  }catch(DataAccessException eDAE){
         	    	log.error(eDAE.getMessage());	    	
         	  }
        	}  
          }
          }}  
		return return_value;
  }

    @Override
    public boolean updateEntry(int logbookid,long id, Entry e) {
	  boolean return_value=false;
	  Atl2Metadata at = new Atl2Metadata();
	  at.setDateTime(now());
	  //System.out.println("has attach? "+e.getHasAttachments());
	  //System.out.println("attach_id ? "+attach_id);
	  
	  //we update the date&time field and the hasAttachments field only if it's 0. 
	  String update_metadata_datetime =
		  "UPDATE   ATL2_METADATA "+
		  "SET DATE_TIME = :DATE_TIME "+
		  "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(update_metadata_datetime, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",id)
		  .addValue("DATE_TIME",at.getDateTime(),Types.TIMESTAMP));
		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());//throw erDAE;
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());//throw eDAE;
	  }	  
	  String update_metadata_hasattach =
		  "UPDATE   ATL2_METADATA "+
		  "SET HAS_ATTACHMENTS = :HAS_ATTACHMENTS "+
		  "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID AND HAS_ATTACHMENTS=0 ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(update_metadata_hasattach, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",id)
		  .addValue("HAS_ATTACHMENTS",(e.getHasAttachments()) ? 1 : 0));
		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());//throw erDAE;
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());//throw eDAE;
	  }	  
	  String update_metadata_body =
		  "UPDATE   ATL2_METADATA "+
		  "SET BODY = :BODY "+
		  "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(update_metadata_body, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",id)
		  .addValue("BODY",e.getBody(),Types.CLOB));

		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());
	  }	  
      //add attachments if there are any
	  if(e.getImagelist().isEmpty()==false){
          for (Iterator<Image> i=e.getImagelist().iterator();i.hasNext();){
          Image img=(Image)i.next();
          //System.out.println(img.getFilename());
          if(img.getFilename()!=""){  
        	  try {
        		  //attach_id=storeImage(ne.getAttachment_path());
        		  attach_id=storeImage(img);
        		  return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        		  log.info(erDAE.getMessage());
        	  }catch(DataAccessException eDAE){
        		  log.info(eDAE.getMessage());	    	
        	  } catch (FileNotFoundException ex) {
        		  // TODO Auto-generated catch block
        		  ex.printStackTrace();
        	  } catch (IOException ex) {
				// TODO Auto-generated catch block
				ex.printStackTrace();
			  }	
      		//System.out.println("returned attach_id = "+attach_id);
        	if(attach_id!=0){
        	  String filename_unique=nowTrimmed().concat(img.getFilename());
        	  String insert_attach=
        		  "INSERT INTO "+ 
        		  "  ATL2_ATTACHMENTS (LOGBOOK, MESS_ID, ATTACH_ID, FILENAME, \"SIZE\" ) "+
        		  "VALUES (:LOGBOOK, :MESS_ID, :ATTACH_ID, :FILENAME, :SIZE ) ";
           	  try {
         	     int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
         	  		.addValue("LOGBOOK",logbookid)
         	  		.addValue("MESS_ID",id)
         	  		.addValue("ATTACH_ID",attach_id)
         	  		.addValue("FILENAME",filename_unique)
         	  		.addValue("SIZE", img.getSize()));
               
                   return_value=true;
         	  }catch(EmptyResultDataAccessException erDAE){
         	    	log.error(erDAE.getMessage());
         	  }catch(DataAccessException eDAE){
         	    	log.error(eDAE.getMessage());	    	
         	  }
        	}  
          }
          }}  

	  return return_value;	  

  }
  
   @Override
    public boolean replyToEntry(int logbookid,long replyID,long newid, Entry e) {
	  boolean return_value=false;
	  Atl2Metadata at = new Atl2Metadata();
	  at.setDateTime(now());
	  log.info("actual id="+newid+" in reply to id "+replyID);
	  //System.out.println("attach_id ? "+attach_id);
	  
	  String reply_metadata =
          "INSERT INTO "+
           	    "  ATL2_METADATA ( LOGBOOK, MESS_ID, DATE_TIME, HAS_REPLIES, REPLY_TO, THREAD_HEAD, HAS_ATTACHMENTS, ENCODING ) "+
            	"SELECT :LOGBOOK, :NEW_MESS_ID, :DATE_TIME, 0, :REPLY_TO, THREAD_HEAD, :HAS_ATTACHMENTS, 3 "+
           	    "FROM   ATL2_METADATA "+
           	    "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID ";
           	    try {
    	     int count = namedParameterJdbcTemplateMsg.update(reply_metadata, new MapSqlParameterSource()
    	     	.addValue("LOGBOOK",logbookid)
    	     	.addValue("NEW_MESS_ID",newid)
    	     	.addValue("DATE_TIME",at.getDateTime(),Types.TIMESTAMP)
     	     	.addValue("REPLY_TO",replyID)
     	     	.addValue("HAS_ATTACHMENTS",(e.getHasAttachments()) ? 1 : 0)
    	        //.addValue("BODY",e.getBody(),Types.CLOB)
 	     		//get the thread_head value from the replyID row
 	     		//and insert it in newid row 
 	     		.addValue("MESS_ID",replyID));
         
             return_value=true;
    	  }catch(EmptyResultDataAccessException erDAE){
    	    	log.error(erDAE.getMessage());//throw erDAE;
    	  }catch(DataAccessException eDAE){
    	    	log.error(eDAE.getMessage());//throw eDAE;
    	  }	  

	  String update_metadata =
		  "UPDATE   ATL2_METADATA "+
		  "SET HAS_REPLIES = :HAS_REPLIES "+
		  "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",replyID)
		  .addValue("HAS_REPLIES",1));

		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());//throw erDAE;
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());//throw eDAE;
	  }	  
	  String update_metadata_body =
		  "UPDATE   ATL2_METADATA "+
		  "SET BODY = :BODY "+
		  "WHERE LOGBOOK = :LOGBOOK AND MESS_ID = :MESS_ID ";
	  try {
		  int count = namedParameterJdbcTemplateMsg.update(update_metadata_body, new MapSqlParameterSource()
		  .addValue("LOGBOOK",logbookid)
		  .addValue("MESS_ID",newid)
		  .addValue("BODY",e.getBody(),Types.CLOB));

		  return_value=true;
	  }catch(EmptyResultDataAccessException erDAE){
		  log.error(erDAE.getMessage());
	  }catch(DataAccessException eDAE){
		  log.error(eDAE.getMessage());
	  }	  
	  String reply_mandat_attributes_author =
		  "INSERT "+
			  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
			  //"VALUES(:LOGBOOK, :MESS_ID, 7, "+0+", '"+StringEscapeUtils.escapeSql(e.getAuthor())+"') ";
              "VALUES(:LOGBOOK, :MESS_ID, 7, "+0+", '"+StringUtils.replace(e.getAuthor(), "'", "''") +"') ";

		  try {
			  int count = namedParameterJdbcTemplateMsg.update(reply_mandat_attributes_author, new MapSqlParameterSource()
			  .addValue("LOGBOOK",logbookid)
			  .addValue("MESS_ID",newid));

			  return_value=true;
		  }catch(EmptyResultDataAccessException erDAE){
			  log.error(erDAE.getMessage());
		  }catch(DataAccessException eDAE){
			  log.error(eDAE.getMessage());	    	
		  }	 

	  String reply_mandat_attributes =
		  "INSERT FIRST "+
			 
			  "WHEN attr_id=5 THEN "	+
			  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
			  "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+e.getUsername()+"') "+

			  "WHEN attr_id=6 THEN "	+
			  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
			  "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+e.getHost_ip()+"') "+

			  "WHEN attr_id=23 THEN "	+
			  "INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
			  //"VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+StringEscapeUtils.escapeSql(e.getSubject())+"') "+
              "VALUES(:LOGBOOK, :MESS_ID, attr_id, "+0+", '"+StringUtils.replace(e.getSubject(), "'", "''")+"') "+

			  "SELECT ATL2_STRING2ID_ATTR_NAME.ID  attr_id "+
			  "FROM   ATL2_STRING2ID_ATTR_NAME ATL2_STRING2ID_ATTR_NAME "+
			  "WHERE ATL2_STRING2ID_ATTR_NAME.STR = 'USER' "+
			  "OR ATL2_STRING2ID_ATTR_NAME.STR = 'REM_IP' "+
			  "OR ATL2_STRING2ID_ATTR_NAME.STR = 'SUBJECT' ";
		  try {
			  int count = namedParameterJdbcTemplateMsg.update(reply_mandat_attributes, new MapSqlParameterSource()
			  .addValue("LOGBOOK",logbookid)
			  .addValue("MESS_ID",newid));

			  return_value=true;
		  }catch(EmptyResultDataAccessException erDAE){
			  log.error(erDAE.getMessage());
		  }catch(DataAccessException eDAE){
			  log.error(eDAE.getMessage());	    	
		  }	 

		  String reply_mt =
			  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
			  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
			  "FROM   ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT "+
			  "WHERE (ATL2_STRING2ID_ATTR_NAME.STR='MESSAGE TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+e.getMessageType()+"') "+ 
			  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'STATUS' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+e.getStatus()+"') "+
			  //TO DO add valid member to Entry class
			  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'VALID' AND ATL2_STRING2ID_ATTR_OPT.STR= 'valid') "+
		  	  "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'AGENT_TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= 'web') ";
		  
	       	  try {
	    	     int count = namedParameterJdbcTemplateMsg.update(reply_mt, new MapSqlParameterSource()
	    	  		.addValue("LOGBOOK",logbookid)
	    	  		.addValue("MESS_ID",newid));
	          
	             return_value=true;
	    	  }catch(EmptyResultDataAccessException erDAE){
	    	    	log.error(erDAE.getMessage());
	    	  }catch(DataAccessException eDAE){
	    	    	log.error(eDAE.getMessage());	    	
	    	  }	  
	      //need to change the status of the whole thread
	      //attrib argument set to null as we are not interested in full entry info, jsut need the id's
    	  List<Entry> thread_list=getThreadID(logbookid,e.getThreadHead(),null);
    	  for(Iterator it= (thread_list).iterator();it.hasNext();) {
					Entry thread_entry=(Entry)it.next();
					String update_status =
						"UPDATE   ATL2_ATTRIBUTES "+
						"SET ATTR_OPT=(SELECT ATL2_STRING2ID_ATTR_OPT.ID "+
						"FROM   ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT "+
						"WHERE ATL2_STRING2ID_ATTR_NAME.STR = 'STATUS' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+e.getStatus()+"') "+
						"WHERE LOGBOOK=:LOGBOOK AND MESS_ID=:MESS_ID AND ATTR_NAME=12 ";
						 
					  try {
						  int count = namedParameterJdbcTemplateMsg.update(update_status, new MapSqlParameterSource()
						  .addValue("LOGBOOK",logbookid)
						  .addValue("MESS_ID",thread_entry.getId()));

						  return_value=true;
					  }catch(EmptyResultDataAccessException erDAE){
						  log.error(erDAE.getMessage());//throw erDAE;
					  }catch(DataAccessException eDAE){
						  log.error(eDAE.getMessage());//throw eDAE;
					  }	  
					
    	  }			
	  	  String sa=e.getSystemAffected();
	  	  String[] eachSA = sa.split (",");
	  	  for (int i=0; i < eachSA.length; i++){
	    	eachSA[i]=eachSA[i].trim();
	        //eachSA[i]=eachSA[i].substring(1, eachSA[i].length()-1);
	  		log.info("SA reply "+eachSA[i]);        	    

        	String reply_sa =
    		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
    		  "SELECT :LOGBOOK, :MESS_ID, 14, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
    		  "FROM   ATL2_STRING2ID_ATTR_OPT "+
    		  "WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR ";
    	      
           	  try {
        	     int count = namedParameterJdbcTemplateMsg.update(reply_sa, new MapSqlParameterSource()
        	  		.addValue("LOGBOOK",logbookid)
        	  		.addValue("MESS_ID",newid)
        	  		.addValue("ATTR_OPT_STR",eachSA[i]));
              
                 return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        	    	log.error(erDAE.getMessage());
        	  }catch(DataAccessException eDAE){
        	    	log.error(eDAE.getMessage());	    	
        	  }	
          }
    	  for (Iterator<String> i=e.getOptattrlist().iterator();i.hasNext();){
    		  String optnameval=(String)i.next();
    		  //System.out.println("each opt in collection "+optnameval);
      		  String[] optsplit=optnameval.split("=");
			  log.info(optsplit[0].toUpperCase()+" and the value "+optsplit[1]);
      		
        	  /*String insert_optattr =
    		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
    		  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
    		  "FROM   ATL2_STRING2ID_ATTR_OPT,  ATL2_STRING2ID_ATTR_NAME "+
    		  "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:ATTR_NAME_STR AND ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR ";
				*/
       	  
        	  String insert_optattr =
    		  "INSERT INTO   ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
    		  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, "+
		      "decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR),0,0, ATL2_STRING2ID_ATTR_OPT.ID), "+ 
		      "decode((SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR),0,:ATTR_OPT_STR,NULL) "+
		      "FROM   ATL2_STRING2ID_ATTR_OPT,  ATL2_STRING2ID_ATTR_NAME "+
		      "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:ATTR_NAME_STR " +
		      "AND (ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR OR NOT EXISTS(SELECT * from ATL2_STRING2ID_ATTR_OPT where ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR)) "+
		      "AND ROWNUM=1 ";
        	  
        	  
        	  
           	  try {
        	     int count = namedParameterJdbcTemplateMsg.update(insert_optattr, new MapSqlParameterSource()
        	  		.addValue("LOGBOOK",logbookid)
        	  		.addValue("MESS_ID",newid)
        	  		.addValue("ATTR_NAME_STR",optsplit[0].toUpperCase())
        	  		.addValue("ATTR_OPT_STR",optsplit[1]));
              
                 return_value=true;
        	  }catch(EmptyResultDataAccessException erDAE){
        	    	log.error(erDAE.getMessage());
        	  }catch(DataAccessException eDAE){
        	    	log.error(eDAE.getMessage());
        	  }  	
          }

          if(e.getImagelist().isEmpty()==false){
              for (Iterator<Image> i=e.getImagelist().iterator();i.hasNext();){
              Image img=(Image)i.next();
              //System.out.println(img.getFilename());
              if(img.getFilename()!=""){  
            	  try {
            		  //attach_id=storeImage(ne.getAttachment_path());
            		  attach_id=storeImage(img);
            		  return_value=true;
            	  }catch(EmptyResultDataAccessException erDAE){
            		  log.info(erDAE.getMessage());
            	  }catch(DataAccessException eDAE){
            		  log.info(eDAE.getMessage());	    	
            	  } catch (FileNotFoundException ex) {
            		  // TODO Auto-generated catch block
            		  ex.printStackTrace();
            	  } catch (IOException ex) {
    				// TODO Auto-generated catch block
    				ex.printStackTrace();
    			  }	
          		//System.out.println("returned attach_id = "+attach_id);
            	if(attach_id!=0){
            	  String filename_unique=nowTrimmed().concat(img.getFilename());
            	  String insert_attach=
            		  "INSERT INTO "+ 
            		  "  ATL2_ATTACHMENTS (LOGBOOK, MESS_ID, ATTACH_ID, FILENAME, \"SIZE\" ) "+
            		  "VALUES (:LOGBOOK, :MESS_ID, :ATTACH_ID, :FILENAME, :SIZE ) ";
               	  try {
             	     int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
             	  		.addValue("LOGBOOK",logbookid)
             	  		.addValue("MESS_ID",newid)
             	  		.addValue("ATTACH_ID",attach_id)
             	  		.addValue("FILENAME",filename_unique)
             	  		.addValue("SIZE", img.getSize()));
                   
                      return_value=true;
             	  }catch(EmptyResultDataAccessException erDAE){
             	    	log.error(erDAE.getMessage());
             	  }catch(DataAccessException eDAE){
             	    	log.error(eDAE.getMessage());	    	
             	  }
            	}  
              }
              }}  
	  
	  return return_value;	  

  }

    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
	public  static String now() {
	    Calendar cal = Calendar.getInstance();
	    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
	    return sdf.format(cal.getTime());
	  }
	public static final String DATE_FORMAT_Trim = "yyMMdd_HHmmss_";
	public  static String nowTrimmed() {
	    Calendar cal = Calendar.getInstance();
	    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_Trim);
	    return sdf.format(cal.getTime());
	  }

    public String decodeEntryBody(int logbookid,long id, String input) {
        String output="";
        //this is a new formatted message created by ELisA version 0.6.0
        if(checkEncoding(logbookid,id)==3){
            output=utils.markdown2html(input);
            log.debug("markdown2html body:\n"+output);
        }
        //this is an ATLOG message; check for ELCode tags
        //else if (input.matches("\\[quote=\".*\"\\]|\\[b\\]|\\[h1\\]|\\[list\\]")){
        else if (input.contains("[quote=")){
            output=utils.elcode2html(input);
            output=output.replaceAll("\n", "<br/>");
            log.debug("elcode2html body:\n"+output);
        }
        //else this is a message created by ELisA prior version 0.6.0
        //don't do anything to the text.
        else {
            output=input.replaceAll("\n", "<br/>");
            log.debug("older ELisA entry body:\n"+output);
        }
        return output;
    }

	public long retrieveNextIdAvailable(long logbookid) {
		//log.info("Getting next message_id for logbook: " + logbookid);

		//need to block the Oracle table when getting the last id.
		String nextIDAvailable =
				"SELECT NEXT_ID " +
						"  FROM  ATL2_MID_SEQUENCE ATL2_MID_SEQUENCE " +
						"WHERE " +
						"  ATL2_MID_SEQUENCE.LOGBOOK = :LOGBOOK ";
		SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		try{
			idavailable = (long)namedParameterJdbcTemplateMsg.queryForObject(nextIDAvailable,namedParameters, Long.class);
			log.info("From the query next id available="+idavailable);

			long updatedID=saveNextId(logbookid,idavailable);

			return idavailable;
		}catch(EmptyResultDataAccessException erDAE){
			log.error(erDAE.getMessage());
			throw erDAE;
		}catch(DataAccessException eDAE){
			log.error(eDAE.getMessage());
			throw eDAE;
		}catch (RuntimeException re) {
			log.error("retrieve next ID available failed", re);
			throw re;
		}
	}

	public long saveNextId(long logbookid, long nextid) {
		log.info("Updating Atl2MidSequence with ID: " + (nextid+1));

		String sql_update =
				"UPDATE "+
						" ATL2_MID_SEQUENCE SET NEXT_ID = ? "+
						"WHERE LOGBOOK = ?";
		//SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
		try {
			int count = jdbcTemplateMsg.update(sql_update,(nextid+1), logbookid);
			log.info("Rows affected: " + count);
			//idavailable=nextid;
			//return idavailable;
			return count;
		}catch(EmptyResultDataAccessException erDAE){
			log.info(erDAE.getMessage());
			throw erDAE;
		}catch(DataAccessException eDAE){
			log.info(eDAE.getMessage());
			throw eDAE;
		}
	}
}


