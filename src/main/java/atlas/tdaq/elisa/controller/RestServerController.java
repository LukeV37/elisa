package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.egroupsoap.*;
import atlas.tdaq.elisa.model.Entry;
import atlas.tdaq.elisa.model.Message;
import atlas.tdaq.elisa.repository.ConfigDAO;
import atlas.tdaq.elisa.repository.ImageDatabase;
import atlas.tdaq.elisa.repository.MessageDAO;
import atlas.tdaq.elisa.service.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.text.ParseException;
import java.util.*;


/*
 * Rest methods used by the Web interface, initially in the WebServerController.
 * Now using @RestController annotation
 */

@RestController
public class RestServerController {

	protected final Logger logger = LogManager.getLogger(getClass());
    private List<String> salist, saselected, attrib, attrib_values;

	@Autowired
    private ConfigDAO configDAO;

	@Autowired
    private Utils utils;

	@Autowired
	private EmailNotification emailNotification;

	@Autowired
    private ImageDatabase imageDatabase;

	@Autowired
	private SoapClient soapClient;

    @Autowired
    private MessageDAO messageDAO;

    @GetMapping("retrieveSAbyMT")
    public Map<String,Object> retrieveSAbyMT(@RequestParam("mt_type") String mt_type, @RequestParam("logbook") String logbook)
            throws ServletException, IOException {
        //logger.info("Get html request for SA for message type: "+mt_type+" and logbook: "+logbook);

        try {
            salist=configDAO.getSA4LgName(logbook);
            saselected=configDAO.getSA4MT(mt_type);
            logger.debug("Get html request for SA for message type: "+mt_type+" and logbook "+logbook+" returns "+saselected.toString());
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        Map<String,Object> samap = new HashMap<String, Object>();
        samap.put("SASEL",saselected);
        samap.put("SAALL",salist);
        return samap;
    }

    @GetMapping("retrieveL1AttributesByMT")
    public List<String> retrieveL1AttributesByMT(@RequestParam(value="mt_type") String mt_type, HttpServletRequest request)
    throws ServletException, IOException {
    	try{
        	attrib=configDAO.getL1OptionsByMT(mt_type);
    		
    		//for (int i=0;i<attrib.size();i++){System.out.println("in Cotroller: "+attrib.get(i));}
     	}catch(EmptyResultDataAccessException erDAE){
    		logger.error("Exception in Controller: "+erDAE.getMessage());
    		throw erDAE;
    	}catch(DataAccessException eDAE){
    		logger.error("Exception in Controller: "+eDAE.getMessage());
    		throw eDAE;
    	}
    	return attrib;
    }


	@GetMapping("retrieveElementType")
	public String retrieveElementType(@RequestParam("attrib_name") String attrib_name, @RequestParam("opt_name") String opt_name)
	{
		logger.debug("Get option type: attrib_name "+attrib_name +" opt_name "+opt_name);
		String elemType;
		try{
			elemType=configDAO.getOptionType(attrib_name, opt_name);
			logger.debug("got option element type:"+elemType);
		}catch(EmptyResultDataAccessException erDAE){
			logger.error("Exception in Controller: "+erDAE.getMessage());
			throw erDAE;
		}catch(DataAccessException eDAE){
			logger.error("Exception in Controller: "+eDAE.getMessage());
			throw eDAE;
		}
		return elemType;
	}

	@GetMapping("retrieveAdditionalAttributesValuesByAttrib")
	public List<String> retrieveAdditionalAttributesValuesByAttrib(@RequestParam("attrib_name") String attrib_name, @RequestParam("mt_name") String mt_name, @RequestParam(value="opt_parent",required=false) String opt_parent, HttpServletRequest request)
			throws ServletException, IOException {
		try{
			String attrib_values_str=configDAO.getOptionValues(attrib_name, mt_name,opt_parent);
			logger.debug("Additional attrib values "+attrib_values_str);
			if(attrib_values_str!=null){
				attrib_values=Arrays.asList(attrib_values_str.split(","));
			}
		}catch(EmptyResultDataAccessException erDAE){
			logger.error("Exception in Controller: "+erDAE.getMessage());
			throw erDAE;
		}catch(DataAccessException eDAE){
			logger.error("Exception in Controller: "+eDAE.getMessage());
			throw eDAE;
		}
		return attrib_values;
	}

    @GetMapping("retrieveOptionPresetSA")
    public Map<String,Object> retrieveOptionPresetSA(@RequestParam("option_name") String option_name,@RequestParam("option_parent") String option_parent, @RequestParam("logbook") String logbook )
            throws ServletException, IOException {
        //logger.info("Get request for SA for option: "+option_name);

        try {
            salist=configDAO.getSA4LgName(logbook);
            logger.debug("option_name "+option_name+" option_parent "+option_parent);
            saselected=configDAO.getPresetOptSA(option_name,option_parent);
            logger.debug("Get request for SA for option: "+option_name+" returns "+saselected.toString());
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        Map<String,Object> samap = new HashMap<String, Object>();
        samap.put("SASEL",saselected);
        samap.put("SAALL",salist);
        return samap;
    }

    @GetMapping("retrievePresetSubject")
    public String retrievePresetSubject(@RequestParam("option_name") String option_name,@RequestParam("option_parent") String option_parent )
    {
        logger.debug("Get request for preset subject for option: "+option_name);
        String preset_subject;
        try {
            preset_subject=configDAO.getPresetSubject(option_name,option_parent);
            logger.info("Preset subject: "+preset_subject);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return preset_subject;
    }

    @GetMapping("getAdditionalOptions")
    public List<String> getAdditionalOptions(@RequestParam("opt_parent") String opt_parent, @RequestParam("mt") String mt, HttpServletRequest request)
            throws ServletException, IOException {
        logger.trace("opt_parent "+opt_parent);
        try{
            attrib=configDAO.getAdditionalOptions(opt_parent, mt);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return attrib;
    }

    @GetMapping("getAllLogbookID")
    public List<String> getAllLogbookID(HttpServletRequest request)
            throws ServletException, IOException
    {
        //logger.info("get logbooks in config");
        List<String> logids = this.configDAO.getAllLogbooks();
        //for(Iterator it= (logids).iterator();it.hasNext();) {
        //    String elem = it.next().toString();
        //logger.debug("logbook ID: "+elem);
        //}
        return logids;
    }

    @GetMapping("retrievePresetSubOption")
    public List<String> retrievePresetSubOption(@RequestParam("option_name") String option_name)
    {
        logger.trace("Request to retrieve preset sub-option for option: "+option_name);
        List<String> presets;
        try {
            presets=configDAO.getPresetSubOption(option_name);
            //for(Iterator it= (presets).iterator();it.hasNext();) {
            //    String elem = it.next().toString();
            //    logger.debug("preset suboption : "+elem);
            //}
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return presets;
    }

    @GetMapping("retrievePresetText")
    public String retrievePresetText(@RequestParam("option_name") String option_name)
    {
        logger.debug("Request to retrieve preset text for option: "+option_name);
        String template_location;
        try {
            template_location=configDAO.getPresetText(option_name);
            logger.debug("Preset text location: "+template_location);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        String template = "";
            if(template_location!="" && template_location!=null) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(template_location));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb = sb.append(line).append('\n');
                }
                reader.close();
                template = sb.toString();
            } catch (java.io.FileNotFoundException e) {
                template = "Template file "+ template_location+" not found!";
                logger.error("Template file not found");
            } catch (Exception e) {
                template = "Error reading template file.";
                e.printStackTrace();
            }
            logger.trace("template text:" + template);
        }
        return template;
    }

    @GetMapping("retrieveOptionDefaultValue")
    public String retrieveOptionDefaultValue(@RequestParam("option_name") String option_name)
    {
        logger.trace("Request to retrieve default value if any for option: "+option_name);
        String defval;
        try {
            defval=configDAO.getOptionDefaultValue(option_name);
            logger.debug("Default value for option '"+option_name+"': "+defval);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return defval;
    }

    @GetMapping("getInfoMessage")
    public Message getInfoMessage(@RequestParam("messID") long messID, @RequestParam("logbook") String logboookname)
    {
        logger.trace("Request for info for message(class Message): " + messID);
        Message entry;
        try {
            entry = (Message) messageDAO.getMessage(this.configDAO.getLogbookID(logboookname), messID);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        //logger.debug("getBody:"+entry.getBody());
        //logger.debug("getBodyHTML:"+entry.getBodyHTML());
        if(entry.getBody()!=null) {
            entry.setBody(messageDAO.decodeEntryBody(this.configDAO.getLogbookID(logboookname), messID, entry.getBody()));
        }
        return entry;
    }

    @GetMapping("checkNotificationConfig")
    public List<String> checkNotification(
            @RequestParam(value="MT[]",required=false) String MT,
            @RequestParam(value="SA[]",required=false) String SA,
            @RequestParam(value="L1names[]",required=false) String[] L1name,
            @RequestParam(value="L1values[]",required=false) String[] L1,
            @RequestParam(value="L2names[]",required=false) String[] L2name,
            @RequestParam(value="L2values[]",required=false) String[] L2)
            throws ServletException, IOException {
        logger.trace("Request for checking email notification");
        String allrecip="";

        //get emails for MT specific, SA specific and for MT-Option specific
        String MTemailRecipients="";
        if(MT != null) {
            MTemailRecipients=configDAO.getEmailrecipientsByMTName(MT);
            logger.debug("getEmailrecipientsByMTName " +MTemailRecipients);
            if(MTemailRecipients!=null)	allrecip=allrecip.concat(MTemailRecipients).concat(", ");
            //logger.debug("allrecip "+allrecip);
        }
        String SAemailRecipients="";
        if(SA != null) {
            String sa=SA;
            String[] eachSA = sa.split (",");
            for (int i=0; i < eachSA.length; i++){
                eachSA[i]=eachSA[i].trim();
                String SAemail=configDAO.getEmailrecipientsBySAName(eachSA[i]);
                logger.debug("SAName " +eachSA[i]+" getEmailrecipientsBySAName " +SAemail);
                if(SAemail!=null){
                    SAemailRecipients=SAemailRecipients.concat(SAemail).concat(", ");}
            }
            logger.debug("SAemailRecipients " +SAemailRecipients);
            if(SAemailRecipients!=null) allrecip=allrecip.concat(SAemailRecipients);
            logger.debug("allrecip "+allrecip);
        }

        if(L1name != null && L1 != null){
            for (int i=0; i < L1name.length; i++) {
                String L1PresetEmail = configDAO.getPresetEmailrecipients(L1name[i], L1[i], MT).concat(", ");
                if (L1PresetEmail != null) {
                    allrecip = allrecip.concat(L1PresetEmail);
                }
                //logger.debug("allrecip "+allrecip);
            }
        }
        else logger.debug("L1name or L1 is null");

        String presetEmailRecipientsL2="";
        if(L2name!=null) {
            if(L2 != null){
                if(L2.length != 0) {
                    for (int i=0; i < L2.length; i++){
                        String OptPresetEmail=configDAO.getPresetEmailrecipients(L2name[i],L2[i],MT);
                        if(OptPresetEmail!=null){
                            presetEmailRecipientsL2=presetEmailRecipientsL2.concat(OptPresetEmail).concat(", ");
                        }
                    }
                    logger.debug(presetEmailRecipientsL2);
                    if(presetEmailRecipientsL2!=null) allrecip=allrecip.concat(", ").concat(presetEmailRecipientsL2);
                }
                //else logger.debug("L2 length "+L2.length);
            }
        }

        //logger.debug("end allrecip "+allrecip);
        List<String> egroupslist = emailNotification.MatchAddresses(allrecip);

        //Map<String,Object> notificationModel = new HashMap<String, Object>();
        //notificationModel.put("emailrecipients",egroupslist);
        return egroupslist;
    }

    @GetMapping("searchEGroupByName")
    public String searchEGroupByName(FindEgroupByNameRequest request) {
        logger.trace("in search request:"+request.getName());
        FindEgroupByNameResponse resp = soapClient.searchEgroupByName(request);
        if(resp.getError()!=null) {
            return resp.getError().getCode()+" : "+resp.getError().getMessage();
        }
        return resp.getResult().getID().toString();
    }

    @GetMapping("checkMemberOfEgroup")
    public String checkMemberOfEgroup(FindEgroupByNameRequest request, HttpServletRequest httprequest) {
        String response = "Subscribe";
        FindEgroupByNameResponse resp = soapClient.searchEgroupByName(request);
        if(resp.getError()!=null) {
            return resp.getError().getCode()+" : "+resp.getError().getMessage();
        }
        String useremail= (String) httprequest.getAttribute("useremail");

        List<MemberType> memberlist = resp.getResult().getMembers();
        for (MemberType member : memberlist) {
            if (member.getType() != MemberTypeCode.STATIC_EGROUP && member.getEmail().equalsIgnoreCase(useremail)) {
                response = "Unsubscribe";
                break;
            } else if (member.getType() == MemberTypeCode.STATIC_EGROUP && !member.getName().equalsIgnoreCase("atlas-atlog")) {
                response = "NOT_MEMBER: You may receive the notification because you are member of the following sub-egroups: " + member.getName();
                break;
            }
        }

        return response;
    }

    @GetMapping("addEmailToEgroup")
    public String addEmailToEgroup(AddEgroupEmailMembersRequest request, HttpServletRequest httprequest) {
        String response ="Success";
        String useremail= (String) httprequest.getAttribute("useremail");
        AddEgroupEmailMembersResponse resp = soapClient.addEmailToEgroup(request, useremail);
        if(resp.getError()!=null) {
            logger.error("return error");
            return resp.getError().getCode()+" : "+resp.getError().getMessage();
        }
        if(resp.getWarnings()!=null && resp.getWarnings().size()!=0) {
            logger.error("return "+resp.getWarnings().size()+" warnings");
            List<ErrorType> warns =resp.getWarnings();
            String temp="";
            for (ErrorType item:warns) {
                logger.error("code: "+item.getCode()+", message: "+item.getMessage());
                temp+=item.getCode()+" "+item.getMessage()+" ";
            }
            response=temp;
        }
        return response;
    }

    @GetMapping("removeEmailFromEgroup")
    public String removeFromEgroup(RemoveEgroupMembersRequest request, HttpServletRequest httprequest) {
        String response= "Success";
        FindEgroupByNameRequest findreq = new FindEgroupByNameRequest();
        findreq.setName(request.getEgroupName());
        FindEgroupByNameResponse findresp = soapClient.searchEgroupByName(findreq);
        if (findresp.getError() != null) {
            logger.error("error on find");
            return findresp.getError().getCode() + " : " + findresp.getError().getMessage();
        }
        String useremail = (String) httprequest.getAttribute("useremail");
        List<MemberType> memberlist = findresp.getResult().getMembers();
        for (MemberType member : memberlist) {
           if (member.getType() != MemberTypeCode.STATIC_EGROUP && member.getEmail().equalsIgnoreCase(useremail)) {
                //member found. unsubscribe it
                logger.debug("found the member ID "+member.getID());
                RemoveEgroupMembersResponse removeresp = soapClient.removeFromEgroup(request, member.getID());
                if (removeresp.getError() != null) {
                    logger.error("return error");
                    return removeresp.getError().getCode() + " : " + removeresp.getError().getMessage();
                }
                if (removeresp.getWarnings() != null && removeresp.getWarnings().size() != 0) {
                    logger.error("return " + removeresp.getWarnings().size() + " warnings");
                    List<ErrorType> warns = removeresp.getWarnings();
                    String temp = "";
                    for (ErrorType item : warns) {
                        logger.error("code: " + item.getCode() + ", message: " + item.getMessage());
                        temp += item.getCode() + " " + item.getMessage() + " ";
                    }
                    response = temp;
                }
                break;
            }
        }
        return response;
    }

    @GetMapping("updateEntryStatus")
    public String updateEntryStatus(HttpServletRequest httprequest, @RequestParam("messID") long messID, @RequestParam("logbook") String logboookname, @RequestParam("newstatus") String newstatus) throws ParseException {
        logger.debug("Update status for message ID " + messID);
        String displayname= (String) httprequest.getAttribute("full-name");
        String changedBy;
        try {
            changedBy = messageDAO.updateMessageStatus(this.configDAO.getLogbookID(logboookname), messID, newstatus, displayname);
            logger.trace("ChangedBy: "+changedBy);

        }catch(EmptyResultDataAccessException | ParseException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }
        return changedBy;
    }

    @GetMapping("getRelatedLogs")
    public String getRelatedLogs(@RequestParam("messID") long messID, @RequestParam("logbook") String logboookname)
    {
        logger.trace("Get related logs list for message ID " + messID +" from logbook "+logboookname);
        String relatedLogs;
        try {
            relatedLogs = messageDAO.getRelatedLogs(this.configDAO.getLogbookID(logboookname), messID);
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return relatedLogs;
    }
    @GetMapping("updateRelatedLogs")
    public String updateRelatedLogs(@RequestParam("messID") long messID, @RequestParam("logbook") String logboookname, @RequestParam("elogs") String elogs)
    {
        logger.debug("Update related logs list for message ID " + messID);
        String s_elogs = InputSanitizer.sanitize(elogs);
        try {
            return messageDAO.updateRelatedLogs(this.configDAO.getLogbookID(logboookname), messID, s_elogs);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
    }

}