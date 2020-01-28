package atlas.tdaq.elisa.service;

import atlas.tdaq.elisa.egroupsoap.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import org.springframework.ws.client.core.WebServiceTemplate;

import javax.servlet.http.HttpServletRequest;

@Service
public class SoapClient {
    protected final Logger logger = LogManager.getLogger(getClass());

    @Autowired
    private Jaxb2Marshaller marshaller;

    @Autowired
    private WebServiceTemplate webServiceTemplate;

    public FindEgroupByNameResponse searchEgroupByName (FindEgroupByNameRequest request) {
        //logger.debug("in soapclient request:"+request.getName());
        FindEgroupByNameResponse soapresponse = (FindEgroupByNameResponse) webServiceTemplate.marshalSendAndReceive(request);
        //logger.debug(soapresponse.getResult().getDescription());
        return soapresponse;
    }

    public AddEgroupEmailMembersResponse addEmailToEgroup (AddEgroupEmailMembersRequest request, String mail) {
        //logger.debug("in soapclient request:"+request.getName());
        request.getEmails().add(mail);
        AddEgroupEmailMembersResponse soapresponse = (AddEgroupEmailMembersResponse) webServiceTemplate.marshalSendAndReceive(request);
        return soapresponse;
    }

    public RemoveEgroupMembersResponse removeFromEgroup (RemoveEgroupMembersRequest request, long userID) {
        MemberType mem= new MemberType();
        mem.setType(MemberTypeCode.PERSON);
        mem.setID(userID);
        request.getMembers().add(mem);
        RemoveEgroupMembersResponse soapresponse = (RemoveEgroupMembersResponse) webServiceTemplate.marshalSendAndReceive(request);
        return soapresponse;
    }

}
