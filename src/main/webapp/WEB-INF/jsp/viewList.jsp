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
   <meta http-equiv="X-UA-Compatible" content="IE=9">
   <link rel="shortcut icon" type="image/ico"
	href="<c:url value="/images/favicon.ico"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
   <link rel="stylesheet" type="text/css" 
	href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
   <link rel="stylesheet" type="text/css"
 	href="<c:url value="/css/elisaTopPage.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
   <link rel="stylesheet" type="text/css"
 	href="<c:url value="/css/styleThread.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
</head>
<body id="dt_example" class="example_alt_pagination" onload="calculateSize();initNewEntry();initSearch();getLogIDs();/*wsconnect();*/">
   <img id="logoimg" src="<c:url value="/images/logoELISA.gif" />" />
   <input id="onlinehelp" type="image" src="<c:url value="/images/info1.png" />" value="help" onclick="window.open('https://atlasdaq.cern.ch/onlinehelp/elisa/','_blank')" title="Online documentation">
   <input id="contactimg" type="image" src="<c:url value="/images/contact.png" />" value="contact" onclick="location.href='mailto:alina.radu@cern.ch'" title="Search for Help? Click here!">
   <label id=contactlabel for="contactimg">Contact us</label>
   <label id=logbookname><c:out value="${logbookName}"/> logbook</label><div id="chooseLogbook_div"></div>
   <h2 style="display: inline;"><fmt:message key="userlogged"/><u><c:out value="${userLogged}"/></u>
   <a href="<c:url value="/logout"/>">Logout</a>
	<!--<span id="conversation" class="table table-striped"><span id="greetings"></span></span>-->
   </h2>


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
	<div id="test_wrapper">	<!-- Test wrapper begin -->
	<div id="tabs-1">
	<table cellpadding="0" cellspacing="0" border="0" class="display" id="example">
    	<jsp:include page="/WEB-INF/jsp/tableDefault.jsp"/>
	</table>
	</div>
	<div id="tabs-2"> 
    <table cellpadding="0" cellspacing="0" border="0" class="display" id="exampleThread">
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
	</div> <!-- Test wrapper end -->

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

	</div>  
  </div> <c:out value="${now}"/> Active users:${activeuser}
	  <footerText> <fmt:message key="bugReportLink"/> <fmt:message key="supportBrowser"/></footerText><a id="changeLogLink"><b>ELisA v<fmt:message key="version"/>-<fmt:message key="release"/></b></a>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery.dataTables.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" charset="utf-8">	var contextPath = "<%= request.getContextPath() %>";</script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script src="<c:url value="/js/tinymce.min.js"></c:url>"></script>
