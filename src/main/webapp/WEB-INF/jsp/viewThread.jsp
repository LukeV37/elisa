<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="threadList" value="${threadList}" scope="session"/>
<c:set var="Ddisplay" value="${target}" scope="session"/>
<c:set var="logbookName" value="${logbookName}" scope="session"/>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<!-- target=1 :open as new page -->
<c:if test="${Ddisplay!=0}">
 <head>
 <title>Display Thread: "<c:out value="${threadList[0].subject}" />"</title>
 <meta http-equiv="X-UA-Compatible" content="IE=9">
 <link rel="shortcut icon" type="image/ico" href="<c:url value="/images/favicon.ico"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
 <link rel="stylesheet" type="text/css" href="<c:url value="/themes/alina/jquery-ui-1.8.24.custom.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
 <link rel="stylesheet" type="text/css" href="<c:url value="/css/elisaTopPage.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
 <link rel="stylesheet" type="text/css" href="<c:url value="/css/styleThread.css"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>">
 <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
 <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
 <script type="text/javascript" language="javascript" src="<c:url value="/js/jquery-ui-1.8.24.custom.min.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
 <script type="text/javascript" language="javascript" src="<c:url value="/js/diverse.js"><c:param name="ver"><fmt:message key="version"/></c:param></c:url>"></script>
 <script type="text/javascript">
	window.onresize = function ()
	{
		document.getElementById("inner_space").style.height=($(window).height()-document.getElementById("header").offsetHeight-document.getElementById("toolbar").offsetHeight-document.getElementById("footer").offsetHeight-30).toString()+"px";
	};
	function thread_optimizeSize()
	{
		//console.log("optimize");
		document.getElementById("inner_space").style.height=($(window).height()-document.getElementById("header").offsetHeight-document.getElementById("toolbar").offsetHeight-document.getElementById("footer").offsetHeight-30).toString()+"px";
		document.getElementById("space").style.overflow="auto";
	}
 </script>
  </head> 
</c:if>

<!-- target=1 :open as new page -->
<c:if test="${Ddisplay!=0}">
  <body class="threadpage" onload ="thread_optimizeSize()">
  <div id="thread_wrapper" class="ui-widget">
   <div id="header">
   </div>
</c:if>	

   <jsp:include page="/WEB-INF/jsp/viewThreadTab.jsp"/>
   
<!-- target=1 :open as new page -->
<c:if test="${Ddisplay!=0}">
   
    <div id="footer" class="clr">
    </div>
  </div>  
  </body>
</c:if>	
</html>