<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><%@page import="java.util.*" %>
<c:set var="cols" value="${addCols}" scope="session"/>
<c:set var="logbookName" value="${logbookName}" scope="session"/>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%><!DOCTYPE html>
<html>
  <head>
   <title>
     <fmt:message key="title"/>
   </title>
   <meta name="viewport" content="width=device-width, initial-scale=1.0" http-equiv="X-UA-Compatible" content="IE=9">


<link rel="stylesheet" type="text/css" href="webjars/datatables/css/dataTables.dataTables.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables/css/dataTables.jqueryui.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-buttons/css/buttons.dataTables.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-buttons/css/buttons.jqueryui.min.css"/>
<link rel="stylesheet" type="text/css" href="webjars/datatables-fixedheader/fixedHeader.dataTables.min.css"/>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
	  <!--<link rel="stylesheet" type="text/css" href="webjars/jquery-ui-themes/overcast/jquery-ui.min.css"/>-->
<link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/styleThread.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">

<script type="text/javascript" src="webjars/jquery/jquery.min.js"></script>
<script src="js/jquery-migrate-1.0.0.js"></script>
<script type="text/javascript" src="webjars/datatables/js/jquery.dataTables.min.js"></script>
<script type="text/javascript" src="webjars/datatables/js/dataTables.jqueryui.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/dataTables.buttons.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/buttons.jqueryui.min.js"></script>
<script type="text/javascript" src="webjars/datatables-buttons/js/buttons.colVis.min.js"></script>
<script type="text/javascript" src="webjars/datatables-fixedheader/dataTables.fixedHeader.min.js"></script>
<script type="text/javascript" src="js/ellipsis.js"></script> <!-- plugin to cut long text in table and display it via tooltip -->
<script type="text/javascript" charset="utf-8">	var contextPath = "<%= request.getContextPath() %>";</script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" src="<c:url value="webjars/tinymce/tinymce.min.js"></c:url>"></script>
<script type="text/javascript" src="<c:url value="/js/json2.js"></c:url>"></script>
<!--<script src="webjars/sockjs-client/sockjs.min.js"></script>
<script src="webjars/stomp-websocket/stomp.min.js"></script>
<script src="js/app.js"></script>-->
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery.multiselect.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
</head>
<body id="dt_elisa" onload="/*calculateSize();*/initNewEntry();initSearch();getLogIDs();/*wsconnect();*/">
<div>
	<h2 style="display: inline-block;"><fmt:message key="userlogged"/><u><c:out value="${userLogged}"/></u> -->
		<c:if test="${authType eq 'SSO'}">
			<a href="<c:url value="/logout?auth=SSO"/>">Logout</a>
		</c:if>
		<c:if test="${authType ne 'SSO'}">
			<a href="<c:url value="/logout?auth=LDAP"/>">Logout</a>
		</c:if>

		<!--<span id="conversation" class="table table-striped"><span id="greetings"></span></span>-->
	</h2>
	<label id=logbookname><c:out value="${logbookName}"/> logbook</label><div id="chooseLogbook_div"></div>

	<img id="logoimg" src="<c:url value="/images/logoELISA.gif" />" />
	<input id="onlinehelp" type="image" src="<c:url value="/images/info1.png" />" value="help" onclick="window.open('https://atlasdaq.cern.ch/onlinehelp/elisa/','_blank')" title="Online documentation">
	<label id=contactlabel onclick="location.href='mailto:alina.radu@cern.ch'" title="Search for Help? Click here!">Contact us</label>
