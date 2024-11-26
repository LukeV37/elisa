<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<c:set var="useRelatedLogs" value="${useRelatedLogs}" scope="session"/><c:set var="threadList" value="${threadList}" scope="session"/><c:set var="Ddisplay" value="${target}" scope="session"/><c:set var="IDexpand" value="${expand}" scope="session"/><c:set var="IDthread" value="${threadID}" scope="session"/>
<%@ page import="java.util.TreeMap"%>
<%@ page import="java.util.Date"%>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/styleThread.css"></c:url>">
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"></c:url>"></script>
<script>
$(document).ready(function() {	
	$("input:button").button();
	$(".tableButton").button();
});

function loadNext(th) {
	//console.log(th);
	var classList =$('#nextth').attr('class').split(/\s+/);
	$.each( classList, function(index, item){
		if (item === 'ui-state-disabled') {
			return false;
		    }
		else{
			if(window.location.search.indexOf("logbook")==1) $('#tabs-5').load("displayNextThreadID.htm"+window.location.search+"&currentThreadID="+th+"&target=0");
			else $('#tabs-5').load("displayNextThreadID.htm?currentThreadID="+th+"&target=0");
		}		
	});	
}
function loadPrev(th) {
	//console.log(th);
	var classList =$('#prevth').attr('class').split(/\s+/);
	$.each( classList, function(index, item){
		if (item === 'ui-state-disabled') {
			return false;
		    }
		else{
			if(window.location.search.indexOf("logbook")==1) $('#tabs-5').load("displayPrevThreadID.htm"+window.location.search+"&currentThreadID="+th+"&target=0");
			else $('#tabs-5').load("displayPrevThreadID.htm?currentThreadID="+th+"&target=0");
		}		
	});	
}
function addRelatedLogs(messID) {
	var logbookName = "${logbookName}";
	let text = $('span#'+messID).text();
	let elogs = prompt("Please enter related elog URL\n(multiple entries are possible separated by comma)", text);
	if (elogs == null || elogs == "") {
		console.log("user canceled prompt");
	}
	else {
		text = elogs;
		$('span#'+messID).text(text);
		$.ajaxSetup({async: false});
		$.get("/elisa/updateRelatedLogs", {messID: messID, logbook: logbookName, elogs:text}, function (data) {
			alldone = data;
		}, 'text');
		$.ajaxSetup({async: true});
		console.log(alldone);
	}
}
</script>   
   <div id="toolbar" class="fg-toolbar ui-toolbar ui-widget-header ui-corner-tl ui-corner-tr ui-helper-clearfix">
    <div class="button_left"><input type='image' src="<c:url value="/images/viewthread.png"></c:url>" height='22px;' class='tableButton' onclick="visible_all('block')" value="Expand all" title='Expand all entries'/></div>
    <div class="button_left"><input type='image' src="<c:url value="/images/hidethread.png"></c:url>" height='22px;' class='tableButton' onclick="visible_all('none')" value="Shrink all" title='Collapse all entries'/></div>
		
	<c:if test="${Ddisplay!=0}">
		<div class="button_right"><input type='image' src="<c:url value="/images/logoELISA.gif"></c:url>" height='22px;' class='tableButton' value="Home" onclick="location.href='${pageContext.request.contextPath}/display'" title="Go to ELisA main page"/></div>
	</c:if>
	<c:if test="${Ddisplay==0}">	
	   <% TreeMap<Date, Long> threadIds=(TreeMap<Date,Long>)request.getSession().getAttribute("threadIdsArray");	   
	   //System.out.println("viewthreadtab: "+request.getAttribute("messID")+threadIds.get(threadIds.firstKey()));
	   //System.out.println(threadIds.get(0)+" si "+threadIds.get(threadIds.size()-1));
	   if(((Long)request.getAttribute("messID")).equals(threadIds.get(threadIds.firstKey()))){
		   request.getSession().setAttribute("nextState","ui-state-disabled");
	   }   
	   else{
		   request.getSession().setAttribute("nextState","");
	   }
	   if( ((Long)request.getAttribute("messID")).equals(threadIds.get(threadIds.lastKey())) ){
		   request.getSession().setAttribute("prevState","ui-state-disabled");
	   }   
	   else{
		   request.getSession().setAttribute("prevState","");		   
	   }  
	   %>	 	
	 	<div class="button_right"><input type='image' id='nextth' class="<%=request.getSession().getAttribute("nextState")%>" src="<c:url value="/images/forward_enabled.jpg"></c:url>" value="Next" onclick='loadNext(<%=request.getAttribute("messID")%>)' title="Display newer thread in time"/></div> 
	    <div class="button_right"><input type='image' id='prevth' class="<%=request.getSession().getAttribute("prevState")%>" src="<c:url value="/images/back_enabled.jpg"></c:url>" value="Prev" onclick='loadPrev(<%=request.getAttribute("messID")%>)' title="Display older thread in time"/></div>
	</c:if>    
    <div class="clr"></div>
   </div>
     
   <div id="space"> 
	<div id="inner_space">
		<!--CONTENT -->
		<div id="thread_subj">
		</div>
		<c:if test="${fn:length(threadList)!=0}">
			<c:forEach items="${threadList}" var="displayEntry" varStatus="status">
			<c:if test="${displayEntry.id eq displayEntry.threadHead}">
			<script>
				var tex="Thread: \"${displayEntry.subject}\"";
				if(tex.length>45){
					tex=tex.substr(0,38);tex=tex+"\"";
				}
				$("#tabs ul li #threadIDTitle").html(tex);
				
				var el=document.getElementById("thread_subj");
				el.innerHTML = "${displayEntry.author}: ${displayEntry.subject}";
			</script>
			</c:if>
			<div class="section ui-widget ui-widget-content ui-corner-all">
				<div class="preview ui-widget ui-corner-all" onclick="change_sect('${status.index}')">
			     		<div class="pre_name">${displayEntry.author}</div>
			     		<div class="pre_attach"><c:if test="${displayEntry.hasAttachments}"><img src="<c:url value="/images/attachment.png"></c:url>"></c:if></div>
			     		<div class="pre_subj">${displayEntry.subject}</div> 
						<div class="pre_text" id="ptx${status.index}">${displayEntry.body}</div>
						<div class="pre_date" id="ptd${status.index}"></div>
					<script>
						var sValue = "${displayEntry.dateTime}";
						var aDate = sValue.substr(0, sValue.lastIndexOf(" "));
						var aTime = sValue.substr(sValue.lastIndexOf(" "),sValue.length);
						var aDateF = aDate.split('-');
						var formatDate = aDateF[2] + "-" + aDateF[1] + "-" + aDateF[0] +" "+aTime;
						//alert(formatDate);
						var el=document.getElementById("ptd${status.index}");el.innerHTML = formatDate;
					</script>
				</div>		   
			   
			   <div id="inf${status.index}" class="info ui-widget ui-corner-all" onclick="change_info('${status.index}')">
			      <table style="font-size:1em;">
			      <tr><td><b>ID</b>:</td><td>${displayEntry.id}</td></tr>
			      <tr><td><b>Status</b>:</td><td>${displayEntry.status}</td></tr>
				  <tr><td><b>System Affected</b>:</td><td>${displayEntry.systemAffected}</td></tr>
				  <tr><td><b>Message Type</b>:</td><td>${displayEntry.messageType}</td></tr>
  				  <c:forEach items="${displayEntry.options.list}" var="option">
					  <tr><td><b>${option.name}</b>:</td><td>${option.value}</td></tr>
					  <c:forEach items="${option.options.list}" var="suboption">
						  <tr><td><b>${suboption.name}</b>:</td><td>${suboption.value}</td></tr>
					  </c:forEach>
				  </c:forEach>
			      </table>
			   </div>
			   <div id="sec${status.index}" class="fullview ui-widget ui-corner-all">
			   		<div class="pre_but">
						<span id="${displayEntry.id}"></span>
						<!-- if useRelatedLogs is true -->
						<c:if test="${useRelatedLogs}">
						<script>
						let relatedLogs, relatedLogsURL='';
						$.ajaxSetup({async: false});
						$.get("/elisa/getRelatedLogs", {messID: ${displayEntry.id}, logbook: '${logbookName}'}, function (data) {
						relatedLogs = data;
						}, 'text');
						$.ajaxSetup({async: true});
						if(relatedLogs.toString().length!=0) {
							relatedLogs.toString().split(",").forEach(function (item) {
								var elog = item.trim();
								relatedLogsURL += '<a href=' + encodeURI(elog) + ' target=\"_blank\">'+elog+'</a>,';
							}); }
						$('span#${displayEntry.id}').html(relatedLogsURL);
						</script>
						<input type="button" value="Related logs" onclick="addRelatedLogs('${displayEntry.id}')"/>
						</c:if>
						<!-- end relatedLogs button -->
			     		<input type="button" value="Info" onclick="change_info('${status.index}')"/>
						<c:if test="${param.logbook!=null}">
							<input type="button" value="Edit"  onclick="location.href='${pageContext.request.contextPath}/edit/'+${displayEntry.id}+'?logbook=${param.logbook}'" title="Edit this entry"/>
							<input type="button" value="Reply" onclick="location.href='${pageContext.request.contextPath}/replyTo/'+${displayEntry.id}+'?logbook=${param.logbook}'" title="Reply to this entry"/>
						</c:if>
						<c:if test="${param.logbook==null}">
							<input type="button" value="Edit"  onclick="location.href='${pageContext.request.contextPath}/edit/'+${displayEntry.id}+''" title="Edit this entry"/>
							<input type="button" value="Reply" onclick="location.href='${pageContext.request.contextPath}/replyTo/'+${displayEntry.id}+''" title="Reply to this entry"/>
						</c:if>
			     	</div>
			     		<!--Text-->
			     		<c:if test="${displayEntry.hasAttachments == true}">
			     		<div class="clr"></div>
			     		
			     		<div class="attach">

			     			<c:forEach items="${displayEntry.attachmentData}" var="attachmentObj">
								<c:choose>
									<c:when test="${fn:indexOf(attachmentObj.fileName,'.')!=-1}">
										<c:set var="fileExtension" value="${fn:substringAfter(attachmentObj.fileName,'.')}"></c:set>
									</c:when>	
									<c:otherwise>
										<c:set var="fileExtension" value="null"></c:set></c:otherwise>
 								</c:choose>
 								<c:choose>
 									<c:when test="${fileExtension=='docx'||fileExtension=='doc'||fileExtension=='xls'||fileExtension=='ppt'||fileExtension=='pptx'|| fileExtension=='ps' || fileExtension=='eps' || fileExtension=='pdf' || fileExtension=='tiff' || fileExtension=='tif' || fileExtension=='txt' || fileExtension=='err' || fileExtension=='out' || fileExtension=='null'}">
  			    						<c:set var="linkURL" value="${pageContext.request.contextPath}/api/${logbookName}/messages/${displayEntry.id}/attachments/${attachmentObj.ID}"></c:set>
							 			<a href="${linkURL}" title="Display in another window" target="_blank">${fn:substring(attachmentObj.fileName,14,-1)}</a>
 									</c:when>
									<c:otherwise>
										<a href='${pageContext.request.contextPath}/api/${logbookName}/messages/${displayEntry.id}/attachments/${attachmentObj.ID}' target="_blank"><img src="${pageContext.request.contextPath}/api/messages/${displayEntry.id}/attachments/${attachmentObj.ID}" title="${fn:substring(attachmentObj.fileName,14,-1)}" width="100%"/></a>
									</c:otherwise>
								</c:choose>
							</c:forEach>
						</div>

						<div class="attach_view">
							${displayEntry.body}
						</div>
						<div class='clr'></div>
			     		</c:if>
			     		<c:if test="${displayEntry.hasAttachments != true}">
			     			${displayEntry.body}
			     		</c:if>
			   </div>
			</div>
			<c:choose>
			  <c:when test="${(IDexpand eq IDthread) && (Ddisplay==0)}">
				<script>
					show_last();
				</script>		
			  </c:when>
			  <c:otherwise>
				<c:if test="${displayEntry.id eq IDexpand}">
				<c:set var="secExpand" value="${status.index}" scope="session"/>
					<script>
					show("${secExpand}");
					</script>			
				</c:if>
			  </c:otherwise>
			</c:choose>						
			</c:forEach>
		</c:if>
    </div>
	</div>
	

 