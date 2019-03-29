package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.repository.ConfigDAO;
import atlas.tdaq.elisa.repository.TestDAO;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
public class DBController {

    private static final Logger log = LogManager.getLogger(DBController.class.getName());

    //@Autowired
    //private MessageDAO messageDAO;

    //@Autowired
    //private ConfigDAO configDAO;

    @Autowired
    public TestDAO dao;

    @RequestMapping("/getconfiginfo")
    @ResponseBody
    public String getLogbookname() {
        String logbook = dao.isData();
        System.out.println(logbook);
        log.info("logbook="+logbook);
        return logbook;
    }

    @RequestMapping("/testSecondDatasource")
    @ResponseBody
    public String dSverify() {
        int id=dao.dsVerification();
        System.out.println(id);
        return String.valueOf(id);
    }

    /*@RequestMapping(value={"/mt","/{logbookName}/mt"}, method = RequestMethod.GET)
    public String getMessageTypes(HttpServletRequest request,
            Model model){

        //log.info("Request handler: getMessageTypes" );
        //String logbookName=DEFAULT_LOGBOOK_NAME;
        Map<String, String> pathVariablesMap = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if(pathVariablesMap != null){
        if (pathVariablesMap.containsKey("logbookName")) {
                logbookName=(String) pathVariablesMap.get("logbookName");
        }
        }
        log.info("Request handler: getMTs from logbook="+logbookName );
        List<String> mt =  configurationDAO.getMessageTypes(this.configurationDAO.getLogbookID(logbookName));
        model.addAttribute("mt", new MessageTypeList(mt));
        return "rest_mt";

    }


    @RequestMapping(value={"/messages/{messageID:[0-9]+}","/{logbookName}/messages/{messageID:[0-9]+}"}, method = RequestMethod.GET)
    public String getMessage(HttpServletRequest request,
            //@PathVariable Map<String, Object> pathVariablesMap,
            Model model) {

        String logbookName=DEFAULT_LOGBOOK_NAME;
        Long messageID=null;
        Map<String, String> pathVariablesMap = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if(pathVariablesMap != null){
        if (pathVariablesMap.containsKey("messageID")) {
                messageID = Long.valueOf((String)pathVariablesMap.get("messageID")).longValue() ;
                log.debug("mesageID="+messageID);
        }
        if (pathVariablesMap.containsKey("logbookName")) {
                logbookName=(String) pathVariablesMap.get("logbookName");
                log.debug("logbook="+logbookName);
        }
        }

        log.info("Request handler: getMessage from logbook "+logbookName );
        try {
            //Retrieve message from DB
            Message message = messageDAO.getMessage(configurationDAO.getLogbookID(logbookName),messageID);
            //Augment message information with attachment links, relative to request URL
            setAttachmentLinks(message, request);
            log.debug("Returning "+messageID+".");
            model.addAttribute("message", message);
            setAttachmentLinks(message, request);
            return "rest_message";

        } catch (DataAccessException e) {
            log.warn("Message with ID "+messageID+" not found.");
            log.trace("Exception: "+e);
            throw new UnknownResourceException("Message not found for ID "+messageID);
        }

    }*/

}
