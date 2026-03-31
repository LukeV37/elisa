<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<c:set var="replyToEntry" value="${replyToEntry}" scope="session"/>
<c:set var="additionalAttributesList" value="${additionalAttributesList}" scope="session"/>
<c:set var="useWebsocket" value="${useWebsocket}" scope="session"/>
<c:set var="fileSizeUploadLimit" value="${fileSizeUploadLimit}" scope="session"/>
<c:set var="status_list" value="${status_list}" scope="session"/>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"></c:url>">
<link href="${pageContext.request.contextPath}/webjars/dropzone/min/dropzone.min.css" rel="stylesheet" type="text/css" />

<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"></c:url>">
<script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"></c:url>"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery.multiselect.js"></c:url>"></script>
<script type="text/javascript" charset="utf-8"> var contextPath = "<%= request.getContextPath() %>";</script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"></c:url>"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/webjars/tinymce/tinymce.min.js"></script>
	  <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/dropzone/min/dropzone.min.js"></script>
<script src="${pageContext.request.contextPath}/webjars/sockjs-client/sockjs.min.js"></script>
<script src="${pageContext.request.contextPath}/webjars/stomp-websocket/stomp.min.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/app.js"></c:url>"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/webjars/dompurify/dist/purify.js"></c:url>"></script>
<script>
    var webso = "${useWebsocket}";
    console.log("reply useWebSocket ",webso);
    if(webso === 'true') {
        initEditor();
        wsconnectReply();
    } else if(webso === 'false')  {
        initEditor();
    }

    saving_record = 0;
    saving_record_attach=0;

    $(window).on('load',function () {
        var tdElem = document.getElementById("mtvalue");
        var mtype = tdElem.innerHTML;
        //alert(mtype);
        if (mtype == "Online" || mtype == "Check list") {
            alert("ELisA email notification is switched off for this message type. \nNo email will be send irrespective of the system affected selected. \nDo you want to continue?");
        }
        fillL1Option(mtype, "replytable", "replyToSA");
        fillExistingAttribValue(mtype);
        $("#replyToSA").multiselect({
            noneSelectedText: 'Select system affected',
            selectedList: 4,
            minWidth: 850
        });

		//toggle all checkbox added for all multiple options
		$(document).on("click", "#toggleAll", function() {
			//find the direct parent with id divlevel1mt or divlevel2mt and then the descendants input checkbox
			var all = $(this).parents('#divlevel1mt,#divlevel2mt').find($("label > input")).prop('checked', this.checked);
		});

        $("input:submit").button();
        $("input:button").button();

        //disable hit enter key on subject and author text fields
        $('#replyToSubject, #replyToAuthor').on('keydown', function(e) {
            if ((e.key && e.key === 'Enter') || e.which === 13) {
                e.preventDefault();
            }
        });

        var $form = $('#replyform');
        $form.bind('submit', function (e) {
            //alert("in bind");
            /*
             * Initial validity checks on client side for: SA, status, author, subject
             * as is faster for the user feedback than waiting after the submit for the object validation
             * the rest of the object attributes validation is done via Annotations and Validator class.
             */

            var res = true;

            //add check on limit text length to 50K
            if (getTextBodySize('replyToBody').chars > 50000) {
                //alert(getTextBodySize('replyToBody').chars );
                $('#error_text_reply').html("  Your text is too long, the limit is 50KB.");
                $('#error_text_reply').show();
                return res = false;
            } else {
                $('#error_text_reply').hide();
            }

            //add check on text <img> html; avoid drag and drop an image into the text field.
            if ($('#replytable iframe').contents().find('body').html().indexOf("<img ") != -1) {
                $('#error_text_reply').html("  Do not insert attachment using drag&drop. Use the icon below the Message text.");
                $('#error_text_reply').show();
                return res = false;
            } else {
                $('#error_text_reply').hide();
            }

            $("input, select").filter("[name=level1mt]").each(function () {
                if ($(this).val() == "Choose one") {
                    $(this).parent().prev().find('.NE-error').html("  Select one");
                    $(this).parent().prev().find('.NE-error').show();
                    return res = false;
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
            if ($('#replyToSA').val() == null || $('#replyToSA').val() == "") {
                $('#error_sa_reply').html("  Select at least one.");
                $('#error_sa_reply').show();
                return res = false;
            } else {
                $('#error_sa_reply').hide();
            }

            if ($('#replyToAuthor').val() == "" || $('#replyToAuthor').val() == "(null)") {
                $('#error_author_reply').html("  Can not be null.");
                $('#error_author_reply').show();
                return res = false;
            } else {
                $('#error_author_reply').hide();
            }

            if ($('#replyToSubject').val() == "" || $.trim($('#replyToSubject').val()) == '') {
                $('#error_subject_reply').html("  Can not be null or blank.");
                $('#error_subject_reply').show();
                return res = false;
            } else {
                $('#error_subject_reply').hide();
            }

            if (res == true) {
                if (saving_record === 0) { //If not submitted yet, submit form
                    saving_record = 1; //Set variable to show form is in submission
                    $('#replybutton').val("Wait..");
                    $('#replybutton').button("option", "disabled", true);
                    $.ajax({
                        url: $('#replyform').attr('action'),
                        type: "post",
                        data: new FormData(this),
                        processData: false,
                        contentType: false,
                        success: function (data) {
                            setTimeout('CloseAndRefresh()',1000);
                            saving_record = 0; //Reset variable to allow record update
                        },
                        error: function (xhr, statusText, err) {
                            console.log("Error:" + xhr.status);
                            console.log("Error response text =" + xhr.responseText);
                            console.log("err: " + err);
                            $('#error_submit_reply').html(xhr.responseText);
                            $('#error_submit_reply').show();
                            $("html, body").animate({scrollTop: 0}, "slow");
                            saving_record = 0; //Reset variable to allow record update in case of error
                        }
                    });
                }
            }
            e.preventDefault();
        });
    });

    function fillExistingAttribValue(mt) {
        //pass the filled attribute name_val list from jsp to js
        var num = "${replyToEntry.options.list}";
        //console.log(num);
        //minimal content is [], else it looks like this:
        // [name: ShiftSummary_Desk, value: Shift Leader]
        // [name: Trigger_Area, value: Trigger Group, options: ]
        // [name: DQ_Type, value: online, options:  [name: Combined Performance, value: Jet/EtMiss] [name: Combined Performance, value: Tau]]
        var optname, optvalue;
        if (num.length > 2) {
            num.split("[").forEach(function (item) {
                if (item.length != 0) {
                    //remove all ']'
                    item = item.split(']').join('');
                    //console.log("item : " + item);
                    item.split("name: ").forEach(function (manynames) {
                        if (manynames.length != 0) {
                            optname = manynames.substring(0, manynames.indexOf(", value:")).trim();
                            optvalue = manynames.substring(manynames.indexOf(", value:") + 9).trim();
                            //console.log(optvalue);
                            if (optvalue.indexOf("options:") != -1) {
                                optvalue = optvalue.substring(0, optvalue.indexOf(", options:")).trim();
                            } else if (optvalue.indexOf(",") != -1) {
                                optvalue = optvalue.replace(",", "").trim();
                            }
                            //console.log("name: **" + optname + "** and  value: **" + optvalue + "**");


                            var selL1 = $('#replytable td[name=last-td2] select[name=level1mt]');
                            //can be a list of level1mt select boxes that corresponds to several L1 attributes
                            for (var i = 0; i < selL1.length; i++) {
                                for (var j = 0; j < selL1[i].options.length; j++) {
                                    if (selL1[i].options[j].value == optvalue) {
                                        selL1[i].options[j].setAttribute('selected', 'selected');
                                        fillAdditionalL2(mt, optvalue, "replytable",optname);
                                    }
                                }
                            }

                            var checkboxL2 = $("#replytable td[name=last-td2] input[type=checkbox]");
                            for (var i = 0; i < checkboxL2.length; i++) {
                                if (checkboxL2[i].value == optvalue) {
                                    checkboxL2[i].setAttribute('checked', 'checked');
                                    fillAdditionalL2(mt, optvalue, "replytable",optname);
                                }
                            }
                            var radioL2 = $("#replytable td[name=last-td2] input[type=radio]");
                            for (var i = 0; i < radioL2.length; i++) {
                                if (radioL2[i].value == optvalue) {
                                    radioL2[i].setAttribute('checked', 'true');
                                    fillAdditionalL2(mt, optvalue, "replytable",optname);
                                }
                            }
                            //a workaround for ATLAS P1 DQSummary message type
                            /*var textboxHiddenL1 = $("#replytable td[name=last-td2] div[name=level1mt_textbox] input[name=level1mt_attr]");
                            var textboxL1 = $("#replytable td[name=last-td2] div[name=level1mt_textbox] input[name=RunNumber]");
                            for (var i = 0; i <textboxHiddenL1.length; i++) {
                                if (typeof textboxHiddenL1[i] !== 'undefined') {
                                    if (textboxHiddenL1[i].value == optname) {
                                        textboxL1[i].value=optvalue;
                                    }
                                }
                            }*/

                            if($("#replytable td[name=last-td2] div[name=level1mt_textbox] input[name='"+optname+"']").length > 0) {
                                var textboxL = $("#replytable td[name=last-td2] div[name=level1mt_textbox] input[name='" + optname + "']");
                                //console.log(textboxL);
                                textboxL[0].value = optvalue;
                            }
                            if($("#replytable td[name=last-td2] div[name=level2mt_textbox] input[name='"+optname+"']").length > 0){
                                var textboxLL = $("#replytable td[name=last-td2] div[name=level2mt_textbox] input[name='"+optname+"']");
                                //console.log(textboxLL);
                                textboxLL[0].value=optvalue;
                            }

                        }
                    });
                }
            });
        }
    }

    function CloseAndRefresh() {
        //if reply form opened by clicking on Reply button in main table
        if (opener) {
            self.close();
            opener.location.reload(true);
        }
        //if reply form is opened direcly as link from email
        else {
            var loc = self.location.href.substring(0, self.location.href.indexOf("/replyTo/"));
            self.location.href = loc;
        }
    }
    function CancelAndConfirm() {
        const response = confirm('Are you sure you want to cancel?');
        if(response) {
            if(opener) {
                self.close();
            }
            else {
                var loc = self.location.href.substring(0, self.location.href.indexOf("/replyTo/"));
                self.location.href = loc;
            }
        }
    }
</script>
<script type="text/javascript" charset="utf-8">
    Dropzone.options.myDZr= {
        url: '${pageContext.request.contextPath}/reply',
        autoProcessQueue: false,
        uploadMultiple: true,
        parallelUploads: 100,
        maxFilesize: ${fileSizeUploadLimit},
        addRemoveLinks: true,
        init: function() {
            dzClosure = this; // Makes sure that 'this' is understood inside the functions below.
            var saving_record_attach=0;
            // for Dropzone to process the queue (instead of default form behavior):
            document.getElementById("replybutton").addEventListener("click", function(e) {
                if (dzClosure.getQueuedFiles().length === 0) {
                    dzClosure.uploadFiles([]);
                } else {
                    e.preventDefault();
                    e.stopPropagation();
                    //alert("in click");
                    var res = true;

                    //add check on limit text length to 50K
                    if (getTextBodySize('replyToBody').chars > 50000) {
                        //alert(getTextBodySize('replyToBody').chars );
                        $('#error_text_reply').html("  Your text is too long, the limit is 50KB.");
                        $('#error_text_reply').show();
                        return res = false;
                    } else {
                        $('#error_text_reply').hide();
                    }
                    //add check on text <img> html; avoid drag and drop an image into the text field.
                    if ($('#replytable iframe').contents().find('body').html().indexOf("<img ") != -1) {
                        $('#error_text_reply').html("  Do not insert attachment using drag&drop. Use the icon below the Message text.");
                        $('#error_text_reply').show();
                        return res = false;
                    } else {
                        $('#error_text_reply').hide();
                    }
                    $("input, select").filter("[name=level1mt]").each(function () {
                        if ($(this).val() == "Choose one") {
                            $(this).parent().prev().find('.NE-error').html("  Select one");
                            $(this).parent().prev().find('.NE-error').show();
                            return res = false;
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
                    if ($('#replyToSA').val() == null || $('#replyToSA').val() == "") {
                        $('#error_sa_reply').html("  Select at least one.");
                        $('#error_sa_reply').show();
                        return res = false;
                    } else {
                        $('#error_sa_reply').hide();
                    }
                    if ($('#replyToAuthor').val() == "" || $('#replyToAuthor').val() == "(null)") {
                        $('#error_author_reply').html("  Can not be null.");
                        $('#error_author_reply').show();
                        return res = false;
                    } else {
                        $('#error_author_reply').hide();
                    }
                    if ($('#replyToSubject').val() == "" || $.trim($('#replyToSubject').val()) == '') {
                        $('#error_subject_reply').html("  Can not be null or blank.");
                        $('#error_subject_reply').show();
                        return res = false;
                    } else {
                        $('#error_subject_reply').hide();
                    }
                    if (res == true) {
                        if (saving_record_attach === 0) { //If not submitted yet, submit form
                            saving_record_attach = 1; //Set variable to show form is in submission
                            $('#replybutton').val("Wait..");
                            $('#replybutton').button("option", "disabled", true);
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
                var data = $('#replyform').serializeArray();
                $.each(data, function(key, el) {
                    if(el.name!="replyToBody") {
                        formData.append(el.name, el.value);
                    }
                });
                formData.append("replyToBody",$('#replytable iframe').contents().find('body').html());
            });
            this.on("successmultiple", function(files, response) {
                setTimeout('CloseAndRefresh()',50);
                saving_record_attach = 0;
            });
        }
    }

</script>

<title>ELisA: Reply to entry</title>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico" />">
<body class="formbody">
<span id="conversation_reply" class="table table-striped"><span id="notifs_reply"></span></span>
<form:form id="replyform" name="replyToForm" action="${pageContext.request.contextPath}/reply"
           enctype="multipart/form-data">
    <table id="replytable" cellpadding="5" cellspacing="0" border="0"
           style="padding-left:10px;font-size:1em;width:100%">
        <tr>
            <td colspan="2"><label id="error_submit_reply" class="NE-error"/></td>
        </tr>
        <tr>
            <td class="replytable-th-row">Entry ID:</td>
            <td><c:out value="${replyToEntry.id}"/>
                <input type="hidden" id="replyTomessID" name="messID" value="${replyToEntry.id}"/><input type="hidden" id="replyTologbook" name="logbook" value="${logbook}"/></td>
        </tr>
        <tr>
            <td class="replytable-th-row">Date&Time:</td>
            <td><c:out value="${replyToEntry.dateTime}"/></td>
        </tr>
        <tr>
            <td class="replytable-th-row">Status:</td>
            <td><select id="replytoStatus" name="replyToStatus">
						<c:forEach items="${status_list}" var="st">
							<c:choose>
                                <c:when test="${replyToEntry.status==st}">
                                    <option value="${st}" selected="selected">${st}</option>
								</c:when>
                                <c:otherwise>
                                    <option value="${st}">${st}</option>
                                </c:otherwise>
                            </c:choose>
						</c:forEach>
                </select>
                </td>
        </tr>

        <tr>
            <td class="replytable-th-row">Author:<label id="error_author_reply" class="NE-error"/></td>
            <td><input type="text" id="replyToAuthor" name="replyToAuthor" value="${reply_author}"/></td>
        </tr>
        <c:set var="subjectEscapeXML" value="${fn:escapeXml(replyToEntry.subject)}"/>
        <c:set var="subjectRE" value="RE: ${fn:escapeXml(replyToEntry.subject)}"/>

        <c:set var="subjectTernaryOper"
               value="${fn:startsWith(subjectEscapeXML,'RE:') ? subjectEscapeXML : subjectRE }"/>
        <tr>
            <td class="replytable-th-row">Subject:<label id="error_subject_reply" class="NE-error"/></td>
            <td><input type="text" id="replyToSubject" name="replyToSubject" value="${subjectTernaryOper}"/></td>
        </tr>
        <tr name="insert_after">
            <td class="replytable-th-row">Message Type:</td>
            <td id="mtvalue"><c:out value="${replyToEntry.messageType}"/></td>
        </tr>
        <tr>
            <td class="replytable-th-row">System Affected:<label id="error_sa_reply" class="NE-error"/></td>
            <td><select id="replyToSA" name="replyToSA" multiple="multiple">
                <c:forEach items="${salist}" var="sa">
                    <c:set var="condition2" value="true"/>
                    <c:set var="condition1" value="true"/>

                    <c:forTokens items="${sasel}" delims="," var="saseleach">
                        <c:if test="${condition2 eq 'true'}">
                            <c:set var="text" value="${saseleach}"/>
                            <c:set var="trimText" value="${fn:trim(text)}"/>
                            <c:set var="saselected" value="${trimText}"></c:set>
                            <c:if test="${sa==saselected}">
                                <option value="${sa}" selected="selected">${sa}</option>
                                <c:set var="condition2" value="false"/>
                                <c:set var="condition1" value="false"/>
                            </c:if>
                        </c:if>
                    </c:forTokens>

                    <c:if test="${condition1 eq 'true'}">
                        <option value="${sa}">${sa}</option>
                    </c:if>

                </c:forEach>
            </select></td>
        </tr>

            <%--When inserting replied body into the text editor
            the text is truncated after <0 (without space in between), correct html encoding is added in this case. --%>
        <c:set var="body_transformed" value="${replyToEntry.body}"/>
        <c:if test="${fn:contains(replyToEntry.body, '&lt;0')}">
            <c:set var="body_transformed" value="${fn:replace(replyToEntry.body,'&lt;0','&amp;lt;0')}"/>
        </c:if>
        <tr>
            <td class="replytable-th-row" valign="top">Text:<label id="error_text_reply" class="NE-error"/></td>
            <td><textarea rows="25" id="replyToBody"
                          name="replyToBody"><br/>On ${replyToEntry.dateTime}, ${replyToEntry.author} wrote:<br/><blockquote>${body_transformed}</blockquote><br/></textarea>
            </td>
        </tr>
        <tr>
            <td>
                <input type="submit" value="Reply" id="replybutton" style="font-size: 11pt;"/>
                <input type="button" value="Cancel" onclick="CancelAndConfirm();" style="font-size: 11pt;"/>
            </td>
            <td>
                <div id="myDZr" class="dropzone" contenteditable="true">
                    <div class="dz-message">
                        <span><img src="<c:url value="/images/attachment-128x128.png" />" style="width:23px;"/></span>
                        <span>Attach files: drag&drop here OR click OR right-click and paste</span>
                    </div>
                </div>
                <input type="button" value="Home" onclick="location.href='<c:url value='/display'/>'"
                       title="Go to ELisA main page" style="font-size: 11pt;display:inline;float:right"/>
            </td>
        </tr>
    </table>
</form:form>
</body>
