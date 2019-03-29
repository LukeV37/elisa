package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.model.*;
import atlas.tdaq.elisa.repository.ConfigDAO;
import atlas.tdaq.elisa.repository.ImageDatabase;
import atlas.tdaq.elisa.repository.MetadataDAO;
import atlas.tdaq.elisa.service.EmailNotification;
import atlas.tdaq.elisa.service.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

//import org.apache.commons.io.IOUtils;

@RestController
public class RestServerController {

	protected final Logger logger = LogManager.getLogger(getClass());
    //private int rlimit;
    private int xmonths;
    private int def_rlimit=500;
    private int def_xmonths=6;
    //private List<Entry> entrList;
    private List<String> mtlist,salist, saselected, attrib, attrib_values;
    private Hashtable<String, List<Entry>> userDefaultList = new Hashtable<String, List<Entry>>();
	private List<String> extra_columns = new ArrayList<String>();
	private String def_logbook;
	private Integer target=1;
	//private ImageDatabase imageDatabase;

	@Autowired
    private ConfigDAO configDAO;

	@Autowired
    private MetadataDAO metadataDAO;

	@Autowired
    private Utils utils;

	@Autowired
	private EmailNotification emailNotification;

	@Autowired
    private ImageDatabase imageDatabase;


    @GetMapping("retrieveSAbyMT")
    public Map<String,Object> retrieveSAbyMT(@RequestParam("mt_type") String mt_type)
            throws ServletException, IOException {
        logger.info("Get html request for SA for message type: "+mt_type);

        try {
            salist=configDAO.getSA();
            saselected=configDAO.getSA4MT(mt_type);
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
		logger.info("Get option type: attrib_name "+attrib_name +" opt_name "+opt_name);
		String elemType;
		try{
			elemType=configDAO.getOptionType(attrib_name, opt_name);
			logger.info("got option element type:"+elemType);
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
    public Map<String,Object> retrieveOptionPresetSA(@RequestParam("option_name") String option_name,@RequestParam("option_parent") String option_parent )
            throws ServletException, IOException {
        logger.info("Get request for SA for option: "+option_name);

        try {
            salist=configDAO.getSA();
            logger.debug("option_name "+option_name+" option_parent "+option_parent);
            saselected=configDAO.getPresetOptSA(option_name,option_parent);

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
        logger.info("Get request for preset subject for option: "+option_name);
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
        logger.debug("opt_parent "+opt_parent);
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
        logger.debug("Request to retrieve preset sub-option for option: "+option_name);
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
        logger.debug("Post html request to retrieve preset text for option: "+option_name);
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

        String template="";
        try{
            BufferedReader reader = new BufferedReader(new FileReader(template_location));
            StringBuilder sb = new StringBuilder();
            String line;
            while((line = reader.readLine())!= null){
                sb = sb.append(line).append('\n');
            }
            reader.close();
            template=sb.toString();
        }
        catch (Exception e){
            template="";e.printStackTrace();
        }
        logger.debug("final:"+template);
        return template;
    }

    @GetMapping("retrieveOptionDefaultValue")
    public String retrieveOptionDefaultValue(@RequestParam("option_name") String option_name)
    {
        logger.debug("Post html request to retrieve default value if any for option: "+option_name);
        String defval;
        try {
            defval=configDAO.getOptionDefaultValue(option_name);
        }catch(EmptyResultDataAccessException erDAE){
            logger.error("Exception in Controller: "+erDAE.getMessage());
            throw erDAE;
        }catch(DataAccessException eDAE){
            logger.error("Exception in Controller: "+eDAE.getMessage());
            throw eDAE;
        }
        return defval;
    }

    @GetMapping("checkNotificationConfig")
    public List<String> checkNotification(
            @RequestParam(value="MT[]",required=false) String MT,
            @RequestParam(value="SA[]",required=false) String SA,
            @RequestParam(value="L1name",required=false) String L1name,
            @RequestParam(value="L1",required=false) String L1,
            @RequestParam(value="L2name",required=false) String L2name,
            @RequestParam(value="L2[]",required=false) String[] L2)
            throws ServletException, IOException {
        logger.info("Request for checking email notification");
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
            String L1PresetEmail=configDAO.getPresetEmailrecipients(L1name,L1,MT).concat(", ");
            if(L1PresetEmail!=null){
                allrecip=allrecip.concat(L1PresetEmail);
            }
            //logger.debug("allrecip "+allrecip);
        }
        else logger.debug("L1name or L1 is null");

        String presetEmailRecipientsL2="";
        if(L2name!=null) {
            if(L2 != null){
                if(L2.length != 0) {
                    for (int i=0; i < L2.length; i++){
                        String OptPresetEmail=configDAO.getPresetEmailrecipients(L2name,L2[i],MT);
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

     /**
     * Attachment viewer
     * @param name: filename as appears in the database
     * @param fileID: the attachment ID as retrieved from the database
     * @param request: needed to get the attachment mimetype
     * @param response
     * @throws IOException
     */
    @GetMapping("attachment")
    public void viewAttachment(@RequestParam("name") String name, @RequestParam("fileID") String fileID, HttpServletRequest request, HttpServletResponse response)
    throws IOException {
    	ServletContext servletContext = request.getSession().getServletContext();
    	String mimetype = servletContext.getMimeType(name);
    	if(mimetype==null){
    		mimetype=imageDatabase.getAttachMimeType(fileID);
    	}
    	logger.debug("mimetype is "+mimetype);
		response.setContentType(mimetype);
    	imageDatabase.streamImage(fileID, response.getOutputStream());
    }

}