<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="logbookName" value="${logbookName}" scope="session"/>
<c:set var="elisaVersion" value="${elisaVersion}" scope="session"/>
<c:set var="elisaRelease" value="${elisaRelease}" scope="session"/>
<c:set var="remoteInstallation" value="${remoteInstallation}" scope="session"/>
<c:set var="useWebsocket" value="${useWebsocket}" scope="session"/>
<c:set var="fileSizeUploadLimit" value="${fileSizeUploadLimit}" scope="session"/>
<c:set var="status_list" value="${status_list}" scope="session"/>
<c:set var="useRelatedLogs" value="${useRelatedLogs}" scope="session"/>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%><!DOCTYPE html>
<html>
  <head>
   <title>
     <fmt:message key="title"/>
   </title>
   <meta name="viewport" content="width=device-width, initial-scale=1.0" http-equiv="X-UA-Compatible" content="IE=9">

<link rel="stylesheet" type="text/css" href="webjars/datatables/css/jquery.dataTables.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables/css/dataTables.jqueryui.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-buttons/css/buttons.dataTables.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-buttons/css/buttons.jqueryui.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-fixedheader/fixedHeader.dataTables.min.css"/>
	  <link rel="stylesheet" type="text/css" href="css/searchBuilder.dataTables.min.css"/>
	  <link rel="stylesheet" type="text/css" href="css/dataTables.dateTime.min.css"/>
<link rel="shortcut icon" type="image/ico" href="images/favicon.ico">
	  <!--<link rel="stylesheet" type="text/css" href="webjars/jquery-ui-themes/overcast/jquery-ui.min.css"/>-->
	  <link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"></c:url>">
	  <link href="webjars/dropzone/min/dropzone.min.css" rel="stylesheet" type="text/css" />
<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/styleThread.css"></c:url>">

<script type="text/javascript" src="webjars/jquery/jquery.min.js"></script>
<script src="js/jquery-migrate-1.0.0.js"></script>
	  <script type="text/javascript" src="js/moment.min.js"></script>
<script type="text/javascript" src="webjars/datatables/js/jquery.dataTables.min.js"></script>
<script type="text/javascript" src="webjars/datatables/js/dataTables.jqueryui.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/dataTables.buttons.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/buttons.jqueryui.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/buttons.colVis.min.js"></script>
<script type="text/javascript" src="webjars/datatables-fixedheader/dataTables.fixedHeader.min.js"></script>
	  <script type="text/javascript" src="js/dataTables.searchBuilder.min.js"></script>
	  <script type="text/javascript" src="js/dataTables.dateTime.min.js"></script>
	  <script type="text/javascript" src="js/datetime-moment.js"></script>
<script type="text/javascript" src="js/ellipsis.js"></script> <!-- plugin to cut long text in table and display it via tooltip -->
<script type="text/javascript" charset="utf-8">	var contextPath = "<%= request.getContextPath() %>";</script>
<script type="text/javascript" src="<c:url value="/js/diverse.js"></c:url>"></script>
<script type="text/javascript" src="<c:url value="webjars/tinymce/tinymce.min.js"></c:url>"></script>
<script type="text/javascript" src="<c:url value="/js/json2.js"></c:url>"></script>
<script src="webjars/sockjs-client/sockjs.min.js"></script>
<script src="webjars/stomp-websocket/stomp.min.js"></script>
<script src="js/app.js"></script>
<script type="text/javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"></c:url>"></script>
<script type="text/javascript" src="<c:url value="/js/jquery.multiselect.js"></c:url>"></script>
<script type="text/javascript" src="webjars/dropzone/min/dropzone.min.js"></script>
<script type="text/javascript" src="webjars/dompurify/dist/purify.js"></script>
</head>
<c:if test="${useWebsocket}">
  <body id="dt_elisa" onload="initNewEntry();initSearch();getLogIDs();wsconnectMain();">
</c:if>
  <c:if test="${!useWebsocket}">
	  <body id="dt_elisa" onload="initNewEntry();initSearch();getLogIDs();">
  </c:if>
<img id="CClogo" src="<c:url value="/images/CClogo.png" />" />
<div>
	<input type="hidden" id="SBfetchfrom"/>
	<input type="hidden" id="SBfetchto"/>
	<input type="hidden" id="SBmessagetype"/>
	<input type="hidden" id="SBfetch" value="Default"/>
	<input type="hidden" id="SBoptval0"/>
	<input type="hidden" id="SBoptval1"/>

	<h2 style="display: inline-block;"><fmt:message key="userlogged"/><u><c:out value="${userLogged}"/></u>
		<c:if test="${authType eq 'SSO'}">
			(SSO) --> <a href="<c:url value="/logout?auth=SSO"/>">Logout</a>
		</c:if>
		<c:if test="${authType eq 'LDAP' || authType eq 'API'}">
			(${authType}) --> <a href="<c:url value="/logout?auth=LDAP"/>">Logout</a>
		</c:if>
		<c:if test="${authType eq 'cern' || authType eq 'google' || authType eq 'github'}">
			(${authType}) --> <a href="<c:url value="/logout"/>">Logout</a>
		</c:if>

		<c:if test="${useWebsocket}">
		<span id="conversation" class="table table-striped"><span id="notifs"></span></span>
		</c:if>
	</h2>
	<label id=logbookname><c:out value="${logbookName}"/> logbook</label><div id="chooseLogbook_div"></div>

	<img id="logoimg" src="<c:url value="/images/logoELISA.gif" />" />
	<input id="onlinehelp" type="image" src="<c:url value="/images/info1.png" />" value="help" onclick="window.open('https://twiki.cern.ch/twiki/bin/view/Sandbox/OnlineHelp','_blank')" title="Online documentation (available only outside P1)">
	<label id=contactlabel onclick="location.href='mailto:alina.radu@cern.ch'" title="Search for Help? Click here!">Contact us</label>
</div>

  <div id="container">
   <div id="tabs">
	<ul>
	<li><span id="group"><a href="#tabs-1">Flat View</a><span id="newentryCounter"></span></span></li>
	<li><a href="#tabs-2">Threaded View</a></li>
	<li><a href="#tabs-3">New Entry</a></li>
	<li><a href="#tabs-4">Advanced Search</a></li>
	<li><a id="threadIDTitle" href="#tabs-5" title="Click on a entry row in the 'ThreadedView' table to display the thread in this tab">Display Thread</a></li>
	<!-- do not show Notification tab inside P1 ATCN nw -->
    <c:if test="${not fn:startsWith(header['x-forwarded-for'], '10.')}">
		<li><a href="#tabs-6">Notification Configuration</a></li>
	</c:if>
	</ul>			

	<div id="tabs-1">
	<table class="display" id="elisatable">
    	<jsp:include page="/WEB-INF/jsp/tableDefault.jsp"/>
	</table>
	</div>
	<div id="tabs-2"> 
    <table class="display" id="elisatableThread">
    	<jsp:include page="/WEB-INF/jsp/tableDefault.jsp"/>
    </table>
	</div>
	<div id="tabs-3">
		    <div>
			    <form:form id="insertform" name="insert" action="insert" modelAttribute="ne" enctype="multipart/form-data">
			    <table id="netable" style="width:100%"><form:input type="hidden" id="hiddenlogbook" name="logbook" path="logbook" value="${logbookName}"/>
				<tr name="insert_after">		    
			    <td style="width:17%"><b>Message Type:</b><label id="error_mt" class="NE-error" /></td> 
			    <td>
			    <form:select path="mt_type" id="domainmt" name="domainmt">
					<option value="No selection" selected="selected">No selection</option>
					<c:forEach items="${mt_list}" var="mt">
				  	   <!-- Hide DCS MT from the newEntry UI, keep it in configDAO.getMT to be able to do searches on DCS old MT
						 hide as well ELisA Agent MT -->
				  	   <c:if test="${ mt ne 'DCS' && mt ne 'ELisA Agent'}">
					   <option value="${mt}">${mt}</option>
  					   </c:if>
			        </c:forEach>	
			    </form:select>							
				</td>
				<td><b>Author:</b><label id="error_author" class="NE-error" /></td>
			    <td><form:input id="nmAuthor" name="author" path="author" value="${authorName}"/></td>
			    <td><b>Status:</b><label id="error_status" class="NE-error" /></td>
			    <td>
				<form:select path="status" id="NEstatus" name="status">
					<c:forEach items="${status_list}" var="status">
					   <option value="${status}">${status}</option>
			        </c:forEach>
			    </form:select>
			    </td>
				</tr>
				<tr><td><b>System Affected:</b><label id="error_sa" class="NE-error" /></td><td>
				<select id="insertSA" name="insertSA" multiple="multiple"></select>
				</td></tr>
				<tr><td><b>Subject:</b><label id="error_subject" class="NE-error" /></td>
			    <td colspan="6">
			    <form:input path="subject" id="nmSubject" name="subject" style="width:100%;"/></td>				    		    			    
			    </tr>
			    <tr>
			    <td><b>Message text:</b><label id="error_text" class="NE-error" /></td>
			    <td colspan="6"><form:textarea rows="25" path="body" id="insertBody" name="insertBody"/> </td>
			    </tr>
			    <tr>
			    <td><input type="submit" id="insertbutton" value="Insert" ><label id="error_upload" class="NE-error" /></td>
				<td colspan="6">
					<div id="myDZ" class="dropzone" contenteditable="true">
						<div class="dz-message" >
							<span><img src="<c:url value="/images/attachment-128x128.png" />" style="width:23px;"/></span>
							<span>Attach files: drag&drop here OR click OR right-click and paste</span>
						</div>
					</div>
				</td>
			    </tr>			
				</table>
			    </form:form>			    			    
		   </div>	
	</div>
	<div id="tabs-4">
		    <div> 
		    <h3>Search by entry attributes:</h3>
		    <form name=search action="search.htm">
		    <input type="submit" value="Do search" id="doSearch" title="Choose your filters, the time interval is mandatory" onclick="return checkSearchform()"/>
		    <input type="button" value="Reset filters" onclick="resetFilters();" title="Reset all filters"/>
			<input type="hidden" id="hiddensearchlogbook" name="searchlogbook" value="${logbookName}"/>
			<hr>
			<table id="filtertable" style="width:100%;table-layout:auto;">
			<tr><td><b>System Affected:</b></td>
				<td><select id="selectboxSA" name="sysAff" multiple="multiple">
				<c:forEach items="${salist}" var="sa">
					<c:set var="condition2" value="true"/>
					<c:set var="condition1" value="true"/>
					<c:forEach items="${SAselected}" var="saselected">
						<c:if test="${condition2 eq 'true'}">
							<c:if test="${sa==saselected}">
								<option value="${sa}" selected="selected">${sa}</option>
								<c:set var="condition2" value="false"/>
								<c:set var="condition1" value="false"/>
							</c:if>
						</c:if>
					</c:forEach>
					<c:if test="${condition1 eq 'true'}">
						<option value="${sa}">${sa}</option>
					</c:if>
				</c:forEach>
				</select></td>
				<td><b>Author:</b></td>
				<td><input type="text" id="author" name="author" value="${author}"/><input type="checkbox" title="Match Case" id="authorMC" name="authorMC" <%=session.getAttribute("authorMC")%> /><label>Match case</label>
				</td>
				<td><b>Entry date:</b></td>
				<td>
 					<label for="from">from</label>
					<input type="text" id="from" name="from" value="${from}" style="width:120px"/>
 					<label for="to">to</label>
 					<input type="text" id="to" name="to" value="${to}" style="width:120px"/>
				</td>
				</tr>
			<tr><td></td>
				<td>
				</td>
				<td><b>Username:</b></td>
				<td><input type="text" id="user" name="user" value="${user}"/><input type="checkbox" title="Match Case" id="userMC" name="userMC" <%=session.getAttribute("userMC")%> /><label>Match case</label></td>
				<td></td><td><b>OR</b> from last: 
					       <input type="radio" id="lastXmonths1" name="lastXmonths" value="1" <%=session.getAttribute("lastXmonths1")%> onclick="checkradio(this);checkEnable(this);">1
		       			   <input type="radio" id="lastXmonths3" name="lastXmonths" value="3" <%=session.getAttribute("lastXmonths3")%> onclick="checkradio(this);checkEnable(this);">3
		       			   <input type="radio" id="lastXmonths6" name="lastXmonths" value="6" <%=session.getAttribute("lastXmonths6")%> onclick="checkradio(this);checkEnable(this);">6
		       			   <input type="radio" id="lastXmonths12" name="lastXmonths" value="12" <%=session.getAttribute("lastXmonths12")%> onclick="checkradio(this);checkEnable(this);">12 months.
			    </td>
				</tr>
			<tr name="insert_after"><td><b>Message Type:</b></td>
				<td><select id="selectboxMT" name="messType" multiple="multiple">
					<c:forEach items="${mt_list}" var="mt">
						<c:set var="condition2" value="true"/>
						<c:set var="condition1" value="true"/>
						<c:forEach items="${MTselected}" var="mtselected">
							<c:if test="${condition2 eq 'true'}">
								<c:if test="${mt==mtselected}">
									<option value="${mt}" selected="selected">${mt}</option>
									<c:set var="condition2" value="false"/>
									<c:set var="condition1" value="false"/>
								</c:if>
							</c:if>
						</c:forEach>
						<c:if test="${condition1 eq 'true'}">
							<option value="${mt}">${mt}</option>
						</c:if>
					</c:forEach>
				</select></td>
				<td><b>Status:</b></td>
				<td>					
					<script>
					function checkradio(theRadio){
					  if(theRadio.getAttribute("wasChecked")=="true"){
					    theRadio.checked = false;
					    theRadio.setAttribute("wasChecked","false");
					  } else {
					    theRadio.setAttribute("wasChecked","true");
					  }
					}
					</script>
					<select id="searchStatus" name="status" multiple="multiple">
						<c:forEach items="${status_list}" var="status">
							<c:set var="condition2" value="true"/>
							<c:set var="condition1" value="true"/>
							<c:forEach items="${statusselected}" var="stsel">
								<c:if test="${condition2 eq 'true'}">
									<c:if test="${status==stsel}">
										<option value="${status}" selected="selected">${status}</option>
										<c:set var="condition2" value="false"/>
										<c:set var="condition1" value="false"/>
									</c:if>
								</c:if>
							</c:forEach>
							<c:if test="${condition1 eq 'true'}">
								<option value="${status}">${status}</option>
							</c:if>
						</c:forEach>
					</select>
				</td>
				<td><b>Subject:</b></td>
				<td><input type="text" id="subject" name="subject" value="${subject}" style="width:65%;"/><input type="checkbox" title="Match Case" id="subjectMC" name="subjectMC" <%=session.getAttribute("subjectMC")%> /><label>Match case</label></td>
				</tr>
				<tr><td></td><td></td><td></td><td></td>
				<td><b>Message text:</b></td>
				<td><input type="text" id="filterbody" name="filterbody" value="${filterbody}" style="width:65%;"/><input type="checkbox" title="Match Case" id="textMC" name="textMC" <%=session.getAttribute("textMC")%> /><label>Match case</label></td>
				</tr>	
		    </table>
	     </form>
		<hr>
		<h3>Search by entry ID:</h3>
		<label for="entryID" style="position:relative;"><b>Entry ID:</b></label>
		<input type="text" id="entryID" name="entryID" value="${entryID}" style="position:relative;width:70px"/>
		<input type="button" id="messDisplay" value="Display" />		
     </div> 
	</div>	
	<div id="tabs-5">
	<p class="errorMessage">
	<img src="<c:url value="/images/alert.png"></c:url>" style="display: inline;float:left;position:relative;padding: 0 0.5em 0 0;"/><fmt:message key="threadDisplayError"/></p>
	</div>
	<!-- do not show Notification tab inside P1 ATCN nw ; could use request header x-forwarded-host
	outside P1: x-forwarded-host : atlasop.cern.ch, pc-atlas-www-priv.cern.ch
	inside P1: x-forwarded-host : pc-atlas-www.cern.ch
	inside P1: x-forwarded-for : 10.144.35.32
	outside P1: x-forwarded-for : 82.216.179.20, 192.168.0.22
    I need client to be outside P1 => in this case I show notificatio tab -->
    <c:if test="${not fn:startsWith(header['x-forwarded-for'], '10.')}">
	<div id="tabs-6">
		    <div>
		    <h3>Check email notification configuration </h3>
            Choose a message type, options and one or more systems affected and check the configuration of the email notification. You can subscribe or unsubscribe to different egroups in the list below.
			<hr>
			<table id="notificationconfig" style="width:90%;">
			<tr><td style="width:15%;">System Affected:</td>
				<td style="width:20%;"><select id="selectboxSA-NC" name="sysAff" multiple="multiple">
				<c:forEach items="${salist}" var="sa">
                   <option value="${sa}">${sa}</option>			
                </c:forEach>
				</select></td>
				<td style="padding-left: 10%;"><input type="button" id="checkNotificationConfig" value="Check" onclick="checkNotificationConfig();" title="Get the list of notification egroups for the chosen configuration."/></td>
				</tr>
			<tr name="insert_after"><td style="width:15%;">Message Type:</td>
				<td><select id="selectboxMT-NC" name="messType" multiple="multiple">			
					<c:forEach items="${mt_list}" var="mt">
					   <option value="${mt}">${mt}</option>
			        </c:forEach>				
				</select></td>
				</tr>
		    </table>
		    <hr>
			<div id="egoupslistmessage"></div>
			<table id="egroupstable"></table>
     </div> 
	</div>
	</c:if>
  </div>
	  <c:out value="${now}"/> Active users:${activeuser}
	  <footerText> <fmt:message key="bugReportLink"/> <fmt:message key="supportBrowser"/></footerText>
	  <a id="changeLogLink" href="https://twiki.cern.ch/twiki/bin/view/Sandbox/ELisAChangeLog" title="View release notes (available only outside P1)">ELisA <b>${elisaVersion}-${elisaRelease}</b></a>

	  <!-- Load JIRA specific scripts only outside P1 context, otherwise page hangs on loading time-->