</div>

  <div id="container">
   <div id="tabs">
	<ul>
	<li><a href="#tabs-1">Flat View</a></li>
	<li><a href="#tabs-2">Threaded View</a></li>
	<li><a href="#tabs-3">New Entry</a></li>
	<li><a href="#tabs-4">Advanced Search</a></li>
	<li><a id="threadIDTitle" href="#tabs-5" title="Click on a entry row in the 'ThreadedView' table to display the thread in this tab">Display Thread</a></li>
	<li><a href="#tabs-6">Notification Configuration</a></li>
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
				  	   <!-- Hide DCS MT from the newEntry UI, keep it in configDAO.getMT to be able to do searches on DCS old MT  -->
				  	   <c:if test="${mt ne 'DCS'}">
					   <option value="${mt}">${mt}</option>
  					   </c:if>
			        </c:forEach>	
			    </form:select>							
				</td>
				<td><b>Author:</b><label id="error_author" class="NE-error" /></td>
			    <td><form:input id="nmAuthor" name="author" path="author" value="${authorName}"/></td>
			    <td><b>Status:</b><label id="error_status" class="NE-error" /></td>
			    <td>
			    <input type="radio" path="status" id="statusopen" name="status" value="open" checked>open</input>
			    <input type="radio" path="status" id="statusclosed" name="status" value="closed" >closed</input>			     			    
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
			    <td><input type="submit" value="Insert" ><label id="error_upload" class="NE-error" /></td>
				<td>
				<input type="image" src="<c:url value="/images/attachment-128x128.png"></c:url>" value="attachment" onclick="return addFile(this.parentNode.parentNode.parentNode.parentNode)" height="35" width="35" align="middle" title="Attach a file">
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
		    <input type="button" value="Reset filters" onclick="resetFilters();<%session.setAttribute("cols",null);%>" title="Reset all filters"/>
			<input type="hidden" id="hiddensearchlogbook" name="searchlogbook" value="${logbookName}"/>
			<hr>
			<table id="filtertable" style="width:100%;">		
			<tr><td><b>System Affected:</b></td>
				<td><select id="selectboxSA" name="sysAff" multiple="multiple">
				<c:forEach items="${salist}" var="sa">
                   <option value="${sa}">${sa}</option>			
                </c:forEach>
				</select></td>
				<td><b>Author:</b></td>
				<td>
 					<% 
 					   String author;
 					   if(session.getAttribute("author")==null) {
 					   author=""; 
 					   }
 					   else {
 					   author=(String)session.getAttribute("author");
 					   }
 					%>					
					<input type="text" id="author" name="author" value="${author}"/>
				</td>
				<td><b>Entry date:</b></td>
				<td>                     
 					<% 
 					   String from;
 					   if(session.getAttribute("from")==null) {
 					   from=""; 
 					   }
 					   else {
 					   from=(String)session.getAttribute("from");
 					   }
 					%>
 					<label for="from">from</label>
					<input type="text" id="from" name="from" value="${from}" style="width:120px"/>
 					<% 
 					   String to;
 					   if(session.getAttribute("to")==null) {
 					   to=""; 
 					   }
 					   else {
 					   to=(String)session.getAttribute("to");
 					   }
 					%>					
 					<label for="to">to</label>
 					<input type="text" id="to" name="to" value="${to}" style="width:120px"/>
				</td>
				</tr>
			<tr><td></td>
				<td>
				</td>
				<td><b>Username:</b></td>
				<td>
 					<% 
 					   String user;
 					   if(session.getAttribute("user")==null) {
 					   user=""; 
 					   }
 					   else {
 					   user=(String)session.getAttribute("user");
 					   }
 					%>					
					<input type="text" id="user" name="user" value="${user}"/>
				</td>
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
					   <option value="${mt}">${mt}</option>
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
 								
					<input type="radio" id="statusopen" name="status" value="open" <%=session.getAttribute("open")%> onclick="checkradio(this);">open 
		       		<input type="radio" id="statusclosed" name="status" value="closed" <%=session.getAttribute("closed")%> onclick="checkradio(this);">closed		       						
				</td>
				<td><b>Subject:</b></td>
				<td><input type="text" id="subject" name="subject" value="${subject}" style="width:100%;"/></td>
				</tr>
				<tr><td></td><td></td><td></td><td></td>
				<td><b>Message text:</b></td>
				<td><input type="text" id="filterbody" name="filterbody" value="${filterbody}" style="width:100%;"/></td>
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
	<div id="tabs-6">
		    <div style="font-size: larger;">
		    <h3>Check email notification configuration</h3>		    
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

  </div> <c:out value="${now}"/> Active users:${activeuser}
	  <footerText> <fmt:message key="bugReportLink"/> <fmt:message key="supportBrowser"/></footerText><a id="changeLogLink"><b>ELisA v<fmt:message key="version"/>-<fmt:message key="release"/></b></a>

	  <!-- Load JIRA specific scripts only outside P1 context, otherwise page hangs on loading time-->
