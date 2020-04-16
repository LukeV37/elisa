package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.model.*;
import atlas.tdaq.elisa.repository.*;
import atlas.tdaq.elisa.service.*;
import net.bytebuddy.dynamic.scaffold.MethodGraph;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.stereotype.Controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

//import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
//@RequestMapping("/")
public class WebServerController {

    protected final Logger logger = LogManager.getLogger(getClass());
    private int xmonths;
    private int def_rlimit = 500;
    private int def_xmonths = 6;
    //private List<Entry> entrList;
    private List<String> mtlist, salist, saselected, attrib, attrib_values;
    private Hashtable<String, List<Entry>> userDefaultList = new Hashtable<String, List<Entry>>();

    private List<String> extra_columns = new ArrayList<String>();
    private Integer target = 1;

    @Autowired
    private ConfigDAO configDAO;

    @Autowired
    private Utils utils;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmailUtils emailUtils;

    @Autowired
    private MessageDAO messageDAO;

    @GetMapping("/")
    public ModelAndView mainredirect()
    {
        return new ModelAndView("redirect:display");
    }

    public List<Image> getFiles(HttpServletRequest request) throws Exception {
        MultipartHttpServletRequest req = (MultipartHttpServletRequest) request;
        Image bean = null;
        List<Image> files = new ArrayList<Image>();

        final Map<String, MultipartFile> fileMap = req.getFileMap();
        for (final String key : fileMap.keySet()) {
            final Object value = fileMap.get(key);
            if (!(value instanceof MultipartFile)) {
                logger.info("fileMap entry isn't MultipartFile");
                continue;
            }
            final MultipartFile multipartFile = (MultipartFile) value;
            if (multipartFile.isEmpty()) {
                logger.info("empty multipart");
                continue;
            }
            logger.info(String.format(
                    "name: %s, originalFilename: %s, empty: %b, size: %d",
                    multipartFile.getName(), multipartFile
                            .getOriginalFilename(), multipartFile.isEmpty(),
                    multipartFile.getSize()));

            bean = new Image();
            bean.setFilename(multipartFile.getOriginalFilename().replaceAll(" ", "_"));
            bean.setSize(multipartFile.getSize());
            try {
                bean.setFile(multipartFile.getInputStream());
            } catch (IOException erDAE) {
                logger.error("Exception in Controller: " + erDAE.getMessage());
                throw erDAE;
            }
            files.add(bean);

        }
        return files;
    }