<c:if test="${not fn:startsWith(header['x-forwarded-for'], '10.')}">
<script>
jQuery.ajax({
    url: "https://its.cern.ch/jira/s/en_US4nnfhl-1988229788/6100/98/1.4.0-m3/_/download/batch/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs.js?collectorId=f19a0dd6",
    type: "get",
    cache: true,
    dataType: "script"
});

 window.ATL_JQ_PAGE_PROPS =  {
	"triggerFunction": function(showCollectorDialog) {
		//Requires that jQuery is available!
		jQuery("#JiraIssueCollector").click(function(e) {
			e.preventDefault();
			showCollectorDialog();
		});
	}};
</script>
</c:if>
<script type="text/javascript" charset="utf-8">
	Dropzone.options.myDZ= {
        url: 'insert',
        autoProcessQueue: false,
        uploadMultiple: true,
        parallelUploads: 100,
        maxFilesize: ${fileSizeUploadLimit},
        addRemoveLinks: true,
        init: function() {
            dzClosure = this;
			var saving_record_attach=0;
			document.getElementById("insertbutton").addEventListener("click", function(e) {

				if (dzClosure.getQueuedFiles().length === 0) {
					dzClosure.uploadFiles([]);
        		}
        		else {
					e.preventDefault();
					e.stopPropagation();
					var res=true;
					//do form validation before submitting
                    //if there is an attachment, the submit is done here, else in form.bind(submit)
					if ($('#domainmt').val() == "No selection") {
						$('#error_mt').html("  Select one.");
						$('#error_mt').show();
						return res=false;
					} else {
						$('#error_mt').hide();
					}
					if ( $('#insertSA').val() == null || $('#insertSA').val()=="") {
						$('#error_sa').html("  Select at least one.");
						$('#error_sa').show();
						return res=false;
					} else {
						$('#error_sa').hide();
					}
					//add check on limit text length to 50K
					if (getTextBodySize('insertBody').chars > 50000) {
						//alert(getTextBodySize('insertBody').chars );
						$('#error_text').html("  Your text is too long, the limit is 50KB.");
						$('#error_text').show();
						return res=false;
					} else {
						$('#error_text').hide();
					}
					//add check on text <img> html; avoid drag and drop an image into the text field.
					if($('#netable iframe').contents().find('body').html().indexOf("<img ") != -1) {
						$('#error_text').html("  Do not insert attachment using drag&drop. Use the area below the Message text.");
						$('#error_text').show();
						return res=false;
					} else {
						$('#error_text').hide();
					}
					if ($('#nmAuthor').val() == "" ||  $('#nmAuthor').val() == "(null)") {
						$('#error_author').html("  Can not be null.");
						$('#error_author').show();
						return res=false;
					} else{
						$('#error_author').hide();
					}
					if ($('#nmSubject').val() == "" || $.trim( $('#nmSubject').val() ) == '') {
						$('#error_subject').html("  Can not be null or blank.");
						$('#error_subject').show();
						return res=false;
					} else {
						$('#error_subject').hide();
					}
                    $("input, select").filter("[name=level1mt]").each(function() {
                        if($(this).val() == "Choose one"){
                            $(this).parent().prev().find('.NE-error').html("  Select one");
                            $(this).parent().prev().find('.NE-error').show();
                            return res=false;
                        } else {
                            $(this).parent().prev().find('.NE-error').hide();
                        }
                    });
                    //sanitize all input text before submitting
                    $("input[type='text']").each(function() {
                        var param = $(this).val();
                        if (param != '') {
                            var paramchecked = DOMPurify.sanitize(param);
                            if(paramchecked != param){
                                alert("Some of the parameters values are not sanitized. Please change values: "+param);
                                return res=false;
                            }
                        }
                    });

					if(res == true) {
						if (saving_record_attach === 0) { //If not submitted yet, submit form
							saving_record_attach = 1; //Set variable to show form is in submission
							$('#insertbutton').button("option", "disabled", true);
							dzClosure.processQueue();
						}
					}
        		}
            });
			//copy-paste attachments
			document.onpaste = function(event){
				var items = (event.clipboardData || event.originalEvent.clipboardData).items;
				for (index in items) {
					var item = items[index];
					if (item.kind === 'file') {
						// adds the file to your dropzone instance
						dzClosure.addFile(item.getAsFile())
					}
				}
			}
			//send all the form data along with the files:
            this.on("sendingmultiple", function(data, xhr, formData) {
				var data = $('#insertform').serializeArray();
    			$.each(data, function(key, el) {
        			if(el.name!="body") {
						formData.append(el.name, el.value);
					}
				});
				formData.append("body",$('#netable iframe').contents().find('body').html());
            });
			this.on("successmultiple", function(files, response) {
				var redir = "display?logbook="+"${logbookName}";
            	window.location.assign(redir);
				saving_record_attach=0;
        	});
        }
    }

