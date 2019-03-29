<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%-- should bring up a window with the exception message and then redirect--%>
<html>
<body background="<c:url value="/images/bkg-small.jpg"/>">
      <h1 style="color:#C11B17;">ERROR:</h1>
      <h4><c:out value="${exception.message}"/></h4>
      <button onclick='location.href="${pageContext.request.contextPath}/display"'>Back</button>
</body>
</html>