    /*
     * method to insert entries in the database.
     * binded object NewEntry has some minimal validation checks on MT, Subject, Author
     * binded object passed below has to have the same name as in jsp modelAttribute <form:form id="insertform" name="insert" action="insert" modelAttribute="ne" enctype="multipart/form-data">
     */
    @RequestMapping(value = "/insert", method = RequestMethod.POST)
    public ModelAndView insert(HttpServletRequest request, HttpServletResponse response, @Valid NewEntry ne)
            throws Exception {
        try {
            List<Image> imagelist = getFiles(request);
            for (Iterator<Image> it = (imagelist).iterator(); it.hasNext(); ) {
                Image file = it.next();
                logger.info(file.getFilename());
            }
            ne.setImagelist(imagelist);

            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            ne.setUser(username);

            logger.info(request.getRemoteAddr());
            String remHost = request.getRemoteAddr();
            ne.setHost_ip(remHost);
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        //TO DO: when to set it invalid??
        ne.setValid("valid");

        //html2markdown body before inserting to DB
        String markdown = utils.cleanhtml2markdown(ne.getBody());
        logger.debug("markdown text: " + markdown);
        ne.setBody(markdown);

        String[] sas = request.getParameterValues("insertSA");
        if (sas != null) {
            for (int i = 0; i < sas.length; i++) {
                logger.debug("insertSA: " + sas[i]);
            }
            //ne.setSa(sa);
            ne.setSaArr(sas);
        }
        try {
            List<Option> options = setOptionsFromRequestParameters(request,ne.getMt_type());
            ne.setOptions(new OptionList(options));
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        long nextidavailable = 0;
        try {
            nextidavailable = messageDAO.retrieveNextIdAvailable(configDAO.getInputLogbookID());
            logger.info("Next message id available is " + nextidavailable);
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        try {
            if (messageDAO.saveEntry(configDAO.getInputLogbookID(), nextidavailable, ne) == true) {
                /*websockets notification sent*/
                logger.info("I should send notification here");
                notificationService.notify("New entry available!");
            }
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        try {
            Message message = messageDAO.getMessage(configDAO.getInputLogbookID(), nextidavailable);
            emailUtils.createEmail(message);

        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        return new ModelAndView("redirect:display");
    }

    /**
     * Edit entry user request form
     *
     * @param messID:  the entry ID to edit
     * @param request: needed to get the user information from the header
     * @return editEntry.jsp view
     */
    @RequestMapping(value = "/edit/{messID:[0-9]+}", method = RequestMethod.GET)
    public ModelAndView editEntryIDForm(@PathVariable long messID, @RequestParam(value = "logbook", required = false) String logbookname, HttpServletRequest request) {

        Map<String, Object> entryModel = new HashMap<String, Object>();

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            logger.debug("use logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already meaning no web UI is started
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
            }
            logger.debug("use already set logbook:" + logbookname);
        }


        Entry entry = (Entry) messageDAO.getEntry(this.configDAO.getLogbookID(logbookname), messID);
        entry.setBody(messageDAO.decodeEntryBody(this.configDAO.getLogbookID(logbookname), messID, entry.getBody()));
        entryModel.put("editEntry", entry);

        //user information is set by the UserInterceptor running before any request handler.
        String username = (String) request.getAttribute("username");
        entryModel.put("editorUsername", username);
        entryModel.put("editorFullname", request.getAttribute("full-name"));

        return new ModelAndView("editEntry", entryModel);
    }

    /**
     * Edit entry
     *
     * @param request: needed to get all params
     * @param messID:  entry ID to edit
     * @return : redirect to main view
     * @throws ServletException
     * @throws IOException
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ModelAndView update(HttpServletRequest request, @RequestParam("messID") long messID, @RequestParam(value = "logbook", required = false) String logbookname)
            throws ServletException, IOException, Exception {

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            logger.debug("use logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already meaning no web UI is started
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
            }
            logger.debug("use already set logbook:" + logbookname);
        }

        if (Long.parseLong(request.getParameter("messID")) != 0) {  //update message id
            logger.info("in controller update message id= " + Long.parseLong(request.getParameter("messID")));

            Entry entry = (Entry) messageDAO.getEntry(this.configDAO.getLogbookID(logbookname), Long.parseLong(request.getParameter("messID")));

            List<Image> imagelist = getFiles(request);
            for (Iterator<Image> it = (imagelist).iterator(); it.hasNext(); ) {
                Image file = it.next();
                logger.info(file.getFilename());
            }
            entry.setImagelist(imagelist);

            if (request.getParameter("editBody") != null) {
                logger.info("in controller update.htm body " + request.getParameter("editBody") + "And timestamp automatic is:" + request.getParameter("insertAutomTimestamp"));
                String addBody = request.getParameter("editBody");
                if (request.getParameter("insertAutomTimestamp") != null) {
                    Calendar cal = Calendar.getInstance();
                    SimpleDateFormat sdf = new SimpleDateFormat("[dd-MM-YYYY HH:mm:ss]");
                    addBody = sdf.format(cal.getTime()) + "<br/>" + addBody;
                }
                String origBody = utils.markdown2html(entry.getBody());
                String html = origBody + "<br/>" + addBody;
                entry.setBody(utils.cleanhtml2markdown(html));
            } else {
                logger.debug("in controller update.htm body null");
            }

            try {
                messageDAO.updateEntry(configDAO.getLogbookID(logbookname), Long.parseLong(request.getParameter("messID")), entry);
                logger.info("email: " + request.getParameter("sendEmailNotification"));
	    	/*String requestURL = request.getRequestURL().toString();
	        if(requestURL!=null) logger.info("request.getRequestURL(): "+requestURL);
	        String baseURL="";
	        if(request.getServletPath()!=null) {
	        	logger.info("request.getServletPath(): "+request.getServletPath());      	
	        	baseURL=requestURL.substring(0,requestURL.indexOf(request.getServletPath()) );
	        	logger.info("baseURL: "+baseURL);
	        } */

                if (request.getParameter("sendEmailNotification") != null && request.getParameter("sendEmailNotification").equals("on")) {
                    Message message = messageDAO.getMessage(configDAO.getLogbookID(logbookname), messID);
                    emailUtils.createEmail(message);

                } else {
                    logger.info("Email notification is switched off for entry: " + Long.parseLong(request.getParameter("messID")));
                }
            } catch (EmptyResultDataAccessException erDAE) {
                logger.error("Exception in Controller: " + erDAE.getMessage());
                //throw erDAE;
            } catch (DataAccessException eDAE) {
                logger.error("Exception in Controller: " + eDAE.getMessage());
                throw eDAE;
            }
        } else {
            logger.error("in controller update messid null");
        }
        return new ModelAndView("redirect:display");
    }

    /**
     * Reply to entry ID user request form
     *
     * @param messID:  the entry to which the user wants to reply to
     * @param request: needed to get user information
     * @return replyToEntry.jsp view
     */
    @RequestMapping(value = "/replyTo/{messID:[0-9]+}", method = RequestMethod.GET)
    public ModelAndView replyToEntryIDForm(@PathVariable long messID, @RequestParam(value = "logbook", required = false) String logbookname, HttpServletRequest request) {
        logger.info("in replyTo form " + messID);
        Map<String, Object> entryModel = new HashMap<String, Object>();

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            logger.debug("use logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already meaning no web UI is started
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
            }
            logger.debug("use already set logbook:" + logbookname);
        }

        //user information is set by the UserInterceptor running before any request handler.
        String username = (String) request.getAttribute("username");
        entryModel.put("userLogged", username);
        entryModel.put("reply_author", request.getAttribute("full-name"));

        Entry entry = (Entry) messageDAO.getEntry(this.configDAO.getLogbookID(logbookname), messID);
        entry.setBody(messageDAO.decodeEntryBody(this.configDAO.getLogbookID(logbookname), messID, entry.getBody()));

        entryModel.put("replyToEntry", entry);
        String saStringsel = entry.getSystemAffected();

        entryModel.put("sasel", saStringsel);

        try {
            salist = this.configDAO.getSA();
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        entryModel.put("salist", salist);
        return new ModelAndView("replyToEntry", entryModel);
    }


    /**
     * Actual method to submit the reply
     *
     * @param messID:  entry id to which user wants to reply to
     * @param request
     * @param response
     * @return
     * @throws ServletException
     * @throws IOException
     * @throws Exception
     */
    @RequestMapping(value = "/reply", method = RequestMethod.POST)
    public ModelAndView reply(@RequestParam("messID") long messID, @RequestParam(value = "logbook", required = false) String logbookname, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, Exception {
        logger.info("in submit reply.htm");

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            logger.debug("use logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already meaning no web UI is started
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
            }
            logger.debug("use already set logbook:" + logbookname);
        }

        if (Long.parseLong(request.getParameter("messID")) != 0) {  //update message id
            long replytoID = Long.parseLong(request.getParameter("messID"));
            logger.info("in controller reply mess id " + replytoID);
            Entry entry = (Entry) messageDAO.getEntry(this.configDAO.getLogbookID(logbookname), replytoID);

            List<Image> imagelist = getFiles(request);
            for (Iterator<Image> it = (imagelist).iterator(); it.hasNext(); ) {
                Image file = it.next();
                logger.info(file.getFilename());
            }
            entry.setImagelist(imagelist);

            if (request.getParameter("replyToBody") != null) {
                logger.info("in controller reply.htm body " + request.getParameter("replyToBody"));
                entry.setBody(utils.cleanhtml2markdown(request.getParameter("replyToBody")));
            }

            String[] sas = request.getParameterValues("replyToSA");
        	if (sas != null) {
            	for (int i = 0; i < sas.length; i++) {
                	logger.debug("replySA: " + sas[i]);
            	}
            	entry.setSaArr(sas);
            } else {
                logger.error("Data Validation error: SA=null");
                throw new Exception("Data Validation error: reply entry SystemAffected is NULL");
            }

            if (request.getParameter("replyToAuthor") != null) {
                logger.info("in controller reply.htm author " + request.getParameter("replyToAuthor"));
                entry.setAuthor(request.getParameter("replyToAuthor"));
            } else {
                logger.error("Data Validation error: replyToAuthor=NULL");
                throw new Exception("Data Validation error: reply entry Author is NULL");
            }
            if (request.getParameter("replyToSubject") != null) {
                entry.setSubject(request.getParameter("replyToSubject"));
            } else {
                logger.error("Data Validation error: replyToSubject=NULL");
                throw new Exception("Data Validation error: reply entry Subject is NULL");
            }

            if (request.getParameter("replyToStatus") != null) {
                entry.setStatus(request.getParameter("replyToStatus"));
            } else {
                logger.error("Data Validation error: replyToStatus=NULL");
                throw new Exception("Data Validation error: reply entry Status is NULL");
            }

            try {
                List<Option> options = setOptionsFromRequestParameters(request,entry.getMessageType());
				entry.setOptions(new OptionList(options));
            } catch (EmptyResultDataAccessException erDAE) {
                logger.error("Exception in Controller: " + erDAE.getMessage());
                throw erDAE;
            } catch (DataAccessException eDAE) {
                logger.error("Exception in Controller: " + eDAE.getMessage());
                throw eDAE;
            } catch (Exception e) {
                logger.error("Other exception: " + e.getMessage());
                throw e;
            }

            String username = (String) request.getAttribute("username");
            entry.setUsername(username);

            //logger.info(request.getRemoteAddr());
            entry.setHost_ip(request.getRemoteAddr());
            try {

                logger.debug("which status now before reply " + entry.getStatus());
                long nextidavailable = messageDAO.retrieveNextIdAvailable(configDAO.getLogbookID(logbookname));
                //update the ATL2_MID_SEQUENCE immediately after getting a next ID.
                logger.info("Next message id available is " + nextidavailable);
                if (messageDAO.replyToEntry(configDAO.getLogbookID(logbookname), replytoID, nextidavailable, entry) == true) {
                    /*websockets notification sent*/
                    logger.info("I should send notification here");
                    notificationService.notify("New entry available!");
				/*String requestURL = request.getRequestURL().toString();
		        if(requestURL!=null) logger.info("request.getRequestURL(): "+requestURL);
		        String baseURL="";
		        if(request.getServletPath()!=null) {
		        	logger.info("request.getServletPath(): "+request.getServletPath());      	
		        	baseURL=requestURL.substring(0,requestURL.indexOf(request.getServletPath()) );
		        	logger.info("baseURL: "+baseURL);
		        } */
                    Message message = messageDAO.getMessage(configDAO.getLogbookID(logbookname), nextidavailable);
                    emailUtils.createEmail(message);
                }
            } catch (EmptyResultDataAccessException erDAE) {
                logger.error("Exception in Controller: " + erDAE.getMessage());
                //throw erDAE;
            } catch (DataAccessException eDAE) {
                logger.error("Exception in Controller: " + eDAE.getMessage());
                throw eDAE;
            } catch (Exception e) {
                logger.error("Other exception: " + e.getMessage());
                throw e;
            }

        } else {
            logger.error("in controller reply.htm messid null");
        }

        return new ModelAndView("redirect:display");
    }

    /**
     * Display thread ID
     *
     * @param messID: the message ID to expand in the threaded view.
     * @param target: 1 if open a new page; 0 if open in a tab in ELisA app
     * @return
     */
    @RequestMapping("/display/{messID:[0-9]+}")
    public ModelAndView displayEntryID(@PathVariable long messID, @RequestParam(value = "target", required = false) Integer target, @RequestParam(value = "logbook", required = false) String logbookname, HttpServletRequest request) {
        logger.info("messId:" + messID + "in logbook: "+ logbookname+ " to display in:" + target);
        long threadID;

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            logger.debug("use logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already meaning no web UI is started
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
            }
            logger.debug("use already set logbook:" + logbookname);
        }

        try {
            threadID = messageDAO.getEntryThID(this.configDAO.getLogbookID(logbookname), messID);
            logger.info("Get threadID " + threadID +" from logbook "+ this.configDAO.getLogbookID(logbookname));
        } catch (EmptyResultDataAccessException erDAE) {
            logger.info(erDAE.getMessage());
            throw new NoMessageFoundException("No message found with id " + messID);
        }

        long startTime = System.currentTimeMillis();
        List<Entry> thread_list = messageDAO.getThreadID(this.configDAO.getLogbookID(logbookname), threadID);
        for (Iterator<Entry> thit = (thread_list).iterator(); thit.hasNext(); ) {
            Entry thit_obj = thit.next();
            thit_obj.setBody(messageDAO.decodeEntryBody(this.configDAO.getLogbookID(logbookname), thit_obj.getId(), thit_obj.getBody()));
        }
        logger.info("Time to decode entry text: " + (double) (System.currentTimeMillis() - startTime) / 1000 + " sec");
        Map<String, Object> entryModel = new HashMap<String, Object>();
        entryModel.put("threadList", thread_list);
        entryModel.put("target", target);
        entryModel.put("expand", messID);
        entryModel.put("threadID", threadID);

        return new ModelAndView("viewThread", entryModel);
    }