</script>
<script type="text/javascript" charset="utf-8">
	function getLogIDs() {
		var logbooks="";
		$.ajaxSetup({async: false});
		$.get("getAllLogbookID", function(data) {
			logbooks=data;
		}, 'json');
		$.ajaxSetup({async: true});
		//add switch logbook dropdown only if there are more than one logbooks defined in the database.
		var lineArrayALL = logbooks.toString().split(',');  // Split into lines
		if(lineArrayALL.length > 1) {
			var d = document.getElementById("chooseLogbook_div");
			var s = document.createElement("SELECT");
			s.id = "chooseLogbook";
			s.setAttribute("style", "font-size:1.0em");
			s.setAttribute("onchange", "changeLogbook(this.value);");
			var o = document.createElement('option');
			var m = document.createTextNode("Switch logbook");
			o.appendChild(m);
			s.appendChild(o);
			for (var i = 0; i < lineArrayALL.length; i++) {
				var sa = TrimString(lineArrayALL[i]); //remove spaces
				var o = document.createElement('option');
				var m = document.createTextNode(sa);
				o.appendChild(m);
				s.appendChild(o);
			}
			d.append(s);
		}
	}
	function changeLogbook(log) {
		var redir = "display?logbook="+log;
		window.location.replace(redir);
	}

	//call initialization of the TinyMCE editor
    initEditor();
    
    var asInitVals_F = new Array();
    var asInitVals_T = new Array();
    var oTable;
    var oTableThread;
    var tableWidth;	
    var oT;
	var RCFiltered;
	var params={};

	/* Formatting function for row details */
	function formatDetails(d) {
		var logbookName = "${logbookName}";
		var entry;
		$.ajaxSetup({async: false});
		$.get("getInfoMessage", {messID: d[4], logbook: logbookName}, function (data) {
			entry = data;
		}, 'json');
		$.ajaxSetup({async: true});

		var bodyStr = entry.body;
		var wHeight = $(window).innerHeight();
		var infoOut = "";
		var opt = entry.options;
		var attachmentList = entry.attachments;
		//console.log(attachmentList);

		if (opt != null) {
			infoOut = '<div id="inf' + d[4] + '" class="info ui-widget ui-corner-all" style="display:none;" onclick="change_info(\'' + d[4] + '\')">' +
					'<table style="font-size:1em; padding:unset;">';
			for (var obj of opt.option) {
				//console.log(obj.name +" "+ obj.value);
				infoOut += '<tr style="padding:unset;background-color: unset;"><td style="padding:unset;"><b>' + obj.name + '</b>:</td><td style="padding:unset;">' + obj.value + '</td></tr>';
				//console.log(obj);
				var subopt = obj.options;
				if (subopt != null) {
					for (var subobj of subopt.option) {
						//console.log(subobj.name + " " +subobj.value);
						infoOut += '<tr style="padding:unset;background-color: unset;"><td style="padding:unset;"><b>' + subobj.name + '</b>:</td><td style="padding:unset;">' + subobj.value + '</td></tr>';
					}
				}
			}
			infoOut += '</table></div>';
		}
		var sOut = infoOut + '<table cellpadding="5" cellspacing="0" border="0" style="padding-left:10px;">';
		sOut += '<tr style="background-color: unset;">';
		sOut += '<td class="tddetails" valign="top" style="position:relative;cursor:default;width:3%;white-space:normal;">';
		if (opt != null) {
			sOut += '<input type=\"button\" id=\"expandMessInfo\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Info\" onclick=\"change_info(' + d[4] + ')\"/>';
		} else {
			//sOut += '<input type=\"button\" id=\"expandMessInfo\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Info\" onclick=\"change_info(' + d[4] + ')\"/>' +
		}
		sOut += '<input type=\"button\" id=\"expandMessReply\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;height:22px;\" value=\"Reply\" onclick=\"messReply(' + d[4] + ')\"/>' +
				'<input type=\"button\" id=\"expandMessEdit\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Edit\" onclick=\"messEdit(' + d[4] + ')\"/>';
				if(bodyStr!=null && bodyStr.length >= wHeight/2) {
					sOut += '<img class="dt-button ui-button ui-state-default tableButton ui-widget ui-corner-all ui-button-text-only"' +
							'title="Collapse the entry details" src="images/hidethread.png" role="button" style="position:absolute; left:10px; bottom:0; height:18px;" onclick="messCollapse(this.parentNode.parentNode)" >';
				}
		sOut +=	'</td>';
		sOut += '<td class="tddetails" valign="top" style="cursor:default;width:65%;white-space:normal;"><div style="overflow:auto;min-height=auto;max-height:' + wHeight * 0.8 + ';">' + '<b><u>Subject</u>: ' + d[8] + '</b>' + bodyStr + '</div></td>';
		if (attachmentList != null) {
			sOut += '<td class="tddetails" valign="top" style="width:30%;white-space:normal;">';
			for (var obj of attachmentList.attachment) {
				//console.log(obj.id);
				//console.log(obj.filename);
				//remove nowTrimmed (format DATE_FORMAT_Trim 14 chars) and attach_id length
				var filenameOnly = obj.filename.substring(14+obj.id.toString().length);
				//console.log(filenameOnly);
				var fileExtension;
				if (obj.filename.indexOf('.') == -1) {
					//alert("Filename has no extension. Can't display.");
					filenameOnly = obj.filename;
					fileExtension = null;
				} else {
					fileExtension = obj.filename.slice(obj.filename.lastIndexOf('.') + 1);
				}
				//console.log(fileExtension);
				//need to set fileID as request attribute not to be passed in clear in the request
				var linkURL = "<c:url value='/api/${logbookName}"+"/messages/"+d[4]+"/attachments/"+obj.id+"'/>"
				//console.log("new linkURL:"+linkURL);
				if (fileExtension == "png" || fileExtension == "jpg" || fileExtension == "jpeg" || fileExtension == "img" || fileExtension == "bmp"
						|| fileExtension == "gif" || fileExtension == "ico") {
					sOut += "<a href=" + encodeURI(linkURL) + " target=\"_blank\"><img src=\"api/" + logbookName + "/messages/" + d[4] + "/attachments/" + obj.id + "\" style=\"max-width:100%;\"></a>";
				} else {
					sOut += " <a href=" + encodeURI(linkURL) + " title=\"Display in another window\" target=\"_blank\">" + filenameOnly + "</a> ";
				}
			}
		sOut += '</td>';
		}
		sOut += '</tr>';

		//if useRelatedLogs is true add button and check db
		var userellog = "${useRelatedLogs}";
		console.log("Use relatedLogs: " +userellog);
		if(userellog.trim()=="true") {
			let relatedLogs;
			$.ajaxSetup({async: false});
			$.get("getRelatedLogs", {messID: d[4], logbook: logbookName}, function (data) {
				relatedLogs = data;
			}, 'text');
			$.ajaxSetup({async: true});
			sOut += '<tr style="background-color: unset;height:25px;">';
			sOut += '<td class="tddetails" style="position:relative;cursor:default;white-space:normal;border-top:0px;">';
			sOut += '<input type=\"button\" id=\"relatedLogs\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; position:absolute; left:9px; bottom:0;\" value=\"Related logs\" onclick=\"addRelatedLogs(this,' + d[4] + ')\"/>';
			sOut += '</td>';
			sOut += '<td class="tddetails" style="position:relative;cursor:default;white-space:normal;border-top:0px;padding:3px;">';
			sOut += '<span>';
			if (relatedLogs.toString().length != 0) {
				relatedLogs.toString().split(",").forEach(function (item) {
					var elog = item.trim();
					sOut += '<a href=' + encodeURI(elog) + ' target=\"_blank\">' + elog + '</a>,';
				});
			}
			sOut += '</span>';
			sOut += '</td>';
			sOut += '</tr>';
		} //end relatedLogs button and check db
		sOut += '</table>';
		return sOut;
	}

