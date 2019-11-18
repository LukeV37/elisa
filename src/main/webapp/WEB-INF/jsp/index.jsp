<%@ include file="/WEB-INF/jsp/include.jsp" %>

<%-- Redirected because we can't set the welcome page to a virtual URL. --%>
<%-- <c:redirect url="/display?logbook=ATLAS"/>  --%>

<c:set var="req" value="${pageContext.request.serverName}" />
<c:choose>
	<c:when test="${req == 'ftkelisa.cern.ch'}">
		<c:redirect url="/display?logbook=FTK"/>
	</c:when>
	<c:when test="${req == 'aiatlas059.cern.ch'}">
		<c:redirect url="/display?logbook=DQshift"/>
	</c:when>
	<c:when test="${req == 'atlasdqlog.cern.ch'}">
		<c:redirect url="/display?logbook=DQshift"/>
	</c:when>
	<c:when test="${req == 'aiatlas036.cern.ch'}">
		<c:redirect url="/display?logbook=ADC"/>
	</c:when>
	<c:when test="${req == 'aiatlas037.cern.ch'}">
		<c:redirect url="/display?logbook=ADC"/>
	</c:when>
	<c:otherwise>
		<c:redirect url="/display?logbook=ATLAS"/>
	</c:otherwise>
</c:choose>

<%-- In case the deployment is done on one common machine we should use switchPage
<c:set var="req" value="${pageContext.request.serverName}" />
<c:choose>
	<c:when test="${req == 'ftkelisa.cern.ch'}">
		<c:redirect url="/display?logbook=FTK"/>
	</c:when>
	<c:when test="${req == 'atlasop.cern.ch'}">
		<c:redirect url="/display?logbook=ATLAS"/>
	</c:when>
	<c:when test="${req == 'atlasop-lb-2.cern.ch'}">
		<c:redirect url="/display?logbook=ATLAS"/>
	</c:when>
	<c:when test="${req == 'pc-atlas-www.cern.ch'}">
		<c:redirect url="/display?logbook=ATLAS"/>
	</c:when>
	<c:when test="${req == 'pc-atlas-www-lb-2.cern.ch'}">
		<c:redirect url="/display?logbook=ATLAS"/>
	</c:when>
	<c:otherwise>
		<jsp:include page="/switchPage.jsp"/>
	</c:otherwise>
</c:choose>
--%>



