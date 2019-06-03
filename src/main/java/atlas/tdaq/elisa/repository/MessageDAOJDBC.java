package atlas.tdaq.elisa.repository;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

import atlas.tdaq.elisa.service.Utils;
import net.sf.jmimemagic.Magic;
import net.sf.jmimemagic.MagicException;
import net.sf.jmimemagic.MagicMatchNotFoundException;
import net.sf.jmimemagic.MagicParseException;
import org.apache.commons.io.IOUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.LobRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.support.AbstractLobCreatingPreparedStatementCallback;
import org.springframework.jdbc.core.support.AbstractLobStreamingResultSetExtractor;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobCreator;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import atlas.tdaq.elisa.model.*;
import org.springframework.util.FileCopyUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;


import atlas.tdaq.elisa.model.Atl2Metadata;
import atlas.tdaq.elisa.model.Image;
import atlas.tdaq.elisa.model.Entry;
import atlas.tdaq.elisa.model.NewEntry;
import java.util.List;

@Repository
public class MessageDAOJDBC implements MessageDAO, ImageDatabase {

    private static final Log log = LogFactory.getLog(MessageDAOJDBC.class.getName());

    @Autowired
    private ConfigDAO configDAO; //used for optional attributes retrieval

    @Autowired
	private JdbcTemplate jdbcTemplateMsg;

	@Autowired
	private NamedParameterJdbcTemplate namedParameterJdbcTemplateMsg;

	@Autowired
    private Utils utils;

	private static List<String> priv_extra_cols=new ArrayList<String>();
	private static long priv_logbookID;
	private long idavailable;
    private static final int DEFAULT_NUMBER_MESSAGES = 100;
    private static final String DEFAULT_LOGBOOK_NAME="ATLAS";
    private static final int DEFAULT_LOGBOOK_ID=70;
    private static final String DATE_FORMAT_Trim = "yyMMdd_HHmmss_";
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";


    /**
     * Return the message information for the specified ID.
     * 
     * @param Long ID 
     * @return the message
     */
    