<script type="text/javascript" src="<c:url value="/js/json2.js"></c:url>"></script>
<!--<script src="webjars/sockjs-client/sockjs.min.js"></script>
<script src="webjars/stomp-websocket/stomp.min.js"></script>
<script src="js/app.js"></script>-->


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
//plugin to refresh the data
$.fn.dataTableExt.oApi.fnReloadAjax = function ( oSettings, sNewSource, fnCallback, bStandingRedraw )
{
    if ( typeof sNewSource != 'undefined' && sNewSource != null )
    {
        oSettings.sAjaxSource = sNewSource;
    }
    this.oApi._fnProcessingDisplay( oSettings, true );
    var that = this;
    var iStart = oSettings._iDisplayStart;
    var aData = [];

    this.oApi._fnServerParams( oSettings, aData );

    oSettings.fnServerData( oSettings.sAjaxSource, aData, function(json) {
        /* Clear the old information from the table */
        that.oApi._fnClearTable( oSettings );

        /* Got the data - add it to the table */
        var aData =  (oSettings.sAjaxDataProp !== "") ?
            that.oApi._fnGetObjectDataFn( oSettings.sAjaxDataProp )( json ) : json;

        for ( var i=0 ; i<aData.length ; i++ )
        {
            that.oApi._fnAddData( oSettings, aData[i] );
        }

        oSettings.aiDisplay = oSettings.aiDisplayMaster.slice();
        that.fnDraw();

        if ( typeof bStandingRedraw != 'undefined' && bStandingRedraw === true )
        {
            oSettings._iDisplayStart = iStart;
            that.fnDraw( false );
        }

        that.oApi._fnProcessingDisplay( oSettings, false );

        /* Callback user function - for event handlers etc */
        if ( typeof fnCallback == 'function' && fnCallback != null )
        {
            fnCallback( oSettings );
        }
    }, oSettings );
}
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
    //var tableDom;
	var RCFiltered;

	/* Formating function for row details */
	function fnFormatDetails ( oT, nTr )
	{
		var aData = oT.fnGetData( nTr );
		/* query db to get attachments for message ID=aData[4] */
		var txt="";
		var filename="";
		var attach_ID="";
		var logbookName="${logbookName}";
		//tell the post to be syncronous with the rest
		$.ajaxSetup({async: false});
		$.post("detailEntry.htm", { messID: aData[4], logbook: logbookName}, function(data) {
   			//txt=data.aaData;
   			txt=data.body;
   			filename=data.attach_filename;
   			attach_ID=data.attach_ID;
 		}, 'json');
		$.ajaxSetup({async: true});

		var entry;
		$.ajaxSetup({async: false});
		$.get("getInfoEntry", { messID: aData[4] ,logbook: logbookName}, function(data) {
			entry=data;
		}, 'json');
		$.ajaxSetup({async: true});

		var bodyStr = txt;
		var wHeight=$(window).height();
		var infoOut="";
		var opt = entry.options;
		infoOut =
			'<div id="inf' + aData[4] + '" class="info ui-widget ui-corner-all" style="display:none;" onclick="change_info(\'' + aData[4] + '\')">' +
			'<table style="font-size:1em;">';
			if(opt!=null) {
			for (var obj of opt.option) {
				//console.log(obj.name +" "+ obj.value);
				infoOut += '<tr><td><b>' + obj.name + '</b>:</td><td>' + obj.value + '</td></tr>';
				//console.log(obj);
				var subopt = obj.options;
				if(subopt!=null){
				for(var subobj of subopt.option) {
					//console.log(subobj.name + " " +subobj.value);
					infoOut += '<tr><td><b>' + subobj.name + '</b>:</td><td>' + subobj.value + '</td></tr>';
				}}
			}}
		infoOut += '</table></div>';
		//change details display
		var sOut = infoOut+'<table cellpadding="5" cellspacing="0" border="0" style="padding-left:10px;">';
		sOut += '<tr>';
		sOut += '<td class="tddetails" valign="top" style="cursor:default;width:3%;white-space:normal;">'+
		'<input type=\"button\" id=\"expandMessInfo\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Info\" onclick=\"change_info('+aData[4]+')\"/>'+
		'<input type=\"button\" id=\"expandMessReply\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Reply\" onclick=\"messReply('+aData[4]+')\"/>'+
		'<input type=\"button\" id=\"expandMessEdit\" class=\"ui-button ui-widget ui-state-default ui-corner-all\" style=\"padding:3px; width:65px;\" value=\"Edit\" onclick=\"messEdit('+aData[4]+')\"/></td>';
		sOut += '<td class="tddetails" valign="top" style="cursor:default;width:60%;white-space:normal;"><div style="overflow:auto;min-height=auto;max-height:'+wHeight*0.8+';">'+'<b><u>Subject</u>: '+aData[8]+'</b>'+bodyStr+'</div></td>';
		if(filename.toString().length!=0){
			sOut += '<td class="tddetails" valign="top" style="width:35%;white-space:normal;">';
			var splitFilenamesArr = filename.toString().split(",");
			var splitAttachIdsArr = attach_ID.toString().split(",");
			
			for(i = 0; i < splitFilenamesArr.length; i++){
               //remove date&time from beginning of the filename
         	   var filenameOnly=splitFilenamesArr[i].substring(14);
         	   //console.log(filenameOnly);
               if(splitFilenamesArr[i].indexOf('.')==-1){
               		//alert("Filename has no extension. Can't display.");
               		filenameOnly=splitFilenamesArr[i];
               		var fileExtension=null;
               }
               else{
	               var fileExtension=splitFilenamesArr[i].slice(splitFilenamesArr[i].lastIndexOf('.')+1);
	               //alert(fileExtension);
	               //for older elisa entries, the date&time is added at the end of file name - (for uniqueness purposes) 
	               if(fileExtension.length>5) {
	                     //alert("Filename extension not known."+fileExtension);
	                     filenameOnly=splitFilenamesArr[i].substring(0,splitFilenamesArr[i].length-19);
	                     fileExtension=filenameOnly.slice(filenameOnly.indexOf('.')+1);
	               }
               }
               //alert(filenameOnly);
               //need to set fileID as request attribute not to be passed in clear in the request  
 			   var linkURL = "<c:url value='/api/"+logbookName+"/messages/"+aData[4]+"/attachments/"+splitAttachIdsArr[i]+"'/>"
				
 			   //var linkURL = "<c:url value='attachment/"+filenameOnly+"'/>";
 			   //console.log(splitAttachIdsArr[i]);		   
 			   //console.log(fileExtension);
 			   if(fileExtension=="png"||fileExtension=="jpg"||fileExtension=="jpeg"||fileExtension=="img"||fileExtension=="bmp"
        		   ||fileExtension=="gif"|| fileExtension=="ico"){
					sOut +="<a href="+linkURL+" target=\"_blank\"><img src=\"api/"+logbookName+"/messages/"+aData[4]+"/attachments/"+splitAttachIdsArr[i]+"\" title=\""+filenameOnly+"\" width=\"100%\"></a>";
         		}else{
					sOut+=" <a href="+linkURL+" title=\"Display in another window\" target=\"_blank\">"+filenameOnly+"</a> ";
		   		}
   			}
		}
		sOut += '</td>';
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
	function showHideTableRow(tr, show){
        if(!tr){ return false; }
        tr.style.display = (show ) ? '' : 'none';
        return true;
    }

	function initTableComplete(oSettings,wrapper_name){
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
    }

	/*
	* DT functions to have a four-button navigation
	*/
	$.fn.dataTableExt.oPagination.four_button = {
		    "fnInit": function ( oSettings, nPaging, fnCallbackDraw )
		    {
		        nFirst = document.createElement( 'span' );
		        nPrevious = document.createElement( 'span' );
		        nNext = document.createElement( 'span' );
		        nLast = document.createElement( 'span' );
		          
		        //nFirst.appendChild( document.createTextNode( oSettings.oLanguage.oPaginate.sFirst ) );
		        //nPrevious.appendChild( document.createTextNode( oSettings.oLanguage.oPaginate.sPrevious ) );
		        //nNext.appendChild( document.createTextNode( oSettings.oLanguage.oPaginate.sNext ) );
		        //nLast.appendChild( document.createTextNode( oSettings.oLanguage.oPaginate.sLast ) );
		          
		        nFirst.className = "paginate_button first";
		        nPrevious.className = "paginate_button previous";
		        nNext.className="paginate_button next";
		        nLast.className = "paginate_button last";
		          
		        nPaging.appendChild( nFirst );
		        nPaging.appendChild( nPrevious );
		        nPaging.appendChild( nNext );
		        nPaging.appendChild( nLast );
		          
		        $(nFirst).click( function () {
		            oSettings.oApi._fnPageChange( oSettings, "first" );
		            fnCallbackDraw( oSettings );
		        } );
		          
		        $(nPrevious).click( function() {
		            oSettings.oApi._fnPageChange( oSettings, "previous" );
		            fnCallbackDraw( oSettings );
		        } );
		          
		        $(nNext).click( function() {
		            oSettings.oApi._fnPageChange( oSettings, "next" );
		            fnCallbackDraw( oSettings );
		        } );
		          
		        $(nLast).click( function() {
		            oSettings.oApi._fnPageChange( oSettings, "last" );
		            fnCallbackDraw( oSettings );
		        } );
		          
		        /* Disallow text selection */
		        $(nFirst).bind( 'selectstart', function () { return false; } );
		        $(nPrevious).bind( 'selectstart', function () { return false; } );
		        $(nNext).bind( 'selectstart', function () { return false; } );
		        $(nLast).bind( 'selectstart', function () { return false; } );
		    },
		     
		     
		    "fnUpdate": function ( oSettings, fnCallbackDraw )
		    {
		        if ( !oSettings.aanFeatures.p )
		        {
		            return;
		        }
		          
		        /* Loop over each instance of the pager */
		        var an = oSettings.aanFeatures.p;
		        for ( var i=0, iLen=an.length ; i<iLen ; i++ )
		        {
		            var buttons = an[i].getElementsByTagName('span');
		            if ( oSettings._iDisplayStart === 0 )
		            {
		                buttons[0].className = "paginate_disabled_previous";
		                buttons[1].className = "paginate_disabled_previous";
		            }
		            else
		            {
		                buttons[0].className = "paginate_enabled_previous";
		                buttons[1].className = "paginate_enabled_previous";
		            }
		              
		            if ( oSettings.fnDisplayEnd() == oSettings.fnRecordsDisplay() )
		            {
		                buttons[2].className = "paginate_disabled_next";
		                buttons[3].className = "paginate_disabled_next";
		            }
		            else
		            {
		                buttons[2].className = "paginate_enabled_next";
		                buttons[3].className = "paginate_enabled_next";
		            }
		        }
		    }
		};

	//console.timeStamp("start initTable");
	//console.time("initTable");
	//console.profile("init");
	function initTable() {
		return $('#example').dataTable({             
			"sDom" : '<"H"C<"toolbarFlatTableManip"><"toolbarTableManip"><"toolbarFetchEntries">fpli>rt<"F">',
			"sAjaxSource": "entries2json.htm?view_type=flat",
			"sAjaxDataProp": "",
			"bProcessing": true,
			"bDeferRender": true,
			"bJQueryUI" : true,
			"oColVis": {
				"aiExclude": [ 0,1,2,3,5]
			},
			"sPaginationType": "four_button",
			//"sPaginationType" : "full_numbers",
			//"sPaginationType" :"two_button",
		    "iDisplayLength": 15,
		    "aLengthMenu": [15, 50, 100, 200],
			"aaSorting" : [ [ 5, "desc" ] ],"bSortCellsTop": true,
			"bAutoWidth" : false,
			"oLanguage" : {
				"sSearch" : "Search all cols:"
			},
			"aoColumnDefs": [	
			     { "bSortable": false, "aTargets": [ 3, 11 ] },
			     { "bVisible": false, "aTargets": [ 0,1,2,4,6 ] },
			     //details +/-
			     { "sWidth": "3%", "sClass": "tdIcon", "aTargets": [ 3 ] },
			     //entryID
			     { "sWidth": "5%", "aTargets": [ 4 ] },
			     //Date&Time
			     { "sWidth": "10%", "sClass": "tdDate","aTargets": [ 5 ] },			     
			     { "fnRender": function ( o, val ) {
			     	  	var sValue = o.aData[5].toString();
			     	  	var aDate = sValue.substr(0, sValue.lastIndexOf(" "));
			     	  	var aTime = sValue.substr(sValue.lastIndexOf(" "),sValue.length);
						var aDateF = aDate.split('-');
						var formatDate = aDateF[2] + "-" + aDateF[1] + "-" + aDateF[0] +" "+aTime;
			          return "<a href=\"display/"+o.aData[4]+window.location.search+"\" target=\"_blank\">"+formatDate+"</a>";
			     }, "bUseRendered": false, "aTargets": [ 5 ]},
			     //status
			     { "sWidth": "5%", "aTargets": [ 6 ] },
			     //Author
			     { "sWidth": "10%", "sClass": "tdAuth nowrap", "aTargets": [ 7] },		     
			     //Subject
			     { "sWidth": "15%", "sClass": "tdSbj nowrap", "aTargets": [ 8 ] },
			     //Message Type
			     { "sWidth": "10%", "aTargets": [ 9] },		     
			     //System Affected
			     { "sWidth": "10%", "sClass": "tdSA nowrap", "aTargets": [ 10 ] },
			     //Text
			     //{ "sWidth": "20%", "sClass": "tdTxt nowrap", "sDefaultContent": "", "aTargets": [ 11 ]}			     
			     { "sWidth": "20%", "sClass": "tdTxt nowrap", "aTargets": [ 11 ]}			     
			],
			"sScrollY": $("#test_wrapper").height()-145,
			//"sScrollX": "100%",
			//the filters and info panels are not shrinking when rows<rows/page 
			"bScrollCollapse": false,
			"bRetrieve": true,
			"fnDrawCallback": function (oSettings, aData) {
				var numcolumns = this.oApi._fnVisbleColumns(oSettings);
				fcmcAddRows(this, numcolumns, oSettings._iDisplayLength);				
			},
			"bStateSave": true,
			//use localStorage not cookie
			"fnStateSave": function (oSettings, oData) {
						localStorage.setItem( 'DataTables_F_'+window.location.pathname, JSON.stringify(oData) );
			},
			"fnStateLoad": function (oSettings) {
						var data = localStorage.getItem('DataTables_F_'+window.location.pathname);
						return JSON.parse(data);
			},
			"fnRowCallback": function( nRow, aData, iDisplayIndex ) {
				//console.log("tableWidht "+tableWidth);
				if(!tableWidth) {
					tableWidth=$('table.display').width();
					//console.log(tableWidth);
				}
                $('td.tdSA', nRow).each(function (){
                	var sCellContent = $(this).html();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdSA div.tddiv').css("width",tableWidth*10/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*10/100);
               		}
                    });
                $('td.tdSbj', nRow).each(function (){
                	var sCellContent = $(this).text();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdSbj div.tddiv').css("width",tableWidth*15/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*15/100);
               		}
                    });
                $('td.tdAuth', nRow).each(function (){
                	var sCellContent = $(this).html();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdAuth div.tddiv').css("width",tableWidth*10/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*10/100);
               		}
                    });
                $('td.tdTxt', nRow).each(function (){
                	var sCellContent = $(this).text();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdTxt div.tddiv').css("width",tableWidth*20/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*20/100);
               		}
                	});
                return nRow;
            },
            "fnInitComplete": function(oSettings) {
            	//console.log("init flat");
            	initTableComplete(oSettings,"#example_wrapper");//console.profileEnd("init");
            }
		});	
	}
	//console.profileEnd("init");
	//console.timeStamp("stop initTable");console.timeEnd("initTable");	
	//console.timeStamp("start initTHRTable");console.time("initTHTable");//console.profile("initThread");	
	function initTableThread() {
		return $('#exampleThread').dataTable({             
			"sDom" : '<"H"C<"toolbarTableManip">fpli>rt<"F">',
			"sAjaxSource": "entries2json.htm?view_type=thread",
			"sAjaxDataProp": "",
			"bProcessing": true,
			"bDeferRender": true,
			"bJQueryUI" : true,
			"oColVis": {
				"aiExclude": [ 0,1,2,3,5]
			},
			"sPaginationType": "four_button",
			//"sPaginationType" : "full_numbers",
			//"sPaginationType" :"two_button",
		    "iDisplayLength": 15,
		    "aLengthMenu": [15, 50, 100, 200],
			"aaSorting" : [ [ 5, "desc" ] ],"bSortCellsTop": true,
			"bAutoWidth" : false,
			"oLanguage" : {
				"sSearch" : "Search:"
			},
			"aoColumnDefs": [	
			     { "bSortable": false, "aTargets": [ 3, 11 ] },
			     { "bVisible": false, "aTargets": [ 0,1,2,4,6 ] },
			     //threadID
			     { "sClass": "tdThreadID", "aTargets": [ 0 ] },
			     //details +/-
			     { "sWidth": "3%", "sClass": "tdIcon", "aTargets": [ 3 ] },
			     //entryID
			     { "sWidth": "5%", "sClass": "tdID", "aTargets": [ 4 ] },
			     //Date&Time
			     { "sWidth": "10%", "sClass": "tdDate","aTargets": [ 5 ] },			     
			     { "fnRender": function ( o, val ) {
			         if(o.aData[1]!=0)  
			    	 	return "["+o.aData[1]+"] "+o.aData[8];
			         else
			        	return o.aData[8];
			     }, "bUseRendered": false, "aTargets": [ 8 ]},
			     //status
			     { "sWidth": "5%", "aTargets": [ 6 ] },
			     //Author
			     { "sWidth": "10%", "sClass": "tdAuth nowrap", "aTargets": [ 7] },		     
			     //Subject
			     { "sWidth": "15%", "sClass": "tdSbj nowrap", "aTargets": [ 8 ] },
			     { "fnRender": function ( o, val ) {
			     	  	var sValue = o.aData[5].toString();
			     	  	var aDate = sValue.substr(0, sValue.lastIndexOf(" "));
			     	  	var aTime = sValue.substr(sValue.lastIndexOf(" "),sValue.length);
						var aDateF = aDate.split('-');
						var formatDate = aDateF[2] + "-" + aDateF[1] + "-" + aDateF[0] +" "+aTime;
			           return "<a href=\"display/"+o.aData[4]+window.location.search+"\" target=\"_blank\">"+formatDate+"</a>"
			     }, "bUseRendered": false, "aTargets": [ 5 ]},
			     //Message Type
			     { "sWidth": "10%", "aTargets": [ 9] },		     
			     //System Affected
			     { "sWidth": "10%", "sClass": "tdSA nowrap", "aTargets": [ 10 ] },
			     //Text
			     { "sWidth": "20%", "sClass": "tdTxt nowrap", "aTargets": [ 11 ]}		     
			],
			"sScrollY": $("#test_wrapper").height()-145,
			//"sScrollX": "100%",
			//the filters and info panels are not shrinking when rows<rows/page 
			"bScrollCollapse": false,
			"bRetrieve": true,
			"fnDrawCallback": function (oSettings, aData) {
				var numcolumns = this.oApi._fnVisbleColumns(oSettings);
				fcmcAddRows(this, numcolumns, oSettings._iDisplayLength);				
			},
			"bStateSave": true,
			//use localStorage not cookie
			"fnStateSave": function (oSettings, oData) {
						localStorage.setItem( 'DataTables_TH_'+window.location.pathname, JSON.stringify(oData) );
			},
			"fnStateLoad": function (oSettings) {
						var data = localStorage.getItem('DataTables_TH_'+window.location.pathname);
						return JSON.parse(data);
			},
			"fnRowCallback": function( nRow, aData, iDisplayIndex ) {				
				//use tableWidth var to calculate the div width otherwise tble.display width=100
				//console.log("tableWidth "+tableWidth);
				if(!tableWidth) {
					tableWidth=$('table.display').width();
				}
                 $('td.tdSA', nRow).each(function (){
                	var sCellContent = $(this).html();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdSA div.tddiv').css("width",tableWidth*10/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*10/100);
               		}
                    });
                $('td.tdSbj', nRow).each(function (){
                	var sCellContent = $(this).text();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdSbj div.tddiv').css("width",tableWidth*15/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*15/100);
               		}
                    });
                $('td.tdAuth', nRow).each(function (){
                	var sCellContent = $(this).html();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdAuth div.tddiv').css("width",tableWidth*10/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*10/100);
               		}
                    });
                $('td.tdTxt', nRow).each(function (){
                	var sCellContent = $(this).text();
               		if(sCellContent.indexOf("div style") !==-1) {
               	 		$('td.tdTxt div.tddiv').css("width",tableWidth*20/100);
               		}
               		else{
                		$(this).html("");
                		var $tddiv = $('<DIV class="tddiv">' + sCellContent + '</DIV>').appendTo($(this));
                		$tddiv.css("width",tableWidth*20/100);
               		}
                	});
                return nRow;
            },
            "fnInitComplete": function(oSettings) {//console.log("init th");
            	initTableComplete(oSettings,"#exampleThread_wrapper");
           }
		});		
	} 
	
	function calculateTableHeaderHeight(wrapper_name) {
		if($(wrapper_name+' .dataTables_scrollHeadInner thead .colfilter').css('display') == 'none'){
			size=$(wrapper_name+' .dataTables_scrollHeadInner th.tdDate').height();
		}	
		else{
			size= $(wrapper_name+' .dataTables_scrollHeadInner thead .colfilter').height()+$(wrapper_name+' .dataTables_scrollHeadInner th.tdDate').height();
		}
		return size;
	}
	/*function calculateTableHeaderHeight_TH() {
		if($('#exampleThread_wrapper .dataTables_scrollHeadInner thead .colfilter').css('display') == 'none'){
			size=$('#exampleThread_wrapper .dataTables_scrollHeadInner th.tdDate').height();
		}	
		else{
			size= $('#exampleThread_wrapper .dataTables_scrollHeadInner thead .colfilter').height()+$('#exampleThread_wrapper .dataTables_scrollHeadInner th.tdDate').height();
		}
		return size;
	}*/
	
	function expandAll() {
	    $('#example tbody td:not(.tdDate):not(.details):not(.tddetails)').each( function() {
	        if( !oTable.fnIsOpen( $(this).parents('tr')[0] ) ){
	            $( this ).click();
	        }
	    })
	}
    
    function collapseAll(){
    	$('#example tbody td:not(.tdDate):not(.details):not(.tddetails)').each( function() {
            if( oTable.fnIsOpen( $(this).parents('tr')[0] ) ){
                $( this ).click();
            }
        })
    }

