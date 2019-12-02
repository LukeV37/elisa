package atlas.tdaq.elisa.controller;

import atlas.tdaq.elisa.repository.ConfigDAO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = "/index", loadOnStartup = 1)
public class LogbookNameServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    protected final Logger log = LogManager.getLogger(getClass());

    @Autowired
    private ConfigDAO configDAO;
    
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        doGet(request,response);
    }
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> maillinks = configDAO.getAllMailLink();
        String lg_name="";
        if(maillinks!=null) {
            //find first occurence in the list of mail_links that contains the serverName
            Optional<String> result = maillinks.stream().filter(elem -> elem.contains(request.getServerName())).findFirst();
            if(result.isPresent()) {
                lg_name = (result.get() != "") ? configDAO.getLogbookNamePerHost(result.get()) : "ATLAS";
            }
            else lg_name = "ATLAS";
            configDAO.setInputLogbookname(lg_name);
        }
        response.sendRedirect(request.getContextPath() + "/display");
     }
}
