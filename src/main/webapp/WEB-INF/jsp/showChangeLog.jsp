<%-- page to display a txt file in the webcontent--%>
<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ page contentType="text/html; charset=UTF-8" language="java"  %>
<link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
<link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
<script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
<script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
<script>
$(window).on('load',function() {
	$("button").button();
});
</script>   
<body background="<c:url value="/images/solid.png"/>" >
<img src="<c:url value="/images/logoELISA.gif"/>" align="right" height="70px"/>
<button onclick='location.href="display"'>Back to ELisA</button>
<pre>
	<%@ include file="ChangeLog.txt" %>
</pre>
</body>