/*    function filterRunControl() {

    if (RCFiltered === true) {
            RCFiltered = false;
            $('[name="search_messageType"]').val("");
            $('[name="search_messageType"]').keyup();
            $('#hideRCBtn span').text("Hide RunControl")
        } else {
            RCFiltered = true;
            $('#example').dataTable().fnFilter(
                "^((?!RunControl Message).)*$",
                9, // index 9 -reference the Message Type column, regardless of hidden columns
                true,
                false
            );
            $('#exampleThread').dataTable().fnFilter(
                "^((?!RunControl Message).)*$",
                9, // index 9 -reference the Message Type column, regardless of hidden columns
                true,
                false
            );
            $('#hideRCBtn span').text("Show RunControl")
        }
    }
*/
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

//console.timeStamp("stop initTHRTable");	console.timeEnd("initTHTable");//console.profileEnd();
	$(document).ready(function() {
	    
		//default flat table
		oTable = initTable();	

		//threaded table init
		oTableThread = initTableThread();
		setTimeout(initTableThread,5000);

		var $tabs = $("#tabs").tabs( {
			fillSpace: true,
			//	autoHeight : true,
			"show": function(event, ui) {
				//console.log("show "+ui.panel.id);
				calculateSize();
				if( ui.panel.id=="tabs-1" ){
					oT=oTable;
					if ( oTable.length > 0 ) {
						//console.log("table1: test_wrapper: "+$("#test_wrapper").height()+" colfilerH: "+calculateTableHeaderHeight());
						//console.log("table1 "+calculateTableHeaderHeight());
						oTable.fnAdjustColumnSizing();
						//recalculate scroll area: test wrapper - (table toolbar top+foot)(66) - table header (including colfilter) 
						$("#example_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-calculateTableHeaderHeight("#example_wrapper"));
						//console.log("table1 scroll body: "+ $(".dataTables_scrollBody").height());
						//console.log("table1 thead th: "+ $(".dataTables_scrollHeadInner th.tdDate").height());
					}					
				}
				if( ui.panel.id=="tabs-2" ){
					oT=oTableThread;
					if ( oTableThread.length > 0 ) {
						//console.log("table2 "+calculateTableHeaderHeight_TH());
						oTableThread.fnAdjustColumnSizing();
						$("#exampleThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-calculateTableHeaderHeight("#exampleThread_wrapper"));
					}					
				}
				if ( ui.panel.id=="tabs-5" ) {
					//console.log("id 5");
					tab_optimizeSize();
				}
				if ( ui.panel.id=="tabs-6" ) {
					initNotificationConfig();
				}
			}
			//cache: true
		} );

		//toggle all checkbox added for all multiple options
		$(document).on("click", "#toggleAll", function() {
			//find the direct parent with id divlevel1mt or divlevel2mt and then the descendants input checkbox
			var all = $(this).parents('#divlevel1mt,#divlevel2mt').find($("label > input")).prop('checked', this.checked);
		});

		$('#exampleThread tbody td:not(.tdDate)').live('click',function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData = oTableThread.fnGetData(nTr);
			$('.errorMessage').html("Loading... please wait.");
			$tabs.tabs('select', 4); // switch to thread tab
			if (window.location.search.indexOf('logbook') == 1) {
				$('#tabs-5').load("display/" + aData[4] + window.location.search + "&target=0");
			} else {
				$('#tabs-5').load("display/" + aData[4] + "?target=0");
			}
			return false;
		});
		 
		//get the height of the first panel and set it for the other panels.
		//$("#tabs div.ui-tabs-panel").css('height', $("#tabs-1").height());

		$(window).resize( function () {
			//get only the visible dataTable that got initialised.
			calculateSize();
			var table = $.fn.dataTable.fnTables(false);
			if ( table.length > 0 ) {
			  //console.log("resize: test_wrapper: "+$("#test_wrapper").height()+" colfilerH: "+calculateTableHeaderHeight());
			  $(table).dataTable().fnAdjustColumnSizing();
			  $("#example_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-calculateTableHeaderHeight("#example_wrapper"));
			  $("#exampleThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-calculateTableHeaderHeight("#exampleThread_wrapper"));
			}
		} );

		$('.dataTables_filter').live('mouseover', function() {
			this.setAttribute( 'title', "Filter all columns" );
		});
		$('table.display tbody td.nowrap').live('mouseover', function() {
			var sTitle;
			sTitle = $(this).text();
			this.setAttribute( 'title', sTitle );
		} );
		$('#example tbody td.tdDate').live('mouseover', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData =	oTable.fnGetData( nTr );
			var sTitle;
			sTitle = "Entry ID="+aData[4];
			this.setAttribute( 'title', sTitle );
		} );
		$('#exampleThread tbody td.tdDate').live('mouseover', function() {
			var nTr = this.parentNode;
			//use the visible table oT
			var aData =	oTableThread.fnGetData( nTr );
			var sTitle;
			sTitle = "Thread ID="+aData[4];
			this.setAttribute( 'title', sTitle );
		} );
		
		$(oT.fnGetNodes(),'.dataTables_filter').tooltip({ //tooltip plugin
			"delay": 10,
			"track": true
		});
		
		$("div.toolbarTableManip").html("\
				<input type='image' src='<c:url value='/images/refresh.png'></c:url>' height='22px;' class='tableButton' value='Refresh table' onclick='location.href=\"display?logbook="+"${logbookName}"+"\"' title='Reload data table'/>");

		$("div.toolbarFlatTableManip").html("\
						<input type='image' src='<c:url value='/images/viewthread.png'></c:url>' height='22px;' class='tableButton' value='ExpandAll' onclick='expandAll()' title='Expand all rows on page'/>\
						<input type='image' src='<c:url value='/images/hidethread.png'></c:url>' height='22px;' class='tableButton' value='CollapseAll' onclick='collapseAll()' title='Collapse all rows on page'/>");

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
		        onclick='oTable.fnReloadAjax(\"entries2json.htm?view_type=flat&fetch=\"+$(\"#daterange option:selected\").text()+\"&clientlogbook="+"${logbookName}"+"\");\
		        setTimeout(function(){oTableThread.fnReloadAjax(\"entries2json.htm?view_type=thread&fetch=\"+$(\"#daterange option:selected\").val()+\"&clientlogbook="+"${logbookName}"+"\");}, 500);'/>");

		/* Add event listener for opening and closing details
		 * Note that the indicator for showing which row is open is not controlled by DataTables,
		 * rather it is done here
		 * Do it only for row cells, not for expanded details
		 */
		$('#example tbody td:not(.tdDate):not(.details):not(.tddetails)').live('click', function () {
			var nTr = this.parentNode;
			var elem=$(this).parent().find('td:eq(0)').find('img:eq(0)').get(0);
			if ( elem.src.match('details_close') )
			{
				/* This row is already open - close it */
				elem.src = "<c:url value='/images/details_open.png'></c:url>";
     			oTable.fnClose( nTr );
			}
			else
			{
				/* Open this row */
				elem.src = "<c:url value='/images/details_close.png'></c:url>";
				oTable.fnOpen( nTr, fnFormatDetails(oTable, nTr), 'details' );
			}                                            						
		});

		$('#example_wrapper .dataTables_scrollHeadInner thead img.showhide').live('click', function () {
			var nTr = $('#example_wrapper .dataTables_scrollHeadInner').find($('thead .colfilter')).get(0);
			if ( this.src.match('zoom_in') )
			{
				this.src = "<c:url value='/images/zoom_out.png'></c:url>";
				showHideTableRow(nTr,true);
				$("#example_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#example_wrapper .dataTables_scrollHeadInner thead .colfilter').height()-$('#example_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}
			else
			{
				this.src = "<c:url value='/images/zoom_in.png'></c:url>";
				showHideTableRow(nTr,false);
				$("#example_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#example_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}                                             
		} );
		$('#exampleThread_wrapper .dataTables_scrollHeadInner thead img.showhide').live('click', function () {
			var nTr = $('#exampleThread_wrapper .dataTables_scrollHeadInner').find($('thead .colfilter')).get(0);
			if ( this.src.match('zoom_in') )
			{
				this.src = "<c:url value='/images/zoom_out.png'></c:url>";
				showHideTableRow(nTr,true);
				$("#exampleThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#exampleThread_wrapper .dataTables_scrollHeadInner thead .colfilter').height()-$('#exampleThread_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}
			else
			{
				this.src = "<c:url value='/images/zoom_in.png'></c:url>";
				showHideTableRow(nTr,false);
				$("#exampleThread_wrapper .dataTables_scrollBody").height($("#test_wrapper").height()-66-$('#exampleThread_wrapper .dataTables_scrollHeadInner th.tdDate').height());
			}                                             
		} );
				
		//calculate correctly the column index after hiding some column
		$("#example_wrapper .dataTables_scrollHeadInner thead input").keyup(function() {
    		var realIndex = oTable.oApi._fnVisibleToColumnIndex( oTable.fnSettings(), $("#example_wrapper .dataTables_scrollHeadInner thead input").index(this));
			oTable.fnFilter(this.value, realIndex);
		});
		$("#exampleThread_wrapper .dataTables_scrollHeadInner thead input").keyup(function() {
    		var realIndex = oTableThread.oApi._fnVisibleToColumnIndex( oTableThread.fnSettings(), $("#exampleThread_wrapper .dataTables_scrollHeadInner thead input").index(this));
			oTableThread.fnFilter(this.value, realIndex);
		});

		/*
		 * Support functions to provide a little bit of 'user friendlyness' to the textboxes in 
		 * the header
		 */
		//remember the values for the filters per table 
		$("#example_wrapper .dataTables_scrollHeadInner thead input").each(function(i) {
			asInitVals_F[this.name] = this.value;
		});
		$("#exampleThread_wrapper .dataTables_scrollHeadInner thead input").each(function(i) {
			asInitVals_T[this.name] = this.value;
		});

		$("#example_wrapper .dataTables_scrollHeadInner thead input").focus(function() {
			if (this.className == "search_init") {
				this.className = "";
				//keep showing on focus preexisting filter is any
				//this.value = "";		
			}
		});
		$("#exampleThread_wrapper .dataTables_scrollHeadInner thead input").focus(function() {
			if (this.className == "search_init") {
				this.className = "";
				//keep showing on focus preexisting filter is any
				//this.value = "";		
			}
		});

		$("#example_wrapper .dataTables_scrollHeadInner thead input").blur( function () {
			if ( this.value == "" )
		    {
		        this.className = "search_init";
		        this.value = asInitVals_F[this.name];
		    }
		} );
		$("#exampleThread_wrapper .dataTables_scrollHeadInner thead input").blur( function () {
		    if ( this.value == "" )
		    {
		        this.className = "search_init";
		        this.value = asInitVals_T[this.name];
		    }
		} );
		
		$("input:submit").button();
		$("input:button").button();
		$("button").button();
		//do not turn all images in buttons
		//$("input:image").button();
        var addimg="<img src=\"<c:url value='/images/tableconfig.png'></c:url>\" height='20px' align='middle' style='padding: .3em .5em;'/>";
        $('.ColVis_Button').html(addimg);
        $('.ColVis_Button').attr('title','Show / Hide columns');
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
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery.multiselect.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" src="js/jquery-ui-tabs.js"></script>
<script type="text/javascript" charset="utf-8" src="<c:url value="/js/ColVis.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script type="text/javascript" src="js/jquery.tooltip.js"></script>
</body> 
</html>