function addRelatedLogs(e,messID) {
	var logbookName = "${logbookName}";
	let text = $(e).parent().next().find('span').text();
	let elogs = prompt("Please enter related elog URL\n(multiple entries are possible separated by comma)", text);
	if (elogs == null || elogs == "") {
		console.log("user canceled prompt");
	}
	else {
		text = elogs;
		$(e).parent().next().find('span').text(text);
		$.ajaxSetup({async: false});
		$.get("updateRelatedLogs", {messID: messID, logbook: logbookName, elogs:text}, function (data) {
			alldone = data;
		}, 'text');
		$.ajaxSetup({async: true});
		console.log(alldone);
	}
}

	function checkSearchform() {
		if (document.search.from.value == ""
				&& (document.search.lastXmonths[0].checked == false)
				&& (document.search.lastXmonths[1].checked == false)
				&& (document.search.lastXmonths[2].checked == false)
				&& (document.search.lastXmonths[3].checked == false)) {
			alert("Please specify a time interval, else the query will take too long.");
			return false;
		} else if ((document.search.from.value != "" && document.search.from.disabled=="disabled")
				&& ((document.search.lastXmonths[0].checked == true && document.search.lastXmonths[0].disabled=="disabled")
						|| (document.search.lastXmonths[1].checked == true && document.search.lastXmonths[1].disabled=="disabled")
						|| (document.search.lastXmonths[2].checked == true && document.search.lastXmonths[2].disabled=="disabled") 
						|| (document.search.lastXmonths[3].checked == true && document.search.lastXmonths[3].disabled=="disabled"))) {
			alert("Please choose time window using calendar form OR a specified interval, but not both.");
			return false;
		} else {
			document.search.submit();
			return true;
		}
	}	
	
	/* fcmcAddrows is a utility function called from within 
	 * fnDrawCallback obj is the jQuery table object, numberColumns is result of _fnVisbleColumns,
	 * and targetRows is the total number of visible rows we need.
	 */ 
	function fcmcAddRows(obj, numberColumns, targetRows) {
	  var tableRows = obj.find('tbody tr'); // grab the existing data rows
	  var numberNeeded = targetRows - tableRows.length; // how many blank rows are needed to fill up to targetRows
	  var lastRow = tableRows.last(); // cache the last data row
	  var lastRowCells = lastRow.children('td'); // how many visible columns are there?
	  var cellString;
	  var highlightColumn;
	  var rowClass;
	 
	  // The first row to be added actually ends up being the last row of the table.
	  // Check to see if it should be odd or even.
	  if (targetRows%2) {
	    rowClass= "odd";
	  } else {
	    rowClass = "even"; //
	  }
	 
	  // We only sort on 1 column, so let's find it based on its classname
	  lastRowCells.each(function(index) {
	    if ($(this).hasClass('sorting_1')) {
	      highlightColumn = index;
	    }
	  });
	 
	  /* Iterate through the number of blank rows needed, building a string that will
	   * be used for the HTML of each row. Another iterator inside creates the desired
	   * number of columns, adding the sorting class to the appropriate TD.
	   */
	  for (i=0;i<numberNeeded;i++) {
	    cellString = "";
	    for (j=0;j<numberColumns;j++) {
	      if (j == highlightColumn) {
	        cellString += '<td class="sorting_1">&nbsp;</td>';
	      } else {
	        cellString += '<td>&nbsp;</td>';
	      }
	    }
	 
	    // Add the TR and its contents to the DOM, then toggle the even/odd class
	    // in preparation for the next.
	    lastRow.after('<tr class="'+rowClass+'">'+cellString+'</tr>');
	    rowClass = (rowClass == "even") ? "odd" : "even";
	  }
	}

	function expandAll() {
	    $('#elisatable tbody tr td:not(.tdDate)').each( function() {
	        var tr = $(this).parents('tr');
	        if(!tr.hasClass("shown")) {
	        	$( this ).click();
	        }
	    })
	}
    
    function collapseAll(){
    	$('#elisatable tbody tr td:not(.tdDate)').each( function() {
	        var tr = $(this).parents('tr');
	        if(tr.hasClass("shown")) {
	        	$( this ).click();
	        }
        })
    }

    function filterRunControl() {
    if (RCFiltered === true) {
            RCFiltered = false;
            //$('[name="search_messageType"]').val("");
            //$('[name="search_messageType"]').keyup();
            $('#hideRCBtn span').text("Hide RunControl")
        } else {
            RCFiltered = true;
            $('#elisatable').DataTable().fnFilter(
                "^((?!RunControl Message).)*$",
                9, // index 9 -reference the Message Type column, regardless of hidden columns
                true,
                false
            );
            $('#elisatableThread').DataTable().fnFilter(
                "^((?!RunControl Message).)*$",
                9, // index 9 -reference the Message Type column, regardless of hidden columns
                true,
                false
            );
            $('#hideRCBtn span').text("Show RunControl")
        }
    }

    //Used on click on "Check" button in Notification Configuration tab
    function checkNotificationConfig() {
		//get list of selected SA, MT and eventually the options selected
		var valueMT = $("#selectboxMT-NC").val();
	    //console.log("valueMT "+valueMT);
		var valuesSA = $("#selectboxSA-NC").val();
	    //console.log("valuesSA "+valuesSA);

        var valuesL1=[];
        var namesL1=[];
        var valuesL2=[];
        var namesL2=[];

	    $('#notificationconfig tr[name=level1mt-row]').each(function() {
	    	var elem;
	    	$(this).find('td[name=last-td1]').each (function() {
	    		elem=$(this).text();
	    		elem=elem.toString().substring(0,elem.length-1);
            });
	    	$(this).find('td[name=last-td2]').each (function() {
                var elemSelect = $(this).find('select[name=level1mt]');
				var elemRadio = $(this).find('input[type=radio]');
                var elemCheckbox = $(this).find('input[type=checkbox]');
                //var elemTextbox =

				if(elemSelect.length > 0 && elemSelect.val()!="Choose one") { namesL1.push(elem); valuesL1.push(elemSelect.val());}
				if(elemRadio.length > 0) {
					for(var i=0;i<elemRadio.length;i++){
					if(elemRadio[i].checked) { namesL1.push(elem); valuesL1.push(elemRadio[i].value);}
					}
				}
				if(elemCheckbox.length > 0) {
					for(var i=0;i<elemCheckbox.length;i++){
					if(elemCheckbox[i].checked) { namesL1.push(elem); valuesL1.push(elemCheckbox[i].value);}
					}
				}
            });
		})
	    $('#notificationconfig tr[name=level2mt-row]').each(function() {
	    	var elem;
	    	$(this).find('td[name=last-td1]').each (function() {
                //remove last char ':
				elem=$(this).text();
	    		elem=elem.toString().substring(0,elem.length-1);
            });
	    	$(this).find('td[name=last-td2]').each (function() {
                var elemSelect = $(this).find('select[name=level2mt]');
				var elemRadio = $(this).find('input[type=radio]');
                var elemCheckbox = $(this).find('input[type=checkbox]');
                //var elemTextbox =

				if(elemSelect.length > 0 && elemSelect.val()!="Choose one") { namesL2.push(elem); valuesL2.push(elemSelect.val());}
				if(elemRadio.length > 0) {
					for(var i=0;i<elemRadio.length;i++){
					if(elemRadio[i].checked) { namesL2.push(elem); valuesL2.push(elemRadio[i].value);}
					}
				}
				if(elemCheckbox.length > 0) {
					for(var i=0;i<elemCheckbox.length;i++){
					if(elemCheckbox[i].checked) { namesL2.push(elem); valuesL2.push(elemCheckbox[i].value);}
					}
				}
            });
		})

		//console.log("namesL1="+namesL1);
	    //console.log("valuesL1="+valuesL1);
		//console.log("namesL2="+namesL2);
	    //console.log("valuesL2="+valuesL2);

		var egroupslist="";
		$.ajaxSetup({async: false});
		$.get("checkNotificationConfig", { MT: valueMT, SA: valuesSA, L1names: namesL1, L1values: valuesL1, L2names: namesL2, L2values: valuesL2}, function(data) {
   			egroupslist=data;
 		}, 'json');
		$.ajaxSetup({async: true});
		//console.log(egroupslist);
		$('#egroupstable tr').remove();
		$('#egoupslistmessage').html("List of egroups used by ELisA for the email notification:");
		var remInst = "${remoteInstallation}";
		//for installation in CERN domain, use egroups api for check user membership, subscribe and usubscribe
		if(remInst === 'false') {
			egroupslist.toString().split(",").forEach(function (item) {
				//keep only the part before the cern.ch domain
				var egrname=item.trim().split("@");
				//check subscription of the user email and add buttons
				var ismemberOf = checkMemberOfEgroup(egrname[0]);
				if(ismemberOf) {
					if (ismemberOf === 'Subscribe') {
						var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'><input type=\"button\" value=\"" + ismemberOf + "\" onclick=\"subscribeEGroup(this,'" + egrname[0] + "');\" /></td><td class='td3'></td></tr>";
					} else if (ismemberOf === 'Unsubscribe') {
						var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'><input type=\"button\" value=\"" + ismemberOf + "\" onclick=\"unsubscribeEGroup(this,'" + egrname[0] + "');\" /></td><td class='td3'></td></tr>";
					} else if (ismemberOf.startsWith("NOT_MEMBER")) {
						var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'><input type=\"button\" value=\"Subscribe\" onclick=\"subscribeEGroup(this,'" + egrname[0] + "');\" />" + ismemberOf + "</td><td class='td3'></td></tr>";
					} else {
						var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'>" + ismemberOf + "</td><td class='td3'></td></tr>";
					}
				} else {
					var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'></td><td class='td3'></td></tr>";
				}
				$('#egroupstable').append(str);
			});
		}
		//for remote installation outside CERN domain, do not check user membership and hide the buttons for subscription
		else {
			egroupslist.toString().split(",").forEach(function (item) {
				var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td></tr>";
				$('#egroupstable').append(str);
			});
		}
    }

	function subscribeEGroup(elem,egroup) {
		var resp="";
		var mails="";
		$.ajaxSetup({async: false});
		$.get("addEmailToEgroup", {egroupName:egroup, emails:mails}, function(result) {
			//console.log(result);
			resp=result;
 		}, 'text');
		$.ajaxSetup({async: true});
		if(resp==='Success') {
			$(elem).parent().next().text(resp+"! Done");
			$(elem).val('Unsubscribe');
			$(elem).attr('onclick', 'unsubscribeEGroup(this,\'' + egroup + '\')');
		}
		else if (resp.toLocaleLowerCase().includes('Insufficient privileges'.toLowerCase())) {
			$(elem).parent().next().text(resp+"! Use CERN IT interface https://e-groups.cern.ch to subscribe.");
		}
	}

	function unsubscribeEGroup(elem,egroup) {
		var resp="";
		var mails="";
		$.ajaxSetup({async: false});
		$.get("removeEmailFromEgroup", {egroupName:egroup, emails:mails}, function(result) {
			//console.log(result);
			resp=result;
 		}, 'text');
		$.ajaxSetup({async: true});
		if(resp==='Success') {
			$(elem).parent().next().text(resp+"! Done");
			$(elem).val('Subscribe');
			$(elem).attr('onclick', 'subscribeEGroup(this,\'' + egroup + '\')');$(elem).parent().next().text(resp+"! Done");
		}
		else if (resp.toLocaleLowerCase().includes('Insufficient privileges'.toLowerCase())) {
			$(elem).parent().next().text(resp+"! Use CERN IT interface https://e-groups.cern.ch to unsubscribe.");
		}

	}

	function searchEGroup(egroup) {
		var resp;
		$.ajaxSetup({async: false});
		$.get("searchEGroupByName", {name:egroup}, function(result) {
			//console.log(result);
			resp=result;
 		}, 'text');
		$.ajaxSetup({async: true});
		return resp;
	}
	function checkMemberOfEgroup(egroup) {
		var resp;
		$.ajaxSetup({async: false});
		$.get("checkMemberOfEgroup", {name:egroup}, function(result) {
			//console.log(result);
			resp=result;
 		}, 'text');
		$.ajaxSetup({async: true});
		return resp;
	}

	$.fn.dataTable.ext.buttons.expandAll = {
    	action: function ( e, dt, node, config ) {
        	expandAll();
    }};
	$.fn.dataTable.ext.buttons.collapseAll = {
    	action: function ( e, dt, node, config ) {
        	collapseAll();
    }};
	$.fn.dataTable.ext.buttons.reload = {
    	action: function ( e, dt, node, config ) {
			$("#daterange").prop("selectedIndex", 0);
			$("#SBfetch").val('');
			$("#SBfetchfrom").val('');
			$("#SBfetchto").val('');
			$("#SBmessagetype").val('');
			$('#elisatable').DataTable().searchBuilder.rebuild();
			$("#SBoptval0").val('');$("#SBoptval1").val('');
			$("#notifs").html("");
			$("#newentryCounter").html("");
			loadDT();
    }};

	function loadDT() {
		//Build the object to pass the request parameters to ajax call
		var params={};
		params['clientlogbook'] = "${logbookName}";
		params['messagetype'] = null;
		params['fetch'] = null;
		var presetdate = $("#daterange option:selected").val();  //entries from last *
		if(presetdate) {
			params['fetch'] = presetdate;
			$("#SBfetch").val(presetdate);
			params['fetchfrom'] = null;
			params['fetchto'] = null;
			params['messagetype'] = null;
		}
		if($("#SBfetchfrom").val().length !==0 && $("#SBfetchto").val().length !==0) {
			params['fetchfrom'] = $("#SBfetchfrom").val();
			params['fetchto'] = $("#SBfetchto").val();
			params['fetch'] = $("#SBfetch").val('');
			$("#daterange").prop("selectedIndex", 0);
		}
		if($("#SBmessagetype").val().length !==0) {
			params['messagetype'] = $("#SBmessagetype").val();
		}
		$(".customMTOption option:selected").each(function(idx) {
			if($(this).val().length !==0 && $(this).val()!="Value") {
				params['optval'+idx] = $(this).val();
				$("#SBoptval"+idx).val($(this).val());
			}
		});
		//console.log(params);
		oTable.ajax.reload();oTable.clear().draw();
		setTimeout(function(){ oTableThread.ajax.reload(); },100 );
	}
	function removeTags(string, array){
	  return array ? string.split("<").filter(function(val){ return f(array, val); }).map(function(val){ return f(array, val); }).join("") : string.split("<").map(function(d){ return d.split(">").pop(); }).join("");
	  function f(array, value){
		return array.map(function(d){ return value.includes(d + ">"); }).indexOf(true) != -1 ? "<" + value : value.split(">")[1];
	  }
	}
	$(document).ready(function() {
		//to format the date and time in the search builder condition
		$.fn.dataTable.moment('YYYY-MM-DD HH:mm');
		//this is to apply ellipsis rendered and joining columns renderer
		$.fn.dataTable.render.multi = function(renderArray) {
			return function(d, type, row, meta) {
				for(var r = 0; r < renderArray.length; r++) {
					d = renderArray[r](d, type, row, meta);
				}
				return d;
			}
		}
		$.fn.dataTable.render.threads = function ( ) {
    		return function ( data, type, row ) {
    			if(row[1]!=0)
					return "["+row[1]+"] "+row[8];
				else
					return row[8];
    	}}
		$.fn.dataTable.render.textashtml = function ( ) {
    		return function ( data, type, row ) {
				var sanitizedHTML = DOMPurify.sanitize(data);
				var cleanHTML = removeTags(sanitizedHTML);
				return cleanHTML;
    	}}
		$.fn.dataTable.render.entryIdURL = function () {
			return  function ( data, type, row ) {
				let link="display/"+row[4]+window.location.search; return "<a href='' onClick=\"window.open('"+link+"');return false\">"+row[5]+"</a>";
			}}

		var $tabs = $("#tabs").tabs( {
			fillSpace: true,
			active:1,
			//	autoHeight : true,
			"show": function(event, ui) {
				//console.log("show "+ui.panel.id);
				if ( ui.panel.id=="tabs-1" || ui.panel.id=="tabs-2" ) { $.fn.dataTable.tables({ visible: true, api: true }).columns.adjust();}
				if ( ui.panel.id=="tabs-6" ) {
					initNotificationConfig();
				}
			}
			//cache: true
		} );

		//disable hit enter key on subject and author text fields
		$('#nmSubject, #nmAuthor').on('keydown', function(e) {
			if ((e.key && e.key === 'Enter') || e.which === 13) {
				e.preventDefault();
			}
		});

		//add row under the header with columns filter
		$('#elisatable thead tr').clone(true).appendTo( '#elisatable thead' );
		$('#elisatable thead tr:eq(1) th').each( function (i) {
			$(this).addClass("thcolfilter");
			var title = $(this).text();
			if(i<3) $(this).html('<input type="text" class="inputcolfilter" />');
			if(i==3) {
				$(this).css('background-color','white');
				$(this).html('<input type="text" class="inputcolfilter" style="display:none" /><a id="resetFilters" title="Reset all filters" style="color: grey;">Reset</a>');
			}
			else $(this).html('<input type="text" class="inputcolfilter" placeholder="Search ' + title + '" />');
			$('input', this).on('keyup change', function () {
				if (oTable.column(i).search() !== this.value) {
					oTable
							.column(i)
							//enable regex
							.search(this.value, true, false)
							.draw();
				}
			});
		});
		//add row under the header with columns filter
		$('#elisatableThread thead tr').clone(true).appendTo( '#elisatableThread thead' );
		$('#elisatableThread thead tr:eq(1) th').each( function (i) {
				$(this).addClass("thcolfilter");
				var title = $(this).text();
				if(i<3) $(this).html('<input type="text" class="inputcolfilter" />');
				if(i==3) $(this).html('<input type="text" class="inputcolfilter" style="display:none" /><a id="resetFiltersTh" title="Reset all filters" style="color: grey;">Reset</a>');
				else $(this).html('<input type="text" class="inputcolfilter" placeholder="Search ' + title + '" />');
				$('input', this).on('keyup change', function () {
					if (oTableThread.column(i).search() !== this.value) {
						oTableThread
								.column(i)
								.search(this.value,true, false)
								.draw();
					}
				});
    	});
		//reset all columns filters
		$('#resetFilters').click(function(){ oTable.search( '' ).columns().search( '' ).draw(); $('thead input').val(''); return false; });
		$('#resetFiltersTh').click(function(){ oTableThread.search( '' ).columns().search( '' ).draw(); $('thead input').val(''); return false; });

		var saalllist="${salist}";
		saalllist=saalllist.toString().slice(1,saalllist.length-1); //remove []
		var lineSA = saalllist.toString().split(',');  // Split into lines

		oTable = $('#elisatable').DataTable({
			dom : '<"H"B<"toolbarFetchEntries">fpli>rt<"F">Q',
			ajax: {
				url: 'entries2json.htm?view_type=flat',
				data: function(d) {
					return $.extend({},d,{
					clientlogbook:"${logbookName}",
					fetch:$("#SBfetch").val(),
					messagetype:$("#SBmessagetype").val(),
					fetchfrom:$("#SBfetchfrom").val(),
					fetchto:$("#SBfetchto").val(),
					optval0:$("#SBoptval0").val(),
					optval1:$("#SBoptval1").val()
					});
				},
				dataSrc: ''
			},
			processing: true,
			deferRender: true,
			jQueryUI : true,
			pagingType: "full",
			pageLength: 15,
			lengthMenu: [15, 50, 100, 200],
			order : [[ 5, "desc" ]] ,
			orderCellsTop: true,
			autoWidth : false,
			language : {
				search : "Search all cols:",
				lengthMenu: "Show _MENU_",
				searchBuilder: {
					button: 'Filter',
					data: 'Column',
					title: {
								0: 'Search Builder',
								_: 'Search builder: choose first Date_Time [%d]'
							},
					add: 'Add filter'
					},
				paginate: {
					first:    '&lt;&lt;',   //<<
					previous: '&lt;',       //<
					next:     '&gt;',       //>
					last:     '&gt;&gt;'    //>>
				}
			},
			columnDefs: [
				{ targets: [ 3,11 ], orderable: false },
				//threadID 0 //hasReplies 1 //replyTo 2 //changedBy 13
				{ targets: [ 0,1,2,13 ], visible: false, "className": "noVis"},
				//details +/-
				{ targets: [ 3 ], "width": "2%", "className":"noVis tdIcon details-control" },
				//entryID
				{ targets: [ 4 ], visible:false, "width": "5%", searchBuilder: {defaultCondition: "="}},
				//Date&Time
				{ targets: [ 5 ], "width": "10%", "className":"noVis tdDate nowrap", searchBuilder: {defaultCondition: "between"},render: $.fn.dataTable.render.entryIdURL()},
				//status
				{ targets: [ 6 ], visible:true, "width": "5%", "className":"status", searchBuilder: {defaultCondition: "="},
					"createdCell": function (td, cellData, rowData, row, col) {
						if ( rowData[13]!=null ) {
							$(td).addClass("statusupdated");
						}
					}
				},
				//Author
				{ targets: [ 7 ], "width": "10%", "className":"nowrap", searchBuilder: {defaultCondition: "contains"},
					//render: $.fn.dataTable.render.ellipsis(25, true, true)
					render: $.fn.dataTable.render.multi([
						$.fn.dataTable.render.textashtml(),
						$.fn.dataTable.render.ellipsis(25,true,true)
					])
				},
				//Subject
				{ targets: [ 8 ], type: 'stringTxtSbj', "width": "15%", "className":"nowrap", searchBuilder: {defaultCondition: "contains"},
					render: $.fn.dataTable.render.multi([
						$.fn.dataTable.render.textashtml(),
						$.fn.dataTable.render.ellipsis(40,true,true)
					])
				},
				//Message Type
				{ targets: [ 9 ], type: 'stringMT', "width": "10%", "className":"nowrap", searchBuilder: {defaultCondition: "="}},
				//System Affected
				{ targets: [ 10 ], type: 'stringSA', "width": "10%", "className":"nowrap", searchBuilder: {defaultCondition: "contains"}, render: $.fn.dataTable.render.ellipsis(25, true, true) },
				//Text
				{ targets: [ 11 ], type: 'stringTxtSbj', "width": "20%", "className": "nowrap", searchBuilder: {defaultCondition: "contains"},
					render: $.fn.dataTable.render.multi([
						$.fn.dataTable.render.textashtml(),
						$.fn.dataTable.render.ellipsis(60,true,true)
					])
				 },
				//Username
				{ targets: [ 12 ], visible:false, "width": "5%",searchBuilder: {defaultCondition: "="}}
			],
			buttons: [
				{
					extend: 'colvis', className: 'tableButton',
					columns: ':not(.noVis)',
					tag: 'img', attr: {src: 'images/tableconfig.png'},titleAttr:'Show/Hide columns'
				},
				{
					extend: 'expandAll', className: 'tableButton',
					tag: 'img',
					attr: {src: 'images/viewthread.png', height: '22px;'},
					titleAttr: 'Expand all rows on page'
				},
				{
					extend: 'collapseAll', className: 'tableButton',
					tag: 'img',
					attr: {src: 'images/hidethread.png', height: '22px;'},
					titleAttr: 'Collapse all rows on page'
				},
				{
					extend: 'searchBuilder', className: 'tableButton',
					tag: 'img',
					attr: {src: 'images/find.png', height: '22px;'},
					titleAttr: 'Search Builder',
					config: {
						columns: [4,5,6,7,8,9,10,11,12],
						greyscale: true,
						conditions:{
							moment:{
								//remove some conditions for date_time
								'!between': null,	// "Not Between"
								'!=': null,			// "Not"
								'null': null,		// "Empty"
								'!null': null,		// "Not Empty"
								'<': null,			// "before"
								'>': null,			// "after"
								'=': null,			// equals
								'between':{
									init: function (that, fn, preDefined = null) {
										let searchDelay = that.s.dt.settings()[0].searchDelay;
										var els = [
											$('<input/>')
													.addClass(that.classes.value)
													.addClass(that.classes.input)
													.dtDateTime({
														prependTo: 'input',
														format: that.s.dateFormat ? that.s.dateFormat : undefined
													})
													.on('change', function () {
														$('#SBfetchfrom').val($(this).val());
														fn(that, this);
													}),
											$('<span>')
													.addClass(that.classes.joiner)
													.html("and"),
											$('<input/>')
													.addClass(that.classes.value)
													.addClass(that.classes.input)
													.dtDateTime({
														prependTo: 'input',
														format: that.s.dateFormat ? that.s.dateFormat : undefined
													})
													.on('change', function () {
														$('#SBfetchto').val($(this).val());
														loadDT();
														fn(that, this);
													}),
										];
										// If there are and preDefined values then add them
										if (preDefined !== null && preDefined.length > 0) {
											els[0].val(preDefined[0]);
											els[2].val(preDefined[1]);
										}
										// This is add responsive functionality to the logic button without redrawing everything else
										that.s.dt.one('draw.dtsb', () => {
											that.s.topGroup.trigger('dtsb-redrawLogic');
										});
										return els;
									},
									//do not compare, just display the entries
									search: function (value, comparison) {
										return value;
									}
								}
							},
							//custom type for MT to be able to overwrite the equal condition only for that column
							stringMT: {
								'=': {
									conditionName: 'Equals',
									init: function (that, fn, preDefined = null,array = false) {
										let column = that.dom.data.children('option:selected').val();
										let indexArray = that.s.dt.rows().indexes().toArray();
										let settings = that.s.dt.settings()[0];
										that.dom.valueTitle.prop('selected', true);
										// Declare select element to be used with all of the default classes and listeners.
										let el =
												$('<select/>')
														.addClass(that.classes.value)
														.addClass(that.classes.dropDown)
														.addClass(that.classes.italic)
														.addClass(that.classes.greyscale)
														.addClass(that.classes.select)
														.append(that.dom.valueTitle)
														.on('change.dtsb', function() {
															$('#SBmessagetype').val($(this).val());
															//clean existing selects and hidden input
															let optionsMT = document.querySelectorAll('.customMTOption');
															optionsMT.forEach(box => { box.remove(); });
															let attribs	= getL1AttrByMT($('#SBmessagetype').val());
															attribs.forEach( function (item) {
																let arrayoptVal = getL1ValuesByMT(item,$('#SBmessagetype').val())
																let op = $('<select/>')
																		.addClass("customMTOption")
																		.addClass(that.classes.value)
																		.addClass(that.classes.dropDown)
																		.addClass(that.classes.italic)
																		.addClass(that.classes.greyscale)
																		.addClass(that.classes.select)
																		.on('change.dtsb', function () {
																			loadDT();
																			fn(that, this);
																		});
																var x = document.createElement('option');
																var y = document.createTextNode('Value');
																x.append(y);
																op.append(x);
																for (var i = 0; i < arrayoptVal.length; i++) {
																	var ab = TrimString(arrayoptVal[i]); //remove spaces
																	var o = document.createElement('option');
																	var m = document.createTextNode(ab);
																	o.appendChild(m);
																	op.append(o);
																}
																that.dom.inputCont.append(op);

															});
															if ($('#SBfetchto').val()!="" && $('#SBfetchto').val()!=null) {
																loadDT();
															}
															fn(that, this);
														});
										let added = [];
										let options = [];
										// Add all of the options from the table to the select element.
										// Only add one option for each possible value
										for (let index of indexArray) {
											let filter = settings.oApi._fnGetCellData(
													settings, index, column, typeof that.c.orthogonal === 'string' ?
															that.c.orthogonal :
															that.c.orthogonal.search
											);
											let value = {
												filter: typeof filter === 'string' ?
														filter.replace(/[\r\n\u2028]/g, ' ') : // Need to replace certain characters to match search values
														filter,
												index,
												text: settings.oApi._fnGetCellData(
														settings,
														index,
														column,
														typeof that.c.orthogonal === 'string' ?
																that.c.orthogonal :
																that.c.orthogonal.display
												)
											};
											// Function to add an option to the select element
											let addOption = (filt, text) => {
												if (that.s.type.includes('html') && filt !== null && typeof filt === 'string') {
													filt.replace(/(<([^>]+)>)/ig, '');
												}
												// Add text and value, stripping out any html if that is the column type
												let opt = $('<option>', {
													type: Array.isArray(filt) ? 'Array' : 'String',
													value: filt
												})
														.data('sbv', filt)
														.addClass(that.classes.option)
														.addClass(that.classes.notItalic)
														// Have to add the text this way so that special html characters are not escaped - &amp; etc.
														.html(
																typeof text === 'string' ?
																		text.replace(/(<([^>]+)>)/ig, '') :
																		text
														);
												let val = opt.val();
												// Check that this value has not already been added
												if (added.indexOf(val) === -1) {
													added.push(val);
													options.push(opt);
													if (preDefined !== null && Array.isArray(preDefined[0])) {
														preDefined[0] = preDefined[0].sort().join(',');
													}
													// If this value was previously selected as indicated by preDefined, then select it again
													if (preDefined !== null && opt.val() === preDefined[0]) {
														opt.prop('selected', true);
														el.removeClass(that.classes.italic);
														that.dom.valueTitle.removeProp('selected');
													}
												}
											};
											addOption(value.filter, Array.isArray(value.text) ? value.text.join(', ') : value.text);
										}
										options.sort((a, b) => {
											if (a.val() < b.val()) {
												return -1;
											}
											else if (a.val() > b.val()) {
												return 1;
											}
											else {
												return 0;
											}
										});
										for (let opt of options) {
											el.append(opt);
										}
										return el;
									},
									inputValue: $.fn.dataTable.Criteria.inputValueSelect,
									isInputValid: $.fn.dataTable.Criteria.isInputValidSelect,
									search: function ( value, comparison) {
										return value === comparison[0];
									}
								},
								//add regex search condition
								'regex': {
									conditionName: 'Matches Regex',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function (value, regex) {
										var reg = new RegExp(regex, 'g');
										return reg.test(value);
									}
								}
							},
							//custom type for SA, as the string specific criteria are not good
							stringSA: {
								'=': {
									conditionName: 'Equals',
									init: function(that, fn, preDefined = null) {
										let added = [];
										let el = $('<select multiple="multiple"/>');
										// Set necessary listener to trigger search
										el.on('change', function() { fn(that, el); });
										for (var i = 0; i < lineSA.length; i++) {
											var sa = TrimString(lineSA[i]); //remove spaces
											// Extract the relevant data
											let value = {
												filter: sa,
												text: sa
											};
											// If we have not already added this value
											if (added.indexOf(value.filter) === -1) {
												// Create the option to add to the select 2 element
												let opt = $('<option>', { text : value.text, value : value.filter })
														.addClass(that.classes.option)
														.addClass(that.classes.italic);
												$(el).append(opt);
												// Take note of the filter value so we do not add it again
												added.push(value.filter);
												if (preDefined !== null && Array.isArray(preDefined[0])) {
													preDefined[0] = preDefined[0].sort().join(',');
												}
												// Check if it is preDefined and if so select it
												if (preDefined !== null) {
													var lineArrayALL = preDefined.toString().split(',');  // Split into lines
													for (var i = 0; i < lineArrayALL.length; i++) {
														var sa = TrimString(lineArrayALL[i]); //remove spaces
														if (opt.val() === sa) {
															opt.attr('selected', true);
														}
													}
												}
											}
										}
										// Trigger select on the select element when it is inserted into the dom
										$(el).on('dtsb-inserted', function(){
											$(el).multiselect({
												noneSelectedText : 'Value',
												selectedList : 3,
												position: {
													my: 'left bottom',
													at: 'left top'
												},
												minWidth: 1000
											});
										})
										return el;
									},
									inputValue: function (el) {
										let values = [];
										for (let element of el) {
											values.push($(element).val());
										}
										return values;
									},
									isInputValid: function (el, that) {
										// If no options have been selected, or one has but it has no value then do not include the criteria
										if ( $(el[0]).has('option:selected').length < 1 ||
												(
														$(el[0]).has('option:selected').length === 1 &&
														$($(el[0]).children('option:selected')[0]).text().length === 0
												)
										) {
											return false;
										}
										return true;
									},
									search: function ( value, comparison) {
										//add space after each comma when multiple SA are selected, else the string comparison is not working
										const spaced = comparison.toString().replaceAll(',', ', ');
										return value === spaced.toString();
									}
								},
								'contains': {
									conditionName: 'Contains',
									init: function(that, fn, preDefined = null) {
										let added = [];
										let el = $('<select multiple="multiple"/>');
										// Set necessary listener to trigger search
										el.on('change', function() { fn(that, el); });
										for (var i = 0; i < lineSA.length; i++) {
											var sa = TrimString(lineSA[i]); //remove spaces
											// Extract the relevant data
											let value = {
												filter: sa,
												text: sa
											};
											// If we have not already added this value
											if (added.indexOf(value.filter) === -1) {
												// Create the option to add to the select 2 element
												let opt = $('<option>', { text : value.text, value : value.filter })
														.addClass(that.classes.option)
														.addClass(that.classes.italic);
												$(el).append(opt);
												// Take note of the filter value so we do not add it again
												added.push(value.filter);
												if (preDefined !== null && Array.isArray(preDefined[0])) {
													preDefined[0] = preDefined[0].sort().join(',');
												}
												// Check if it is preDefined and if so select it
												if (preDefined !== null) {
													var lineArrayALL = preDefined.toString().split(',');  // Split into lines
													for (var i = 0; i < lineArrayALL.length; i++) {
														var sa = TrimString(lineArrayALL[i]); //remove spaces
														if (opt.val() === sa) {
															opt.attr('selected', true);
														}
													}
												}
											}
										}
										// Trigger select on the select element when it is inserted into the dom
										$(el).on('dtsb-inserted', function(){
											$(el).multiselect({
												noneSelectedText : 'Value',
												selectedList : 3,
												position: {
													my: 'left bottom',
													at: 'left top'
												},
												minWidth: 1000
											});
										})
										return el;
									},
									inputValue: function (el) {
										let values = [];
										for (let element of el) {
											values.push($(element).val());
										}
										return values;
									},
									isInputValid: function (el, that) {
										// If no options have been selected, or one has but it has no value then do not include the criteria
										if ( $(el[0]).has('option:selected').length < 1 ||
												(
														$(el[0]).has('option:selected').length === 1 &&
														$($(el[0]).children('option:selected')[0]).text().length === 0
												)
										) {
											return false;
										}
										return true;
									},
									search: function ( value, comparison) {
										var returnsearch=false;
										var lineArrayALL = comparison.toString().split(',');  // Split into lines
										for (var i = 0; i < lineArrayALL.length; i++) {
											var sa = TrimString(lineArrayALL[i]); //remove spaces
											if(value.includes(sa)) {
												returnsearch = true;
											}
										}
										return returnsearch;
										//return value.includes(comparison[0][i]);
									}
								}
							},
							stringTxtSbj:{
								//change Equals and Not as they fill in select dropdown with all values from table
								//this can be problematic for performance and not really useful
								//had to add all other conditions by hand here as I can't overwrite just '=' and '!='
								'=': {
									conditionName: 'Equals',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return value === comparison[0];
									}
								},
								'!=': {
									conditionName: 'Not',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.inputValueInput,
									search: function ( value, comparison) {
										return value !== comparison[0];
									},
								},
								'starts': {
									conditionName: 'Starts With',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return value.toLowerCase().indexOf(comparison[0].toLowerCase()) === 0;
									},
								},
								'!starts': {
									conditionName: 'Does Not Start With',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return value.toLowerCase().indexOf(comparison[0].toLowerCase()) !== 0;
									},
								},
								'contains': {
									conditionName: 'Contains',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return value.toLowerCase().includes(comparison[0].toLowerCase());
									},
								},
								// eslint-disable-next-line sort-keys
								'!contains': {
									conditionName: 'Does Not Contain',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return !value.toLowerCase().includes(comparison[0].toLowerCase());
									},
								},
								'ends': {
									conditionName: 'Ends With',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return value.toLowerCase().endsWith(comparison[0].toLowerCase());
									},
								},
								// eslint-disable-next-line sort-keys
								'!ends': {
									conditionName: 'Does Not End With',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function ( value, comparison) {
										return !value.toLowerCase().endsWith(comparison[0].toLowerCase());
									},
								},
								'null': {
									conditionName: 'Empty',
									init: $.fn.dataTable.Criteria.initNoValue,
									inputValue() {
										return;
									},
									isInputValid() {
										return true;
									},
									search: function ( value ) {
										return value === null || value === undefined || value.length === 0;
									},
								},
								'!null': {
									conditionName: 'Not Empty',
									init: $.fn.dataTable.Criteria.initNoValue,
									inputValue() {
										return;
									},
									isInputValid() {
										return true;
									},
									search: function ( value ) {
										return !(value === null || value === undefined || value.length === 0);
									},
								},
								//add regex search condition for columns type string
								'regex': {
									conditionName: 'Matches Regex',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function (value, regex) {
										var reg = new RegExp(regex, 'g');
										return reg.test(value);
									}
								},
							},
							string:{
								//add regex search condition for columns type string
								'regex': {
									conditionName: 'Matches Regex',
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput,
									search: function (value, regex) {
										var reg = new RegExp(regex, 'g');
										return reg.test(value);
									}
								},
							},
							//for EntryID column equals condition show input field instead of select with all ids
							num: {
								'=':{
									init: $.fn.dataTable.Criteria.initInput,
									inputValue: $.fn.dataTable.Criteria.inputValueInput,
									isInputValid: $.fn.dataTable.Criteria.isInputValidInput
								}
							}
						}
					}
				},
				{
					extend: 'reload', className: 'tableButton',
					tag: 'img',
					attr: {src: 'images/refresh.png', height: '22px;'},
					titleAttr: 'Reload default data table and remove all filters'
				}
			],
			scrollY: $(window).height() - 200,
			scrollX: false,
			fixedHeader:false,
			//the filters and info panels are not shrinking when rows<rows/page
			scrollCollapse: false,
			retrieve: true,
			drawCallback: function (settings) {
				var numcolumns = this.oApi._fnVisbleColumns(settings);
				fcmcAddRows(this, numcolumns, settings._iDisplayLength);
			},
			stateSave: true,
			stateDuration: 0, //no time limit for the state saved
			//use localStorage not cookie
			stateSaveCallback: function (settings, data) {
				localStorage.setItem( 'DataTables_F_'+window.location.pathname, JSON.stringify(data) );
			},
			stateLoadCallback: function (settings) {
				var data = localStorage.getItem('DataTables_F_'+window.location.pathname);
				return JSON.parse(data);
			},
			stateLoadParams: function(settings, data) {
				for (i = 0; i < data.columns["length"]; i++) {
					var col_search_val = data.columns[i].search.search;
					if (col_search_val != "") {
						$("input", $("thead tr:eq(1) th")[i]).val(col_search_val);
					}
				}
			},
		});
		oTable.on( 'xhr', function ( e, settings, json ) {
			//console.log( 'Ajax event occurred. settings data params: ', settings.ajax.data() );
		} );

		var slist="${status_list}";
		slist=slist.toString().slice(1,slist.length-1); //remove []
		var linestatus = slist.toString().split(',');  // Split into lines
		const default_status = ["open", " closed"];

		$('#elisatable tbody').on('click', '.status', function() {
			//if status is the default [open,closed], do not show the update status dropdown.
		    if (!(linestatus.toString() === default_status.toString())) {
				var nTr = this.parentNode;
				if (!$('#elisatable').hasClass("editing")) {
					$(this).addClass("statusupdated");
					$('#elisatable').addClass("editing");
					var aData = oTable.row(nTr).data();
					$(this).empty().append($("<select></select>", {
						"id": "Status_" + aData[4],
						"class": "changeStatus"
					}).append(function () {
						var options = [];
						options.push($("<option></option>"));
						$.each(linestatus, function (k, v) {
							options.push($("<option></option>", {
								"text": v.trim(),
								"value": v.trim()
							}))
						})
						return options;
					}));
				}
			}
		});

		$('#elisatable tbody').on('change', '.changeStatus', function() {
				var $this = $(this);
				var $thisCell = oTable.cell($this.parents('td'));
				var tempData = oTable.row($this.closest("tr")).data().slice();
				if($this.val()==tempData[6]){
					if(tempData[13]==null) {
						$this.parents('td').removeClass("statusupdated");
					}
					oTable.row($this.closest("tr")).data(tempData);
			    	$thisCell.draw(false);  //does not do anything I think
				}
				else {
					tempData[6] = $this.val();
					var changedby="";
					var logbook = "${logbookName}";
					$.ajaxSetup({async: false});
					$.get("updateEntryStatus", {messID:tempData[4], logbook:logbook, newstatus:$this.val()}, function (result) {
						changedby = result;
					}, 'text');
					$.ajaxSetup({async: true});
					tempData[13]=changedby;
					//update the data in the table
					oTable.row($this.closest("tr")).data(tempData);
				}
				//$thisCell.data($this.val()).draw();  //this is scrolling the table to top
				$('#elisatable').removeClass("editing");
		});

		$(document).on('click','#buttonFetch',function () {
			$("#SBfetchfrom").val('');
			$("#SBfetchto").val('');
			$("#SBmessagetype").val('');
			$("#SBfetch").val($("#daterange option:selected").val());
			$("#SBoptval0").val('');$("#SBoptval1").val('');
			$("#notifs").html("");
			$("#newentryCounter").html("");
			loadDT();
		});
		$(document).on('mouseup','button.dtsb-clearAll',function(){
			//console.log("clear All SB");
			$("#SBfetch").val('');
			$("#SBfetchfrom").val('');
			$("#SBfetchto").val('');
			$("#SBmessagetype").val('');
			$("#SBoptval0").val('');$("#SBoptval1").val('');
			$('#elisatable').DataTable().searchBuilder.rebuild();
			$("#notifs").html("");
			$("#newentryCounter").html("");
			loadDT();
		});
		 oTableThread = $('#elisatableThread').DataTable({
			dom : '<"H"Bfpli>rt<"F">',
			ajax: {
				url: "entries2json.htm?view_type=thread",
				data: function(d) {
				/*	d.clientlogbook="${logbookName}";
					d.fetch=$("#SBfetch").val(),
					d.messagetype=$("#SBmessagetype").val();
					d.fetchfrom=$("#SBfetchfrom").val();
					d.fetchto=$("#SBfetchto").val();
				*/
				return $.extend({},d,{
					clientlogbook:"${logbookName}",
					fetch:$("#SBfetch").val(),
					messagetype:$("#SBmessagetype").val(),
					fetchfrom:$("#SBfetchfrom").val(),
					fetchto:$("#SBfetchto").val(),
					optval0:$("#SBoptval0").val(),
					optval1:$("#SBoptval1").val()
				});
				},
				dataSrc: ''
			},
			processing: true,
			deferRender: true,
			jQueryUI : true,
			pagingType: "full",
			pageLength: 15,
			lengthMenu: [15, 50, 100, 200],
			order : [[ 5, "desc" ]] ,
			orderCellsTop: true,
			autoWidth : false,
			language : {
				search : "Search all cols:",
				lengthMenu: "Show _MENU_",
				paginate: {
					first:    '&lt;&lt;',   //<<
					previous: '&lt;',       //<
					next:     '&gt;',       //>
					last:     '&gt;&gt;' }}, //>>
			columnDefs: [
				{ targets: [ 3,11 ], orderable: false },
				//hasReplies 1 //replyTo 2 //changedBy 13
				{ targets: [ 0,1,2,4,13 ], visible: false },
				{ targets: [ 1,2,13 ], "className": "noVis"},
				//threadID
				{ targets: [ 0 ], "className":"noVis tdThreadID" },
				//details +/-
				{ targets: [ 3 ], "width": "3%", "className":"noVis tdIcon" },
				//entryID
				{ targets: [ 4 ], "width": "5%", "className":"tdID"},
				//Date&Time
				{ targets: [ 5 ], "width": "10%", "className":"noVis tdDate nowrap",
					render: function ( data, type, row ) { return "<a href=\"display/"+row[4]+window.location.search+"\" target=\"_blank\">"+row[5]+"</a>";}},
				//status
				{ targets: [ 6 ], visible:true, "width": "5%", "className":"status", searchBuilder: {defaultCondition: "="},
					"createdCell": function (td, cellData, rowData, row, col) {
						if ( rowData[13]!=null ) {
							$(td).addClass("statusupdated");
						}
					}
				},
				//Author
				{ targets: [ 7 ], "width": "10%", "className":"nowrap",render: $.fn.dataTable.render.ellipsis(25, true, true)},
				//Subject
				{ targets: [ 8 ], "width": "15%", "className":"nowrap",
					render: $.fn.dataTable.render.multi([
    					$.fn.dataTable.render.threads(),
						$.fn.dataTable.render.textashtml(),
						$.fn.dataTable.render.ellipsis(40,true,true)
					])},
				//Message Type
				{ targets: [ 9 ], "width": "10%", "className":"nowrap"},
				//System Affected
				{ targets: [ 10 ], "width": "10%", "className":"nowrap",render: $.fn.dataTable.render.ellipsis(25, true, true) },
				//Text
				{ targets: [ 11 ], "width": "20%", "className":"nowrap",
					render: $.fn.dataTable.render.multi([
						$.fn.dataTable.render.textashtml(),
						$.fn.dataTable.render.ellipsis(60,true,true)
					])},
				//Username
				{ targets: [ 12 ], visible:false, "width": "5%" }
			],
			 buttons: [{
				extend: 'colvis', className: 'tableButton',
				columns: ':not(.noVis)',
				tag: 'img',
				attr: {src: 'images/tableconfig.png'},titleAttr:'Show/Hide columns'
			},
			{
				 extend: 'reload', className: 'tableButton',
				 tag: 'img',
				 attr: {src: 'images/refresh.png', height: '22px;'},
				 titleAttr: 'Reload data table'
			 }],
			fixedHeader:true,
			//the filters and info panels are not shrinking when rows<rows/page
			scrollCollapse: false,
			retrieve: true,
			drawCallback: function (settings) {
				var numcolumns = this.oApi._fnVisbleColumns(settings);
				fcmcAddRows(this, numcolumns, settings._iDisplayLength);
			},
			stateSave: true,
			stateDuration: 0,
			//use localStorage not cookie
			stateSaveCallback: function (settings, data) {
				localStorage.setItem( 'DataTables_TH_'+window.location.pathname, JSON.stringify(data) );
			},
			stateLoadCallback: function (settings) {
				var data = localStorage.getItem('DataTables_TH_'+window.location.pathname);
				return JSON.parse(data);
			},
			 stateLoadParams: function(settings, data) {
				 for (i = 0; i < data.columns["length"]; i++) {
					 var col_search_val = data.columns[i].search.search;
					 if (col_search_val != "") {
						 $("input", $("thead tr:eq(1) th")[i]).val(col_search_val);
					 }
				 }
			 },
		});

		//remove from save state the hidden columns filters that were maybe set before
		$('#elisatable').on( 'column-visibility.dt', function ( e, settings, column, state ) {
			if (state) {
				var visibleIndex = oTable.column.index('toVisible', column);
				$('#elisatable thead tr:eq(1) th:eq('+visibleIndex+') input').val('');
			}
			else {
				oTable.columns(column).search('').draw();
			}
		});
		$('#elisatableThread').on( 'column-visibility.dt', function ( e, settings, column, state ) {
			if (state) {
				var visibleIndex = oTableThread.column.index('toVisible', column);
				$('#elisatableThread thead tr:eq(1) th:eq('+visibleIndex+') input').val('');
			}
			else {
				oTableThread.columns(column).search('').draw();
			}
		});
		//restore saved column filters for visible columns
		var state = oTable.state.loaded();
    	if (state) {
        	oTable.columns().eq(0).each(function (dataIndex) {
			var visibleIndex = oTable.column.index('toVisible', dataIndex);
			//console.log(dataIndex,visibleIndex);
			var colSearch = state.columns[dataIndex].search;
            if (colSearch.search) {
				$('#elisatable thead tr:eq(1) th:eq('+visibleIndex+') input').val(colSearch.search);
            }
        	});
        	oTable.draw();

			oTableThread.columns().eq(0).each(function (dataIndex) {
				var visibleIndex = oTableThread.column.index('toVisible', dataIndex);
				//console.log(dataIndex,visibleIndex);
				var colSearch = state.columns[dataIndex].search;
				if (colSearch.search) {
					$('#elisatableThread thead tr:eq(1) th:eq('+visibleIndex+') input').val(colSearch.search);
				}
			});
			oTableThread.draw();

		}

		$(window).resize( function () {
			if (parseInt($('#elisatable').css('height')) >= $(window).height() - 200) {
                $('.dataTables_scrollBody').css('height', ($(window).height() - 200));
                $('.dataTables_scrollBody').css('max-height', ($(window).height() - 200));
            }
			//get only the visible dataTable that got initialised
			$.fn.dataTable.tables({ visible: true, api: true }).columns.adjust();
		} );
		//toggle all checkbox added for all multiple options
		$(document).on("click", "#toggleAll", function() {
			//find the direct parent with id divlevel1mt or divlevel2mt and then the descendants input checkbox
			var all = $(this).parents('#divlevel1mt,#divlevel2mt').find($("label > input")).prop('checked', this.checked);
		});
		$(document).on('click', '#elisatableThread tbody td:not(.tdDate)', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData = oTableThread.row(nTr).data();
			$('.errorMessage').html("Loading... please wait.");
			$tabs.tabs('select', 4); // switch to thread tab
			if (window.location.search.indexOf('logbook') == 1) {
				$('#tabs-5').load("display/" + aData[4] + window.location.search + "&target=0");
			} else {
				$('#tabs-5').load("display/" + aData[4] + "?target=0");
			}
			return false;
		});
		$(document).on('mouseover','.dataTables_filter', function() {
			this.setAttribute( 'title', "Filter all columns" );
		});
		$(document).on('mouseover','table.display tbody td.nowrap', function() {
			var sTitle;
			sTitle = $(this).text();
			this.setAttribute( 'title', sTitle );
		} );
		$(document).on('mouseover','#elisatable tbody td.tdDate', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData =	oTable.row( nTr ).data();
			var sTitle;
			sTitle = "Entry ID="+aData[4];
			this.setAttribute( 'title', sTitle );
		} );
		$(document).on('mouseover','#elisatable tbody td.status', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData = oTable.row(nTr).data();
			if (aData[13]!=null) {
				var sTitle;
				sTitle = "Changed by " + aData[13];
				this.setAttribute('title', sTitle);
			}
		} );

		$(document).on('mouseover','#elisatableThread tbody td.tdDate', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData =	oTableThread.row( nTr ).data();
			var sTitle;
			sTitle = "Thread ID="+aData[4];
			this.setAttribute( 'title', sTitle );
		} );

		if($('#logbookname').html()=="ProtoDUNE-SP logbook") {
			$("div.dataTables_filter").append("<button' id='hideRCBtn' class='tableButton' onclick='filterRunControl()'>Hide RunControl</button>");
		}

		$("div.toolbarFetchEntries").html("\
			<label>Entries from last: </label>\
			<select id=\"daterange\" name=\"daterange\">\
			<option>Default</option>\
			<option>1 day</option>\
			<option>1 week</option>\
			<option>2 weeks</option>\
			<option>1 month</option>\
			<option>3 months</option>\
			<option>6 months</option>\
			<option>12 months</option></select>\
			<input type='button' class='tableButton' id='buttonFetch' height='28px;' value='Fetch' title='Fetch entries. Default data table is from the last 6 months or last 500 entries' />");

		/* Add event listener for opening and closing details
		 * Note that the indicator for showing which row is open is not controlled by DataTables,
		 * rather it is done here
		 * Do it only for row cells, not for expanded details
		 */
		$('#elisatable tbody').on( 'click', 'td:not(.tdDate):not(.details):not(.tddetails):not(.status)', function () {
			var tr = $(this).closest('tr');
			var row = oTable.row( tr );
			if ( row.child.isShown() ) {
				// This row is already open - close it
				tr.removeClass('shown');
				row.child.hide();
			}
			else {
				// Open this row
				tr.addClass('shown');
				row.child( formatDetails(row.data()),"details" ).show();
			}
		} );
		
		$("input:submit").button();
		$("input:button").button();
		$("button").button();
		//do not turn all images in buttons
		//$("input:image").button();
		$(".tableButton").button();
		$("#searchStatus").multiselect({
			selectedList : 4
		});
        $("#selectboxMT").multiselect({
        	selectedList : 4,
			noneSelectedText : 'Select filter'
		});
        $("#selectboxMT-NC").multiselect({
        	multiple: false,
            header: "Choose one",
            selectedList: 1,
			noneSelectedText : 'Choose one'
		});
        $("#selectboxSA").multiselect({
			noneSelectedText : 'Select filter',
			selectedList : 4,
			minWidth: 1000
		});
		$("#selectboxSA-NC").multiselect({
			noneSelectedText : 'Choose one or more',
			selectedList : 4,
			minWidth: 1000
		});
		$("#insertSA").multiselect({ 
			noneSelectedText : 'Select system affected',			
			selectedList : 4,
			minWidth: 1000
		});

		$('#messDisplay').click(function() {
		    var messID=document.getElementById('entryID').value;
			messDisplay(messID);
		});
		$('#messReply').click(function() {
		    var messID=document.getElementById('entryID').value;
		    messReply(messID);
		});
		$('#messEdit').click(function() {
		    var messID=document.getElementById('entryID').value;
		    messEdit(messID);
		});

		saving_record = 0;
		var $form = $('#insertform');
		$form.bind('submit', function(e) {
			/*	
			 * Initial validity checks on client side for: MT, SA, status, author, subject
			 * as is faster for the user feedback than waiting after the submit for the object validation 
			 * the rest of the object attributes validation is done via Annotations and Validator class.
			 */
			var res=true;
			//add check on limit text length to 50K
			if (getTextBodySize('insertBody').chars > 50000) {
				alert(getTextBodySize('insertBody').chars );
				$('#error_text').html("  Your text is too long, the limit is 50KB.");
				$('#error_text').show();						
	            return res=false;
	        } else {
				$('#error_text').hide();
			}
			
			//add check on text <img> html; avoid drag and drop an image into the text field.
			if($('#netable iframe').contents().find('body').html().indexOf("<img ") != -1) {
				$('#error_text').html("  Do not insert attachment using drag&drop. Use the icon below the Message text.");
				$('#error_text').show();						
				return res=false;
			} else {
				$('#error_text').hide();
			}

			if ($('#domainmt').val() == "No selection") {
				$('#error_mt').html("  Select one.");
				$('#error_mt').show();			
				return res=false;	
			} else {
				$('#error_mt').hide();
			} 

			$("input, select").filter("[name=level1mt]").each(function() { 
			    if($(this).val() == "Choose one"){
			        $(this).parent().prev().find('.NE-error').html("  Select one");
			        $(this).parent().prev().find('.NE-error').show();
				    return res=false;
			    } else {
			        $(this).parent().prev().find('.NE-error').hide();
				}
			});

            //sanitize all input text before submitting
            $("input[type='text']").each(function() {
                var param = $(this).val();
                if (param != '') {
                    var paramchecked = DOMPurify.sanitize(param);
                    if(paramchecked != param){
                        alert("Some of the parameters values are not sanitized. Please change values: "+param);
                        return res=false;
                    }
                }
            });

			if ( $('#insertSA').val() == null || $('#insertSA').val()=="") {
				$('#error_sa').html("  Select at least one.");
				$('#error_sa').show();			
				return res=false;
			} else {
				$('#error_sa').hide();
			} 

			var getstatusValue = $('#NEstatus').val();
			if(getstatusValue == null) {
				$('#error_status').html("  Select one.");
				$('#error_status').show();
				return res = false;
			} else {
				$('#error_status').hide();
			}

			if ($('#nmAuthor').val() == "" ||  $('#nmAuthor').val() == "(null)") {
				$('#error_author').html("  Can not be null.");
				$('#error_author').show();						
				return res=false;	
			} else{
				$('#error_author').hide();
			} 

			if ($('#nmSubject').val() == "" || $.trim( $('#nmSubject').val() ) == '') {
				$('#error_subject').html("  Can not be null or blank.");
				$('#error_subject').show();						
				return res=false;		
			} else {
				$('#error_subject').hide();
			}
			//return res;
			if (res == true) {
				//alert("submit form.");
				if (saving_record === 0) { //If not submitted yet, submit form
					saving_record = 1; //Set variable to show form is in submission
					$('#insertbutton').button("option", "disabled", true);
					$.ajax({
						url: $('#insertform').attr('action'),
						type: "post",
						data: new FormData(this),
						processData: false,
						contentType: false,
						success: function (data) {
							setTimeout('window.location.reload( true )',1000);
							//window.location.reload( true );
							saving_record = 0; //Reset variable to allow record update
						},
						error: function (xhr, statusText, err) {
							console.log("Error:" + xhr.status);
							console.log("Error response text =" + xhr.responseText);
							console.log("err: " + err);
							$('#error_upload').html(xhr.responseText);
							$('#error_upload').show();
							saving_record = 0; //Reset variable to allow record update in case of error
						}
					});
				}
			}
			e.preventDefault();
		});
	}); //end document.ready()
	
