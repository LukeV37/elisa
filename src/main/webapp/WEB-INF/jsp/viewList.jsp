<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@page import="java.util.*" %>
<c:set var="jspEntrList" value="${entries}" scope="session"/>
<c:set var="cols" value="${addCols}" scope="session"/>
<c:set var="logbookName" value="${logbookName}" scope="session"/>
<!DOCTYPE html>
<html>
<head>
    <title><fmt:message key="title"/></title>
    <meta http-equiv="Content-type" content="text/html; charset=utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link rel="stylesheet" type="text/css" href="css/datatables.min.css"/>
    <link rel="stylesheet" href="css/bootstrap-select.css"/>
    <link rel="stylesheet" href="css/elisaTopPage.css"/>

    <link rel="shortcut icon" type="image/ico" href="images/favicon.ico">

    <script src="js/popper.min.js"></script>

    <script type="text/javascript" src="js/datatables.min.js"></script>
    <script type="text/javascript" src="js/ellipsis.js"></script> <!-- plugin to cut long text in table and display it via tooltip -->
    <script src="js/bootstrap-select.min.js"></script>

    <script type="text/javascript" charset="utf-8">    var contextPath = "<%= request.getContextPath() %>";</script>
    <script type="text/javascript" src="js/diverse.js"></script>
    <script type="text/javascript" src="js/tinymce.min.js"></script>
    <script type="text/javascript" src="js/json2.js"></script>
    <script type="text/javascript" src="webjars/sockjs-client/sockjs.min.js"></script>
    <script type="text/javascript" src="webjars/stomp-websocket/stomp.min.js"></script>
    <script type="text/javascript" src="js/elisasocket.js"></script>

    <script type="text/javascript">

        <c:if test="${fn:startsWith(pageContext.request.remoteHost,'10.')==false}">
        jQuery.ajax({
            url: "https://its.cern.ch/jira/s/en_US4nnfhl-1988229788/6100/98/1.4.0-m3/_/download/batch/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs/com.atlassian.jira.collector.plugin.jira-issue-collector-plugin:issuecollector-embededjs.js?collectorId=f19a0dd6",
            type: "get",
            cache: true,
            dataType: "script"
        });
        window.ATL_JQ_PAGE_PROPS = {
            "triggerFunction": function (showCollectorDialog) {
                //Requries that jQuery is available!
                jQuery("#contactimg").click(function (e) {
                    e.preventDefault();
                    showCollectorDialog();
                });
            }
        };
        </c:if>

        function refreshSA4MT(mt) {
            /* query db to get SA for a certain MT */
            var saSEL = "";
            var saALL = "";
            var samap;
            //tell the post to be syncronous with the rest
            $.ajaxSetup({async: false});
            $.get("retrieveSAbyMT", {mt_type: mt}, function (data) {
                samap = data;
            }, 'json');
            $.ajaxSetup({async: true});

            //console.log("saALL:"+samap.SAALL);
            //get a comma separated string
            // saALL:Pixel,SCT,TRT,ID Gen. (IC),BCM,Lumi/Beam Conditions,LAr,Tile,Lucid,ZDC,ALFA (RPO),AFP,MDT,RPC,TGC,CSC,DAQ,Central DAQ,
            // HLT,LVL1,FTK,Monitoring,DataQuality,Event Displays,Network,SysAdmins,Magnets,Cryo,DCS,Central DCS,DSS,Counting Room,GAS,
            // Radioprotection,Tech. Infra,Safety,Tier0,RunCoord Info,OnlineDB,Other
            saALL = samap.SAALL;
            saSEL = samap.SASEL;

            //$("#insertSA").attr('disabled',true);
            $('#insertSA').find('option').each(function () {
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

                var sa = TrimString(lineArrayALL[i]); //remove spaces

                if (sa.toString().charAt(0) == '[') {
                    sa = sa.toString().slice(1, sa.length - 1); //remove again []
                }
                opt = $('<option />', {
                    value: sa,
                    text: sa
                });
                if (saSEL != "") {
                    var lineArraySEL = saSEL.toString().split(',');  // Split into lines
                    for (var j = 0; j < lineArraySEL.length; j++) {
                        var sasel = TrimString(lineArraySEL[j]); //remove spaces
                        if (sasel.toString().charAt(0) == '[') {
                            sasel = sasel.toString().slice(1, sasel.length - 1); //remove again []
                        }
                        if (sa == sasel) {
                            opt.attr('selected', 'selected');
                        }
                    }
                }
                opt.appendTo($("#insertSA").selectpicker());
            }
            $("#insertSA").selectpicker('refresh');
        }

        function initNewEntry() {
            var mmt = document.getElementById('domainmt');
            if (mmt.value == "No selection") {
                //$("#insertSA").attr('disabled',true);
                $('#netable tr[name=level1mt-row]').remove();
                $('#netable tr[name=level2mt-row]').remove();
                fillPresetSubject("", mmt.value);
            } else {
                //$("#insertSA").attr('disabled',false);
                refreshSA4MT(mmt.value);
            }
            mmt.onchange = function () {
                //clear subject and text fields on change of MT
                fillPresetSubject("", this.value);
                tinyMCE.activeEditor.setContent("");
                if (this.value == "No selection") {
                    //$("#insertSA").attr('disabled',true);
                    $('#netable tr[name=level1mt-row]').remove();
                    $('#netable tr[name=level2mt-row]').remove();
                } else if (this.value == "Online" || this.value == "Check list") {
                    alert("ELisA email notification is switched off for this message type. \nNo email will be send irrespective of the system affected selected. \nDo you want to continue?");
                } else {
                    //$("#insertSA").attr('disabled',false);
                }
                if (this.value == "Shift Summary" || this.value == "Online") {
                    $("#statusopen").attr('checked', false);
                    $("#statusclosed").attr('checked', true);
                } else {
                    $("#statusopen").attr('checked', true);
                    $("#statusclosed").attr('checked', false);
                }
                if (this.value != "No selection") {
                    $('#netable tr[name=level1mt-row]').remove();
                    $('#netable tr[name=level2mt-row]').remove();

                    fillL1Option(this.value, "netable", "insertSA");
                    refreshSA4MT(this.value);
                }
            }
        }

        function messageReply(messID) {
            if(messID != "") {
                var r=window.open('replyTo/'+messID,'myreplywindow','width=1000,height=800,toolbar=0,location=0,directories=0,status=0,menubar=0,scrollbars=yes,copyhistory=no,resizable=yes');
                r.moveTo(100, 200);
                r.focus();
                return false;
            }
            else
                alert("Please specify a valid message ID");
        }

        function messageEdit(messID) {
            if(messID != "") {
                var w=window.open('edit/'+messID,'myeditwindow','width=1000,height=800,toolbar=0,location=0,directories=0,status=0,menubar=0,scrollbars=yes,copyhistory=no,resizable=yes');
                w.focus();
                return false;
            }
            else
                alert("Please specify a valid message ID");
        }


        $(document).ready(function () {

            //tab-1 Display
            //call initialization of the TinyMCE editor
            initEditor();
            initNewEntry();

            $('#elisa_table tfoot th').each( function (i) {
                if(i!=3) {
                    var title = $('#elisa_table thead th').eq($(this).index()).text();
                    $(this).html('<input type="text" placeholder="Search ' + title + '" data-index="' + i + '" />');
                }
            });

            var table = $('#elisa_table').DataTable({
                ajax: {
                    url: 'entries2json.htm?view_type=flat',
                    dataSrc: ''
                },
                dom:"<'d-flex justify-content-between'B<'ml-2 mt-1'f><'ml-auto'i><'ml-5 mr-5'l>p>",
                buttons: [
                   // {extend: 'columnsToggle', columns: ':not(.noVis)'}
                   {extend: 'colvis', columns: ':not(.noVis)',tag: 'img', attr: {src: 'images/tableconfig.png'},titleAttr:'Show/Hide columns'}
                ],
                //colReorder: true, //does not work correctly with the hidden cols
                columnDefs: [
                    { targets: [8,10,11], render: $.fn.dataTable.render.ellipsis(50, true, true) }, //display only first x chars of text in subject, SA and Text cols
                    { targets: [0,1,2,4,6], visible: false, },    //hide first 3 empty, entryID, status at init from the table display
                    { targets: [0,1,2,3], className: 'noVis', },         //remove first 4 cols from column visibility button
                    { targets: [5], render: function ( data, type, row ) { return "<a href=\"display/"+row[4]+"\" target=\"_blank\">"+row[5]+"</a>";}},
                ],
                lengthMenu: [20,50,100],
                pageLength:20,
                order: [[ 5, 'desc' ]],
                fixedHeader: { header:true ,footer:true },
                stateSave: true,
                    stateSaveCallback: function(settings,data) {localStorage.setItem( 'DataTables_' + settings.sInstance, JSON.stringify(data))},
                    stateLoadCallback: function(settings) {return JSON.parse( localStorage.getItem( 'DataTables_' + settings.sInstance ))},
                pagingType: 'full',
                language: {
                    paginate: {
                        first:    '&lt;&lt;',   //<<
                        previous: '&lt;',       //<
                        next:     '&gt;',       //>
                        last:     '&gt;&gt;' }}, //>>

                initComplete: function () {
                   table.buttons().container().appendTo( $('.col-md-6:eq(0)', table.table().container() ) );
                   //Apply cols search
                   table.columns().every( function () {
                        var that = this;
                        $( 'input', this.footer() ).on( 'keyup change clear', function () {
                            if ( that.search() !== this.value ) {
                                that.search( this.value ).draw();
                            }
                        });
                    });
                   //use instead of browser black tooltip
                   $('[data-toggle="tooltip"]').tooltip();
                } //end table initComplete
            }); //end table def

            /* FixedHeader not working properly with tabs
            //disable FixedHeader on other tabs, enable only on tab-1
            $('a[data-toggle="tab"]').on('show.bs.tab', function (e) {
                var currId = $(e.target).attr("id");
                if(currId==="atabs-1") {table.fixedHeader.enable();}
                else {table.fixedHeader.disable();}
            });*/
            //action clicks on first col buttons
            $('#elisa_table tbody').on('click', '.imgreply', function () {
                var data = table.row($(this).parents('tr')).data();
                messageReply(data[4]);
            });
             $('#elisa_table tbody').on('click', '.imgedit', function () {
                var data = table.row($(this).parents('tr')).data();
                messageEdit(data[4]);
            });

            //tab-2 New Entry
            $('#insertSA').selectpicker();
            $('#domainmt').selectpicker();
            $('#selectboxSA').selectpicker();
            $('#selectboxMT').selectpicker();

            var globalUploadFileSize = 0;
            var sizemap = new Object();
            $(document).delegate('[type=file]', 'change', function (e) {
                //console.log("id of the object:"+this.id+" and parent "+$(this).closest("tr").attr('id'));
                var trid = $(this).closest("tr").attr('id');
                sizemap[trid] = this.files[0].size;
                globalUploadFileSize = globalUploadFileSize + this.files[0].size;
                //console.log("upload file size: "+Math.round(parseInt(this.files[0].size)/1024)+" KB. globalUploadFileSize: "+Math.round(parseInt(globalUploadFileSize)/1024)+" KB");
                //warning to user when total files size is more than 5MB in the form binding
            });
            $(document).delegate('input[type=button][value=Remove]', 'click', function () {
                var trremove = $(this).closest("tr").attr('id');
                for (var key in sizemap) {
                    if (key == trremove) {
                        globalUploadFileSize = globalUploadFileSize - sizemap[key];
                    }
                }
            });

            //validation before submit new entry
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
        //toggle all checkbox added for all multiple options
        $(document).on("click", "#toggleAll", function() {
            //find the direct parent with id divlevel1mt or divlevel2mt and then the descendants input checkbox
            var all = $(this).parents('#divlevel1mt,#divlevel2mt').find($("label > input")).prop('checked', this.checked);
        });

        }); //end of document.ready

    </script>
</head>
<body style="background:url('images/solid.png')" onload="wsconnect();">
<div class="container-fluid">
    <div class="d-flex flex-row align-self-baseline justify-content-between">
            <p>You are logged in as: <strong><c:out value="${userLogged}"/></strong></p>
            <strong><a class="ml-2" href="<c:url value="/logout"/>" role="button">Logout</a></strong>
            <span class="mr-auto" id="conversation"><span id="greetings"></span></span>
            <label id=logbookname><c:out value="${logbookName}"/> logbook</label>
            <div class="ml-auto"><img id="onlinehelp" src="<c:url value="/images/info1.png" />" onclick="window.open('https://atlasdaq.cern.ch/onlinehelp/elisa/','_blank')" data-toggle="tooltip" title="Online documentation" /></div>
            <div class="ml-2 mr-2"><img id="contactimg" src="<c:url value="/images/contact.png"/>" title="Contact us on JIRA" /></div>
            <a id="changeLogLink" href="<c:url value="showChangeLog.jsp"/>">ChangeLog v<fmt:message key="versionNumber"/></a>
    </div>

<div class="container-fluid bg-light rounded">
    <ul class="nav nav-tabs rounded" style="background:#155975 url(images/top-nav.png) 60% 40% repeat-x;">
        <li class="nav-item">
            <a class="nav-link active" data-toggle="tab" href="#tabs-1" id="atabs-1">Display</a>
        </li>
        <li class="nav-item">
            <a class="nav-link" data-toggle="tab" href="#tabs-2" id="atabs-2">New Entry</a>
        </li>
        <li class="nav-item">
            <a class="nav-link" data-toggle="tab" href="#tabs-3" id="atabs-3">Advanced Search</a>
        </li>
        <li class="nav-item">
            <a class="nav-link" data-toggle="tab" href="#tabs-4" id="atabs-4">Notification Configuration</a>
        </li>
    </ul>
    <div class="tab-content">
        <div id="tabs-1" class="tab-pane active">
            <div class="table-responsive">
            <table id="elisa_table" class="table table-striped table-bordered" style="width:100%">
                <thead>
                <tr>
                    <th></th>
                    <th></th>
                    <th></th>
                    <th></th>
                    <th>Entry ID</th>
                    <th>Date&Time</th>
                    <th>Status</th>
                    <th>Author</th>
                    <th>Subject</th>
                    <th>Message Type</th>
                    <th>System Affected</th>
                    <th>Text</th>
                    <c:if test="${fn:length(cols)!=0}">
                        <c:forEach items="${cols}" var="curr">
                            <th><c:out value="${curr}"></c:out></th>
                        </c:forEach>
                    </c:if>
                </tr>
                </thead>
                <tbody>
                </tbody>
                <tfoot>
                <tr>
                    <th></th>
                    <th></th>
                    <th></th>
                    <th></th>
                    <th>Entry ID</th>
                    <th>Date&Time</th>
                    <th>Status</th>
                    <th>Author</th>
                    <th>Subject</th>
                    <th>Message Type</th>
                    <th>System Affected</th>
                    <th>Text</th>
                    <c:if test="${fn:length(cols)!=0}">
                        <c:forEach items="${cols}" var="curr">
                            <th><c:out value="${curr}"></c:out></th>
                        </c:forEach>
                    </c:if>
                </tr>
                </tfoot>
            </table>
            </div>
        </div>
        <div id="tabs-2" class="tab-pane fade">
            <div>
                <form:form id="insertform" name="insert" action="insert" modelAttribute="ne" enctype="multipart/form-data">
                    <table id="netable" class="table table-borderedless" style="width:100%">
                        <tr name="insert_after">
                            <td style="width:15%"><b>Message Type:</b><label id="error_mt" class="NE-error"/></td>
                            <td>
                                <form:select path="mt_type" id="domainmt" name="domainmt">
                                    <option value="No selection" selected="selected">No selection</option>
                                    <c:forEach items="${mt_list}" var="mt">
                                        <!-- Hide DCS MT from the newEntry UI, keep it in configDAO.getMT to be able to do searches on DCS old MT -->
                                        <c:if test="${mt ne 'DCS'}">
                                            <option value="${mt}">${mt}</option>
                                        </c:if>
                                    </c:forEach>
                                </form:select>
                            </td>
                            <td><b>Author:</b><label id="error_author" class="NE-error"/></td>
                            <td><form:input id="nmAuthor" name="author" path="author" value="${authorName}"/></td>
                            <td><b>Status:</b><label id="error_status" class="NE-error"/></td>
                            <td>
                                <input type="radio" path="status" id="statusopen" name="status" value="open" checked>open</input>
                                <input type="radio" path="status" id="statusclosed" name="status" value="closed">closed</input>
                            </td>
                        </tr>
                        <tr>
                            <td><b>System Affected:</b><label id="error_sa" class="NE-error"/></td>
                            <td><select id="insertSA" name="insertSA" multiple data-selected-text-format="count > 5" data-actions-box="true" title="Select system affected"></select></td>
                        </tr>
                        <tr>
                            <td><b>Subject:</b><label id="error_subject" class="NE-error"/></td>
                            <td colspan="6"><form:input path="subject" id="nmSubject" name="subject" style="width:100%;"/></td>
                        </tr>
                        <tr>
                            <td><b>Message text:</b><label id="error_text" class="NE-error"/></td>
                            <td colspan="6"><form:textarea rows="25" path="body" id="insertBody" name="insertBody"/></td>
                        </tr>
                        <tr>
                            <td><button type="submit" value="Insert" class="btn btn-success">Insert</button><label id="error_upload" class="NE-error"/></td>
                            <td><input type="image" src="<c:url value="/images/attachment-128x128.png"></c:url>" value="attachment"
                                       onclick="return addFile(this.parentNode.parentNode.parentNode.parentNode)"
                                       height="35" width="35" align="middle" title="Attach a file">
                            </td>
                        </tr>
                    </table>
                </form:form>
            </div>
        </div>
        <div id="tabs-3" class="tab-pane fade">
            <div>
                <h3>Search by entry attributes:</h3>
                <form name=search action="search.htm">
                    <input type="submit" value="Do search" id="doSearch"
                           title="Choose your filters, the time interval is mandatory"
                           onclick="return checkSearchform()">
                    <input type="button" value="Reset filters"
                           onclick="resetFilters();<%session.setAttribute("cols",null);%>"
                           title="Reset all filters">
                    <hr>
                    <table id="filtertable" style="width:100%;">
                        <tr>
                            <td><b>System Affected:</b></td>
                            <td><select id="selectboxSA" name="sysAff" multiple data-selected-text-format="count > 5" data-actions-box="true" title="Select filter">
                                <c:forEach items="${salist}" var="sa">
                                    <option value="${sa}">${sa}</option>
                                </c:forEach>
                            </select></td>
                            <td><b>Author:</b></td>
                            <td>
                                <%
                                    String author;
                                    if (session.getAttribute("author") == null) {
                                        author = "";
                                    } else {
                                        author = (String) session.getAttribute("author");
                                    }
                                %>
                                <input type="text" id="author" name="author" value="${author}"/>
                            </td>
                            <td><b>Entry date:</b></td>
                            <td>
                                <%
                                    String from;
                                    if (session.getAttribute("from") == null) {
                                        from = "";
                                    } else {
                                        from = (String) session.getAttribute("from");
                                    }
                                %>
                                <label for="from">from</label>
                                <input type="text" id="from" name="from" value="${from}" style="width:120px"/>
                                <%
                                    String to;
                                    if (session.getAttribute("to") == null) {
                                        to = "";
                                    } else {
                                        to = (String) session.getAttribute("to");
                                    }
                                %>
                                <label for="to">to</label>
                                <input type="text" id="to" name="to" value="${to}" style="width:120px"/>
                            </td>
                        </tr>
                        <tr>
                            <td></td>
                            <td>
                            </td>
                            <td><b>Username:</b></td>
                            <td>
                                <%
                                    String user;
                                    if (session.getAttribute("user") == null) {
                                        user = "";
                                    } else {
                                        user = (String) session.getAttribute("user");
                                    }
                                %>
                                <input type="text" id="user" name="user" value="${user}"/>
                            </td>
                            <td></td>
                            <td><b>OR</b> from last:
                                <input type="radio" id="lastXmonths1" name="lastXmonths"
                                       value="1" <%=session.getAttribute("lastXmonths1")%>
                                       onclick="checkradio(this);checkEnable(this);">1
                                <input type="radio" id="lastXmonths3" name="lastXmonths"
                                       value="3" <%=session.getAttribute("lastXmonths3")%>
                                       onclick="checkradio(this);checkEnable(this);">3
                                <input type="radio" id="lastXmonths6" name="lastXmonths"
                                       value="6" <%=session.getAttribute("lastXmonths6")%>
                                       onclick="checkradio(this);checkEnable(this);">6
                                <input type="radio" id="lastXmonths12" name="lastXmonths"
                                       value="12" <%=session.getAttribute("lastXmonths12")%>
                                       onclick="checkradio(this);checkEnable(this);">12 months.
                            </td>
                        </tr>
                        <tr name="insert_after">
                            <td><b>Message Type:</b></td>
                            <td><select id="selectboxMT" name="messType" title="Select filter">
                                <c:forEach items="${mt_list}" var="mt">
                                    <option value="${mt}">${mt}</option>
                                </c:forEach>
                            </select></td>
                            <td><b>Status:</b></td>
                            <td>
                                <script>
                                    function checkradio(theRadio) {
                                        if (theRadio.getAttribute("wasChecked") == "true") {
                                            theRadio.checked = false;
                                            theRadio.setAttribute("wasChecked", "false");
                                        } else {
                                            theRadio.setAttribute("wasChecked", "true");
                                        }
                                    }
                                </script>

                                <input type="radio" id="statusopen" name="status"
                                       value="open" <%=session.getAttribute("open")%> onclick="checkradio(this);">open
                                <input type="radio" id="statusclosed" name="status"
                                       value="closed" <%=session.getAttribute("closed")%>
                                       onclick="checkradio(this);">closed
                            </td>
                            <td><b>Subject:</b></td>
                            <td><input type="text" id="subject" name="subject" value="${subject}"
                                       style="width:100%;"/></td>
                        </tr>
                        <tr>
                            <td></td>
                            <td></td>
                            <td></td>
                            <td></td>
                            <td><b>Message text:</b></td>
                            <td><input type="text" id="filterbody" name="filterbody" value="${filterbody}"
                                       style="width:100%;"/></td>
                        </tr>
                    </table>
                </form>
                <hr>
                <h3>Search by entry ID:</h3>
                <label for="entryID" style="position:relative;"><b>Entry ID:</b></label>
                <input type="text" id="entryID" name="entryID" value="${entryID}"
                       style="position:relative;width:70px"/>
                <input type="button" id="messDisplay" value="Display"/>
            </div>
        </div>
        <div id="tabs-4" class="tab-pane fade">
            <div style="font-size: larger;">
                <h3>Check email notification configuration</h3>
                Choose a message type, options and one or more systems affected and check the configuration of the
                email notification. You can subscribe or unsubscribe to different egroups in the list below if you
                provide an email address.
                <hr>
                <table id="notificationconfig" style="width:90%;">
                    <tr>
                        <td style="width:15%;">System Affected:</td>
                        <td style="width:20%;"><select id="selectboxSA-NC" name="sysAff" multiple data-selected-text-format="count > 5" data-actions-box="true">
                            <c:forEach items="${salist}" var="sa">
                                <option value="${sa}">${sa}</option>
                            </c:forEach>
                        </select></td>
                        <td style="padding-left: 10%;"><input type="button" id="checkNotificationConfig"
                                                              value="Check" onclick="checkNotificationConfig();"
                                                              title="Get the list of notification egroups for the chosen configuration. Provide an email address if you wish to check the subscription to each egroup."/>
                        </td>
                    </tr>
                    <tr name="insert_after">
                        <td style="width:15%;">Message Type:</td>
                        <td><select id="selectboxMT-NC" name="messType">
                            <c:forEach items="${mt_list}" var="mt">
                                <option value="${mt}">${mt}</option>
                            </c:forEach>
                        </select></td>
                        <td style="padding-left: 10%;"><input type="text" id="useremail"/> Provide your email
                            address if you want to subscribe or unsubscribe to any of the egroups listed below.
                        </td>
                    </tr>
                </table>
                <hr>
                <div id="egoupslistmessage"></div>
                <table id="egroupstable"></table>
            </div>
        </div>
    </div>
</div></div>
</body>
</html>