    /**
     * Display next thread ID (newer in time)
     *
     * @param currentThreadID: the ID of the current thread
     * @param target:          1 if open a new page; 0 if open in a tab in ELisA app
     * @return
     */
    @RequestMapping("displayNextThreadID.htm")
    public ModelAndView displayNextThreadID(HttpServletRequest request, @RequestParam("currentThreadID") long currentThreadID, @RequestParam(value = "target", required = true) Integer target) {
        TreeMap<Date, Long> threadIds = (TreeMap<Date, Long>) request.getSession().getAttribute("threadIdsArray");
        //System.out.println(threadIds.size()+" "+currentThreadID);
        long nextThID = 0;
        for (Map.Entry<Date, Long> entry : threadIds.entrySet()) {
            //System.out.println(entry.getValue());
            if (entry.getValue().equals(currentThreadID)) {
                nextThID = threadIds.lowerEntry(entry.getKey()).getValue();
                break;
            }
        }
        //logger.info(nextThID);
        return new ModelAndView("redirect:display/" + nextThID + "?target=" + target);
    }

    /**
     * Display previous thread ID (meaning older in time)
     *
     * @param currentThreadID: the ID of the current thread
     * @param target:          1 if open a new page; 0 if open as a tab
     * @return
     */
    @RequestMapping("displayPrevThreadID.htm")
    public ModelAndView displayPrevThreadID(HttpServletRequest request, @RequestParam("currentThreadID") long currentThreadID, @RequestParam(value = "target", required = true) Integer target) {
        TreeMap<Date, Long> threadIds = (TreeMap<Date, Long>) request.getSession().getAttribute("threadIdsArray");
        //System.out.println(threadIds.size()+" "+currentThreadID);
        long prevThID = 0;
        for (Map.Entry<Date, Long> entry : threadIds.entrySet()) {
            //logger.debug(entry.getValue());
            if (entry.getValue().equals(currentThreadID)) {
                prevThID = threadIds.higherEntry(entry.getKey()).getValue();
                break;
            }
        }
        //logger.info(nextThID);
        return new ModelAndView("redirect:display/" + prevThID + "?target=" + target);

    }