function messDisplay(messID) {
	if(messID != "") {
		var win = window.open("display/" + messID + "?logbook=" + "${logbookName}", "_blank");
		win.focus();
	} else alert ("Please specify a valid message ID");
}

function messReply(messID) {
	if(messID != "") {
		var win = window.open("replyTo/" + messID + "?logbook=" + "${logbookName}", "_blank");
		win.focus();
	} else alert("Please specify a valid message ID");
}

function messEdit(messID) {
	if(messID != "") {
		var win = window.open("edit/" + messID + "?logbook=" + "${logbookName}", "_blank");
		win.focus();
	} else alert("Please specify a valid message ID");
}
function messCollapse(emt) {
	var tr = $(emt).parents('tr').prev();
	var row = oTable.row( tr );
	if ( row.child.isShown() ) {
		// This row is already open - close it
		tr.removeClass('shown');
		row.child.hide();
	}
}

$(function() {
	var dates = $( "#from, #to" ).datepicker({
	    dateFormat: "yy-mm-dd",
		onSelect: function( selectedDate ) {
			var option = this.id == "from" ? "minDate" : "maxDate",
				instance = $( this ).data( "datepicker" ),
				date = $.datepicker.parseDate(
					instance.settings.dateFormat ||
					$.datepicker._defaults.dateFormat,
					selectedDate, instance.settings );
			dates.not( this ).datepicker( "option", option, date );
		},
		onClose: function(dateText, inst) { 
			if(dateText=='') {
			    $("#lastXmonths1").removeAttr("disabled"); 
			    $("#lastXmonths3").removeAttr("disabled"); 
			    $("#lastXmonths6").removeAttr("disabled"); 
			    $("#lastXmonths12").removeAttr("disabled");
			    $( "#doSearch" ).button( "option", "disabled", true);
			}
			else if(dateText!=''){
			    $("#lastXmonths1").attr("disabled","disabled"); 
			    $("#lastXmonths3").attr("disabled","disabled"); 
			    $("#lastXmonths6").attr("disabled","disabled"); 
			    $("#lastXmonths12").attr("disabled","disabled");
			    $( "#doSearch" ).button( "option", "disabled", false);
			}
			
		}
	});
 });

