<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <link href="themes/alina/jquery-ui-1.8.24.custom.css?ver=<fmt:message key="version"/>" rel="stylesheet" type="text/css">
    <link href="css/elisaTopPage.css?ver=<fmt:message key="version"/>" rel="stylesheet" type="text/css">
    <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
    <script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
    <script type="text/javascript" language="javascript" src="js/jquery-ui-1.8.24.custom.min.js?ver=<fmt:message key="version"/>"></script>
    <script>
        $(window).on('load', function() {
            $("input:button").button();
        });
    </script>
</head>
<body>
<h2 style="color:#C11B17;">ERROR:</h2>
<table id="err_table">
        <tr>
            <td>Date</td>
            <td>${timestamp}</td>
        </tr>
        <tr>
            <td>Error</td>
            <td>${error}</td>
        </tr>
        <tr>
            <td>Status</td>
            <td>${status}</td>
        </tr>
        <tr>
            <td>Message</td>
            <td>${message}</td>
        </tr>
        <tr>
            <td>Exception</td>
            <td>${exception}</td>
        </tr>
    <c:set var="errmsg" value="${message}"/>
    <c:if test="${fn:contains(errmsg, 'There is no such a logbook ')}">
    <script>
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
            radio.id = id;
            radio.name = name;
            radio.value = value;
            radio.setAttribute("onclick","createOutput();");
            label.appendChild(radio);
            label.appendChild(document.createTextNode(text));
            return label;
        }
        function getLogIDs() {
            var logbooks = "";
            $.ajaxSetup({async: false});
            $.get("getAllLogbookID", function (data) {
                logbooks = data;
            }, 'json');
            $.ajaxSetup({async: true});
            console.log(logbooks);
            var radio_container = document.getElementById("radio_container");
            var lineArrayALL = logbooks.toString().split(',');  // Split into lines
            for (var i = 0; i < lineArrayALL.length; i++) {
                var sa = TrimString(lineArrayALL[i]); //remove spaces
                var yes_button = makeRadioButton(sa, "logbook", sa, sa);
                radio_container.appendChild(yes_button);
                radio_container.appendChild(document.createElement("br"));
            }
        }
    </script>
    <tr>
        <td></td><td><input type="button" name="SelectLogbook" value="Select a valid logbook" onclick="getLogIDs();"></td>
    </tr>
    <tr>
        <td></td><td><div id="radio_container"></div></td>
    </tr>
    </c:if>
</table>
</body>
</html>