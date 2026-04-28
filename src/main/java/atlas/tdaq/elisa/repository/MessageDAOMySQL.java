package atlas.tdaq.elisa.repository;

import atlas.tdaq.elisa.model.*;
import atlas.tdaq.elisa.model.hibernate.Atl2Metadata;
import atlas.tdaq.elisa.service.Utils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Repository
@Profile({"mysql-local","mysql-dbod"})
public class MessageDAOMySQL implements MessageDAO, ImageDatabase {

    private static final Log log = LogFactory.getLog(MessageDAOMySQL.class.getName());

    @Autowired
    private ConfigDAOMySQL configDAO; //used for optional attributes retrieval

    @Autowired
    private JdbcTemplate jdbcTemplateMsg;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplateMsg;

    @Autowired
    private Utils utils;

    private static long priv_logbookID;
    private long idavailable;
    private static final int DEFAULT_NUMBER_MESSAGES = 100;
    private static final String DEFAULT_LOGBOOK_NAME = "ATLAS";
    private static final int DEFAULT_LOGBOOK_ID = 70;
    private static final String DATE_FORMAT_Trim = "ddMMyy_HHmmss_";
    public static final String DATE_FORMAT = "dd-MM-yyyy HH:mm:ss";
    @Value("#{${elisa.config.status_list:'open,closed'}}")
    private List<String> status_list;
    static List<String> defaultlist = Arrays.asList("open", "closed");

    //METHODS USED BY THE REST API

    /**
     * Return the message information for the specified ID.
     *
     * @param ID
     * @return the message
     */

    @Cacheable("messages")
    @Override
    public Message getMessage(int logbookID, Long ID) throws DataAccessException {
        log.trace("Get from logbook " + this.configDAO.getLogbookName(logbookID) + " the message ID= " + ID);

        String sql =
                "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                        "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                        "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, " +
                        "D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
        if(!status_list.equals(defaultlist)) {sql+= ", D_MESSAGES.CHANGEDBY "; }
                        sql+= "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                        "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                        "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
                        "AND D_MESSAGES.MESSAGE_ID=:MESSAGE_ID group by D_MESSAGES.MESSAGE_ID ";

        Message m = namedParameterJdbcTemplateMsg.queryForObject(sql,
                new MapSqlParameterSource().addValue("MESSAGE_ID", ID).addValue("LOGBOOK", logbookID),
                new MessageMapper());
        m.setLogbook(logbookID);
        m.setEncoding(checkEncoding(logbookID,ID));

        /******* TODO
         * Do this also when getting message list
         * Or we may decide to do that with an option like ?show_metadata=true...
         *********/

        //Get Attachments information
        List<Attachment> attachments = getAttachmentsMetadata(logbookID, ID);
        if (!attachments.isEmpty())
            m.setAttachmentList(new AttachmentList(attachments));

        //Get optional attributes
        List<Option> OPTIONS = getOptions(m);
        if (OPTIONS != null && !OPTIONS.isEmpty()) {
            m.setOptionalAttributes(OPTIONS);
        }
        log.debug("Message with ID " + ID + " from logbook " + this.configDAO.getLogbookName(m.getLogbook()) + " successfully retrieved from DB with " + (OPTIONS == null ? "0" : OPTIONS.size()) + " optional paramters.");
        return m;
    }

    @Override
    public List<Message> getThreadMessages(int logbookid, long id) {
        List<Entry> entries = getThreadID(logbookid, id);
        List<Message> messages = new ArrayList<>();
        for (Entry entry : entries) {
            Message msg = getMessage(logbookid, entry.getId());
            messages.add(msg);
        }
        return messages;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public Message createMessage(Message m) {

        log.trace("Creating new message with subject " + m.getSubject());
        //TODO be atomic!
        long nextID = retrieveNextIdAvailable(m.getLogbook());
        log.trace("Next message ID :" + nextID);

        if (m.getThreadHead() == 0L)
            m.setThreadHead(nextID);
        m.setBody(m.getBody().replace("\n", "<br>"));
        String insert_metadata =
            "insert into D_MESSAGES(logbook_id,message_id,mt,author,username,subject,has_replies,reply_to,thread_head,has_attachments,status,host_ip,body,encoding) " +
                 "VALUES (:LOGBOOKID, :MESSAGE_ID, :MT, :AUTHOR, :USERNAME, :SUBJECT, :HAS_REPLIES, :REPLY_TO, :THREAD_HEAD, :HAS_ATTACHMENTS, :STATUS, :HOSTIP, :BODY,:ENCODING)";
        //DATE_TIME column is of type TIMESTAMP DEFAULT CURRENT_TIMESTAMP, so it gets inserted automatically.
        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_metadata, new MapSqlParameterSource()
                    .addValue("LOGBOOKID", m.getLogbook())
                    .addValue("MESSAGE_ID", nextID)
                    .addValue("MT", this.configDAO.getMTbyID(m.getMessageType()))
                    .addValue("AUTHOR", StringUtils.replace(m.getAuthor(), "'", "''"))
                    .addValue("USERNAME", m.getUsername())
                    .addValue("SUBJECT", StringUtils.replace(m.getSubject(), "'", "''"))
                    .addValue("HAS_REPLIES", 0)
                    .addValue("REPLY_TO", 0)
                    .addValue("THREAD_HEAD", m.getThreadHead())
                    .addValue("HAS_ATTACHMENTS", (m.getHasAttachments() == 1 ? 1 : 0))
                    .addValue("STATUS", m.getStatus())
                    .addValue("HOSTIP", m.getHost_ip())
                    .addValue("BODY", m.getBody())
                    .addValue("ENCODING", m.getEncoding()));
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            //throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            //throw eDAE;
        }