function refreshSA4MT (mt) {
	/* query db to get SA for a certain MT */
	var saSEL="";
	var saALL="";
	var samap;
	var logbook = "${logbookName}";
	//tell the post to be syncronous with the rest
	$.ajaxSetup({async: false});
	$.get("retrieveSAbyMT", { mt_type: mt ,logbook: logbook}, function(data) {
			samap=data;
		}, 'json');
	$.ajaxSetup({async: true});

    //console.log("saALL:"+samap.SAALL);
    //get a comma separated string
	// saALL:Pixel,SCT,TRT,ID Gen. (IC),BCM,Lumi/Beam Conditions,LAr,Tile,Lucid,ZDC,ALFA (RPO),AFP,MDT,RPC,TGC,CSC,DAQ,Central DAQ,
	// HLT,LVL1,FTK,Monitoring,DataQuality,Event Displays,Network,SysAdmins,Magnets,Cryo,DCS,Central DCS,DSS,Counting Room,GAS,
	// Radioprotection,Tech. Infra,Safety,Tier0,RunCoord Info,OnlineDB,Other
    saALL=samap.SAALL;
    saSEL=samap.SASEL;

	var el = $("#insertSA").multiselect();
   	$('#insertSA').find('option').each(function() {
                $(this).remove();
    });	
	
   	//console.log("saSELL: "+saSEL.toString());
   	//console.log("saALL: "+saALL.toString());
   	//  when get back from json the format is:
   	//	saSELL: [[Pixel], [SCT], [TRT], [OnlineDB], [Other]]
    //this is not true anymore as I use removeBrackets in COnfigDAOJDBCImpl
	// saSEL=saSEL.toString().slice(1,saSEL.length-1); //remove first and last []
	//saALL=saALL.toString().slice(1,saALL.length-1); //remove first and last []
	
	var lineArrayALL = saALL.toString().split(',');  // Split into lines
	for (var i = 0; i < lineArrayALL.length; i++) {
	 
	 var sa  = TrimString(lineArrayALL[i]); //remove spaces
	 
	 if(sa.toString().charAt(0)=='['){
	 sa=sa.toString().slice(1,sa.length-1); //remove again []
	 }
	 opt = $('<option />', {
			value: sa,
			text: sa
	 });
	 if(saSEL != ""){
	 var lineArraySEL = saSEL.toString().split(',');  // Split into lines
	 for (var j = 0; j < lineArraySEL.length; j++) {
	     var sasel  = TrimString(lineArraySEL[j]); //remove spaces
	     if(sasel.toString().charAt(0)=='['){
	     sasel=sasel.toString().slice(1,sasel.length-1); //remove again []
	     }	     
	     if ( sa == sasel ) {
	       opt.attr('selected','selected');
	     }
	}}
	opt.appendTo( el );
	}
	el.multiselect('refresh');	
}

