<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%><!DOCTYPE html><%@ page import="java.util.List"%><%@ page import="atlas.tdaq.elisa.model.Entry"%><%@ page import="atlas.tdaq.elisa.model.Attachment"%><%@ page import="java.util.Arrays"%><%@ page import="java.util.Iterator"%><%@ page import="java.util.ArrayList"%><c:set var="editEntry" value="${editEntry}" scope="session"/>
<c:set var="editorUsername" value="${editorUsername}" scope="session"/>
<c:set var="originalUsername" value="${editEntry.username}" scope="session"/>
<c:set var="editorFullname" value="${editorFullname}" scope="session"/>
<c:set var="useWebsocket" value="${useWebsocket}" scope="session"/>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"></c:url>">
<link href="${pageContext.request.contextPath}/webjars/dropzone/min/dropzone.min.css" rel="stylesheet" type="text/css" />

<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"></c:url>">
<script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"></c:url>"></script>
<script type="text/javascript" charset="utf-8">	var contextPath = "<%= request.getContextPath() %>";</script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"></c:url>"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/webjars/tinymce/tinymce.min.js"></script>
	  <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/dropzone/min/dropzone.min.js"></script>
<script src="${pageContext.request.contextPath}/webjars/sockjs-client/sockjs.min.js"></script>
<script src="${pageContext.request.contextPath}/webjars/stomp-websocket/stomp.min.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/app.js"></c:url>"></script>
<script>

var webso = "${useWebsocket}";
if(webso === 'true') {
	initEditor();
	wsconnect('/elisa/edit');
} else if(webso === 'false')  {
	initEditor();
}

$(window).on('load',function() {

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

	$("input:button").button();
	$("input:submit").button();
	var $form = $('#updateForm');
	$form.bind('submit', function(e) {
		/*	
		 * Initial validity checks on client side
		 * as is faster for the user feedback than waiting after the submit for the object validation 
		 * the rest of the object attributes validation is done via Annotations and Validator class.
		 */
		var res=true;

		//add check on maximum upload file size 5MB
    	if(globalUploadFileSize > 5000000){
			$('#error_upload_update').html(" Maximum upload size (5MB) is exceeded: "+Math.round(parseInt(globalUploadFileSize)/1024)+" KB. Please remove some of the attachments (insert them with another entry). ");
			$('#error_upload_update').show();						
    		return res=false;
    	} else {
			$('#error_upload_update').hide();
		}

		//add check on limit text length to 50K
		if (getTextBodySize('editBody').chars > 50000) {
			$('#error_text_update').html("  Your text is too long, the limit is 50KB.");
			$('#error_text_update').show();						
            return res=false;
        } else {
			$('#error_text_update').hide();
		}

		//add check on text <img> html; avoid drag and drop an image into the text field.
		if($('#edittable iframe').contents().find('body').html().indexOf("<img ") != -1) {
			$('#error_text_update').html("  Do not insert attachment using drag&drop. Use the icon below the Message text.");
			$('#error_text_update').show();						
			return res=false;
		} else {
			$('#error_text_update').hide();
		}
				
		if(res==true) {
			RefreshDelay('updateAndRefresh()',500);
		}
		return res;
	});

	});
			
	function refreshEditWindow(){
		self.location.reload( true );
		self.focus();
	}

	function delayMainRefresh()
	{	
	//console.log("delay main refresh");
	opener.location.reload(true);
	}

	function delayClose()
	{	
	if(document.getElementById('keepOpen').checked===false)
	{
	//console.log("delay close");
	self.close();
	}
	}
	
	function updateAndRefresh()
	{	
	//console.log(self.location.href);	
	var sloc=self.location.href;
	RefreshDelay('delayMainRefresh()',500);
	RefreshDelay('delayClose()',500);
	self.location.href=sloc;
	}
	
	function addEditor(){
		var editor="<%=session.getAttribute("editorUsername")%>";
		var original="<%=session.getAttribute("originalUsername")%>";
		if(original!=editor){
			var editorFull="<%=session.getAttribute("editorFullname")%>";
			//$('#edittable iframe').contents().find('body').css('color','green');
			$('#editBody_ifr').contents().find('body').prepend("Edited by "+editorFull+' ('+editor+')<br/>');
		}
	}

