<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"></c:url>">
    <link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"></c:url>">
    <script type="text/javascript" language="javascript" src="<c:url value="/webjars/jquery/jquery.min.js"></c:url>"></script>
    <script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-migrate-1.0.0.js"></c:url>"></script>
    <script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"></c:url>"></script>
    <script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"></c:url>"></script>
    <script>
        $(window).on('load', function() {
            $("input:button").button();
            getLogIDs();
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
            var stringParam = "?logbook="
            var log = document.querySelector('input[name=\'logbook\']:checked');
            var newpath = window.location.pathname + stringParam +log.value;
            window.location.replace(newpath);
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
            var contextPath = $('#contextPath').val();
            $.ajaxSetup({async: false});
            $.get(contextPath+"/getAllLogbookID", function (data) {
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
        <td></td><td><input type="button" name="SelectLogbook" value="Select a valid logbook"></td>
        <input type="hidden" id="contextPath" value="<%=request.getContextPath()%>"/>
    </tr>
    <tr>
        <td></td><td><div id="radio_container"></div></td>
    </tr>
    </c:if>
</table>
</body>
</html>