function initNewEntry() {
	var mmt=document.getElementById('domainmt');
	if(mmt.value=="No selection"){
		$("#insertSA").multiselect("disable");
		$('#netable tr[name=level1mt-row]').remove();
		$('#netable tr[name=level2mt-row]').remove();
		fillPresetSubject("",mmt.value);
	}
	else {
		$("#insertSA").multiselect("enable");
	    refreshSA4MT(mmt.value);
	}
	mmt.onchange=function() {
	//clear subject and text fields on change of MT
	fillPresetSubject("",this.value);
	//tinyMCE.activeEditor.setContent("");
	if(this.value=="No selection") {
		$("#insertSA").multiselect("disable");
		$('#netable tr[name=level1mt-row]').remove();
		$('#netable tr[name=level2mt-row]').remove();
	}
	else if(this.value=="Online" || this.value=="Check list") {
		alert("ELisA email notification is switched off for this message type. \nNo email will be send irrespective of the system affected selected. \nDo you want to continue?");
	}
	else {
		$("#insertSA").multiselect("enable");
	}
	if(this.value=="Shift Summary" || this.value=="Online") {
		$("#NEstatusclosed").attr('checked',true);
	}
	else{
		$("#NEstatusopen").attr('checked',true);
	}
	if(this.value!="No selection") {
		$('#netable tr[name=level1mt-row]').remove(); 
		$('#netable tr[name=level2mt-row]').remove(); 
		
	    fillL1Option(this.value,"netable","insertSA");
	    refreshSA4MT(this.value);
	}
	}
}