<c:if test="${fn:startsWith(pageContext.request.remoteHost,'10.')==false}">
<script>
jQuery.ajax({
    url: "https://its.cern.ch/jira/s/en_US4nnfhl-1988229788/6100/98/1.4.0-m3/_/download/batch/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs.js?collectorId=f19a0dd6",
    type: "get",
    cache: true,
    dataType: "script"
});

 window.ATL_JQ_PAGE_PROPS =  {
	"triggerFunction": function(showCollectorDialog) {
		//Requries that jQuery is available! 
		jQuery("#JiraIssueCollector").click(function(e) {
			e.preventDefault();
			showCollectorDialog();
		});
	}};
</script>
</c:if>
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
function calculateSize()
{
	//calculate size of the tabs: viewport - tab_labels_toolbar - changeLog height - footer - body margin(8+0) -22 (i don't know where from)
	$("#test_wrapper").css('height',($(window).height() - $('.ui-tabs-nav').height() - 25 - $('footerText').height() - 8 -22).toString()+"px");	

//console.log("window: "+$(window).height()+" tabheader: "+$('.ui-tabs-nav').height()+" footer: "+$('footerText').height());
//console.log("test_wrapper: "+$("#test_wrapper").height());
}
function tab_optimizeSize()
{
	i=0;
	try
	{
		var elem = document.getElementById("sec"+i.toString());
		while (elem)
		{
			display_all(i.toString(), 'none');
			i++;
			elem = document.getElementById("sec"+i.toString());
		}
		i--;
		if (i!=-1)
		{
			document.getElementById("sec"+i.toString()).style.display='block';
		}
		fill_pre_text();
	}
	catch (e)
	{
		alert(e.name+"  "+i.toString());
	}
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
		var wHeight = $(window).height();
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
		sOut += '<td class="tddetails" valign="top" style="cursor:default;width:3%;white-space:normal;">';
		if (opt != null) {
			sOut += '<input type=\"button\" id=\"expandMessInfo\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Info\" onclick=\"change_info(' + d[4] + ')\"/>';
		} else {
			//sOut += '<input type=\"button\" id=\"expandMessInfo\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Info\" onclick=\"change_info(' + d[4] + ')\"/>' +
		}
		sOut += '<input type=\"button\" id=\"expandMessReply\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Reply\" onclick=\"messReply(' + d[4] + ')\"/>' +
				'<input type=\"button\" id=\"expandMessEdit\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Edit\" onclick=\"messEdit(' + d[4] + ')\"/></td>';
		sOut += '<td class="tddetails" valign="top" style="cursor:default;width:60%;white-space:normal;"><div style="overflow:auto;min-height=auto;max-height:' + wHeight * 0.8 + ';">' + '<b><u>Subject</u>: ' + d[8] + '</b>' + bodyStr + '</div></td>';
		//sOut += '<td class="tddetails" valign="top" style="cursor:default;width:60%;white-space:normal;"><div style="overflow:auto;min-height=auto;max-height:'+wHeight*0.8+';">'+'<b><u>Subject</u>: '+d[8]+'</b>'+ $('<span/>').html(d[11]).html() +'</div></td>';
		if (attachmentList != null) {
			sOut += '<td class="tddetails" valign="top" style="width:35%;white-space:normal;">';
			for (var obj of attachmentList.attachment) {
				//console.log(obj.id);
				//console.log(obj.filename);
				var filenameOnly = obj.filename.substring(14);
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
				var linkURL = "<c:url value='/api/"+logbookName+"/messages/"+d[4]+"/attachments/"+obj.id+"'/>"
				if (fileExtension == "png" || fileExtension == "jpg" || fileExtension == "jpeg" || fileExtension == "img" || fileExtension == "bmp"
						|| fileExtension == "gif" || fileExtension == "ico") {
					sOut += "<a href=" + linkURL + " target=\"_blank\"><img src=\"api/" + logbookName + "/messages/" + d[4] + "/attachments/" + obj.id + "\" title=\"" + filenameOnly + "\" width=\"100%\"></a>";
				} else {
					sOut += " <a href=" + linkURL + " title=\"Display in another window\" target=\"_blank\">" + filenameOnly + "</a> ";
				}
			}
		sOut += '</td>';
		}
		sOut += '</table>';
		return sOut;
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
	/*
	* Function to be called to hide and show the tr containing the column individual filters
	*/
	/*function showHideTableRow(tr, show){
        if(!tr){ return false; }
        tr.style.display = (show ) ? '' : 'none';
        return true;
    }*/

	/*function initTableComplete(oSettings,wrapper_name){
		//console.log("table complete");
    	$('table.display').css('width','');
    	//console.log("set "+$('table.display').width());
    	tableWidth=$('table.display').width();
        for ( var i=0 ; i<oSettings.aoPreSearchCols.length ; i++ ){
            if(oSettings.aoPreSearchCols[i].sSearch.length>0){
            	var hiddenColumnsCount=0;
            	var aoColumns=oSettings.aoColumns;
            	for(j=0; j<=i; j++) {
            	    if (!aoColumns[j].bVisible) {
            	        hiddenColumnsCount++;
            	    }
            	}

                //keep visible column filters if there is any saved value
            	$(wrapper_name+" .dataTables_scrollHeadInner thead input")[i-hiddenColumnsCount].value = oSettings.aoPreSearchCols[i].sSearch;
        		var nTr = $(wrapper_name+' .dataTables_scrollHeadInner').find($('thead .colfilter')).get(0);
        		//console.log("column filters: "+oSettings.aoPreSearchCols[i].sSearch);
        		if(oSettings.aoPreSearchCols[i].sSearch.length>0){
            		showHideTableRow(nTr,true);
            		$(wrapper_name+' .dataTables_scrollHeadInner thead img.showhide').attr("src", "<c:url value='/images/zoom_out.png'></c:url>");
            	}
            	else {
            		showHideTableRow(nTr,false);
            		$(wrapper_name+' .dataTables_scrollHeadInner thead img.showhide').attr("src", "<c:url value='/images/zoom_in.png'></c:url>");
             	}
            }
        }
    }*/

	/*function calculateTableHeaderHeight(wrapper_name) {
		if($(wrapper_name+' .dataTables_scrollHeadInner thead .colfilter').css('display') == 'none'){
			size=$(wrapper_name+' .dataTables_scrollHeadInner th.tdDate').height();
		}
		else{
			size= $(wrapper_name+' .dataTables_scrollHeadInner thead .colfilter').height()+$(wrapper_name+' .dataTables_scrollHeadInner th.tdDate').height();
		}
		return size;
	}*/
	/*function calculateTableHeaderHeight_TH() {
		if($('#elisatableThread_wrapper .dataTables_scrollHeadInner thead .colfilter').css('display') == 'none'){
			size=$('#elisatableThread_wrapper .dataTables_scrollHeadInner th.tdDate').height();
		}
		else{
			size= $('#elisatableThread_wrapper .dataTables_scrollHeadInner thead .colfilter').height()+$('#elisatableThread_wrapper .dataTables_scrollHeadInner th.tdDate').height();
		}
		return size;
	}*/

	function expandAll() {
	    $('#elisatable tbody tr[role="row"] td:not(.tdDate)').each( function() {
	        var tr = $(this).parents('tr');
	        if(!tr.hasClass("shown")) {
	        	$( this ).click();
	        }
	    })
	}
    
    function collapseAll(){
    	$('#elisatable tbody tr[role="row"] td:not(.tdDate)').each( function() {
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
            $('#elisatable').dataTable().fnFilter(
                "^((?!RunControl Message).)*$",
                9, // index 9 -reference the Message Type column, regardless of hidden columns
                true,
                false
            );
            $('#elisatableThread').dataTable().fnFilter(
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
		egroupslist.toString().split(",").forEach(function (item) {
			//keep only the part before the cern.ch domain
			var egrname=item.trim().split("@");
			//check subscription of the user email and add buttons
			var ismemberOf = checkMemberOfEgroup(egrname[0]);
			if(ismemberOf) {
				if (ismemberOf === 'Subscribe') {
					var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "</td><td class='td2'><input type=\"button\" value=\"" + ismemberOf + "\" onclick=\"subscribeEGroup(this,'" + egrname[0] + "');\" /></td><td class='td3'></td></tr>";
				} else if (ismemberOf === 'Unsubscribe') {
					var str = "<tr><td class='td0'></td><td class='td1'>" + item.trim() + "<img src=\"<c:url value='/images/member.png'></c:url>\" style=\"vertical-align: middle;float: right;\" height=25 width=25></img></td><td class='td2'><input type=\"button\" value=\"" + ismemberOf + "\" onclick=\"unsubscribeEGroup(this,'" + egrname[0] + "');\" /></td><td class='td3'></td></tr>";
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
	function subscribeEGroup(elem,egroup) {
		var resp="";
		var mails="";
		$.ajaxSetup({async: false});
		$.get("addEmailToEgroup", {egroupName:egroup, emails:mails}, function(result) {
			//console.log(result);
			resp=result;
 		}, 'text');
		$.ajaxSetup({async: true});
		var pn=$(elem).parent().next().text(resp);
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
		var pn=$(elem).parent().next().text(resp);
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
			oTable.ajax.url("entries2json.htm?view_type=flat&fetch=all&clientlogbook="+"${logbookName}").load();
			setTimeout(function(){ oTableThread.ajax.url("entries2json.htm?view_type=thread&fetch=all&clientlogbook="+"${logbookName}").load(); },1000 );
			$("#daterange").prop("selectedIndex", 0);
    }};

	$(document).ready(function() {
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
    			return $("<div/>").html(data).text();
    	}}

		var $tabs = $("#tabs").tabs( {
			fillSpace: true,
			active:1,
			//	autoHeight : true,
			"show": function(event, ui) {
				//console.log("show "+ui.panel.id);
				//calculateSize();
				if ( ui.panel.id=="tabs-1" || ui.panel.id=="tabs-2" ) { $.fn.dataTable.tables({ visible: true, api: true }).columns.adjust();}
				if ( ui.panel.id=="tabs-5" ) {
					//console.log("id 5");
					//tab_optimizeSize();
				}
				if ( ui.panel.id=="tabs-6" ) {
					initNotificationConfig();
				}
			}
			//cache: true
		} );

		//add row under the header with columns filter
		$('#elisatable thead tr').clone(true).appendTo( '#elisatable thead' );
		$('#elisatable thead tr:eq(1) th').each( function (i) {
				$(this).addClass("thcolfilter");
				var title = $(this).text();
				if(i<3) $(this).html('<input type="text" class="inputcolfilter" />');
				if(i==3) $(this).html('<input type="text" class="inputcolfilter" style="display:none" /><a id="resetFilters" title="Reset all filters" style="color: grey; text-decoration-line: underline">Reset</a>');
				else $(this).html('<input type="text" class="inputcolfilter" placeholder="Search ' + title + '" />');
				$('input', this).on('keyup change', function () {
					if (oTable.column(i).search() !== this.value) {
						oTable
								.column(i)
								.search(this.value)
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
				if(i==3) $(this).html('<input type="text" class="inputcolfilter" style="display:none" /><a id="resetFilters" title="Reset all filters" style="color: grey; text-decoration-line: underline">Reset</a>');
				else $(this).html('<input type="text" class="inputcolfilter" placeholder="Search ' + title + '" />');
				$('input', this).on('keyup change', function () {
					if (oTableThread.column(i).search() !== this.value) {
						oTableThread
								.column(i)
								.search(this.value)
								.draw();
					}
				});
    	});
		$('#resetFilters').click(function(){ oTable.search( '' ).columns().search( '' ).draw(); $('thead input').val(''); return false; });

		oTable = $('#elisatable').DataTable({
			dom : '<"H"B<"toolbarFetchEntries">fpli>rt<"F">',
			ajax: {
				url: 'entries2json.htm?view_type=flat',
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
				paginate: {
					first:    '&lt;&lt;',   //<<
					previous: '&lt;',       //<
					next:     '&gt;',       //>
					last:     '&gt;&gt;' }}, //>>
			columnDefs: [
				{ targets: [ 3,11 ], orderable: false },
				{ targets: [ 0,1,2,4,6 ], visible: false },
				{ targets: [ 0,1,2], "className": "noVis"},
				//details +/-
				{ targets: [ 3 ], "width": "2%", "className":"noVis tdIcon details-control" },
				//entryID
				{ targets: [ 4 ], "width": "5%" },
				//Date&Time
				{ targets: [ 5 ], "width": "10%", "className":"noVis tdDate nowrap", render: function ( data, type, row ) { return "<a href=\"display/"+row[4]+window.location.search+"\" target=\"_blank\">"+row[5]+"</a>";}},
				//status
				{ targets: [ 6 ], "width": "5%" },
				//Author
				{ targets: [ 7 ], "width": "10%", "className":"nowrap" },
				//Subject
				{ targets: [ 8 ], "width": "15%", "className":"nowrap", render: $.fn.dataTable.render.ellipsis(40, true, true) },
				//Message Type
				{ targets: [ 9 ], "width": "10%", "className":"nowrap"},
				//System Affected
				{ targets: [ 10 ], "width": "10%", "className":"nowrap", render: $.fn.dataTable.render.ellipsis(25, true, true) },
				//Text
				{ targets: [ 11 ], "width": "20%", "className": "nowrap",
					render: $.fn.dataTable.render.multi([
						$.fn.dataTable.render.textashtml(),
						//$.fn.dataTable.render.text(),
						$.fn.dataTable.render.ellipsis(60,true,true)
					])}

					//render: $.fn.dataTable.render.ellipsis(60, true, true) }
				    //render: $.fn.dataTable.render.text() }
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
					extend: 'reload', className: 'tableButton',
					tag: 'img',
					attr: {src: 'images/refresh.png', height: '22px;'},
					titleAttr: 'Reload data table'
				}
			],
			//"sScrollY": $("#test_wrapper").height()-145,
			//scrollY: "100%" ,
			fixedHeader:true,
			//the filters and info panels are not shrinking when rows<rows/page
			scrollCollapse: false,
			retrieve: true,
			drawCallback: function (settings) {
				var numcolumns = this.oApi._fnVisbleColumns(settings);
				fcmcAddRows(this, numcolumns, settings._iDisplayLength);
			},
			stateSave: true,
			//use localStorage not cookie
			stateSaveCallback: function (settings, data) {
				localStorage.setItem( 'DataTables_F_'+window.location.pathname, JSON.stringify(data) );
			},
			stateLoadCallback: function (settings) {
				var data = localStorage.getItem('DataTables_F_'+window.location.pathname);
				return JSON.parse(data);
			},
			/*initComplete: function(settings) {
				initTableComplete(settings,"#elisatable_wrapper");//console.profileEnd("init");
			}*/
		});

		 oTableThread = $('#elisatableThread').DataTable({
			dom : '<"H"Bfpli>rt<"F">',
			ajax: {
				url: 'entries2json.htm?view_type=thread',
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
				paginate: {
					first:    '&lt;&lt;',   //<<
					previous: '&lt;',       //<
					next:     '&gt;',       //>
					last:     '&gt;&gt;' }}, //>>
			columnDefs: [
				{ targets: [ 3,11 ], orderable: false },
				{ targets: [ 0,1,2,4,6 ], visible: false },
				{ targets: [ 1,2 ], "className": "noVis"},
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
				{ targets: [ 6 ], "width": "5%" },
				//Author
				{ targets: [ 7 ], "width": "10%", "className":"nowrap" },
				//Subject
				{ targets: [ 8 ], "width": "15%", "className":"nowrap",
					render: $.fn.dataTable.render.multi([
    					$.fn.dataTable.render.threads(),
						$.fn.dataTable.render.ellipsis(40,true,true)
					])},
				//Message Type
				{ targets: [ 9 ], "width": "10%", "className":"nowrap"},
				//System Affected
				{ targets: [ 10 ], "width": "10%", "className":"nowrap",render: $.fn.dataTable.render.ellipsis(25, true, true) },
				//Text
				{ targets: [ 11 ], "width": "20%", "className":"nowrap",render: $.fn.dataTable.render.ellipsis(60, true, true) }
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
			//"sScrollY": $("#test_wrapper").height()-145,
			//scrollY: "100%" ,
			fixedHeader:true,
			//the filters and info panels are not shrinking when rows<rows/page
			scrollCollapse: false,
			retrieve: true,
			drawCallback: function (settings) {
				var numcolumns = this.oApi._fnVisbleColumns(settings);
				fcmcAddRows(this, numcolumns, settings._iDisplayLength);
			},
			stateSave: true,
			//use localStorage not cookie
			stateSaveCallback: function (settings, data) {
				localStorage.setItem( 'DataTables_TH_'+window.location.pathname, JSON.stringify(data) );
			},
			stateLoadCallback: function (settings) {
				var data = localStorage.getItem('DataTables_TH_'+window.location.pathname);
				return JSON.parse(data);
			},
			/*initComplete: function(settings) {
				initTableComplete(settings,"#elisatableThread_wrapper");//console.profileEnd("init");
			}*/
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
			//get only the visible dataTable that got initialised
			$.fn.dataTable.tables({ visible: true, api: true }).columns.adjust();
			//calculateSize();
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
			<option>None</option>\
			<option>1 day</option>\
			<option>1 week</option>\
			<option>2 weeks</option>\
			<option>1 month</option>\
			<option>3 months</option>\
			<option>6 months</option>\
			<option>12 months</option></select>\
			<input type='button' class='tableButton' height='28px;' value='Fetch' title='Fetch entries. Default data table is from the last 6 months or last 500 entries' \
		        onclick='oTable.ajax.url(\"entries2json.htm?view_type=flat&fetch=\"+$(\"#daterange option:selected\").text()+\"&clientlogbook="+"${logbookName}"+"\").load();\
		        setTimeout(function() { oTableThread.ajax.url(\"entries2json.htm?view_type=thread&fetch=\"+$(\"#daterange option:selected\").text()+\"&clientlogbook="+"${logbookName}"+"\").load(); },1000);'/>");

		/* Add event listener for opening and closing details
		 * Note that the indicator for showing which row is open is not controlled by DataTables,
		 * rather it is done here
		 * Do it only for row cells, not for expanded details
		 */
		$('#elisatable tbody').on( 'click', 'td:not(.tdDate):not(.details):not(.tddetails)', function () {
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

		/*$(document).on('click','#elisatable_wrapper .dataTables_scrollHeadInner thead img.showhide', function () {
			alert("hi");
			var nTr = $('#elisatable_wrapper .dataTables_scrollHeadInner').find($('thead .colfilter')).get(0);
			if ( this.src.match('zoom_in') )
			{
				this.src = "<c:url value='/images/zoom_out.png'></c:url>";
				showHideTableRow(nTr,true);
				$("#elisatable_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#elisatable_wrapper .dataTables_scrollHeadInner thead .colfilter').height()-$('#elisatable_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}
			else
			{
				this.src = "<c:url value='/images/zoom_in.png'></c:url>";
				showHideTableRow(nTr,false);
				$("#elisatable_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#elisatable_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}                                             
		} );
		$(document).on('click','#elisatableThread_wrapper .dataTables_scrollHeadInner thead img.showhide', function () {
			var nTr = $('#elisatableThread_wrapper .dataTables_scrollHeadInner').find($('thead .colfilter')).get(0);
			if ( this.src.match('zoom_in') )
			{
				this.src = "<c:url value='/images/zoom_out.png'></c:url>";
				showHideTableRow(nTr,true);
				$("#elisatableThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#elisatableThread_wrapper .dataTables_scrollHeadInner thead .colfilter').height()-$('#elisatableThread_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}
			else
			{
				this.src = "<c:url value='/images/zoom_in.png'></c:url>";
				showHideTableRow(nTr,false);
				$("#elisatableThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#elisatableThread_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}                                             
		} );*/

		//search per column filters
		/*$("#elisatable_wrapper .dataTables_scrollHeadInner thead input").on( 'keyup change', function () {
        	oTable
            .column( $(this).parent().index()+':visible' )
            .search( this.value )
            .draw();
    	});
		$("#elisatableThread_wrapper .dataTables_scrollHeadInner thead input").on( 'keyup change', function () {
        	oTableThread
            .column( $(this).parent().index()+':visible' )
            .search( this.value )
            .draw();
    	});
		//remember the values for the filters per table 
		$("#elisatable_wrapper .dataTables_scrollHeadInner thead input").each(function(i) {
			asInitVals_F[this.name] = this.value;
		});
		$("#elisatableThread_wrapper .dataTables_scrollHeadInner thead input").each(function(i) {
			asInitVals_T[this.name] = this.value;
		});

		$("#elisatable_wrapper .dataTables_scrollHeadInner thead input").focus(function() {
			if (this.className == "search_init") {
				this.className = "";
				//keep showing on focus preexisting filter is any
				//this.value = "";		
			}
		});
		$("#elisatableThread_wrapper .dataTables_scrollHeadInner thead input").focus(function() {
			if (this.className == "search_init") {
				this.className = "";
				//keep showing on focus preexisting filter is any
				//this.value = "";		
			}
		});

		$("#elisatable_wrapper .dataTables_scrollHeadInner thead input").blur( function () {
			if ( this.value == "" )
		    {
		        this.className = "search_init";
		        this.value = asInitVals_F[this.name];
		    }
		} );
		$("#elisatableThread_wrapper .dataTables_scrollHeadInner thead input").blur( function () {
		    if ( this.value == "" )
		    {
		        this.className = "search_init";
		        this.value = asInitVals_T[this.name];
		    }
		} );*/
		
		$("input:submit").button();
		$("input:button").button();
		$("button").button();
		//do not turn all images in buttons
		//$("input:image").button();
		$(".tableButton").button();
        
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
			minWidth: 850
		});

		$("#selectboxSA-NC").multiselect({
			noneSelectedText : 'Choose one or more',
			selectedList : 4,
			minWidth: 850
		});

		$("#insertSA").multiselect({ 
			noneSelectedText : 'Select system affected',			
			selectedList : 4,
			minWidth: 850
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

		var globalUploadFileSize=0;
    	var sizemap= new Object();
	    $(document).delegate('[type=file]','change',function(e){
	    	//console.log("id of the object:"+this.id+" and parent "+$(this).closest("tr").attr('id'));
	    	var trid=$(this).closest("tr").attr('id');
	    	sizemap[trid] = this.files[0].size;
    		globalUploadFileSize=globalUploadFileSize+this.files[0].size;
    		//console.log("upload file size: "+Math.round(parseInt(this.files[0].size)/1024)+" KB. globalUploadFileSize: "+Math.round(parseInt(globalUploadFileSize)/1024)+" KB");
    		//warning to user when total files size is more than 5MB in the form binding
        });
	    
	    $(document).delegate('input[type=button][value=Remove]','click',function(){
    		var trremove=$(this).closest("tr").attr('id');
    		for (var key in sizemap){
    			if(key==trremove) {
    				globalUploadFileSize=globalUploadFileSize-sizemap[key];
    			}
    		}
        });

		var $form = $('#insertform');
		$form.bind('submit', function(e) {
			/*	
			 * Initial validity checks on client side for: MT, SA, status, author, subject
			 * as is faster for the user feedback than waiting after the submit for the object validation 
			 * the rest of the object attributes validation is done via Annotations and Validator class.
			 */
			var res=true;
			//add check on maximum upload file size 5MB
	    	if(globalUploadFileSize > 5000000){
				$('#error_upload').html(" Maximum upload size (5MB) is exceeded: "+Math.round(parseInt(globalUploadFileSize)/1024)+" KB. Please remove some of the attachments (insert them with another entry).");
				$('#error_upload').show();						
	    		return res=false;
	    	} else {
				$('#error_upload').hide();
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
				
			if ( $('#insertSA').val() == null ) {
				$('#error_sa').html("  Select at least one.");
				$('#error_sa').show();			
				return res=false;
			} else {
				$('#error_sa').hide();
			} 
				
			if (document.insert.status[0].checked==false && document.insert.status[1].checked==false ){
				$('#error_status').html("  Select one.");
				$('#error_status').show();						
				return res=false;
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
			
			return res;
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

function refreshSA4MT (mt)
{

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
	tinyMCE.activeEditor.setContent("");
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
		$("#statusopen").attr('checked',false);
		$("#statusclosed").attr('checked',true);
	}
	else{
		$("#statusopen").attr('checked',true);
		$("#statusclosed").attr('checked',false);		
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
	if (document.search.from.value == ""
		&& (document.search.lastXmonths[0].checked == false)
		&& (document.search.lastXmonths[1].checked == false)
		&& (document.search.lastXmonths[2].checked == false)
		&& (document.search.lastXmonths[3].checked == false)) {
	$( "#doSearch" ).button( "option", "disabled", true );
    }
	else $( "#doSearch" ).button( "option", "disabled", false);
	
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
		$( "#from, #to" ).datepicker( "disable" );
	}
	else {
		$( "#doSearch" ).button( "option", "disabled", true);
		$( "#from, #to" ).datepicker( "enable" );
	}
}
</script>
<!--Script is blocking all the other scripts to load before the onload event thus adding waiting time
  <script type="text/javascript" src="https://its.cern.ch/jira/s/en_US-az7p2c/733/82/1.1.1/_/download/batch/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector.js?collectorId=7ff66113"></script>		-->	
</body>
</html>
