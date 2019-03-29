<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%-- should bring up a window with the exception message and then redirect--%>
<html>
<script type="text/javascript" language="javascript" src="js/jquery.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"><c:param name="ver"><fmt:message key="versionNumber"/></c:param></c:url>"></script>

<head>
<title>ELisA Logbook: Index</title>
<meta http-equiv="X-UA-Compatible" content="IE=9">
<link rel="shortcut icon" type="image/ico" href="images/favicon.ico?ver=<fmt:message key="versionNumber"/>">
</head>
<link href="themes/alina/jquery-ui-1.8.24.custom.css?ver=<fmt:message key="versionNumber"/>" rel="stylesheet" type="text/css">
<link href="css/elisaTopPage.css?ver=<fmt:message key="versionNumber"/>" rel="stylesheet" type="text/css">
<script type="text/javascript" language="javascript" src="js/jquery.js?ver=<fmt:message key="versionNumber"/>"></script>
<script type="text/javascript" language="javascript" src="js/jquery-ui-1.8.24.custom.min.js?ver=<fmt:message key="versionNumber"/>"></script>
<script>
$(window).load(function() {
	$("input:button").button();
});

function createOutput() {
	var string = "display?logbook="
	var log = document.querySelector('input[name=\'logbook\']:checked');
	var path = string + log.value;
	window.location.replace(path);
}

function makeRadioButton(id, name, value, text) {
	var label = document.createElement("label");
    var radio = document.createElement("input");
    radio.type = "radio";
    radio.id=id;
    radio.name = name;
    radio.value = value;

    label.appendChild(radio);
    label.appendChild(document.createTextNode(text));
    return label;
}

function getLogIDs() {
		var logbooks="";
		$.ajaxSetup({async: false});
		$.get("getAllLogbookID", function(data) {
				logbooks=data;
			}, 'json');
		$.ajaxSetup({async: true});
		console.log(logbooks);
		var radio_container = document.getElementById("radio_container");
		var lineArrayALL = logbooks.toString().split(',');  // Split into lines
		for (var i = 0; i < lineArrayALL.length; i++) {		 
			var sa  = TrimString(lineArrayALL[i]); //remove spaces
			var yes_button = makeRadioButton(sa, "logbook", sa, sa);
			radio_container.appendChild(yes_button);
			radio_container.appendChild(document.createElement("br"));
		}
}
</script>

<body background="<c:url value="/images/bkg-small.jpg"/>" onload="getLogIDs();">
	<img src="images/logoELISA.gif" align="right" height="100px"/>
	</br></br></br>
    <h1 style="color:#C11B17;">ERROR:</h1>
    <h4><c:out value="${exception.message}"/></h4>
	</br></br>
	<b>Please select a valid logbook:</b> <br>
	
	<div id="radio_container"></div>
    <table>
    <tr><td><input type="button" name="Continue" value="Continue" onclick="createOutput();"> </td></tr>
    </table>
</body>
</html>
