<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ page contentType="text/html; charset=UTF-8" language="java"  %>
<!DOCTYPE html>

<html>
<script type="text/javascript" language="javascript" src="js/jquery.js"></script>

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

</script>
<body background="<c:url value="/images/bkg-small.jpg"/>">
	<img src="images/logoELISA.gif" align="right" height="100px"/>
	</br></br></br>
	<h3>
		Welcome to the ELisA Logbook.<br><br>
	</h3>
	<b>Please select a logbook:</b> <br>
	<input id="ATLAS" type="radio" name="logbook" value="ATLAS" />ATLAS <br>
    <input id="FTK" type="radio" name="logbook" value="FTK" />FTK <br>
    <input id="TEST" type="radio" name="logbook" value="TEST" />TEST <br>
     <input id="ATLOG_TEST" type="radio" name="logbook" value="ATLOG_TEST" />ATLOG_TEST <br>
    <table>
    <tr><td><input type="button" name="Continue" value="Continue" onclick="createOutput();"> </td></tr>
    </table>
</body>
</html>
