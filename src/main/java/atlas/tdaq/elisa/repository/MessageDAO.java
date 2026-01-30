package atlas.tdaq.elisa.repository;


import atlas.tdaq.elisa.model.*;

import java.io.InputStream;
import java.text.ParseException;
import java.util.List;

public interface MessageDAO {

    public Message getMessage(int logbookid, Long ID);
    public String getMessageBody(int logbookid, Long messageID);
    public Message createMessage(Message m);
    //public void updateMessage(Long ID, Message m);
    public List<Message> findByQuery(QueryParams qp);
    public String updateMessageTextAndDate(int logbookid, Long messageID, String text);
    public String updateMessageDate(int logbookid, Long messageID, String date) throws ParseException;
    public String updateMessageStatus(int logbookid, Long messageID, String status, String username) throws ParseException;
    public Attachment createAttachment(int logbookid, Long messageID, InputStream inputStream, long l, String originalFilename);
    public List<Attachment> getAttachmentsMetadata(int logbookid, Long messageID);
    public Attachment getAttachment(Long messageID, Long attachmentID);
    public void setHasReplies(int logbookid, long id);
    public String getRelatedLogs(int logbookid, Long messageID);
    public String updateRelatedLogs(int logbookid, Long messageID, String relatedLogs);
    public List<Message> getThreadMessages(int logbookid, long threadID);

    //from MetadataDAO
    public List<Entry> getEntriesWithFilter(int logbookid);
    public List<Entry> getAllList(int logbookid,int interval, int rowlimit);
    public boolean saveEntry(int logbookid,long nextid,NewEntry ne);
    public boolean updateEntry(int logbookid,long id,Entry e);
    public boolean replyToEntry(int logbookid,long replyID,long id,Entry e);
    public void addFilter(String a,String b);
    public void addFilter(String a,int x);
    public void addFilter(String a,String[] b);
    public void addFilter(String a,String b, String c);
    public Entry getEntry(int logbookid,long id);
    public int checkEncoding(int logbookid,long id);
    public String decodeEntryBody(int logbookid,long id, String input);
    public List<Entry> getThreadID(int logbookid,long id);
    public long getEntryThID(int logbookid,long id);

    //from MidSeqDAO
    public long retrieveNextIdAvailable(long logbookid);
    public long saveNextId(long logbookid, long mid);


}