</script>
<script type="text/javascript" charset="utf-8">
    Dropzone.options.myDZe= {
        url: '${pageContext.request.contextPath}/update',
        autoProcessQueue: false,
        uploadMultiple: true,
        parallelUploads: 5,
        maxFilesize: 5,
        addRemoveLinks: true,
        init: function() {
            dzClosure = this; // Makes sure that 'this' is understood inside the functions below.

            // for Dropzone to process the queue (instead of default form behavior):
            document.getElementById("updatebutton").addEventListener("click", function(e) {
				if (dzClosure.getQueuedFiles().length === 0) {
					dzClosure.uploadFiles([]);
				}
				else {
					e.preventDefault();
					e.stopPropagation();
					dzClosure.processQueue();
				}
            });

            //send all the form data along with the files:
            this.on("sendingmultiple", function(data, xhr, formData) {
                var data = $('#updateForm').serializeArray();
                $.each(data, function(key, el) {
					if(el.name!="editBody") {
						formData.append(el.name, el.value);
					}
                });
				formData.append("editBody",$('#edittable iframe').contents().find('body').html());

            });
			this.on("successmultiple", function(files, response) {
				setTimeout('updateAndRefresh()',500);
            });
        }
    }

</script>

<title>ELisA: Edit entry</title>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico" />">
<body class="formbody" onload="addEditor();">
<span id="conversation_edit" class="table table-striped"><span id="notifs_edit"></span></span>
<form:form name="updateForm" id="updateForm" action="${pageContext.request.contextPath}/update" enctype="multipart/form-data">
<table id="edittable" cellpadding="5" cellspacing="0" border="0" style="padding-left:10px;font-size:1em;width:100%">
		<tr><td class="edittable-th-row">Entry ID:</td><td><c:out value="${editEntry.id}"/>
		<input type="hidden" id="editmessID" name="messID" value="${editEntry.id}"/><input type="hidden" id="editlogbook" name="logbook" value="${logbook}"/></td></tr>
		<tr><td class="edittable-th-row">Date&Time:</td><td><c:out value="${editEntry.dateTime}"/></td></tr>
		<tr><td class="edittable-th-row">Status:</td><td><c:out value="${editEntry.status}"/></td></tr>
		<tr><td class="edittable-th-row">Author:</td><td><c:out value="${editEntry.author}"/></td></tr>
		<tr><td class="edittable-th-row">Subject:</td><td><c:out value="${editEntry.subject}"/></td></tr>
		<tr><td class="edittable-th-row">Message Type:</td><td><c:out value="${editEntry.messageType}"/></td></tr>
        <c:forEach items="${editEntry.options.list}" var="option">
            <tr><td class="edittable-th-row">${option.name}:</td><td>${option.value}</td></tr>
            <c:forEach items="${option.options.list}" var="suboption">
                <tr><td class="edittable-th-row">${suboption.name}:</td><td>${suboption.value}</td></tr>
            </c:forEach>
        </c:forEach>
		<tr><td class="edittable-th-row">System Affected:</td><td><c:out value="${editEntry.systemAffected}"/></td></tr>		
		<tr><td class="edittable-th-row" valign="top">Original Text:</td><td><div id="divorigbody" style="overflow:auto;min-height:auto;max-height:250px;">${editEntry.body}</div></td></tr>		
		<tr><td class="edittable-th-row" valign="top">Additional Text:<label id="error_text_update" class="NE-error" /></td><td><textarea id="editBody" name="editBody"></textarea></td></tr>		
		<tr><td class="edittable-th-row"><label id="error_upload_update" class="NE-error" /></td>
		<td>
		<div id="myDZe" class="dropzone">
			<div class="dz-message">
				<span><img src="<c:url value="/images/attachment-128x128.png" />" style="width:23px;"/></span>
				<span>To attach files, drag and drop here OR Click</span>
			</div>
		</div>
		<input type="checkbox" id="insertAutomTimestamp" name="insertAutomTimestamp" checked value="insertAutomTimestamp" title="Insert automatically the timestamp when changes are submitted">Insert automatically timestamp
		</td></tr>		
		<tr><td class="edittable-th-row">Email notification:</td>
		<td><input type="radio" id="editsendEmailNotificationOn" name="sendEmailNotification" value="on" >on</input>
		<input type="radio" id="editsendEmailNotificationOff" name="sendEmailNotification" value="off" checked >off</input>
		</td></tr>
<tr><td class="edittable-th-row" colspan="2">
<hr>
<input type="submit" id="updatebutton" value="Update" title="You will change the text of the entry and the entry time. The entry ID is not changed." style="font-size: 11pt;"/>
<input type="button" value="Refresh" onclick="refreshEditWindow();" style="font-size: 11pt;"/>
<input type="button" value="Cancel" onclick="javascript:self.close();" style="font-size: 11pt;"/>
<input type="checkbox" id="keepOpen" checked value="keepOpen">Keep Window Open
<input type="button" value="Home" onclick="location.href='<c:url value='/display'/>'" title="Go to ELisA main page" style="font-size: 11pt;display:inline;float:right"/>
</td></tr>
</table>
</form:form>
</body>