    @RequestMapping("search.htm")
    public ModelAndView search(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (extra_columns.size() != 0) {
            extra_columns.clear();
        }

        String lastXmonths = request.getParameter("lastXmonths");
        if (lastXmonths == null) {
            request.getSession().setAttribute("lastXmonths1", "");
            request.getSession().setAttribute("lastXmonths3", "");
            request.getSession().setAttribute("lastXmonths6", "");
            request.getSession().setAttribute("lastXmonths12", "");
        } else {
            if (lastXmonths.equals("1")) request.getSession().setAttribute("lastXmonths1", "checked");
            else request.getSession().setAttribute("lastXmonths1", "");
            if (lastXmonths.equals("3")) request.getSession().setAttribute("lastXmonths3", "checked");
            else request.getSession().setAttribute("lastXmonths3", "");
            if (lastXmonths.equals("6")) request.getSession().setAttribute("lastXmonths6", "checked");
            else request.getSession().setAttribute("lastXmonths6", "");
            if (lastXmonths.equals("12")) request.getSession().setAttribute("lastXmonths12", "checked");
            else request.getSession().setAttribute("lastXmonths12", "");
        }
        if (lastXmonths != null) {
            //logger.info("change to: "+lastXmonths);
            xmonths = Integer.parseInt(lastXmonths);
            messageDAO.addFilter("lastXmonths", xmonths);
        } else xmonths = 0;
    	/*String rowlimit=request.getParameter("rowlimit");
    	if(rowlimit!=null){
    		logger.info("rowlimit: "+rowlimit);
    		rlimit=Integer.parseInt(rowlimit); 		
    	}
    	else rlimit=0;*/

        String fromfield = request.getParameter("from");
        if (fromfield == null) {
            fromfield = "";
        } else {
            request.getSession().setAttribute("from", fromfield);
        }

        String tofield = request.getParameter("to");
        if (tofield == null) {
            tofield = "";
        } else {
            request.getSession().setAttribute("to", tofield);
        }

        if (fromfield != "" && tofield != "") {
            logger.info("from: " + fromfield + " to: " + tofield);
            messageDAO.addFilter(fromfield, tofield);
        }

        String authorfield = request.getParameter("author");
        if (authorfield == null) authorfield = "";
        request.getSession().setAttribute("author", authorfield);
        if (authorfield != "") {
            logger.info("author: " + authorfield);
            messageDAO.addFilter("author", authorfield);
        }

        String userfield = request.getParameter("user");
        if (userfield == null) userfield = "";
        request.getSession().setAttribute("user", userfield);
        if (userfield != "") {
            logger.info("user: " + userfield);
            messageDAO.addFilter("user", userfield);
            extra_columns.add("username");
        }

        String statusfield = request.getParameter("status");
        if (statusfield == null) {
            request.getSession().setAttribute("open", "");
            request.getSession().setAttribute("closed", "");
        } else {
            if (statusfield.equals("open")) request.getSession().setAttribute("open", "checked");
            else request.getSession().setAttribute("open", "");
            if (statusfield.equals("closed")) request.getSession().setAttribute("closed", "checked");
            else request.getSession().setAttribute("closed", "");
        }
        //System.out.println("who wasChecked="+request.getSession().getAttribute("open"));
        //System.out.println("who wasChecked="+request.getSession().getAttribute("closed"));

        if (statusfield != null) {
            logger.info("status: " + statusfield);
            messageDAO.addFilter("status", statusfield);
            //extra_columns.add("status");
        }

        //get Subject filter
        String subjectfield = request.getParameter("subject");
        if (subjectfield == null) subjectfield = "";
        request.getSession().setAttribute("subject", subjectfield);
        if (subjectfield != "") {
            logger.info("subject filter: " + subjectfield);
            messageDAO.addFilter("subject", subjectfield);
        }

        //get free text filter
        String bodyfield = request.getParameter("filterbody");
        if (bodyfield == null) bodyfield = "";
        request.getSession().setAttribute("filterbody", bodyfield);
        if (bodyfield != "") {
            logger.info("free text filter: " + bodyfield);
            messageDAO.addFilter("filterbody", bodyfield);
        }

        String[] mtfields = request.getParameterValues("messType");
        //if(mtfields==null) {request.getSession().setAttribute("selected","");}
        //else {  request.getSession().setAttribute("selected",mtfields);}

        if (mtfields != null) {
            messageDAO.addFilter("messType", mtfields);
        }
        //System.out.println("MT selected="+request.getSession().getAttribute("selected"));


        String[] safields = request.getParameterValues("sysAff");
        if (safields != null) {
            for (int i = 0; i < safields.length; i++) {
                logger.info("filter SA: " + safields[i]);
            }
            messageDAO.addFilter("sysAff", safields);
        }


        try {
            List<String> myCollection = new ArrayList<String>();

            String[] opt1_list = request.getParameterValues("level1mt");
            if (opt1_list != null) {
                for (int i = 0; i < opt1_list.length; i++) {
                    String opt1 = opt1_list[i];
                    if (opt1 != null && !opt1.equals("*")) {
                        String tmp = this.configDAO.getOptionAttrName(mtfields[0], opt1, null);
                        logger.info(tmp);
                        myCollection.add(tmp + "=" + opt1);
                    } else {
                        List attrlist = this.configDAO.getL1OptionsByMT(mtfields[0]);
                        for (Iterator it = attrlist.iterator(); it.hasNext(); ) {
                            String it_next = it.next().toString();
                            logger.debug("Attrlist for level1mt is:" + it_next);
                            /**
                             * FIX 1
                             *
                             * The substring is removed to prevent the out of index.
                             * To my understanding, the filtering is ok without it, but
                             * is to be understood why the substring was here originally.
                             * May be some special case?
                             *
                             *  luca
                             *
                             *  This bug is a leftover from the time the attributes had different syntax when read from the database.
                             *  alina
                             */
                            String un_attrib = it_next;//it_next.substring(10, it_next.length()-1);

                            /**
                             * FIX 2
                             * '*' is not working ok with oracle as wild card for all field
                             *
                             * Fix: Adding attribute to filter only if it's specified by user
                             */
                            if (!opt1.equals("*"))
                                myCollection.add(un_attrib + "=" + opt1);
                        }

                    }

                    String[] opt2_list = request.getParameterValues("level2mt");
                    if (opt2_list != null) {
                        for (int j = 0; j < opt2_list.length; j++) {
                            String opt2 = opt2_list[j];
                            if (opt2 != null) {
                                String tmp = this.configDAO.getOptionAttrName(mtfields[0], opt2, opt1);
                                logger.info(tmp);
                                myCollection.add(tmp + "=" + opt2);
                            }
                        }
                    }
                }
            }
            String[] textbox_attr_l1 = request.getParameterValues("level1mt_attr");
            if (textbox_attr_l1 != null) {
                for (int k = 0; k < textbox_attr_l1.length; k++) {
                    logger.info("this is a textbox attr name: " + textbox_attr_l1[k]);
                    String textbox_value = request.getParameter(textbox_attr_l1[k]);
                    logger.info("this is a textbox value: " + textbox_value);
                    myCollection.add(textbox_attr_l1[k] + "_TEXTBOX" + "=" + textbox_value);
                }
            }
            String[] textbox_attr_l2 = request.getParameterValues("level2mt_attr");
            if (textbox_attr_l2 != null) {
                for (int k = 0; k < textbox_attr_l2.length; k++) {
                    String textbox_value = request.getParameter(textbox_attr_l2[k]);
                    logger.info("this is a textbox attr name: " + textbox_attr_l2[k]);
                    logger.info("this is a textbox value: " + textbox_value);
                    myCollection.add(textbox_attr_l2[k] + "_TEXTBOX" + "=" + textbox_value);
                }
            }

            Set<String> myCollectionSet = new LinkedHashSet<String>(myCollection);

            for (Iterator<String> i = myCollectionSet.iterator(); i.hasNext(); ) {
                String optnameval = (String) i.next();
                logger.debug("each opt in collection " + optnameval);
                String[] optsplit = optnameval.split("=");
                logger.info(optsplit[0].toUpperCase() + " and the value " + optsplit[1]);
                if (optsplit[0].contains("_TEXTBOX")) {
                    optsplit[0] = optsplit[0].substring(0, optsplit[0].length() - 8);
                    messageDAO.addFilter("opt_attr_txt", optsplit[0] + "=" + optsplit[1]);
                } else {
                    messageDAO.addFilter("opt_attr", optnameval);
                }
                if (i.hasNext() == false) {
                    extra_columns.add(optsplit[0]);
                }
            }
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }

        try {
            List<Entry> entrList = messageDAO.getEntriesWithFilter(this.configDAO.getInputLogbookID(), extra_columns);
            logger.info("extra cols added " + extra_columns.size());
            request.getSession().setAttribute("cols", extra_columns);
            this.userDefaultList.put(SecurityContextHolder.getContext().getAuthentication().getName(), entrList);

        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }

        return new ModelAndView("redirect:display?search_on=" + true);
    }