function initSearch() {
	var $radios = $('input:radio[name="lastXmonths"]');
	if($radios.is(':checked') === false && $("#from").val() == "" ) {
		$( "#doSearch" ).button( "option", "disabled", true);
	}

	var values = "Select filter";
	$("#selectboxMT").bind("multiselectclose", function(event, ui){
		var values = $("#selectboxMT").val();
		if(values==null){ var values = "Select filter";$('#filtertable tr[name=level1mt-row]').remove();$('#filtertable tr[name=level2mt-row]').remove();}
		else{
	  		//clear the boxes and refill
	  		$('#filtertable tr[name=level1mt-row]').remove();
	  		$('#filtertable tr[name=level2mt-row]').remove();
	  		//present attributes if only one MT is selected
	  		if(values.length==1){
	  		fillL1Option(this.value,"filtertable","selectboxSA");
	  		}
		}
	});
}

function initNotificationConfig() {
	var values = "Choose one";
	$("#selectboxMT-NC").bind("multiselectclose", function(event, ui){
		var values = $("#selectboxMT-NC").val();
		if(values==null){ var values = "Choose one";$('#notificationconfig tr[name=level1mt-row]').remove();$('#notificationconfig tr[name=level2mt-row]').remove();}
		else{
	  		//clear the boxes and refill
	  		$('#notificationconfig tr[name=level1mt-row]').remove();
	  		$('#notificationconfig tr[name=level2mt-row]').remove();
	  		//present attributes if only one MT is selected
	  		if(values.length==1){
	  		fillL1Option(this.value,"notificationconfig","selectboxSA-NC");
	  		}
		}
	});
	
} 
function checkEnable(radioObj){
	if(radioObj.checked){
		$( "#doSearch" ).button( "option", "disabled", false);
		$("#from").val(''); $("#to").val('');
	}
	else {
		if($("#from").val()=="" || $("#to").val()=="") {
			$("#doSearch").button("option", "disabled", true);
		}
	}
}
</script>
<!--Script is blocking all the other scripts to load before the onload event thus adding waiting time
  <script type="text/javascript" src="https://its.cern.ch/jira/s/en_US-az7p2c/733/82/1.1.1/_/download/batch/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector.js?collectorId=7ff66113"></script>		-->	
</body>
</html>