    @Cacheable("messages")
    @Override
    public Message getMessage(int logbookID, Long ID) throws DataAccessException {
        log.debug("Retrieving from logbook "+logbookID+" the message ID= "+ID);
        
        String sql = "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, " +
                "ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
                "MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, ATTRIBUTES.USERN, MESSAGE.BODY "+
                "FROM "+ 
                "(SELECT ATL2_METADATA.MESS_ID," +
                "ATL2_METADATA.DATE_TIME," +
                "ATL2_METADATA.THREAD_HEAD,"+ 
                "ATL2_METADATA.HAS_REPLIES,"+ 
                "ATL2_METADATA.REPLY_TO,"+ 
                "ATL2_METADATA.HAS_ATTACHMENTS,"+ 
                "ATL2_METADATA.BODY "+
                "FROM   ATL2_METADATA ATL2_METADATA "+
                "WHERE  ATL2_METADATA.LOGBOOK = :logbook "+ 
                " AND ATL2_METADATA.MESS_ID = :message_id "+
                "ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
                "INNER JOIN "+
                "(SELECT M.MESS_ID,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERN,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS,"+
                "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , \';\')"+ 
                "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED,"+ 
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE "+
                " FROM "+
                "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
                " FROM ATL2_METADATA ATL2_METADATA "+
                " WHERE ATL2_METADATA.LOGBOOK = :logbook "+
                " AND ATL2_METADATA.MESS_ID = :message_id "+
                "ORDER by ATL2_METADATA.MESS_ID DESC) m,"+ 
                "ATL2_ATTRIBUTES, "+
                "ATL2_STRING2ID_ATTR_OPT "+
                "WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
                "AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+ 
                "AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+ 
                "GROUP BY M.MESS_ID "+
                "ORDER by M.MESS_ID DESC) ATTRIBUTES "+
                "ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID";  

        Message m = namedParameterJdbcTemplateMsg.queryForObject(sql,
                new MapSqlParameterSource().addValue("message_id", ID).addValue("logbook", logbookID),
                new MessageMapper());
        m.setLogbook(logbookID);
        
        
        /******* TODO
         * Do this also when getting message list
         * Or we may decide to do that with an option like ?show_metadata=true...
         *********/
        
        //Get Attachments information
        List<Attachment> attachments = getAttachmentsMetadata(logbookID, ID);
        if(!attachments.isEmpty())
            m.setAttachmentList(new AttachmentList(attachments));
        
        //Get optional attributes
        List<Option> options =  getOptions(m);
        if(options!=null&&!options.isEmpty()) {
            m.setOptionalAttributes(options);
        }
        //log.debug("Message with ID "+ID +"from logbook "+m.getLogbook()+" successfully retrieved from DB with "+(options==null?"0":options.size())+" optional paramters.");
        return  m;


    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public Message createMessage(Message m) {

        log.trace("Creating new message with subject " + m.getSubject());
        //log.debug("logbookid="+m.getLogbook());
        //Get the next message ID, and atomically increment it
        //TODO be atomic!
        long nextID = (int)jdbcTemplateMsg.queryForObject("SELECT NEXT_ID FROM ATL2_MID_SEQUENCE WHERE LOGBOOK= "+m.getLogbook()+" ",Integer.class);
        try {
        	int count = jdbcTemplateMsg.update("UPDATE ATL2_MID_SEQUENCE SET NEXT_ID=NEXT_ID + 1 WHERE LOGBOOK= "+m.getLogbook()+" ");
        	if(count==0){
            	log.error("Can not set the next message id.");
            	throw new RuntimeException("ERROR: can not set the next message id.");        		
        	}
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());
        	throw new RuntimeException(eDAE.getMessage());        		
        }   
        
        log.trace("Next message ID :"+nextID);

        
        if(m.getThreadHead()==0L)
            m.setThreadHead(nextID);


        String insert_metadata =
                "INSERT INTO "+
                        "ATL2_METADATA ( LOGBOOK, MESS_ID, DATE_TIME, HAS_REPLIES, REPLY_TO, THREAD_HEAD, HAS_ATTACHMENTS, ENCODING, BODY )"+
                        "VALUES (:logbook,"+nextID+",:date,:hasReplies, :replyTo, :threadHead, :hasAttachments, :encoding, :body)";

        //This extract the paramter from the Message bean using
        //standard getter.  Be careful on JavaBean name convention
        //getLogbook() -> logbook
        SqlParameterSource namedParameters = new BeanPropertySqlParameterSource(m); 

        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_metadata, namedParameters);
        	if(count==0){
            	log.error("Can not update metadata table.");
            	throw new RuntimeException("ERROR: can not update metadata table.");        		
        	}
        //this method does not throw EmptyResultDataAccessException, only DataAccessException
        //}catch(EmptyResultDataAccessException erDAE){
        //    log.error(erDAE.getMessage());   //throw erDAE;
        }catch(DataAccessException eDAE){
            log.info(eDAE.getMessage());
        	throw new RuntimeException(eDAE.getMessage());        		
        }   
        
        //log.trace("Author: "+ StringEscapeUtils.escapeSql(m.getAuthor()));
        log.trace("Author: "+ StringUtils.replace(m.getAuthor(),"'","''") +"') ");

        String insert_mandat_attributes =
                "INSERT FIRST "+
                        "WHEN attr_id=7 THEN "+
                        "INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "VALUES(:LOGBOOK, :MESS_ID, attr_id, 0, '"+StringUtils.replace(m.getAuthor(),"'","''") +"') "+

                        "WHEN attr_id=5 THEN "    +
                        "INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "VALUES(:LOGBOOK, :MESS_ID, attr_id, 0, '"+m.getUsername()+"') "+

                        "WHEN attr_id=6 THEN "    +
                        "INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "VALUES(:LOGBOOK, :MESS_ID, attr_id, 0, '"+m.getHost_ip()+"') "+

                        "WHEN attr_id=23 THEN "   +
                        "INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "VALUES(:LOGBOOK, :MESS_ID, attr_id, 0, '"+StringUtils.replace(m.getSubject(),"'","''")+"')" +
                        
                        "SELECT ATL2_STRING2ID_ATTR_NAME.ID  attr_id "+
                        "FROM ATL2_STRING2ID_ATTR_NAME ATL2_STRING2ID_ATTR_NAME "+
                        "WHERE ATL2_STRING2ID_ATTR_NAME.STR = 'USER' "+
                        "OR ATL2_STRING2ID_ATTR_NAME.STR = 'REM_IP' "+
                        "OR ATL2_STRING2ID_ATTR_NAME.STR = 'SUBJECT' " +
                        "OR ATL2_STRING2ID_ATTR_NAME.STR = 'AUTHOR'";

        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_mandat_attributes, new MapSqlParameterSource()
            .addValue("LOGBOOK",m.getLogbook())
            .addValue("MESS_ID",nextID));
        	if(count!=4){
            	log.error("Can not insert Author or Username or hostip or Subject.");
            	throw new RuntimeException("ERROR: can not insert Author or Username or hostip or Subject.");        		
        	}
       //this method does not throw EmptyResultDataAccessException, only DataAccessException
        //}catch(EmptyResultDataAccessException erDAE){
        //    log.error(erDAE.getMessage());//throw erDAE;
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());       
        	throw new RuntimeException(eDAE.getMessage());        		
        }     

        String insert_mt =
                "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
                        "FROM ATL2_STRING2ID_ATTR_NAME, ATL2_STRING2ID_ATTR_OPT "+
                        "WHERE (ATL2_STRING2ID_ATTR_NAME.STR='MESSAGE TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+m.getMessageType()+"') "+ 
                        "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'STATUS' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+m.getStatus()+"') "+
                        "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'VALID' AND ATL2_STRING2ID_ATTR_OPT.STR= '"+m.getValid()+"') "+
                        "OR (ATL2_STRING2ID_ATTR_NAME.STR = 'AGENT_TYPE' AND ATL2_STRING2ID_ATTR_OPT.STR= 'api') ";

        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_mt, new MapSqlParameterSource()
            .addValue("LOGBOOK",m.getLogbook())
            .addValue("MESS_ID",nextID));
            //validation for Status is done at InputMessage.
        	if(count!=4){
            	log.error("Can not insert Message Type  or Status or Validity or Agent_type.");
            	throw new RuntimeException("ERROR: can not insert Message Type  or Status or Validity or Agent_type.");        		
        	}
           
        //this method does not throw EmptyResultDataAccessException, only DataAccessException
        //}catch(EmptyResultDataAccessException erDAE){
        //    log.error(erDAE.getMessage());  //throw erDAE;
        }catch(DataAccessException eDAE){
           log.error(eDAE.getMessage());  
           throw new RuntimeException(eDAE.getMessage());
        } 