        for (String sa : m.getSystemAffected().getList()) {
            log.trace("System affected to insert: " + sa);
            String insert_sa =
                    "insert into D_SA4MESSAGE(message_id,logbook_id,sa_id) values(:MESSAGEID, :LOGBOOKID, :SAID) ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(insert_sa, new MapSqlParameterSource()
                        .addValue("LOGBOOKID", m.getLogbook())
                        .addValue("MESSAGEID", nextID)
                        .addValue("SAID", this.configDAO.getSAbyID(sa)));
                if (count == 0) {
                    log.error("no SA inserted, invalid value: " + sa);
                    throw new RuntimeException("ERROR: System_Affected invalid: " + sa);
                }
                //this method does not throw EmptyResultDataAccessException, only DataAccessException
                //}catch(EmptyResultDataAccessException erDAE){
                //    log.error(erDAE.getMessage());  //throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());
                throw new RuntimeException(eDAE.getMessage());
            }

        }

        /****** Insert Optional attributes **********/
        log.trace("Insertion additional OPTIONS");
        if (m.getOptionalAttributes() != null)
            for (Option o : m.getOptionalAttributes().getList()) {

                log.trace("Insertion additional OPTIONS");

                String sql = "";
                MapSqlParameterSource map = new MapSqlParameterSource();

                // If option is a free text
                if (o.getOptionMetadata().getType().equals("FREETEXT")) {

                    //Get option ID
                    sql = //"INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )" +
                            //  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , 0 , :TEXT " +
                            //  "FROM ATL2_STRING2ID_ATTR_NAME " +
                            //  "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME ";

                            "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                    "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                    "from OPTIONS " +
                                    "where OPTIONS.opt_name=:OPTION_NAME ";


                    map.addValue("LOGBOOKID", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPTION_NAME", o.getName().toUpperCase()).addValue("TEXT", o.getValue());

                } else {
                    //or option is a predefined value
                    sql = //"INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )" +
                            //  "SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , ATL2_STRING2ID_ATTR_OPT.ID  , NULL " +
                            // "FROM ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT " +
                            // "WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME AND ATL2_STRING2ID_ATTR_OPT.STR = :OPT_VALUE";
                            "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                    "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                    "from OPTIONS " +
                                    "where OPTIONS.opt_name=:OPTION_NAME ";


                    log.trace("Data for option insertion: Message ID: " + nextID + ", OPT_NAME: " + o.getName().toUpperCase() + ", OPT_VALUE: " + o.getValue());
                    map.addValue("LOGBOOKID", m.getLogbook()).addValue("MESS_ID", nextID).addValue("OPTION_NAME", o.getName().toUpperCase()).addValue("OPTION_VALUE", o.getValue());

                }

                try {
                    int count = namedParameterJdbcTemplateMsg.update(sql, map);
                    if (count == 0) {
                        log.error("no Option inserted, invalid value: " + o.getValue());
                        throw new RuntimeException("ERROR: Option invalid: " + o.getValue());
                    }
                    //this method does not throw EmptyResultDataAccessException, only DataAccessException
                    //}catch(EmptyResultDataAccessException erDAE){
                    //    log.error(erDAE.getMessage());//throw erDAE;
                } catch (DataAccessException eDAE) {
                    log.error(eDAE.getMessage());
                    throw new RuntimeException(eDAE.getMessage());
                }

                //Insert inner OPTIONS

                if (o.getOptions() != null)
                    for (Option inneropt : o.getOptions().getList()) {

                        log.trace("Insertion additional inner OPTIONS for " + o.getName());

                        String innersql = "";
                        MapSqlParameterSource innermap = new MapSqlParameterSource();

                        // If option is a free text
                        if (inneropt.getOptionMetadata().getType().equals("FREETEXT")) {

                            //Get option ID
                            innersql = //"INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )" +
                                    //"SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , 0 , :TEXT " +
                                    //"FROM ATL2_STRING2ID_ATTR_NAME " +
                                    //"WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME ";
                                    "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                            "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                            "from OPTIONS " +
                                            "where OPTIONS.opt_name=:OPTION_NAME and OPTIONS.opt_parent_value=:PARENT_VALUE ";

                            innermap.addValue("LOGBOOKID", m.getLogbook())
                                    .addValue("MESS_ID", nextID)
                                    .addValue("OPTION_NAME", inneropt.getName().toUpperCase())
                                    .addValue("TEXT", inneropt.getValue())
                                    .addValue("PARENT_VALUE", o.getValue());

                        } else {
                            //or option is a predefined value
                            innersql = //"INSERT INTO ATL2_ATTRIBUTES ( LOGBOOK, MESS_ID, ATTR_NAME, ATTR_OPT, ATTR_VALUE )" +
                                    //"SELECT :LOGBOOK, :MESS_ID, ATL2_STRING2ID_ATTR_NAME.ID , ATL2_STRING2ID_ATTR_OPT.ID  , NULL " +
                                    //"FROM ATL2_STRING2ID_ATTR_NAME,  ATL2_STRING2ID_ATTR_OPT " +
                                    //"WHERE ATL2_STRING2ID_ATTR_NAME.STR=:OPT_NAME AND ATL2_STRING2ID_ATTR_OPT.STR = :OPT_VALUE";
                                    "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                            "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                            "from OPTIONS " +
                                            "where OPTIONS.opt_name=:OPTION_NAME and OPTIONS.opt_parent_value=:PARENT_VALUE ";

                            log.trace("Data for option insertion: Message ID: " + nextID + ", OPT_NAME: " + inneropt.getName().toUpperCase() + ", OPT_VALUE: " + inneropt.getValue());
                            innermap.addValue("LOGBOOKID", m.getLogbook())
                                    .addValue("MESS_ID", nextID)
                                    .addValue("OPTION_NAME", inneropt.getName().toUpperCase())
                                    .addValue("OPTION_VALUE", inneropt.getValue())
                                    .addValue("PARENT_VALUE", o.getValue());
                        }

                        try {
                            int count = namedParameterJdbcTemplateMsg.update(innersql, innermap);
                            if (count == 0) {
                                log.error("no Inner Option inserted, invalid value: " + inneropt.getValue());
                                throw new RuntimeException("ERROR: Inner Option invalid: " + inneropt.getValue());
                            }
                            //this method does not throw EmptyResultDataAccessException, only DataAccessException
                            //}catch(EmptyResultDataAccessException erDAE){
                            //    log.error(erDAE.getMessage());//throw erDAE;
                        } catch (DataAccessException eDAE) {
                            log.error(eDAE.getMessage());
                            throw new RuntimeException(eDAE.getMessage());
                        }
                    }
            }
        return this.getMessage(m.getLogbook(), nextID);
    }

    @Override
    public List<Message> findByQuery(QueryParams qp) {
        if (qp.hasFilterCriteria()) {
            log.info("With filtering");
            return this.getMessagesWithFiltering(qp);
        } else {
            log.info("No filtering");
            return this.getMessagesNoFiltering(qp.getNumberOfMessagesToReturn(), qp.getPage(), qp.getNumberOfMonthsToQuery(), qp.getLogbookID());
        }
    }


    /**
     * Get the last n messages ordered by decreasing time.
     * Please note that the query has a 1 month hard limit built-in.
     *
     * @param numberOfMessages the number of messages to be retrieved
     * @return the list of messages
     */
    private List<Message> getMessagesNoFiltering(Integer numberOfMessages, Integer page, Integer timeinterval, Integer logbookID) {

        log.info("Retrieving messages with no filtering query...");

        //At this stage numberOfMessage may be null
        if (numberOfMessages == null)
            numberOfMessages = DEFAULT_NUMBER_MESSAGES;

        if (logbookID == null)
            logbookID = DEFAULT_LOGBOOK_ID;
        String sql = "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
        if(!status_list.equals(defaultlist)) { sql+=", D_MESSAGES.CHANGEDBY " ;}
                sql+="FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
                "and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + timeinterval + " month) group by D_MESSAGES.MESSAGE_ID order by D_MESSAGES.MESSAGE_ID desc LIMIT :num_of_rows ";

        log.info(sql);

        try {
            //Define parameters
            Map<String, Object> parameters = new HashMap<String, Object>();
            parameters.put("num_of_rows", numberOfMessages);
            parameters.put("LOGBOOK", logbookID);

            long start = System.currentTimeMillis();
            List<Message> atls = namedParameterJdbcTemplateMsg.query(sql, parameters, new MessageMapper());


            /**
             * Setting attachments. How much it cost?
             */
            //for(Message m:atls) {
            //    //Get Attachments information
            //    List<Attachment> attachments = getAttachmentsMetadata(m.getID());
            //     if(!attachments.isEmpty())
            //        m.setAttachmentList(new AttachmentList(attachments));
            // }
            log.trace("Time elapsed to query DB and constructu objects: " + (System.currentTimeMillis() - start));
            return atls;

        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        }
    }

    private List<Message> getMessagesWithFiltering(QueryParams qp) {
        Integer defaultNumberOfMonthsToQuery = null;
        log.info("Querying messages with Criteria");

        //At this stage numberOfMessage may be null
        Integer numberOfMessages = qp.getNumberOfMessagesToReturn();
        if (numberOfMessages == null)
            numberOfMessages = DEFAULT_NUMBER_MESSAGES;

        Integer logbookID = qp.getLogbookID();
        if (logbookID == null)
            logbookID = DEFAULT_LOGBOOK_ID;

        //BUILD SQL FILTER STRING
        String criteria_query = "";
        List<String> criteria = new LinkedList<String>();
        if (qp.hasFilterCriteria()) {

            //GET LIST OF CRITERIA
            if (qp.getAuthor() != null)
                criteria.add(" LOWER(D_MESSAGES.AUTHOR) LIKE LOWER('%" + qp.getAuthor() + "%') ");
            if (qp.getUsername() != null)
                criteria.add("D_MESSAGES.USERNAME='" + qp.getUsername() + "'");
            if (qp.getSystemAffected() != null) {
                if(qp.getSystemAffected().contains(",")) {
                    String[] sa = qp.getSystemAffected().split(",");
                    String tmp = " (";
                    for (int i = 0; i < sa.length; i++) {
                        tmp = tmp.concat(" SYSTEM_AFFECTED.sa_name='" + sa[i] + "'");
                        if (i < sa.length - 1) tmp = tmp.concat(" OR ");
                    }
                    tmp = tmp.concat(" )");
                    criteria.add(tmp);
                }
                else
                    criteria.add("SYSTEM_AFFECTED.sa_name='" + qp.getSystemAffected() + "'");
            }
            if (qp.getMessageType() != null)
                criteria.add("MESSAGE_TYPE.mt_name='" + qp.getMessageType() + "'");
            if (qp.getSubject() != null)
                criteria.add(" LOWER(D_MESSAGES.SUBJECT) LIKE LOWER('%" + qp.getSubject() + "%') ");
            if (qp.getText() != null)
                criteria.add(" LOWER(D_MESSAGES.body) LIKE LOWER('%" + qp.getText() + "%') ");


            //Please note the data interval is handled directly in the SQL query below
            //BUG fix for default months interval that is filled in anyway
            if (qp.getStartDate() != null || qp.getEndDate() != null) defaultNumberOfMonthsToQuery = null;
            else defaultNumberOfMonthsToQuery = qp.getNumberOfMonthsToQuery();

            if (!criteria.isEmpty()) {

                //BUILD SQL CONCATENATION
                StringBuilder sb = new StringBuilder();
                sb.append(" AND ");
                for (int i = 0; i < criteria.size(); i++) {
                    sb.append(criteria.get(i));
                    if (!(i + 1 == criteria.size()))
                        sb.append(" AND ");
                }
                criteria_query = sb.toString();
            }

        }
        String sql = "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
        if(!status_list.equals(defaultlist)) { sql+=", D_MESSAGES.CHANGEDBY " ;}
                sql+="FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id  " +
                (defaultNumberOfMonthsToQuery != null ? "and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + defaultNumberOfMonthsToQuery + " month) " : "") +
                (qp.getStartDate() != null ? " AND  D_MESSAGES.DATE_TIME >= STR_TO_DATE('" + qp.getStartDate() + "', '%d-%b-%y %H:%i') " : "") +
                (qp.getEndDate() != null ? " AND  D_MESSAGES.DATE_TIME < STR_TO_DATE('" + qp.getEndDate() + "', '%d-%b-%y %H:%i') " : "") +
                criteria_query +
                " group by D_MESSAGES.MESSAGE_ID order by D_MESSAGES.MESSAGE_ID desc LIMIT :num_of_rows ";

        log.info(sql);

        try {
            //Define parameters
            Map<String, Object> parameters = new HashMap<String, Object>();
            parameters.put("num_of_rows", numberOfMessages);
            parameters.put("LOGBOOK", logbookID);

            long start = System.currentTimeMillis();
            List<Message> atls = namedParameterJdbcTemplateMsg.query(sql, parameters, new MessageMapper());
            log.trace("Time elapsed to query DB and build objects mapping: " + (System.currentTimeMillis() - start));
            return atls;

        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        }
    }


    @Override
    public String updateMessageTextAndDate(int logbookid, Long messageID, String text) {

        String update_metadata =
                "update D_MESSAGES set date_time=:DATE_TIME, BODY = :BODY " +
                        "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
        try {
            int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
                    .addValue("LOGBOOK", logbookid)
                    .addValue("MESS_ID", messageID)
                    .addValue("DATE_TIME", new java.sql.Timestamp(Calendar.getInstance().getTime().getTime()))
                    .addValue("BODY", text));
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());//throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());//throw eDAE;
        }
        return getMessageBody(logbookid, messageID);
    }

    @Override
    public String updateMessageDate(int logbookid, Long messageID, String newdatetime) throws EmptyResultDataAccessException,DataAccessException {

        String update_metadata =
                "update D_MESSAGES set date_time=:DATE_TIME " +
                        "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";

        DateTimeFormatter sqlformat = DateTimeFormatter.ofPattern(DATE_FORMAT);
        LocalDateTime datetime = LocalDateTime.parse(newdatetime, sqlformat);
        java.sql.Timestamp sqlTimestamp = Timestamp.valueOf(datetime);

            try {
                int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESS_ID", messageID)
                        .addValue("DATE_TIME", sqlTimestamp));
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());
            }

        return getMessageBody(logbookid, messageID);
    }

    @Override
    public String updateMessageStatus(int logbookid, Long messageID, String status, String displayname) {
        String changedby = null;
        String query = "SELECT count(*) FROM information_schema.COLUMNS WHERE TABLE_NAME = 'D_MESSAGES' AND COLUMN_NAME = 'CHANGEDBY'";
        Integer result = jdbcTemplateMsg.queryForObject(query, Integer.class);
        if(result==1) {
            String update_metadata =
                    "update D_MESSAGES set STATUS = :STATUS " +
                            "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESS_ID", messageID)
                        .addValue("STATUS", status));
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
            String update_changedby =
                    "update D_MESSAGES set CHANGEDBY = :CHANGEDBY " +
                            "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(update_changedby, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESS_ID", messageID)
                        .addValue("CHANGEDBY", displayname + " on " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
            String select_changedby =
                    "select CHANGEDBY from D_MESSAGES where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
            try {
                changedby = namedParameterJdbcTemplateMsg.queryForObject(select_changedby, new MapSqlParameterSource().addValue("LOGBOOK", logbookid).addValue("MESS_ID", messageID), String.class);
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
        }
        //No CHANGEDBY column defined, add log
        else {
            log.error("No CHANGEDBY column exist in this table. Update your database.");
        }
        return changedby;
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

        long lastAttachmentID = namedParameterJdbcTemplateMsg.queryForObject("select COALESCE(MAX(attach_id),0) from D_ATTACH4MESSAGE where logbook_id=:LOGBOOKID ",
                new MapSqlParameterSource().addValue("LOGBOOKID", logbookid), Integer.class);
        String filename_unique = nowTrimmed().concat(String.valueOf(lastAttachmentID)).concat(originalFilename);
        String insert_attach =
                "insert into D_ATTACH4MESSAGE(message_id,logbook_id,filename,content) " +
                        " values(:MESS_ID, :LOGBOOKID, :FILENAME, :CONTENT) ";

        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
                    .addValue("LOGBOOKID", logbookid)
                    .addValue("MESS_ID", messageID)
                    .addValue("FILENAME", filename_unique)
                    .addValue("CONTENT", blobIs));
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
        }
        long attachmentID = namedParameterJdbcTemplateMsg.queryForObject("select MAX(attach_id) from D_ATTACH4MESSAGE where logbook_id=:LOGBOOKID ",
                new MapSqlParameterSource().addValue("LOGBOOKID", logbookid), Integer.class);
        return new Attachment(attachmentID, originalFilename, null);
    }


    @Override
    public List<Attachment> getAttachmentsMetadata(int logbookid, Long messageID) {

        List<Attachment> attachments = namedParameterJdbcTemplateMsg.query(
                "select attach_id,filename from D_ATTACH4MESSAGE where logbook_id=:LOGBOOK and message_id=:MESS_ID ",
                new MapSqlParameterSource().addValue("MESS_ID", messageID).addValue("LOGBOOK", logbookid),
                new AttachmentMetadataMapper());

        return attachments;

    }


    @Override
    public Attachment getAttachment(Long messageID, Long attachmentID) {

        String sql = "select CONTENT from D_ATTACH4MESSAGE where attach_id = " + attachmentID;
        //BE CAREFUL HANDINGLING STREAM! JDBC CLOSE THE CONNECTION JUST AFTER THE QUERY, SO TRANSFORMATIONS
        // HAVE TO BE DONE INTO THE ROWMAPPER FUNCTION
        byte[] ba = jdbcTemplateMsg.queryForObject(sql, new FileMapper());
        String sqlForName = " SELECT FILENAME FROM  D_ATTACH4MESSAGE WHERE message_id = " + messageID + " AND attach_id=" + attachmentID;
        String fileName = jdbcTemplateMsg.queryForObject(sqlForName, String.class);
        return new Attachment(attachmentID, fileName, ba);

    }

    @Override
    public String getMessageBody(int logbookid, Long messageID) {
        String sql =
                "SELECT D_MESSAGES.BODY FROM D_MESSAGES " +
                        "WHERE D_MESSAGES.logbook_id=:LOGBOOKID AND D_MESSAGES.MESSAGE_ID=:MESSAGE_ID ";
        return namedParameterJdbcTemplateMsg.queryForObject(sql, new MapSqlParameterSource().addValue("LOGBOOKID", logbookid).addValue("MESSAGE_ID", messageID), String.class);
    }


    private static class FileMapper implements RowMapper<byte[]> {
        public byte[] mapRow(ResultSet rs, int rowNum) throws SQLException {
            try {
                return IOUtils.toByteArray(rs.getBinaryStream(1));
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

            Message message = new Message();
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
            message.setBody(lobHandler.getClobAsString(rs, 13));
            //message.setBody(body==null?body:body.replace("\\*", "*").replace("\\+", "+").replace("\\-", "-")
            //      .replace("\\_", "_").replace("\\=", "="));          //BODY
            if(rs.getMetaData().getColumnCount()==14) {
                message.setChangedBy(rs.getString(14));        //CHANGEDBY
            }
            return message;
        }
    }


    private static class AttachmentMetadataMapper implements RowMapper<Attachment> {

        public Attachment mapRow(ResultSet rs, int rowNum) throws SQLException {

            Attachment attachment = new Attachment();
            attachment.setID(rs.getLong(1));
            attachment.setFileName(rs.getString(2));

            return attachment;
        }
    }

    /**
     * SELECT OPTIONS.opt_name, D_OPTION4MESSAGE.option_value
     *
     * @author lucamag
     */
    private static class OptionMapper implements RowMapper<Option> {

        public Option mapRow(ResultSet rs, int rowNum) throws SQLException {

            Option option = new Option();
            option.setName(rs.getString(1));
            option.setValue(rs.getString(2));
            return option;
        }
    }


    private List<Option> getOptions(Message m) {

        log.trace("Retrieving from DB additional attributes for message ID: " + m.getID());

        // GET LIST OF OPTION NAMES PER MESSAGE TYPE FROM CONFIGURATION
        List<OptionMetadata> OPTIONSMetadata = configDAO.getOptionsMetadata(m.getMessageType());
        if (OPTIONSMetadata.isEmpty())
            return null;
        else
            log.trace(OPTIONSMetadata.size() + " OPTIONS found from configuration for message type " + m.getMessageType());

        List<String> optionNames = new LinkedList<String>();
        List<Option> OPTIONS = new LinkedList<>();

        for (OptionMetadata o : OPTIONSMetadata)
            optionNames.add(o.getName());
        log.debug(OPTIONSMetadata.size() + " OPTIONS found from configuration for MT=" + m.getMessageType()+" and Option names: " + StringUtils.join(optionNames, ", "));

        if (optionNames.isEmpty())
            return null;

        String bsql =
                "select OPTIONS.opt_name, D_OPTION4MESSAGE.option_value from D_OPTION4MESSAGE, OPTIONS where D_OPTION4MESSAGE.message_id = :MESSAGE_ID " +
                        "and D_OPTION4MESSAGE.logbook_id=:LOGBOOK and D_OPTION4MESSAGE.option_id=OPTIONS.id and OPTIONS.opt_name IN (:names) order by OPTIONS.id";
        try {
            OPTIONS = namedParameterJdbcTemplateMsg.query(bsql, new MapSqlParameterSource()
                            .addValue("names", optionNames)
                            .addValue("LOGBOOK", m.getLogbook())
                            .addValue("MESSAGE_ID", m.getID()),
                    new OptionMapper());

        } catch (EmptyResultDataAccessException erDAE) {
            log.debug("No additional attributes filled for this entry.");
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
        }

        log.trace("Evaluating inner OPTIONS.");

        //For every Option search for innerOpions
        for (Option opt : OPTIONS) {

            //Get list of inner option for the current OPTIONS from configuration
            List<OptionMetadata> innerOptionsMetadata = configDAO.getSecondLevelOptionsMetadata(m.getMessageType(), opt.getName());
            if (innerOptionsMetadata == null || innerOptionsMetadata.isEmpty())
                continue;
            else
                log.debug(innerOptionsMetadata.size() + " inner OPTIONS found from configuration for option " + opt.getName());

            List<String> innerOptionNames = new LinkedList<String>();
            List<Option> innerOptions = new LinkedList<>();
            for (OptionMetadata o : innerOptionsMetadata)
                innerOptionNames.add(o.getName());
            log.debug("Inner Option names: " + StringUtils.join(innerOptionNames, ", "));

            if (innerOptionNames.isEmpty())
                return null;

            String osql =
                    "select OPTIONS.opt_name, D_OPTION4MESSAGE.option_value from D_OPTION4MESSAGE, OPTIONS where D_OPTION4MESSAGE.message_id = :MESSAGE_ID " +
                            "and D_OPTION4MESSAGE.logbook_id=:LOGBOOK and D_OPTION4MESSAGE.option_id=OPTIONS.id and OPTIONS.opt_name IN (:names) order by OPTIONS.id";
            try {
                innerOptions = namedParameterJdbcTemplateMsg.query(osql, new MapSqlParameterSource()
                                .addValue("names", innerOptionNames)
                                .addValue("LOGBOOK", m.getLogbook())
                                .addValue("MESSAGE_ID", m.getID()),
                        new OptionMapper());

            } catch (EmptyResultDataAccessException erDAE) {
                log.info("No additional attributes filled for this entry.");
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());
            }

            log.debug("Inner Option values: " + StringUtils.join(innerOptions, ", "));

            /**
             * Ugly Workaround for uppercase option name
             */

            for (Option o : innerOptions)
                for (OptionMetadata om : innerOptionsMetadata)
                    if (om.getName().toUpperCase().equals(o.getName())) {
                        o.setName(om.getName());
                        continue;
                    }

            if (!innerOptionNames.isEmpty())
                opt.setOptions(new OptionList(innerOptions));
        }
        return OPTIONS;

    }

    @Override
    public void setHasReplies(int logbookid, long id) {
        /**
         * Update HAS_REPLIES field of the message
         */
        namedParameterJdbcTemplateMsg.update("update D_MESSAGES set has_replies=1 where logbook_id=:LOGBOOKID and message_id=:REPLY_ID ",
                new MapSqlParameterSource().addValue("REPLY_ID", id).addValue("LOGBOOKID", logbookid));
    }

    @Override
    public String getRelatedLogs(int logbookid, Long messageID) {
        return "";
    }

    @Override
    public String updateRelatedLogs(int logbookid, Long messageID, String relatedLogs) {
        return "";
    }

    //METHODS  USED BY THE WEB INTERFACE

    private String mainQuery = "";
    private static String query0 =
            "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                    "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                    "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
    private static String query00 = ", D_MESSAGES.CHANGEDBY ";
    private static String query01 =
            "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE ";
    private static String query1 =
            "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                    "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id ";

    private static String query2 = "group by D_MESSAGES.MESSAGE_ID ";


    String query0_tmp = query0;
    String query00_tmp = query00;
    String query01_tmp = query01;
    String query1_tmp = query1;
    String query2_tmp = query2;

    private String buildQuery() {
        if(!status_list.equals(defaultlist)) {
            mainQuery = query0_tmp.concat(query00_tmp).concat(query01_tmp).concat(query1_tmp).concat(query2_tmp);
        }
        else  mainQuery = query0_tmp.concat(query01_tmp).concat(query1_tmp).concat(query2_tmp);
        query0_tmp = query0;
        query00_tmp = query00;
        query01_tmp = query01;
        query1_tmp = query1;
        query2_tmp = query2;
        return mainQuery;
    }

    public void addFilter(String filter_type, int interval) {
        log.debug("Add interval filter " + filter_type + " = " + interval);
        if(filter_type.equals("lastXmonths") || filter_type.equals("Default") ) {
            query1_tmp = query1_tmp.concat(" and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + interval + " month) ");
        }
        else if(filter_type.equals("lastXdays")) {
            query1_tmp = query1_tmp.concat(" and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + interval + " day) ");
        }
        else if(filter_type.equals("lastXweeks")) {
            query1_tmp = query1_tmp.concat(" and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + interval + " week) ");
        }
    }

    public void addFilter(String filter_type, String[] valarray) {
        if (valarray.length == 1) {
            query1_tmp = query1_tmp.concat("AND ");
        } else {
            query1_tmp = query1_tmp.concat("AND ( ");
        }
        if (filter_type.equals("messType")) {
            for (int i = 0; i < valarray.length; i++) {
                log.debug("Add MT filter " + filter_type + " = " + valarray[i]);
                query1_tmp = query1_tmp.concat("mt_name = '" + valarray[i] + "' ");
                if (i < valarray.length - 1) query1_tmp = query1_tmp.concat(" OR ");
            }
        } else if (filter_type.equals("sysAff")) {
            for (int i = 0; i < valarray.length; i++) {
                log.debug("Add SA filter " + filter_type + " = " + valarray[i]);
                query1_tmp = query1_tmp.concat("SYSTEM_AFFECTED.sa_name= '" + valarray[i] + "' ");
                if (i < valarray.length - 1) query1_tmp = query1_tmp.concat(" OR ");
            }
        } else if (filter_type.equals("status")) {
            for (int i = 0; i < valarray.length; i++) {
                log.debug("Add status filter " + filter_type + " = " + valarray[i]);
                query1_tmp = query1_tmp.concat("D_MESSAGES.status = '" + valarray[i] + "' ");
                if (i < valarray.length - 1) query1_tmp = query1_tmp.concat(" OR ");
            }
        }
        if (valarray.length > 1) {
            query1_tmp = query1_tmp.concat(" )");
        }
    }

    public void addFilter(String filter_type, String filter) {
        log.debug("Add string filter " + filter_type + " = " + filter);

        //if filter type is free text search, add condition
        if (filter_type.equals("opt_attr") || filter_type.equals("opt_attr_txt")) {
            String[] splitting = filter.split("=");
            log.debug(splitting[0] + " and the value " + splitting[1]);

            if (!query0_tmp.contains(splitting[0])) {
                query0_tmp = query0_tmp.concat(", D_OPTION4MESSAGE.option_value AS " + splitting[0].replaceAll(" ", "_").replaceAll("-", "_") + " ");
                if (!query01_tmp.contains(", OPTIONS, D_OPTION4MESSAGE "))
                    query01_tmp = query01_tmp.concat(", OPTIONS, D_OPTION4MESSAGE ");
            }
            if (splitting[1].compareTo("*") == 0) {
                query1_tmp = query1_tmp.concat("and D_OPTION4MESSAGE.option_id=OPTIONS.id and D_OPTION4MESSAGE.message_id=D_MESSAGES.MESSAGE_ID and OPTIONS.opt_name='" + splitting[0] + "' and D_OPTION4MESSAGE.option_value IS NOT NULL ");
            } else {
                query1_tmp = query1_tmp.concat("AND D_OPTION4MESSAGE.option_id=OPTIONS.id and D_OPTION4MESSAGE.message_id=D_MESSAGES.MESSAGE_ID and OPTIONS.opt_name='" + splitting[0] + "' and D_OPTION4MESSAGE.option_value LIKE '%" + splitting[1] + "%' ");
            }
        } else {
            String from = filter_type;
            String to = filter;
            log.debug("Add time limits filter " + from + " " + to);
            // the query is done between DATE1 00:00:00 and DATE2 00:00:00, therefore the last day is actually not included
            // to include the DATE2 as well we add 1 day.
            query1_tmp = query1_tmp.concat("and D_MESSAGES.date_time BETWEEN STR_TO_DATE('" + from + "','%Y-%m-%d %H:%i:%s') AND STR_TO_DATE('" + to + "','%Y-%m-%d %H:%i:%s')+1 ");
        }
    }
    public void addFilter(String filter_type, String filter, String match_case) {
        log.debug("Add string filter " + filter_type + " = " + filter+" case sensitive = "+match_case);
        if (filter_type.equals("author")) {
            if(match_case.equals("on")) {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.AUTHOR like BINARY '%" + filter + "%' ");
            } else {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.AUTHOR like '%" + filter + "%' ");
            }
        }
        else if (filter_type.equals("user")) {
            //query0_tmp = query0_tmp.concat(", D_MESSAGES.username ");
            if(match_case.equals("on")) {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.username LIKE BINARY '%" + filter + "%' ");
            }
            else {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.username LIKE '%" + filter + "%' ");
            }
        }
        //if filter type is subject, add corresponding filter to the query
        else if (filter_type.equals("subject")) {
            if(match_case.equals("on")) {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.SUBJECT LIKE BINARY '%" + filter + "%' ");
            }
            else {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.SUBJECT LIKE '%" + filter + "%' ");
            }
        }
        //if filter type is free text search, add condition
        else if (filter_type.equals("filterbody")) {
            if(match_case.equals("on")) {
                query1_tmp = query1_tmp.concat("AND D_MESSAGES.BODY LIKE '%" + filter + "%' ");
            }
            else {
                query1_tmp = query1_tmp.concat("AND lower(D_MESSAGES.BODY) LIKE lower('%" + filter + "%') ");
            }
        }
    }

    public List<Entry> getEntriesWithFilter(int logbookid) {
        mainQuery = buildQuery();
        log.info("mainQuery= " + mainQuery);
        if (mainQuery.contains("and D_MESSAGES.date_time") == false) {
            log.error("No time filter in the query. Stop it.");
            throw new EmptyResultDataAccessException("No time filter in this query. Specify correctly the time interval.", 1);
        }
        priv_logbookID = logbookid;

        SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
        try {
            //this.getJdbcTemplate().setQueryTimeout(10); //in sec. 5 minutes; does not work
            long start = System.currentTimeMillis();
            List<Entry> atls = namedParameterJdbcTemplateMsg.query(mainQuery, namedParameters, new EntryMapper());
            log.info("getEntriesWithFilter-query DB: " + (double) ((System.currentTimeMillis() - start) / 1000) + " sec; Rows: " + atls.size());
            return atls;
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        }
    }

    private static class EntryMapper implements RowMapper<Entry> {
        //LobHandler lobHandler = new DefaultLobHandler();
        public Entry mapRow(ResultSet rs, int rowNum) throws SQLException {
            Entry atr = new Entry();
            atr.setId(rs.getLong(1));                    //MESS_ID
            atr.setDateTime(rs.getTimestamp(2));        //DATE_TIME
            atr.setAuthor(rs.getString(3));                //AUTHOR
            atr.setSubject(rs.getString(4));            //SUBJECT
            atr.setSystemAffected(rs.getString(5));        //SYSTEM_AFFECTEd
            atr.setMessageType(rs.getString(6));        //MESSAGE_TYPE
            atr.setThreadHead(rs.getLong(7));            //THREAD_HEAD
            atr.setHasReplies(rs.getInt(8));            //HAS_REPLIES
            atr.setReplyTo(rs.getLong(9));                //REPLY_TO
            atr.setHasAttachments(rs.getBoolean(10));    //HAS_ATTACHMENTS
            atr.setStatus(rs.getString(11));            //STATUS
            atr.setUsername(rs.getString(12));          //USERNAME
            Atl2Metadata meta = new Atl2Metadata();
            try {
                meta.setBodystr(rs.getClob(13));        //BODY
                atr.setBody(meta.getBodystr());
            } catch (IOException e) {
                e.printStackTrace();
            }
            if(rs.getMetaData().getColumnCount()==14) {
                atr.setChangedBy(rs.getString(14));          //CHANGEDBY
            }
            return atr;
        }
    }

    @Override
    public List<Entry> getAllList(int logbookid, int interval, int rowlimit) {
        log.trace("rowlimit "+rowlimit);
        log.trace("how many status defined: "+status_list.size());
        priv_logbookID = logbookid;
        String metadataSql = "";
        if (interval != 0 && rowlimit != 0) {
            metadataSql =
            "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
            "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
            "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
            if(!status_list.equals(defaultlist)) { metadataSql+= ", D_MESSAGES.CHANGEDBY "; }
            metadataSql+= "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
            "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
            "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
            "and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + interval + " month) group by D_MESSAGES.MESSAGE_ID order by D_MESSAGES.MESSAGE_ID desc LIMIT " + rowlimit;
        }
        else if (rowlimit == 0) {
            metadataSql =
          "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
            "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
            "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
            if(!status_list.equals(defaultlist)) {metadataSql+=  ", D_MESSAGES.CHANGEDBY ";}
            metadataSql+= "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
            "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
            "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
            "and D_MESSAGES.date_time >= DATE_SUB(now(), INTERVAL " + interval + " month) group by D_MESSAGES.MESSAGE_ID order by D_MESSAGES.MESSAGE_ID desc ";
        }
        else if (interval == 0) {
            metadataSql =
                    "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                            "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                            "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
            if(!status_list.equals(defaultlist)) {metadataSql+=  ", D_MESSAGES.CHANGEDBY  ";}
              metadataSql+= "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                            "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                            "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
                            "group by D_MESSAGES.MESSAGE_ID order by D_MESSAGES.MESSAGE_ID desc LIMIT " + rowlimit;
        }
        SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
        try {
            long start = System.currentTimeMillis();
            log.trace(metadataSql);
            List<Entry> atls = namedParameterJdbcTemplateMsg.query(metadataSql, namedParameters, new EntryMapper());
            log.info("getAllList-query DB: " + (double) (System.currentTimeMillis() - start) / 1000 + " sec; Rows: " + atls.size());
            return atls;
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        }
    }

    private LobHandler lobHandler = new DefaultLobHandler();

    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public void streamImage(final String fileID, final OutputStream contentStream) throws DataAccessException {
        //use REST API getAttachment
        /*log.debug("Get image with attachment ID:"+fileID);
        jdbcTemplateMsg.query(
                "select CONTENT from D_ATTACH4MESSAGE where attach_id=?", new Object[] {fileID},
                new AbstractLobStreamingResultSetExtractor() {
                    protected void streamData(ResultSet rs) throws SQLException, IOException {
                        FileCopyUtils.copy(lobHandler.getBlobAsBinaryStream(rs, 1), contentStream);
                    }
                });*/
    }

    @Transactional
    public long storeImage(final Image image) throws DataAccessException, IOException {
        //not used in MySQL
        return 0;
    }

    public int checkEncoding(int logbookid, long id) {
        int encoding=0;
         String sql =
            "SELECT D_MESSAGES.ENCODING FROM D_MESSAGES WHERE D_MESSAGES.logbook_id=:LOGBOOKID AND D_MESSAGES.MESSAGE_ID=:MESSAGE_ID ";
        try {
            encoding = namedParameterJdbcTemplateMsg.queryForObject(sql, new MapSqlParameterSource().addValue("LOGBOOKID", logbookid).addValue("MESSAGE_ID", id), int.class);
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
        } catch(Exception e) {
            log.error(e.getMessage());
        }
        log.trace("encoding is:"+encoding);
        return encoding;
    }

    /**
     * method to retrieve the THREAD_HEAD of an entry
     *
     * @param logbookid = 70 for ATLAS_ATLOG
     * @param id        = entryID
     *                  <p>
     *                  From email link: used to display an entry in the threaded display
     */
    public long getEntryThID(int logbookid, long id) {
        String sql =
                "select thread_head from D_MESSAGES where logbook_id=:LOGBOOKID and message_id=:MESSAGE_ID ";

        try {
            long thid = (long) namedParameterJdbcTemplateMsg.queryForObject(sql,
                    new MapSqlParameterSource().addValue("LOGBOOKID", logbookid).addValue("MESSAGE_ID", id), Long.class);
            return thid;
        } catch (EmptyResultDataAccessException erDAE) {
            log.info(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.info(eDAE.getMessage());
            throw eDAE;
        }

    }

    /**
     * method to retrieve a list of entries that have the same THREAD_HEAD=id
     *
     * @param logbookid = 70 for ATLAS_ATLOG
     * @param id        = threadID
     * @param attrib    = List of attributes that message type can have
     *                  <p>
     *                  this list of entries is displayed in a specific tab "Display Thread ID" or as a separate browser page.
     */
    public List<Entry> getThreadID(int logbookid, long id) {
        //atrib arg not used in mysql
        log.trace("Get messages with thread id=" + id);

        String sql =
                "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                        "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                        "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, " +
                        "D_MESSAGES.STATUS, D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
        if(!status_list.equals(defaultlist)) {sql+= ", D_MESSAGES.CHANGEDBY ";}
                       sql+= "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                        "where D_MESSAGES.logbook_id=:LOGBOOKID AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                        "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id " +
                        "AND D_MESSAGES.MT=MESSAGE_TYPE.id AND D_MESSAGES.THREAD_HEAD=:THREAD_ID " +
                        "group by D_MESSAGES.MESSAGE_ID " +
                        "order by D_MESSAGES.MESSAGE_ID ASC";

        SqlParameterSource namedParameters = new MapSqlParameterSource().addValue("LOGBOOKID", logbookid).addValue("THREAD_ID", id);
        List<Entry> thread_list = null;
        try {
            thread_list = namedParameterJdbcTemplateMsg.query(sql, namedParameters, new EntryMapper());
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        }
        for (Iterator<Entry> thit = (thread_list).iterator(); thit.hasNext(); ) {
            Entry thit_obj = thit.next();
            List<Attachment> attach = getAttachmentsMetadata(logbookid, thit_obj.getId());
            thit_obj.setAttachmentData(attach);
            Message msg = getMessage(logbookid, thit_obj.getId());
            if(msg.getOptionalAttributes() !=null && msg.getOptionalAttributes().getList().size()!=0) {
                thit_obj.setOptions(new OptionList(msg.getOptionalAttributes().getList()));
            }
        }
        return thread_list;
    }


    public Entry getEntry(int logbookid, long id) {
        log.trace("get entry");

        String sql =
                "SELECT D_MESSAGES.MESSAGE_ID, D_MESSAGES.DATE_TIME, D_MESSAGES.AUTHOR, D_MESSAGES.SUBJECT,	" +
                        "group_concat(SYSTEM_AFFECTED.sa_name) as SYSTEM_AFFECTED, " +
                        "MESSAGE_TYPE.mt_name,D_MESSAGES.THREAD_HEAD, D_MESSAGES.HAS_REPLIES, D_MESSAGES.REPLY_TO, D_MESSAGES.HAS_ATTACHMENTS, D_MESSAGES.STATUS,D_MESSAGES.USERNAME, D_MESSAGES.BODY ";
        if(!status_list.equals(defaultlist)) {sql+= ", D_MESSAGES.CHANGEDBY  ";}
                 sql+=  "FROM D_MESSAGES,D_SA4MESSAGE, SYSTEM_AFFECTED,MESSAGE_TYPE " +
                        "where D_MESSAGES.logbook_id=:LOGBOOK AND D_MESSAGES.logbook_id=D_SA4MESSAGE.logbook_id " +
                        "AND D_MESSAGES.message_id=D_SA4MESSAGE.message_id AND D_SA4MESSAGE.sa_id=SYSTEM_AFFECTED.id AND D_MESSAGES.MT=MESSAGE_TYPE.id " +
                        "AND D_MESSAGES.MESSAGE_ID=:MESSAGE_ID group by D_MESSAGES.MESSAGE_ID ";

        SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid).addValue("MESSAGE_ID", id);
        Entry entry = namedParameterJdbcTemplateMsg.queryForObject(sql, namedParameters, new EntryMapper());

        List<Attachment> attach = getAttachmentsMetadata(logbookid, id);
        entry.setAttachmentData(attach);
        Message msg = getMessage(logbookid,id);
        if(msg.getOptionalAttributes() !=null && msg.getOptionalAttributes().getList().size()!=0) {
            entry.setOptions(new OptionList(msg.getOptionalAttributes().getList()));
        }

        return entry;
    }

    @Override
    public boolean saveEntry(int logbookid, long nextid, NewEntry ne) {
        boolean return_value = false;

        String insert_metadata =
                "insert into D_MESSAGES(logbook_id,message_id,mt,author,username,subject,has_replies,reply_to,thread_head,has_attachments,status,host_ip,body,encoding) " +
                        "VALUES (:LOGBOOKID, :MESSAGE_ID, :MT, :AUTHOR, :USERNAME, :SUBJECT, :HAS_REPLIES, :REPLY_TO, :THREAD_HEAD, :HAS_ATTACHMENTS, :STATUS, :HOSTIP, :BODY, 183)";
        //DATE_TIME column is of type TIMESTAMP DEFAULT CURRENT_TIMESTAMP, so it gets inserted automatically.
        try {
            int count = namedParameterJdbcTemplateMsg.update(insert_metadata, new MapSqlParameterSource()
                    .addValue("LOGBOOKID", logbookid)
                    .addValue("MESSAGE_ID", nextid)
                    .addValue("MT", this.configDAO.getMTbyID(ne.getMt_type()))
                    .addValue("AUTHOR", StringUtils.replace(ne.getAuthor(), "'", "''"))
                    .addValue("USERNAME", ne.getUser())
                    .addValue("SUBJECT", StringUtils.replace(ne.getSubject(), "'", "''"))
                    .addValue("HAS_REPLIES", 0)
                    .addValue("REPLY_TO", 0)
                    .addValue("THREAD_HEAD", nextid)
                    .addValue("HAS_ATTACHMENTS", (ne.getHasAttach()) ? 1 : 0)
                    .addValue("STATUS", ne.getStatus())
                    .addValue("HOSTIP", ne.getHost_ip())
                    .addValue("BODY", ne.getBody()));

            return_value = true;
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            //throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            //throw eDAE;
        }

        for (int i = 0; i < ne.getSaArr().length; i++) {
            if (ne.getSaArr()[i].startsWith("[")) {
                ne.getSaArr()[i] = ne.getSaArr()[i].substring(1, ne.getSaArr()[i].length() - 1);
            }
            log.trace("SA insert " + ne.getSaArr()[i]);

            String insert_sa = "insert into D_SA4MESSAGE(message_id,logbook_id,sa_id) values(:MESSAGEID, :LOGBOOKID, :SAID) ";

            try {
                int count = namedParameterJdbcTemplateMsg.update(insert_sa, new MapSqlParameterSource()
                        .addValue("LOGBOOKID", logbookid)
                        .addValue("MESSAGEID", nextid)
                        .addValue("SAID", this.configDAO.getSAbyID(ne.getSaArr()[i])));
                return_value = true;
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
        }

        if (ne.getOptions() != null && !ne.getOptions().getList().isEmpty()) {
            for (Option opt : ne.getOptions().getList()) {
                log.debug("Opt: " + opt.getName() + " " + opt.getValue());
                String insert_optattr =
                        "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                "from OPTIONS " +
                                "where OPTIONS.opt_name=:OPTION_NAME ";

                try {
                    int count = namedParameterJdbcTemplateMsg.update(insert_optattr, new MapSqlParameterSource()
                            .addValue("LOGBOOKID", logbookid)
                            .addValue("MESS_ID", nextid)
                            .addValue("OPTION_NAME", opt.getName())
                            .addValue("OPTION_VALUE", opt.getValue()));

                    return_value = true;
                } catch (EmptyResultDataAccessException erDAE) {
                    log.error(erDAE.getMessage());//throw erDAE;
                } catch (DataAccessException eDAE) {
                    log.error(eDAE.getMessage());//throw eDAE;
                }
                if (opt.getOptions() != null && !opt.getOptions().getList().isEmpty()) {
                    for (Option inn : opt.getOptions().getList()) {
                        log.debug("Inner opt: " + inn.getName() + " " + inn.getValue());

                        String insert_inneroptattr =
                                "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                        "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                        "from OPTIONS " +
                                        "where OPTIONS.opt_name=:OPTION_NAME and OPTIONS.opt_parent_value=:PARENT_VALUE ";

                        try {
                            int count = namedParameterJdbcTemplateMsg.update(insert_inneroptattr, new MapSqlParameterSource()
                                    .addValue("LOGBOOKID", logbookid)
                                    .addValue("MESS_ID", nextid)
                                    .addValue("OPTION_NAME", inn.getName())
                                    .addValue("OPTION_VALUE", inn.getValue())
                                    .addValue("PARENT_VALUE", opt.getValue()));
                            return_value = true;
                        } catch (EmptyResultDataAccessException erDAE) {
                            log.error(erDAE.getMessage());//throw erDAE;
                        } catch (DataAccessException eDAE) {
                            log.error(eDAE.getMessage());//throw eDAE;
                        }
                    }
                }
            }
        }
        if (ne.getImagelist().isEmpty() == false) {
            for (Iterator<Image> i = ne.getImagelist().iterator(); i.hasNext(); ) {
                Image img = (Image) i.next();
                log.debug(img.getFilename());
                if (img.getFilename() != "") {
                    long lastAttachmentID = namedParameterJdbcTemplateMsg.queryForObject("select COALESCE(MAX(attach_id),0) from D_ATTACH4MESSAGE where logbook_id=:LOGBOOKID ",
                            new MapSqlParameterSource().addValue("LOGBOOKID", logbookid), Integer.class);
                    String filename_unique = nowTrimmed().concat(String.valueOf(lastAttachmentID)).concat(img.getFilename());
                    String insert_attach =
                            "insert into D_ATTACH4MESSAGE(message_id,logbook_id,filename,content) " +
                                    " values(:MESS_ID, :LOGBOOKID, :FILENAME, :CONTENT) ";

                    try {
                        int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
                                .addValue("LOGBOOKID", logbookid)
                                .addValue("MESS_ID", nextid)
                                .addValue("FILENAME", filename_unique)
                                .addValue("CONTENT", img.getFile()));

                        return_value = true;
                    } catch (EmptyResultDataAccessException erDAE) {
                        log.error(erDAE.getMessage());
                    } catch (DataAccessException eDAE) {
                        log.error(eDAE.getMessage());
                    }
                }
            }
        }
        return return_value;
    }

    @Override
    public boolean updateEntry(int logbookid, long id, Entry e) {
        boolean return_value = false;
        String update_metadata = "update D_MESSAGES set date_time=:DATE_TIME, BODY = :BODY " +
                    "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESS_ID", id)
                        .addValue("DATE_TIME", new java.sql.Timestamp(Calendar.getInstance().getTime().getTime()))
                        .addValue("BODY", e.getBody()));
                return_value = true;
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
        //update has_attachments if it has any
        if(e.getHasAttachments()) {
            String update_hasAttach = "update D_MESSAGES set has_attachments=:HAS_ATTACHMENTS " +
                    "where logbook_id=:LOGBOOK and message_id=:MESS_ID ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(update_hasAttach, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESS_ID", id)
                        .addValue("HAS_ATTACHMENTS", 1));
                return_value = true;
            } catch (EmptyResultDataAccessException erDAE) {
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                log.error(eDAE.getMessage());//throw eDAE;
            }
        }

        //add attachments if there are any
        if (e.getImagelist().isEmpty() == false) {
            for (Iterator<Image> i = e.getImagelist().iterator(); i.hasNext(); ) {
                Image img = (Image) i.next();
                log.debug(img.getFilename());
                if (img.getFilename() != "") {
                    long lastAttachmentID = namedParameterJdbcTemplateMsg.queryForObject("select COALESCE(MAX(attach_id),0) from D_ATTACH4MESSAGE where logbook_id=:LOGBOOKID ",
                            new MapSqlParameterSource().addValue("LOGBOOKID", logbookid), Integer.class);
                    String filename_unique = nowTrimmed().concat(String.valueOf(lastAttachmentID)).concat(img.getFilename());
                    String insert_attach =
                            "insert into D_ATTACH4MESSAGE(message_id,logbook_id,filename,content) " +
                                    " values(:MESS_ID, :LOGBOOKID, :FILENAME, :CONTENT) ";

                    try {
                        int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
                                .addValue("LOGBOOKID", logbookid)
                                .addValue("MESS_ID", id)
                                .addValue("FILENAME", filename_unique)
                                .addValue("CONTENT", img.getFile()));

                        return_value = true;
                    } catch (EmptyResultDataAccessException erDAE) {
                        log.error(erDAE.getMessage());
                    } catch (DataAccessException eDAE) {
                        log.error(eDAE.getMessage());
                    }
                }
            }
        }
        return return_value;
    }

    @Override
    public boolean replyToEntry(int logbookid, long replyID, long newid, Entry e) {
        boolean return_value = false;
        log.debug("actual id=" + newid + " in reply to id " + replyID);

        //no need to update manually DATE_TIME as it is on type TIMESTAMP DEFAULT CURRENT_TIMESTAMP so it gets inserted automatically at INSERT
        String reply_metadata =
                "insert into D_MESSAGES(logbook_id,message_id,mt,author,username,subject,has_replies,reply_to,thread_head,has_attachments,status,host_ip,body,encoding ) " +
                        "VALUES (:LOGBOOKID, :MESSAGE_ID, :MT, :AUTHOR, :USERNAME, :SUBJECT, :HAS_REPLIES, :REPLY_TO, :THREAD_HEAD, :HAS_ATTACHMENTS, :STATUS, :HOSTIP, :BODY,183)";

        try {
            int count = namedParameterJdbcTemplateMsg.update(reply_metadata, new MapSqlParameterSource()
                    .addValue("LOGBOOKID", logbookid)
                    .addValue("MESSAGE_ID", newid)
                    .addValue("MT", this.configDAO.getMTbyID(e.getMessageType()))
                    .addValue("AUTHOR", StringUtils.replace(e.getAuthor(), "'", "''"))
                    .addValue("USERNAME", e.getUsername())
                    .addValue("SUBJECT", StringUtils.replace(e.getSubject(), "'", "''"))
                    .addValue("HAS_REPLIES", 0)
                    .addValue("REPLY_TO", replyID)
                    .addValue("THREAD_HEAD", e.getThreadHead())
                    .addValue("HAS_ATTACHMENTS", (e.getHasAttachments()) ? 1 : 0)
                    .addValue("STATUS", e.getStatus())
                    .addValue("HOSTIP", e.getHost_ip())
                    .addValue("BODY", e.getBody()));

            return_value = true;
        } catch (EmptyResultDataAccessException erDAE) {
            return_value = false;
            log.error(erDAE.getMessage());//throw erDAE;
        } catch (DataAccessException eDAE) {
            return_value = false;
            log.error(eDAE.getMessage());//throw eDAE;
        }
        //update the initial entry.has_replies field
        String update_metadata =
                "update D_MESSAGES set has_replies=1 where logbook_id=:LOGBOOK and message_id=:REPLY_ID ";
        try {
            int count = namedParameterJdbcTemplateMsg.update(update_metadata, new MapSqlParameterSource()
                    .addValue("LOGBOOK", logbookid)
                    .addValue("REPLY_ID", replyID));
            return_value = true;
        } catch (EmptyResultDataAccessException erDAE) {
            return_value = false;
            log.error(erDAE.getMessage());//throw erDAE;
        } catch (DataAccessException eDAE) {
            return_value = false;
            log.error(eDAE.getMessage());//throw eDAE;
        }
        //need to change the status of the whole thread
        List<Entry> thread_list = getThreadID(logbookid, e.getThreadHead());
        for (Iterator it = (thread_list).iterator(); it.hasNext(); ) {
            Entry thread_entry = (Entry) it.next();
            String update_status =
                    "update D_MESSAGES set status=:STATUS where logbook_id=:LOGBOOK and message_id=:MESSAGE_ID ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(update_status, new MapSqlParameterSource()
                        .addValue("LOGBOOK", logbookid)
                        .addValue("MESSAGE_ID", thread_entry.getId())
                        .addValue("STATUS", e.getStatus()));

                return_value = true;
            } catch (EmptyResultDataAccessException erDAE) {
                return_value = false;
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                return_value = false;
                log.error(eDAE.getMessage());//throw eDAE;
            }

        }

        for (int i = 0; i < e.getSaArr().length; i++) {
            if (e.getSaArr()[i].startsWith("[")) {
                e.getSaArr()[i] = e.getSaArr()[i].substring(1, e.getSaArr()[i].length() - 1);
            }
            log.trace("SA reply " + e.getSaArr()[i]);
            String reply_sa = "insert into D_SA4MESSAGE(message_id,logbook_id,sa_id) values(:MESSAGEID, :LOGBOOKID, :SAID) ";
            try {
                int count = namedParameterJdbcTemplateMsg.update(reply_sa, new MapSqlParameterSource()
                        .addValue("LOGBOOKID", logbookid)
                        .addValue("MESSAGEID", newid)
                        .addValue("SAID", this.configDAO.getSAbyID(e.getSaArr()[i])));
                return_value = true;
            } catch (EmptyResultDataAccessException erDAE) {
                return_value = false;
                log.error(erDAE.getMessage());//throw erDAE;
            } catch (DataAccessException eDAE) {
                return_value = false;
                log.error(eDAE.getMessage());//throw eDAE;
            }
        }

        if (e.getOptions() != null && !e.getOptions().getList().isEmpty()) {
            for (Option opt : e.getOptions().getList()) {
                log.debug("Opt: " + opt.getName() + " " + opt.getValue());
                String insert_optattr =
                        "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                "from OPTIONS " +
                                "where OPTIONS.opt_name=:OPTION_NAME ";

                try {
                    int count = namedParameterJdbcTemplateMsg.update(insert_optattr, new MapSqlParameterSource()
                            .addValue("LOGBOOKID", logbookid)
                            .addValue("MESS_ID", newid)
                            .addValue("OPTION_NAME", opt.getName())
                            .addValue("OPTION_VALUE", opt.getValue()));

                    return_value = true;
                } catch (EmptyResultDataAccessException erDAE) {
                    log.error(erDAE.getMessage());//throw erDAE;
                } catch (DataAccessException eDAE) {
                    log.error(eDAE.getMessage());//throw eDAE;
                }
                if (opt.getOptions() != null && !opt.getOptions().getList().isEmpty()) {
                    for (Option inn : opt.getOptions().getList()) {
                        log.debug("Inner opt: " + inn.getName() + " " + inn.getValue());

                        String insert_inneroptattr =
                                "insert into D_OPTION4MESSAGE(message_id,logbook_id,option_id,option_value) " +
                                        "select :MESS_ID, :LOGBOOKID, OPTIONS.id, :OPTION_VALUE " +
                                        "from OPTIONS " +
                                        "where OPTIONS.opt_name=:OPTION_NAME and OPTIONS.opt_parent_value=:PARENT_VALUE ";

                        try {
                            int count = namedParameterJdbcTemplateMsg.update(insert_inneroptattr, new MapSqlParameterSource()
                                    .addValue("LOGBOOKID", logbookid)
                                    .addValue("MESS_ID", newid)
                                    .addValue("OPTION_NAME", inn.getName())
                                    .addValue("OPTION_VALUE", inn.getValue())
                                    .addValue("PARENT_VALUE", opt.getValue()));
                            return_value = true;
                        } catch (EmptyResultDataAccessException erDAE) {
                            log.error(erDAE.getMessage());//throw erDAE;
                        } catch (DataAccessException eDAE) {
                            log.error(eDAE.getMessage());//throw eDAE;
                        }
                    }
                }
            }
        }

        if (e.getImagelist().isEmpty() == false) {
            for (Iterator<Image> i = e.getImagelist().iterator(); i.hasNext(); ) {
                Image img = (Image) i.next();
                log.debug(img.getFilename());
                if (img.getFilename() != "") {
                    long lastAttachmentID = namedParameterJdbcTemplateMsg.queryForObject("select COALESCE(MAX(attach_id),0) from D_ATTACH4MESSAGE where logbook_id=:LOGBOOKID ",
                            new MapSqlParameterSource().addValue("LOGBOOKID", logbookid), Integer.class);
                    String filename_unique = nowTrimmed().concat(String.valueOf(lastAttachmentID)).concat(img.getFilename());
                    String insert_attach =
                            "insert into D_ATTACH4MESSAGE(message_id,logbook_id,filename,content) " +
                                    " values(:MESS_ID, :LOGBOOKID, :FILENAME, :CONTENT) ";

                    try {
                        int count = namedParameterJdbcTemplateMsg.update(insert_attach, new MapSqlParameterSource()
                                .addValue("LOGBOOKID", logbookid)
                                .addValue("MESS_ID", newid)
                                .addValue("FILENAME", filename_unique)
                                .addValue("CONTENT", img.getFile()));

                        return_value = true;
                    } catch (EmptyResultDataAccessException erDAE) {
                        return_value = false;
                        log.error(erDAE.getMessage());
                    } catch (DataAccessException eDAE) {
                        return_value = false;
                        log.error(eDAE.getMessage());
                    }
                }
            }
        }
        return return_value;

    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static String nowTrimmed() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT_Trim));
    }

    public String decodeEntryBody(int logbookid, long id, String input) {
        String output = "";
        int encoding = checkEncoding(logbookid, id);
        //if no encoding information in the db or is 3, the data is stored using markdown
        if (encoding == 0 || encoding == 3) {
            output = utils.markdown2html(input);
            log.trace("markdown2html body:\n" + output);
        }
        //if encoding is 183, no markdown is used, the text is stored in html
        else if (encoding == 183) {
            output = input;
            log.trace("ELisA entry HTML body:\n" + output);
        } else {
            output = input.replaceAll("\n", "<br/>");
            log.debug("older ELisA entry body:\n" + output);
        }
        return output;
    }

    public long retrieveNextIdAvailable(long logbookid) {
        //log.info("Getting next message_id for logbook: " + logbookid);

        //need to block the Oracle table when getting the last id.
        String nextIDAvailable =
                "select last_id from LOGBOOK where logbookid= :LOGBOOK ";
        SqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOK", logbookid);
        try {
            idavailable = (long) namedParameterJdbcTemplateMsg.queryForObject(nextIDAvailable, namedParameters, Long.class);
            //log.info("From the query next id available=" + idavailable);

            long updatedID = saveNextId(logbookid, idavailable);

            return idavailable;
        } catch (EmptyResultDataAccessException erDAE) {
            log.error(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.error(eDAE.getMessage());
            throw eDAE;
        } catch (RuntimeException re) {
            log.error("retrieve next ID available failed", re);
            throw re;
        }
    }

    public long saveNextId(long logbookid, long nextid) {
        log.debug("Updating MidSeq with ID: " + (nextid + 1));

        String sql_update = "UPDATE LOGBOOK  SET last_id = ? WHERE logbookid = ? ";
        try {
            int count = jdbcTemplateMsg.update(sql_update, (nextid + 1), logbookid);
            //log.info("Rows affected: " + count);
            return count;
        } catch (EmptyResultDataAccessException erDAE) {
            log.info(erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            log.info(eDAE.getMessage());
            throw eDAE;
        }
    }

}