    /**
     * Request to get the default main view
     *
     * @param logbookname: if null, default is set to ATLAS
     * @param search_on:   default false, if is a redirect from Advanced Search tab search_on=true
     * @param request
     * @param response
     * @return viewList.jsp view
     */
    @RequestMapping(value = "/display", method = RequestMethod.GET)
    public ModelAndView defaultList(@RequestParam(value = "logbook", required = false) String logbookname, @RequestParam(value = "search_on", required = false) boolean search_on, HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Cache-Control", "max-age=0, no-cache, no-store");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "Thu, 01 Jan 1970 00:00:00 GMT");
        Map<String, Object> myModel = new HashMap<String, Object>();

        String serverIP = request.getLocalAddr();
        logger.info("serverIP " + serverIP);

        //get the logbook name from the request url or from mail_link definition; else hardcode to ATLAS
        if (logbookname != null) {
            configDAO.setInputLogbookname(logbookname);
            logger.info("set logbook:" + logbookname);
        } else {
            logbookname = configDAO.getInputLogbookname();
            //if not set already
            if (logbookname == null) {
                //get the setting from mail_link - a default LOGBOOK per host
                List<String> maillinks = configDAO.getAllMailLink();
                if(maillinks!=null) {
                    //find first occurence in the list of mail_links that contains the serverName
                    Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
                    if(result.isPresent()) {
                        logbookname = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
                    }
                    else logbookname = "ATLAS";
                }
                else
                    logbookname = "ATLAS";
                configDAO.setInputLogbookname(logbookname);
            }
            logger.info("get logbook:" + logbookname);
        }

        //just for info purpose print baseURL; will be passed to Email object in insert, update and replyTo methods
    	/*String requestURL = request.getRequestURL().toString();
        if(requestURL!=null) logger.debug("request.getRequestURL(): "+requestURL);
        String baseURL="";
        if(request.getServletPath()!=null) {
        	//logger.debug("request.getServletPath(): "+request.getServletPath());
        	baseURL=requestURL.substring(0,requestURL.indexOf(request.getServletPath()) );
        	//logger.debug("baseURL: "+baseURL);
        } */

        //user information is set by the UserInterceptor running before any request handler.
        String username = (String) request.getAttribute("username");
        myModel.put("userLogged", username);

        logger.debug(request.getRemoteAddr());
        myModel.put("remHost", request.getRemoteAddr());

        myModel.put("authorName", request.getAttribute("full-name"));

        //String  startTime= (new Date()).toString();
        //logger.info("Start render the view at: " + startTime);

        try {
            List<Entry> entrList = new ArrayList<Entry>();
            if (search_on == true) {
                //look in the hashTable for last entrList for a given user
                if (this.userDefaultList.containsKey(username) == false) {
                    logger.info("search=on No entries list available yet for user '" + username + "', get data from DB.");
                } else {
                    logger.info("Use existing entries list for user '" + username + "'.");
                }
            } else {
                logger.info("No entries list available yet for user '" + username + "', get data from DB.");
                entrList = messageDAO.getAllList(configDAO.getInputLogbookID(), this.def_xmonths, this.def_rlimit);
                this.userDefaultList.put(username, entrList);
            }
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }

        //myModel.put("entries",entrList);

        try {
            mtlist = this.configDAO.getMT();
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        myModel.put("mt_list", mtlist);


        try {
            // If salist is already filled in when starting the app, it will not be called again.
            // In case user accesses another logbook using a request parameter, the SA will not be filled accordingly.
            salist = this.configDAO.getSA();
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }

        myModel.put("salist", salist);

        myModel.put("ne", new NewEntry());
        String now = (new Date()).toString();
        //logger.info("Finish render the list view at: " + now);
        myModel.put("now", now);
        if (request.getSession().getAttribute("cols") == null) extra_columns.clear();
        logger.info("extra cols " + extra_columns.size());
        myModel.put("addCols", extra_columns);
        myModel.put("logbookName", logbookname);
        return new ModelAndView("viewList", myModel);

    }

    /**
     * get the entries list, build the list of Object for the DT and return it in json format.
     *
     * @return
     * @throws ServletException
     * @throws IOException
     * @throws ParseException
     */
    @RequestMapping(value = "entries2json.htm", method = RequestMethod.GET)
    public @ResponseBody
    List<Object> entries2json(HttpServletRequest request, @RequestParam("view_type") String view_type) throws ServletException, IOException, ParseException {
        logger.info("getEntries on view: " + view_type + " " + (new Date()).toString());
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //if(userDefaultList.get(username)==null){
        //logger.info("No entries list available yet for user '"+username+"', get data from DB.");
        //entrList=messageDAO.getDisplayEntries(this.configDAO.getInputLogbookID(),this.def_xmonths,this.def_rlimit);
        //replace last search result
        //userDefaultList.put(username, entrList);
        //}
        //else {
        //logger.info("Use existing entries list for user '"+username+"'.");
        List<Entry> locallist = new ArrayList<Entry>();
        if (this.userDefaultList.containsKey(username)) {
            locallist.addAll((List<Entry>) this.userDefaultList.get(username.toString()));
            //System.out.println("locallist "+this.userDefaultList.get(username.toString()).size());
            //for(int i=0;i<this.userDefaultList.get(username.toString()).size();i++){
            //System.out.println("locallist "+this.userDefaultList.get(username.toString()).get(i).getDateTime());
            //}
        }
        //}

        logger.info("get extra cols " + extra_columns.size());

        List<Object> entrObjList = new ArrayList<Object>();
        //process the entrList differently depending on the view_type
        if (view_type.equals("flat")) {
            long start = System.currentTimeMillis();
            for (Iterator<Entry> it = locallist.iterator(); it.hasNext(); ) {
                Entry one = (Entry) it.next();

                one.setBody(utils.markdownUnescaping(one.getBody()));
                String displayicons = "<img class=\"imgdetail\" src=\"images/details_open.png\">";
                if (one.getHasAttachments() == true) {
                    displayicons = "<img class=\"imgdetail\" src=\"images/details_open.png\"><img src=\"images/attachment.png\">";
                }
                if (extra_columns != null && extra_columns.size() == 2) {
                    Object oneObj[] = {
                            one.getThreadHead(),    //0
                            one.getHasReplies(),    //1
                            one.getReplyTo(),        //2
                            displayicons,            //3
                            one.getId(),            //4
                            one.getDateTime(),        //5
                            one.getStatus(),        //6
                            one.getAuthor(),        //7
                            one.getSubject(),        //8
                            one.getMessageType(),    //9
                            one.getSystemAffected(),    //10
                            one.getBody(),                    //11
                            one.getUsername(),        //12
                            one.getExtraAttribute()};    //13
                    entrObjList.add(oneObj);
                } else if (extra_columns != null && extra_columns.size() == 1 && extra_columns.get(0).equals("username")) {
                    Object oneObj[] = {
                            one.getThreadHead(),    //0
                            one.getHasReplies(),    //1
                            one.getReplyTo(),        //2
                            displayicons,            //3
                            one.getId(),            //4
                            one.getDateTime(),        //5
                            one.getStatus(),        //6
                            one.getAuthor(),        //7
                            one.getSubject(),        //8
                            one.getMessageType(),    //9
                            one.getSystemAffected(), //10
                            one.getBody(),                    //11
                            one.getUsername()};         //12
                    entrObjList.add(oneObj);
                } else if (extra_columns != null && extra_columns.size() == 1 && extra_columns.get(0).equals("username") == false) {
                    Object oneObj[] = {
                            one.getThreadHead(),    //0
                            one.getHasReplies(),    //1
                            one.getReplyTo(),        //2
                            displayicons,            //3
                            one.getId(),            //4
                            one.getDateTime(),        //5
                            one.getStatus(),        //6
                            one.getAuthor(),        //7
                            one.getSubject(),        //8
                            one.getMessageType(),        //9
                            one.getSystemAffected(),    //10
                            one.getBody(),                        //11
                            one.getExtraAttribute()};    //12
                    entrObjList.add(oneObj);
                } else {
                    Object oneObj[] = {
                            one.getThreadHead(),        //0
                            one.getHasReplies(),        //1
                            one.getReplyTo(),            //2
                            displayicons,                //3
                            one.getId(),                //4
                            one.getDateTime(),            //5
                            one.getStatus(),            //6
                            one.getAuthor(),            //7
                            one.getSubject(),            //8
                            one.getMessageType(),        //9
                            one.getSystemAffected(),    //10
                            one.getBody()                //11
                    };
                    entrObjList.add(oneObj);
                }
            }
            logger.info("time to build json flat OBJ: " + (double) (System.currentTimeMillis() - start) / 1000 + " sec");
        } else if (view_type.equals("thread")) {
            long start = System.currentTimeMillis();
            //TO DO: temporary workaround for the corrupted flat list
            try {
                //delay the execution by 500 ms, enough for the flat view to be rendered
                Thread.sleep(500);

                //compute array of threadID's to be used to navigate through the threads in the DisplayThread tab
                //put them in an ordered map by date.
                TreeMap<Date, Long> threadIds = new TreeMap<Date, Long>();
                long prevThID;
                for (Iterator<Entry> it = locallist.iterator(); it.hasNext(); ) {
                    Entry one = (Entry) it.next();
                    //keep previous threadID for comparison
                    prevThID = one.getThreadHead();
                    //System.out.println(prevThID);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                    int i = 0;
                    for (Iterator<Entry> itt = locallist.iterator(); itt.hasNext(); ) {
                        Entry tt = (Entry) itt.next();
                        if (prevThID == tt.getThreadHead() && prevThID != tt.getId()) {
                            i++;
                            Date date1 = sdf.parse(one.getDateTime().toString());
                            Date date2 = sdf.parse(tt.getDateTime().toString());
                            //set the DateTime for the threadHead with the DateTime of the last reply
                            if (date1.before(date2)) {
                                //System.out.println("Date1 is before Date2");
                                one.setDateTime(date2);
                                //set text to display as the last reply text.
                                one.setBody(utils.markdownUnescaping(tt.getBody()));
                                //set the author as the author of the last reply
                                one.setAuthor(tt.getAuthor());
                                //set the SA as the SA of the last reply
                                one.setSystemAffected(tt.getSystemAffected());
                            }
                            one.setHasReplies(i);
                        }
                    }
                    if (one.getThreadHead() == one.getId()) {
                        Date date1 = sdf.parse(one.getDateTime().toString());
                        threadIds.put(date1, one.getThreadHead());

                        String displayicons = "";
                        if (one.getHasReplies() != 0) {
                            displayicons = "<img class=\"threadexpand\" src=\"images/toggle-expand-dark.png\">";
                        } else {
                            displayicons = "<img class=\"threadexpand\" src=\"images/toggle-expand-dark.png\" style=\"visibility:hidden;\">";
                        }
                        if (one.getHasAttachments() == true) {
                            displayicons += "<img src=\"images/attachment.png\">";
                        }
                        if (extra_columns != null && extra_columns.size() == 2) {
                            Object oneObj[] = {
                                    one.getThreadHead(),    //0
                                    one.getHasReplies(),    //1
                                    one.getReplyTo(),        //2
                                    displayicons,            //3
                                    one.getId(),            //4
                                    one.getDateTime(),        //5
                                    one.getStatus(),        //6
                                    one.getAuthor(),        //7
                                    one.getSubject(),        //8
                                    one.getMessageType(),    //9
                                    one.getSystemAffected(),    //10
                                    one.getBody(),                    //11
                                    one.getUsername(),        //12
                                    one.getExtraAttribute()};    //13
                            entrObjList.add(oneObj);
                        } else if (extra_columns != null && extra_columns.size() == 1 && extra_columns.get(0).equals("username")) {
                            Object oneObj[] = {
                                    one.getThreadHead(),    //0
                                    one.getHasReplies(),    //1
                                    one.getReplyTo(),        //2
                                    displayicons,            //3
                                    one.getId(),            //4
                                    one.getDateTime(),        //5
                                    one.getStatus(),        //6
                                    one.getAuthor(),        //7
                                    one.getSubject(),        //8
                                    one.getMessageType(),    //9
                                    one.getSystemAffected(), //10
                                    one.getBody(),                    //11
                                    one.getUsername()};         //12
                            entrObjList.add(oneObj);
                        } else if (extra_columns != null && extra_columns.size() == 1 && extra_columns.get(0).equals("username") == false) {
                            Object oneObj[] = {
                                    one.getThreadHead(),    //0
                                    one.getHasReplies(),    //1
                                    one.getReplyTo(),        //2
                                    displayicons,            //3
                                    one.getId(),            //4
                                    one.getDateTime(),        //5
                                    one.getStatus(),        //6
                                    one.getAuthor(),        //7
                                    one.getSubject(),        //8
                                    one.getMessageType(),        //9
                                    one.getSystemAffected(),    //10
                                    one.getBody(),                    //11
                                    one.getExtraAttribute()};    //12
                            entrObjList.add(oneObj);
                        } else {
                            Object oneObj[] = {
                                    one.getThreadHead(),        //0
                                    one.getHasReplies(),        //1
                                    one.getReplyTo(),            //2
                                    displayicons,                //3
                                    one.getId(),                //4
                                    one.getDateTime(),            //5
                                    one.getStatus(),            //6
                                    one.getAuthor(),            //7
                                    one.getSubject(),            //8
                                    one.getMessageType(),        //9
                                    one.getSystemAffected(),    //10
                                    one.getBody()                //11
                            };
                            entrObjList.add(oneObj);
                        }
                    }
                }
                logger.info("how many threads " + threadIds.size());
                threadIds = reverseChrono(threadIds);
        	/*for(Map.Entry<Date, Long> entry : threadIds.entrySet()){
        		System.out.println(entry.getValue());
        	}*/
                request.getSession().setAttribute("threadIdsArray", threadIds);
                logger.info("time to build json thread OBJ: " + (double) (System.currentTimeMillis() - start) / 1000 + " sec");
            } catch (InterruptedException ie) {
                //If this thread was intrerupted by another thread
                logger.error(ie);
            }
        } else
            logger.error("Not known view type specified");
        logger.info("end getEntries view: " + view_type + " " + (new Date()).toString());
        return entrObjList;
    }

    /*
     * order map of threadIds in reverse chronological order
     */
    private static TreeMap<Date, Long> reverseChrono(Map<Date, Long> input) {
        TreeMap<Date, Long> chronomap = new TreeMap<Date, Long>(Collections.reverseOrder());
        chronomap.putAll(input);
        return chronomap;
    }


    @RequestMapping("detailEntry.htm")
    public ModelAndView detailEntry(@RequestParam("messID") long messID)
            throws ServletException, IOException {
        logger.info("Post html request for details for message: " + messID);
        Entry entryDetails = (Entry) messageDAO.getEntry(this.configDAO.getInputLogbookID(), messID);
        entryDetails.setBody(messageDAO.decodeEntryBody(this.configDAO.getInputLogbookID(), messID, entryDetails.getBody()));

        List<Attachment> images = entryDetails.getAttachmentData();
        //System.out.println("how many attachments: "+entryDetails.getAttachmentData().size());
        Map<String, Object> detailsModel = new HashMap<String, Object>();
        detailsModel.put("entry", entryDetails);
        detailsModel.put("images", images);

        return new ModelAndView("details", detailsModel);
    }

    @RequestMapping("emptyList.htm")
    public ModelAndView emptyList(@RequestParam(value = "logbook", required = false) String logbookname)
            throws ServletException, IOException, EmptyResultDataAccessException, DataAccessException {
        //get the logbook name from the request url
        if (logbookname != null) {
            this.configDAO.setInputLogbookname(logbookname);
            logger.info("logbook:" + logbookname);
        }

        Map<String, Object> myModel = new HashMap<String, Object>();

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        logger.info("User logged in: " + username);
        myModel.put("userLogged", username);
        String startTime = (new Date()).toString();
        logger.info("Start render the view at: " + startTime);
        List<Entry> entrList = Collections.emptyList();

        //keep the last users with their search results
        //TO DO - should be limited to 10
        //userDefaultList.put(username,entrList);

        myModel.put("entries", entrList);
        //myModel.put("entriesSize", entrList.size());

        try {
            mtlist = this.configDAO.getMT();
        } catch (EmptyResultDataAccessException erDAE) {
            logger.error("Exception in Controller: " + erDAE.getMessage());
            throw erDAE;
        } catch (DataAccessException eDAE) {
            logger.error("Exception in Controller: " + eDAE.getMessage());
            throw eDAE;
        }
        myModel.put("mt_list", mtlist);

        salist = this.configDAO.getSA();

        myModel.put("salist", salist);
        myModel.put("ne", new NewEntry());
        String now = (new Date()).toString();
        logger.info("Finish render the list view at: " + now);
        myModel.put("now", now);

        return new ModelAndView("viewList", myModel);
    }


    /**
     * ** Methods for backward compatibility for requests mapping**
     */
    @RequestMapping("displayEntryIDInThread.htm")
    public ModelAndView displayEntryIDInThread(@RequestParam("messID") long messID, @RequestParam(value = "display", required = false) Integer display) {
        //consider display=1 as all links will be opened as new page
        //call displayEntryID
        return new ModelAndView("redirect:display/" + messID);
    }

    @RequestMapping("replyToEntryID.htm")
    public ModelAndView replyToEntryID(@RequestParam("messID") long messID, HttpServletRequest request) {
        //call replyToEntryIDForm
        return new ModelAndView("redirect:replyTo/" + messID);
    }

    @RequestMapping("editEntryID.htm")
    public ModelAndView editEntryID(@RequestParam("messID") long messID, HttpServletRequest request) {
        //call editEntryIDForm
        return new ModelAndView("redirect:edit/" + messID);
    }

    @RequestMapping("displayThreadID.htm")
    public ModelAndView displayThreadID(@RequestParam("threadID") long threadID, @RequestParam(value = "display", required = true) int display, @RequestParam(value = "expand", required = false) Long mID) {
        //call displayEntryID
        return new ModelAndView("redirect:display/" + mID);
    }

    //private List<Option> setOptionsFromRequestParameters(List<String> opt1List,List<String> opt2List,String mt, HttpServletRequest request) {
    private List<Option> setOptionsFromRequestParameters(HttpServletRequest request,String mt) {
        List<String> myCollection = new ArrayList<String>();
        List<Option> options = new LinkedList<>();
        List<String> opt1List = new ArrayList<>();
        List<String> opt2List = new ArrayList<>();

        //quite some gymnastics here: get all params with level1mt* and level2mt*
        String[] opt1Array = request.getParameterValues("level1mt");
        //add opt1Array into opt1List
        if (opt1Array != null) Collections.addAll(opt1List, opt1Array);
        String[] opt2Array = request.getParameterValues("level2mt");
        if (opt2Array != null) Collections.addAll(opt2List, opt2Array);
        //add radio options that have name level1mt_radio_optName and level2mt_radio_optName
        Enumeration<String> e = request.getParameterNames();
        for (String key : Collections.list(e)) {
            if (key.startsWith("level1mt_radio_")) {
                String[] opt1_radio = request.getParameterValues(key);
                if (opt1_radio != null) Collections.addAll(opt1List, opt1_radio);
            }
            if (key.startsWith("level2mt_radio_")) {
                String[] opt2_radio = request.getParameterValues(key);
                if (opt2_radio != null) Collections.addAll(opt2List, opt2_radio);
            }
        }
        //add textbox options with name level1_attr
        String[] textbox_attr_l1 = request.getParameterValues("level1mt_attr");
        if (textbox_attr_l1 != null) {
            for(int k=0;k<textbox_attr_l1.length;k++) {
                String textbox_value=request.getParameter(textbox_attr_l1[k]);
                if (textbox_value!=null) Collections.addAll(opt1List, textbox_attr_l1[k]);
            }
        }
        //add textbox options with name level2_attr
        String[] textbox_attr_l2 = request.getParameterValues("level2mt_attr");
        if (textbox_attr_l2 != null) {
            for(int k=0;k<textbox_attr_l2.length;k++) {
                String textbox_value=request.getParameter(textbox_attr_l2[k]);
                if (textbox_value!=null) Collections.addAll(opt2List, textbox_attr_l2[k]);
            }
        }

        for(String opt1 : opt1List) {
            logger.debug("options in list1 "+opt1);
        }
        for(String opt2 : opt2List) {
            logger.debug("options in list2 "+opt2);
        }

        if (opt1List != null) {
            for (String opt1 : opt1List) {
                if (opt1 != null) {
                    logger.debug("opt1 string: " + opt1);
                    Option l1o = new Option();
                    if (!opt1.equals("Choose one")) {
                        String tmp = this.configDAO.getOptionAttrName(mt, opt1, null);
                        if (tmp != null && tmp != "") {
                            myCollection.add(tmp + "=" + opt1);
                            logger.debug("mycollection " + tmp + "=" + opt1);
                            l1o.setName(tmp);
                            l1o.setValue(opt1);
                        } else if (tmp == "") {
                            String textbox_value = request.getParameter(opt1);
                            if (textbox_value != null) {
                                myCollection.add(opt1 + "=" + textbox_value);
                                logger.debug("mycollection " + opt1 + "=" + textbox_value);
                                l1o.setName(opt1);
                                l1o.setValue(textbox_value);
                            }
                        }
                    }
                    //check for level2
                    List<Option> inneroptions = new LinkedList<>();
                    for (String opt2 : opt2List) {
                        if (opt2 != null) {
                            logger.debug("opt2 string: " + opt2);
                            Option l2o = new Option();
                            if (!opt2.equals("Choose one")) {
                                String tmp = this.configDAO.getOptionAttrName(mt, opt2, opt1);
                                if (tmp != null && tmp != "") {
                                    myCollection.add(tmp + "=" + opt2);
                                    logger.debug("mycollection " + tmp + "=" + opt2);
                                    l2o.setName(tmp);
                                    l2o.setValue(opt2);
                                    inneroptions.add(l2o);
                                } else if (tmp == "") {
                                    String textbox_value = request.getParameter(opt2);
                                    if (textbox_value != null) {
                                        myCollection.add(opt2 + "=" + textbox_value);
                                        logger.debug("mycollection " + opt2 + "=" + textbox_value);
                                        l2o.setName(opt2);
                                        l2o.setValue(textbox_value);
                                        inneroptions.add(l2o);
                                    }
                                }
                            }
                        }
                        l1o.setOptions(new OptionList(inneroptions));
                    }
                    options.add(l1o);
                }
            }
        }
        return options;
    }
}