<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ page import="java.util.List" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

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
	  </tfoot>