//        /***********************************
//         * Conditional insert of the System affected type if not existing, just for the test database, to be removed in production
//         */
//
//        //Check if the System Affected string exists
//        long id = namedParameterJdbcTemplateMsg.queryForLong("SELECT COUNT(*) FROM ATL2_STRING2ID_ATTR_OPT WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR",
//                new MapSqlParameterSource().addValue("ATTR_OPT_STR",m.getSystemAffectedAsString()));
//
//        if (id<=0) {
//            //Get last ID
//            long lastID = namedParameterJdbcTemplateMsg.queryForLong("SELECT * FROM ( SELECT ID FROM ATL2_STRING2ID_ATTR_OPT ORDER BY ID DESC) WHERE ROWNUM<=1",
//                    new MapSqlParameterSource().addValue("ATTR_OPT_STR",m.getSystemAffectedAsString()));
//            String insert_sa_type =
//                    "INSERT "+
//                            "INTO ATL2_STRING2ID_ATTR_OPT ( STR, ID) "+
//                            "VALUES(:ATTR_OPT_STR, :ID)";
//            int count = namedParameterJdbcTemplateMsg.update(insert_sa_type, new MapSqlParameterSource()
//            .addValue("ATTR_OPT_STR",m.getSystemAffectedAsString())
//            .addValue("ID",lastID+1));
//
//        }
//        /*********************************/

        for(String sa:m.getSystemAffected().getList()) {
            log.info("System affected to insert: "+sa);
        	String insert_sa =
                "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                        "SELECT :LOGBOOK, :MESS_ID, 14, ATL2_STRING2ID_ATTR_OPT.ID, NULL "+
                        "FROM ATL2_STRING2ID_ATTR_OPT "+
                        "WHERE ATL2_STRING2ID_ATTR_OPT.STR=:ATTR_OPT_STR ";
        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_sa, new MapSqlParameterSource()
            .addValue("LOGBOOK",m.getLogbook())
            .addValue("MESS_ID",nextID)
            .addValue("ATTR_OPT_STR",sa));
            if (count==0 ) {
            	log.error("no SA inserted, invalid value: "+sa);
            	throw new RuntimeException("ERROR: System_Affected invalid: "+sa);
            }
        //this method does not throw EmptyResultDataAccessException, only DataAccessException
        //}catch(EmptyResultDataAccessException erDAE){
        //    log.error(erDAE.getMessage());  //throw erDAE;
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());  
            throw new RuntimeException(eDAE.getMessage());
        } 
           
        }
         
        /****** Insert Optional attributes **********/
        log.trace("Insertion additional options");
        if(m.getOptionalAttributes()!=null)
            for(Option o: m.getOptionalAttributes().getList()) {
                
                log.trace("Insertion additional options");

                String sql ="";
                MapSqlParameterSource map = new MapSqlParameterSource();

                // If option is a free text
                if(o.getOptionMetadata().getType().equals("FREETEXT")) {

                    //Get option ID
                    sql = "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                            "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , 0 , :TEXT "+
                            "FROM ATL2_STRING2ID_ATTR_NAME "+
                            "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME ";
                    map.addValue("LOGBOOK", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPT_NAME", o.getName().toUpperCase()).addValue("TEXT", o.getValue());

                } else {
                    //or option is a predefined value
                    sql = "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                            "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , ATL2_STRING2ID_ATTR_OPT.ID  , NULL "+
                            "FROM ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT "+
                            "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME AND ATL2_STRING2ID_ATTR_OPT.STR = :OPT_VALUE";
                    
                    log.trace("Data for option insertion: Message ID: "+nextID+", OPT_NAME: "+o.getName().toUpperCase()+", OPT_VALUE: "+o.getValue());
                    map.addValue("LOGBOOK", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPT_NAME", o.getName().toUpperCase()).addValue("OPT_VALUE", o.getValue());

                }    

                try {
                    int count = namedParameterJdbcTemplateMsg.update(sql, map);
                    if (count==0 ) {
                    	log.error("no Option inserted, invalid value: "+o.getValue());
                    	throw new RuntimeException("ERROR: Option invalid: "+o.getValue());
                    }
                //this method does not throw EmptyResultDataAccessException, only DataAccessException
                //}catch(EmptyResultDataAccessException erDAE){
                //    log.error(erDAE.getMessage());//throw erDAE;
                }catch(DataAccessException eDAE){
                    log.error(eDAE.getMessage());         
                    throw new RuntimeException(eDAE.getMessage());
               } 
                
                //Insert inner options
                
                if(o.getOptions()!=null)
                    for(Option inneropt: o.getOptions().getList()) {
                        
                        log.trace("Insertion additional inner options for "+o.getName());

                        String innersql ="";
                        MapSqlParameterSource innermap = new MapSqlParameterSource();

                        // If option is a free text
                        if(inneropt.getOptionMetadata().getType().equals("FREETEXT")) {

                            //Get option ID
                            innersql = "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                                    "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , 0 , :TEXT "+
                                    "FROM ATL2_STRING2ID_ATTR_NAME "+
                                    "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME ";
                            innermap.addValue("LOGBOOK", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPT_NAME", inneropt.getName().toUpperCase()).addValue("TEXT", inneropt.getValue());

                        } else {
                            //or option is a predefined value
                            innersql = "INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )"+
                                    "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , ATL2_STRING2ID_ATTR_OPT.ID  , NULL "+
                                    "FROM ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT "+
                                    "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME AND ATL2_STRING2ID_ATTR_OPT.STR = :OPT_VALUE";
                            
                            log.trace("Data for option insertion: Message ID: "+nextID+", OPT_NAME: "+inneropt.getName().toUpperCase()+", OPT_VALUE: "+inneropt.getValue());
                            innermap.addValue("LOGBOOK", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPT_NAME",inneropt.getName().toUpperCase()).addValue("OPT_VALUE", inneropt.getValue());

                        }    

                        try {
                            int count = namedParameterJdbcTemplateMsg.update(innersql, innermap);
                            if (count==0 ) {
                            	log.error("no Inner Option inserted, invalid value: "+inneropt.getValue());
                            	throw new RuntimeException("ERROR: Inner Option invalid: "+inneropt.getValue());
                            }
                        //this method does not throw EmptyResultDataAccessException, only DataAccessException
                        //}catch(EmptyResultDataAccessException erDAE){
                        //    log.error(erDAE.getMessage());//throw erDAE;
                        }catch(DataAccessException eDAE){
                            log.error(eDAE.getMessage());         
                            throw new RuntimeException(eDAE.getMessage());
                       } 
                        
                    }

            }

        return this.getMessage(m.getLogbook(),nextID);

    }

    @Override
    public List<Message> findByQuery(QueryParams qp) {
        if(qp.hasFilterCriteria()){
            log.info("With filtering");
        	return this.getMessagesWithFiltering(qp);
        }    
        else {
        	log.info("No filtering");
            return this.getMessagesNoFiltering(qp.getNumberOfMessagesToReturn(), qp.getPage(), qp.getNumberOfMonthsToQuery(),qp.getLogbookID());
        }    
    }



    /**
     * Get the last n messages ordered by decreasing time.
     * Please note that the query has a 1 month hard limit built-in.
     * @param numberOfMessages the number of messages to be retrieved
     * @return the list of messages
     */
    private  List<Message> getMessagesNoFiltering(Integer numberOfMessages, Integer page, Integer timeinterval, Integer logbookID){

        log.info("Retrieving messages with no filtering query...");
         
        //At this stage numberOfMessage may be null
        if(numberOfMessages==null)
            numberOfMessages=DEFAULT_NUMBER_MESSAGES;

        if(logbookID==null)
        	logbookID=DEFAULT_LOGBOOK_ID;
        	
        String sql = "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, " +
                "ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
                "MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, ATTRIBUTES.USERN," +
                " MESSAGE.BODYCLOB "+
                "FROM "+ 
                "(SELECT * FROM "+
                "(SELECT  ATL2_METADATA.MESS_ID," +
                "ATL2_METADATA.DATE_TIME," +
                "ATL2_METADATA.THREAD_HEAD,"+ 
                "ATL2_METADATA.HAS_REPLIES,"+ 
                "ATL2_METADATA.REPLY_TO,"+ 
                "ATL2_METADATA.HAS_ATTACHMENTS,"+ 
                "ATL2_METADATA.BODY AS BODYCLOB "+
                "FROM   ATL2_METADATA ATL2_METADATA "+
                "WHERE  ATL2_METADATA.LOGBOOK = " + logbookID +
                (timeinterval!=null?" AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+timeinterval+" ) ":" ")+
                (page!=null&&page>1?" AND ATL2_METADATA.MESS_ID <= :last_id ":" ")+
                "ORDER by ATL2_METADATA.MESS_ID DESC)"+  
                "WHERE ROWNUM <=:num_of_rows ) MESSAGE "+
                "INNER JOIN "+
                "(SELECT M.MESS_ID,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERN,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS,"+
                "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , \';\') "+ 
                "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED,"+ 
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE "+
                " FROM "+
                "(SELECT * FROM "+ 
                "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
                " FROM ATL2_METADATA ATL2_METADATA "+
                " WHERE ATL2_METADATA.LOGBOOK = " + logbookID +
                (timeinterval!=null?" AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+timeinterval+" ) ":" ")+
                (page!=null&&page>1?" AND ATL2_METADATA.MESS_ID <= :last_id ":" ")+
                "ORDER by ATL2_METADATA.MESS_ID DESC) "+ 
                "WHERE ROWNUM <=:num_of_rows) m,"+ 
                "ATL2_ATTRIBUTES, "+
                "ATL2_STRING2ID_ATTR_OPT "+
                "WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
                "AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+ 
                "AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+ 
                "GROUP BY M.MESS_ID "+
                "ORDER by M.MESS_ID DESC) ATTRIBUTES "+
                "ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID";

        log.info(sql);

        try {


            //Define parameters
            Map<String, Object> parameters = new HashMap<String, Object>();

            parameters.put("num_of_rows", numberOfMessages);

            //Compute first message ID for the desired page
            if(page!=null&&page>1) {

                //Note, this is the next ID, the last one is -1
                int lastMessageID = (int)namedParameterJdbcTemplateMsg.queryForObject("select next_id from ATL2_MID_SEQUENCE where LOGBOOK= "+logbookID,new HashMap<String, Object>(),Integer.class);
                lastMessageID=lastMessageID-1;

                //int lastMessageID= jdbcTemplate.queryForInt("select * from ( select MESS_ID from ATL2_METADATA  " +
                //        " where ATL2_METADATA.LOGBOOK = 70 ORDER BY MESS_ID DESC) where ROWNUM<=1" , new HashMap<String, Object>());
                parameters.put("last_id", lastMessageID - (page-1)*numberOfMessages);
            }

            long start=System.currentTimeMillis();
            List<Message> atls=namedParameterJdbcTemplateMsg.query(sql, parameters, new MessageMapper());
            
            
            /**
             * Setting attachments. How much it cost?
             */
            //for(Message m:atls) {
            //    //Get Attachments information
            //    List<Attachment> attachments = getAttachmentsMetadata(m.getID());
           //     if(!attachments.isEmpty())
            //        m.setAttachmentList(new AttachmentList(attachments));
           // }
            log.trace("Time elapsed to query DB and constructu objects: "+(System.currentTimeMillis()-start));
            return atls;

        }catch(EmptyResultDataAccessException erDAE){
            log.error(erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());           
            throw eDAE;
        }       

    }

    private List<Message> getMessagesWithFiltering(QueryParams qp)  {
    	Integer defaultNumberOfMonthsToQuery=null;
        log.info("Querying messages with Criteria");

        //At this stage numberOfMessage may be null
        Integer numberOfMessages = qp.getNumberOfMessagesToReturn();
        if(numberOfMessages==null)
            numberOfMessages=DEFAULT_NUMBER_MESSAGES;

        Integer logbookID = qp.getLogbookID();
        if(logbookID==null)
        	logbookID=DEFAULT_LOGBOOK_ID;

        //BUILD SQL FILTER STRING
        String criteria_query = "";
        List<String> criteria = new LinkedList<String>();
        if(qp.hasFilterCriteria()) {

            //GET LIST OF CRITERIA
            if(qp.getAuthor()!=null)
                criteria.add(" LOWER(ATTRIBUTES.AUTHOR) LIKE LOWER('%"+qp.getAuthor()+"%') ");
            if(qp.getUsername()!=null)
                criteria.add("ATTRIBUTES.USERN='"+qp.getUsername()+"'");
            if(qp.getSystemAffected()!=null)
                criteria.add("REGEXP_LIKE(ATTRIBUTES.SYSTEM_AFFECTED, '.*"+qp.getSystemAffected()+".*')");
            if(qp.getMessageType()!=null)
                criteria.add("MESSAGE_TYPE='"+qp.getMessageType()+"'");
            if(qp.getSubject()!=null)
                criteria.add(" LOWER(ATTRIBUTES.SUBJECT) LIKE LOWER('%"+qp.getSubject()+"%') ");
            if(qp.getText()!=null)
                criteria.add(" LOWER(MESSAGE.BODYCLOB) LIKE LOWER('%"+qp.getText()+"%') ");
            if(qp.getRunNumber()!=null)
            	criteria.add(" MESSAGE_TYPE='DQSummary' AND upper(ATTRIBUTES.RUNNUMBER) LIKE '%"+qp.getRunNumber()+"%'");
            
            //Please note the data interval is handled directly in the SQL query below
            //BUG fix for default months interval that is filled in anyway
            if(qp.getStartDate()!=null || qp.getEndDate()!=null) defaultNumberOfMonthsToQuery=null;
            else defaultNumberOfMonthsToQuery=qp.getNumberOfMonthsToQuery();
            	
            if(!criteria.isEmpty()) {

                //BUILD SQL CONCATENATION
                StringBuilder sb = new StringBuilder();
                sb.append(" WHERE ");
                for(int i=0; i< criteria.size(); i++){
                    sb.append(criteria.get(i));
                    if(!(i+1==criteria.size()))
                        sb.append(" AND ");
                }
                criteria_query = sb.toString();
            }

        }

        String sql = "SELECT MESSAGE.MESS_ID, MESSAGE.DATE_TIME, ATTRIBUTES.AUTHOR, ATTRIBUTES.SUBJECT, " +
                "ATTRIBUTES.SYSTEM_AFFECTED, ATTRIBUTES.MESSAGE_TYPE,MESSAGE.THREAD_HEAD, MESSAGE.HAS_REPLIES, "+
                "MESSAGE.REPLY_TO, MESSAGE.HAS_ATTACHMENTS, ATTRIBUTES.STATUS, ATTRIBUTES.USERN, " +
                " MESSAGE.BODYCLOB "+
                "FROM "+ 
                "(SELECT  ATL2_METADATA.MESS_ID," +
                "ATL2_METADATA.DATE_TIME," +
                "ATL2_METADATA.THREAD_HEAD,"+ 
                "ATL2_METADATA.HAS_REPLIES,"+ 
                "ATL2_METADATA.REPLY_TO,"+ 
                "ATL2_METADATA.HAS_ATTACHMENTS,"+ 
                "ATL2_METADATA.BODY AS BODYCLOB "+
                "FROM   ATL2_METADATA ATL2_METADATA "+
                "WHERE  ATL2_METADATA.LOGBOOK = "+logbookID +
                (defaultNumberOfMonthsToQuery!=null?" AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+defaultNumberOfMonthsToQuery+" ) ":"")+
                (qp.getStartDate()!=null?" AND  ATL2_METADATA.DATE_TIME >= '"+qp.getStartDate()+"' ":"")+
                (qp.getEndDate()!=null?" AND  ATL2_METADATA.DATE_TIME < '"+qp.getEndDate()+"' ":"")+
                //(qp.getLastID()!=null?" AND ATL2_METADATA.MESS_ID<"+qp.getLastID()+" ":"")+
                //(qp.getFirstID()!=null?" AND ATL2_METADATA.MESS_ID>"+qp.getFirstID()+" ":"")+

                "ORDER by ATL2_METADATA.MESS_ID DESC) MESSAGE "+
                "INNER JOIN "+
                "(SELECT M.MESS_ID,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 7, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS AUTHOR,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 5, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS USERN,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 23, ATL2_ATTRIBUTES.ATTR_VALUE, NULL ) ) AS SUBJECT,"+
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 12, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS STATUS,"+
                "LISTAGG(decode(ATL2_ATTRIBUTES.ATTR_NAME, 14, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) , \';\') "+ 
                "WITHIN GROUP (ORDER BY M.MESS_ID) AS SYSTEM_AFFECTED,"+ 
                "max( decode( ATL2_ATTRIBUTES.ATTR_NAME, 772, ATL2_STRING2ID_ATTR_OPT.STR, NULL ) ) AS MESSAGE_TYPE "+
                (qp.getRunNumber()!=null?", LISTAGG(decode(ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME_STR,'RUNNUMBER',ATL2_ATTRIBUTES_VERBOSE.ATTR_VALUE, NULL) , ', ') WITHIN GROUP (ORDER BY M.MESS_ID) AS RUNNUMBER ":"")+
                
                " FROM "+
                "(SELECT  ATL2_METADATA.MESS_ID, ATL2_METADATA.LOGBOOK "+
                " FROM ATL2_METADATA ATL2_METADATA "+
                " WHERE ATL2_METADATA.LOGBOOK = "+ logbookID +
                (defaultNumberOfMonthsToQuery!=null?" AND ATL2_METADATA.DATE_TIME > ADD_MONTHS(SYSDATE, -"+defaultNumberOfMonthsToQuery+" ) ":"")+
                (qp.getStartDate()!=null?" AND  ATL2_METADATA.DATE_TIME >= '"+qp.getStartDate()+"' ":"")+
                (qp.getEndDate()!=null?" AND  ATL2_METADATA.DATE_TIME < '"+qp.getEndDate()+"' ":"")+
                //(qp.getLastID()!=null?" AND ATL2_METADATA.MESS_ID<"+qp.getLastID()+" ":"")+
                //(qp.getFirstID()!=null?" AND ATL2_METADATA.MESS_ID>"+qp.getFirstID()+" ":"")+
                "ORDER by ATL2_METADATA.MESS_ID DESC)  m,"+ 
                "ATL2_ATTRIBUTES, "+
                "ATL2_STRING2ID_ATTR_OPT "+
                (qp.getRunNumber()!=null?", ATL2_ATTRIBUTES_VERBOSE ":"")+
                "WHERE ATL2_ATTRIBUTES.LOGBOOK = M.LOGBOOK "+
                "AND M.MESS_ID=ATL2_ATTRIBUTES.MESS_ID "+ 
                "AND ATL2_ATTRIBUTES.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID "+ 
                (qp.getRunNumber()!=null?" AND ATL2_ATTRIBUTES_VERBOSE.MESS_ID=ATL2_ATTRIBUTES.MESS_ID AND ATL2_ATTRIBUTES_VERBOSE.ATTR_NAME=ATL2_ATTRIBUTES.ATTR_NAME AND ATL2_ATTRIBUTES_VERBOSE.LOGBOOK=ATL2_ATTRIBUTES.LOGBOOK AND ATL2_ATTRIBUTES_VERBOSE.ATTR_OPT = ATL2_STRING2ID_ATTR_OPT.ID ":"")+
                "GROUP BY M.MESS_ID "+
                "ORDER by M.MESS_ID DESC) ATTRIBUTES "+
                "ON MESSAGE.MESS_ID = ATTRIBUTES.MESS_ID "+
                criteria_query +
                (criteria_query.equals("")?" WHERE ROWNUM <= :num_of_rows":" AND ROWNUM <= :num_of_rows");

        log.info(sql);

        try {


            //Define parameters
            Map<String, Object> parameters = new HashMap<String, Object>();
            parameters.put("num_of_rows", numberOfMessages);

            //Compute first message ID for the desired page
            //int firstIDPerPage = lastMessageID - (page==1?0:((page-1))*limit);
            //parameters.put("last_id", firstIDPerPage);
            //Page cannot be null
            //parameters.put("begin_pagination", page==1?0:((page-1)*numberOfMessages));
            //parameters.put("end_pagination", (page*numberOfMessages));
            //log.trace("begin " +parameters.get("begin_pagination")+ "end "+parameters.get("end_pagination"));


            long start=System.currentTimeMillis();
            List<Message> atls=namedParameterJdbcTemplateMsg.query(sql, parameters, new MessageMapper());
            log.trace("Time elapsed to query DB and build objects mapping: "+(System.currentTimeMillis()-start));
            return atls;

        }catch(EmptyResultDataAccessException erDAE){
            log.error(erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            log.error(eDAE.getMessage());           
            throw eDAE;
        }       


    }



    @Override
    public String updateMessageTextAndDate(int logbookid, Long messageID, String text) {

        java.util.Date date = new java.util.Date();
        long t = date.getTime();
        java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(t);
        //log.trace(sqlTimestamp);
      
        namedParameterJdbcTemplateMsg.update("UPDATE atl2_metadata SET body = BODY || :TEXT, DATE_TIME = :DATE_TIME where MESS_ID = :ID AND LOGBOOK=:LOGBOOKID",
                new MapSqlParameterSource().addValue("TEXT", text).addValue("ID", messageID).addValue("DATE_TIME",sqlTimestamp).addValue("LOGBOOKID",logbookid ));
        
        return getMessageBody(logbookid, messageID);
        
    }

    /*
     * From the spring doc:
     * http://static.springsource.org/spring/docs/3.0.x/spring-framework-reference/html/jdbc.html
     * 
     * (non-Javadoc)
     * @see elisa.rest.MessageDAO#addAttachment(java.lang.Long, java.io.InputStream, java.lang.String)
     */
    @Override
    public Attachment createAttachment(int logbookid, final Long messageID, 
            final InputStream blobIs,
            final long fileSize, 
             String originalFilename) {


        /**
         * Get last attachment ID (WHY NOT AUTO INCREMENT?)
         */

        //Please note, already incremented
        final Long attachmentID = (Long)jdbcTemplateMsg.queryForObject("SELECT MAX(ATTACH_ID)+1 FROM ATL2_BLOB",Long.class);
        //UPDATE TODO be atomic
        //jdbc.update("UPDATE ATL2_BLOB SET ATTACH_ID=ATTACH_ID + 1");
        
        final long blobid;

        /**
         * Create the new Blob entry in the ATLS_BLOB table
         */

        log.trace("Next blob id: "+attachmentID );
        final LobHandler lobHandler = new DefaultLobHandler();
        blobid = jdbcTemplateMsg.execute(
                "INSERT INTO ATL2_BLOB (ATTACH_ID, DATA) VALUES (?, ?)",
                new AbstractLobCreatingPreparedStatementCallback(lobHandler) {                                                       
                    protected void setValues(PreparedStatement ps, LobCreator lobCreator) 
                            throws SQLException {
                        ps.setLong(1, attachmentID);
                        lobCreator.setBlobAsBinaryStream(ps, 2, blobIs, (int)fileSize);  
                    }
                }
                );
        try {
            blobIs.close();
        } catch (IOException e) {
            log.error("Error closing blob handler stream "+e.getMessage());
        }

        /**
         * Update Blob ID sequence 
         */
        String sql_update =
                "UPDATE ATL2_SEQUENCE SET NEXT_ID = "+ attachmentID+1;
        int count = jdbcTemplateMsg.update(sql_update);
        
        
        /**
         * Original filename approach name-messageID-1.extension is removed to be compliant to EliSA web interface.
         * 
         */
        
//        /** 
//         * Add message ID to file name to avoid conflict
//         */
//        originalFilename = FilenameUtils.removeExtension(originalFilename)+"-"+messageID+"."+FilenameUtils.getExtension(originalFilename);
//        
//        /**
//         * 
//         */
//        Integer numberOfAttachmentsWithSameName = jdbcTemplate.queryForInt("SELECT COUNT(*) FROM ATL2_ATTACHMENTS WHERE MESS_ID = ? AND FILENAME LIKE ?",
//                new Object[]{messageID, FilenameUtils.removeExtension(originalFilename)+"%"});
//        
//        String filename;
//        
//        if(numberOfAttachmentsWithSameName>0) {
//            filename =  FilenameUtils.removeExtension(originalFilename)+"-"+
//                    (numberOfAttachmentsWithSameName)+"."+FilenameUtils.getExtension(originalFilename);
//        } else {
//            filename = originalFilename;
//        }
        
        String filename=nowTrimmed().concat(originalFilename);
        
        log.trace("Filename: "+filename);
        
        /**
         * Link the new blob entry to the message in the ATL2_ATTACHMENTS TABLE
         */
        namedParameterJdbcTemplateMsg.update("INSERT INTO ATL2_ATTACHMENTS (LOGBOOK, MESS_ID, ATTACH_ID, FILENAME, \"SIZE\")" +
        		" VALUES (:LOGBOOKID, :MESS_ID, :ATTACH_ID, :FILENAME,:SIZE)",
        		new MapSqlParameterSource().addValue("LOGBOOKID",logbookid).addValue("MESS_ID", messageID).addValue("ATTACH_ID", attachmentID).addValue("FILENAME", filename)
                .addValue("SIZE", fileSize)); 
        
        /**
         * Update HAS_ATTRIBUTE field of the message
         */
        namedParameterJdbcTemplateMsg.update("UPDATE ATL2_METADATA SET HAS_ATTACHMENTS = 1 WHERE MESS_ID = :MESS_ID AND LOGBOOK=:LOGBOOKID",
                new MapSqlParameterSource().addValue("MESS_ID", messageID).addValue("LOGBOOKID", logbookid)); 
        
       
        return new Attachment(attachmentID, filename, null);

    }


    @Override
    public List<Attachment> getAttachmentsMetadata(int logbookid, Long messageID) {
        
        List<Attachment> attachments = this.namedParameterJdbcTemplateMsg.query("SELECT ATTACH_ID, FILENAME FROM ATL2_ATTACHMENTS WHERE MESS_ID = :MESS_ID AND LOGBOOK=:LOGBOOKID",
                new MapSqlParameterSource().addValue("MESS_ID", messageID).addValue("LOGBOOKID", logbookid), new AttachmentMetadataMapper());
      
        return attachments;
        
    }


    @Override
    public Attachment getAttachment(Long messageID, Long attachmentID) {

        String sql = " SELECT * FROM ATL2_BLOB  WHERE ATTACH_ID =  "+attachmentID;
        //BE CAREFUL HANDINGLING STREAM! JDBC CLOSE THE CONNECTION JUST AFTER THE QUERY, SO TRANSFORMATIONS
        // HAVE TO BE DONE INTO THE ROWMAPPER FUNCTION
        byte[] ba  = jdbcTemplateMsg.queryForObject(sql, new FileMapper());
        String sqlForName = " SELECT FILENAME FROM ATL2_ATTACHMENTS  WHERE MESS_ID = "+messageID+" AND ATTACH_ID="+attachmentID;
        String fileName = jdbcTemplateMsg.queryForObject(sqlForName, String.class);
        return new Attachment(attachmentID,fileName,ba);

    }
    
    /*@Override
    public Attachment getAttachmentbyName(Long messageID, String attachmentName) {
        
        NamedParameterJdbcTemplate jdbc = new NamedParameterJdbcTemplate(dataSource);
        
        log.trace("Searching for attachment "+attachmentName+" for message "+messageID);
        
        Attachment attachment = jdbc.queryForObject("SELECT ATTACH_ID, FILENAME FROM ATL2_ATTACHMENTS WHERE MESS_ID = :MESS_ID AND FILENAME = :FILENAME", 
                new MapSqlParameterSource().addValue("MESS_ID", messageID).addValue("FILENAME", attachmentName), new AttachmentMetadataMapper());
        
        String sql = " SELECT * FROM ATL2_BLOB  WHERE ATTACH_ID =  "+attachment.getID();
        
        //BE CAREFUL HANDINGLING STREAM! JDBC CLOSE THE CONNECTION JUST AFTER THE QUERY, SO TRANSFORMATIONS
        // HAVE TO BE DONE INTO THE ROWMAPPER FUNCTION

        jdbcTemplateMsg simplejdbc = new jdbcTemplateMsg();
        byte[] ba  = simplejdbc.queryForObject(sql, new FileMapper());
        
        attachment.setByteArray(ba);
        return attachment;
    }*/

    
    
    @Override
    public String getMessageBody(int logbookid, Long messageID) {
        String sql = "SELECT BODY FROM ATL2_METADATA WHERE LOGBOOK=:LOGBOOKID AND MESS_ID=:MESS_ID";
        return namedParameterJdbcTemplateMsg.queryForObject(sql, new MapSqlParameterSource().addValue("LOGBOOKID",logbookid).addValue("MESS_ID",messageID), String.class);
        
    }
    

    private static class  FileMapper implements RowMapper<byte[]>
    {
        public byte[] mapRow(ResultSet rs, int rowNum) throws SQLException
        {
            try {
                return IOUtils.toByteArray(rs.getBinaryStream(2));
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return null;
            }
        }
    }

    private static class MessageMapper implements RowMapper<Message> {

        LobHandler lobHandler = new DefaultLobHandler();


        public Message mapRow(ResultSet rs, int rowNum) throws SQLException {

            Message message=new Message();
            message.setID(rs.getLong(1));               //MESS_ID
            message.setDate(rs.getTimestamp(2));    // getDate(2));//DATE_TIME
            //log.trace("DATE "+rs.getTimestamp(2));
            message.setAuthor(rs.getString(3));         //AUTHOR
            message.setSubject(rs.getString(4));        //SUBJECT
            message.setSystemAffectedFromString(rs.getString(5)); //SYSTEM_AFFECTED
            message.setMessageType(rs.getString(6));    //MESSAGE_TYPE
            message.setThreadHead(rs.getLong(7));       //THREAD_HEAD
            message.setHasReplies(rs.getInt(8));        //HAS_REPLIES  
            message.setReplyTo(rs.getLong(9));          //REPLY_TO
            message.setHasAttachments(rs.getInt(10));   //HAS_ATTACHMENTS
            message.setStatus(rs.getString(11));        //STATUS
            message.setUsername(rs.getString(12));      //USERNAME
            //Clob body = rs.getClob(13);				//BODY
            //message.setBody(body==null?"-":lobHandler.getClobAsString(rs, 13));
            //         
            message.setBody( lobHandler.getClobAsString(rs, 13));
            //message.setBody(body==null?body:body.replace("\\*", "*").replace("\\+", "+").replace("\\-", "-")
            //      .replace("\\_", "_").replace("\\=", "="));          //BODY  
            return message;
        }
    }
    
    
    private static class AttachmentMetadataMapper implements RowMapper<Attachment> {

        public Attachment mapRow(ResultSet rs, int rowNum) throws SQLException {

            Attachment attachment =  new Attachment();
            attachment.setID(rs.getLong(1));
            attachment.setFileName(rs.getString(2));
         
            return attachment;
        }
    }
    
    /**
     * SELECT ATTR_NAME_STR, ATTR_OPT, ATTR_OPT_STR, ATTR_VALUE ...
     * 
     * @author lucamag
     *
     */
    private static class OptionMapper implements RowMapper<Option> {

        public Option mapRow(ResultSet rs, int rowNum) throws SQLException {

            Option option = new Option();
            option.setName(rs.getString(1));
            Long option_attr_id = rs.getLong(2);
            if(option_attr_id==0) //Means its a FREETEXT
                option.setValue(rs.getString(4));
            else
                option.setValue(rs.getString(3));
      
            return option;
        }
    }



    private List<Option> getOptions(Message m) {
        
        log.trace("Retrieving from DB additional attributes for message ID: "+m.getID());
        
        /**
         * This requires a lot of gymnastic:
         * - get list of optional attributes names per message type from configuration
         * - translate the names in IDS from the tl2string2is_attr_name table
         * - get the list of attributes  from the attributes table for the certain message ID
         */
      
        // GET LIST OF OPTIONAL ATTRIBUTE NAMES PER MESSAGE TYPE FROM CONFIGURATION (WTF???)
        List<OptionMetadata> optionsMetadata = configDAO.getOptionsMetadata(m.getMessageType());
        if(optionsMetadata.isEmpty())
            return null;
        else
            log.debug(optionsMetadata.size()+" options found from configuration for message type "+m.getMessageType());
        
        // GET LIST OF ATTR_NAME IDS from atl2string2is_attr_name for the list of names above 
        List<String> optionNames = new LinkedList<String>();
        for(OptionMetadata o : optionsMetadata )
            optionNames.add(o.getName().toUpperCase()); //REMEMBER THE UPPERCASE!!!
        
        log.debug("Option names: "+StringUtils.join(optionNames, ", "));
        
        if(optionNames.isEmpty())
            return null;
        
        List<Long> optionNameIDs = namedParameterJdbcTemplateMsg.queryForList("SELECT ID FROM ATL2_STRING2ID_ATTR_NAME WHERE STR IN (:names)",
                new MapSqlParameterSource().addValue("names", optionNames),
                Long.class);
        
        if(optionNameIDs.isEmpty())
            return null;
        log.debug("Option ids: "+StringUtils.join(optionNameIDs, ", "));
        
             
        // GET from ATL2ATTRIBUTES THE LIST OF ATTRIBUTES options FOR MESS_ID MATCHING IDs above
        List<Option> options = namedParameterJdbcTemplateMsg.query("SELECT ATTR_NAME_STR, ATTR_OPT, ATTR_OPT_STR, ATTR_VALUE " +
                "FROM ATL2_ATTRIBUTES_VERBOSE WHERE LOGBOOK=:logbook AND MESS_ID =:mess_id AND  ATTR_NAME IN (:nameIDs) ", 
                new MapSqlParameterSource().addValue("logbook", m.getLogbook()).addValue("mess_id", m.getID()).addValue("nameIDs", optionNameIDs),
                new OptionMapper());
        
        
        log.debug("Evaluating inner options.");
        
        //For every Option search for innerOpions
        for(Option opt: options) {
            
            //Get list of inner option for the current options from configuration
            List<OptionMetadata> innerOptionsMetadata = configDAO.getSecondLevelOptionsMetadata(m.getMessageType(), opt.getName());
            if(innerOptionsMetadata==null||innerOptionsMetadata.isEmpty())
                continue;
            else
                log.debug(innerOptionsMetadata.size()+" inner options found from configuration for option "+opt.getName());
           
            // GET LIST OF ATTR_NAME IDS from atl2string2is_attr_name for the list of names above 
            List<String> innerOptionNames = new LinkedList<String>();
            for(OptionMetadata o : innerOptionsMetadata )
                innerOptionNames.add(o.getName().toUpperCase()); //REMEMBER THE UPPERCASE!!!
            log.debug("Inner Option names: "+StringUtils.join(innerOptionNames, ", "));
            
            if(innerOptionNames.isEmpty())
                return null;
            List<Long> innerOptionNameIDs = namedParameterJdbcTemplateMsg.queryForList("SELECT ID FROM ATL2_STRING2ID_ATTR_NAME WHERE STR IN (:names)",
                    new MapSqlParameterSource().addValue("names", innerOptionNames),
                    Long.class);
            log.debug("Inner Option ids: "+StringUtils.join(innerOptionNameIDs, ", "));
            
            if(innerOptionNameIDs.isEmpty())
                return null;
            // GET from ATL2ATTRIBUTES THE LIST OF ATTRIBUTES options FOR MESS_ID MATCHING IDs above
            List<Option> innerOptions = namedParameterJdbcTemplateMsg.query("SELECT ATTR_NAME_STR, ATTR_OPT, ATTR_OPT_STR, ATTR_VALUE " +
                    "FROM ATL2_ATTRIBUTES_VERBOSE WHERE LOGBOOK=:logbook AND MESS_ID =:mess_id AND  ATTR_NAME IN (:nameIDs) ", 
                    new MapSqlParameterSource().addValue("logbook", m.getLogbook()).addValue("mess_id", m.getID()).addValue("nameIDs", innerOptionNameIDs),
                    new OptionMapper());
            log.debug("Inner Option values: "+StringUtils.join(innerOptions, ", "));
           
            /**
             * Ugly Workaround for uppercase option name
             */
            
            for (Option o: innerOptions) 
                for(OptionMetadata om: innerOptionsMetadata) 
                    if(om.getName().toUpperCase().equals(o.getName())) {
                        o.setName(om.getName());
                        continue;
                    }
            
            if(!innerOptionNameIDs.isEmpty())
                opt.setOptions(new OptionList(innerOptions));
        }
      
        /**
         * Ugly Workaround for uppercase option name
         */
        for (Option o: options) 
            for(OptionMetadata om: optionsMetadata) 
                if(om.getName().toUpperCase().equals(o.getName())) {
                    o.setName(om.getName());
                    continue;
                }
        return options;
        
    }


    @Override
    public void setHasReplies(int logbookid, long id) {
        /**
         * Update HAS_REPLIES field of the message
         */
        namedParameterJdbcTemplateMsg.update("UPDATE ATL2_METADATA SET HAS_REPLIES = 1 WHERE MESS_ID = :MESS_ID AND LOGBOOK=:LOGBOOKID",
                new MapSqlParameterSource().addValue("MESS_ID", id).addValue("LOGBOOKID", logbookid)); 
        
    }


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
            try{
                long thid= (long)namedParameterJdbcTemplateMsg.queryForObject(sql,namedParameters, Long.class);
                return thid;
            } catch(EmptyResultDataAccessException erDAE){
                log.info(erDAE.getMessage());
                throw erDAE;
            } catch(DataAccessException eDAE){
                log.info(eDAE.getMessage());
                throw eDAE;
            }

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

                List<Attachment> attach=getAttachmentsMetadata(logbookid,thit_obj.getId());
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

            List<Attachment> attach=getAttachmentsMetadata(logbookid,id);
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
            //List<Attachments> attach=getAttachmentsIDForEntry(logbookid,id);
            List<Attachment> attach=getAttachmentsMetadata(logbookid,id);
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
        /*public List<Attachment> getAttachmentsIDForEntry(int logbookid,long id) {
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
                List<Attachment> attach=namedParameterJdbcTemplateMsg.query(detailSql,namedParameters, new AttachmentMetadataMapper());
                return attach;
            }catch(EmptyResultDataAccessException erDAE){
                log.error(erDAE.getMessage());
                throw erDAE;
            }catch(DataAccessException eDAE){
                log.error(eDAE.getMessage());
                throw eDAE;
            }
        }*/


        /*private static class AttachmentMapper implements RowMapper<Attachments> {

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
            //    return att;
            //}
        //}*/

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
                        .addValue("DATE_TIME",at.getDateTime(), Types.TIMESTAMP)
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

        public  static String now() {
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
            return sdf.format(cal.getTime());
        }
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
