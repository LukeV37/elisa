<%@ include file="/WEB-INF/jsp/include.jsp" %>
<%@ page import="java.util.List" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

 	  <thead>
	    <tr>
		<th></th>	    	
		<th></th>	    	
		<th></th>	    	
		<th><img class="showhide" src="images/zoom_in.png" style="height: 20px;" title="Click to show individual column filters"></th>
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
		<tr class="colfilter" style="display:none;">
	  		<td class="ui-state-default"><input type="hidden" name="no_search" value="no_search" /></td>
	  		<td class="ui-state-default"><input type="hidden" name="no_search" value="no_search" /></td>
	  		<td class="ui-state-default"><input type="hidden" name="no_search" value="no_search" /></td>
	  		<td class="ui-state-default"><input type="hidden" name="no_search" value="no_search" /></td>
			<td class="ui-state-default"><input type="text" name="search_id" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_dateTime" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_status" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_author" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_subject" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_messageType" value="" class="search_init" /></td>
			<td class="ui-state-default"><input type="text" name="search_systemAffected" value="" class="search_init" /></td>
			<!-- <td class="ui-state-default"><input type="hidden" name="no_search" value="no_search" /></td>-->
			<td class="ui-state-default"><input type="text" name="search_body" value="" class="search_init" /></td>
		    <c:if test="${fn:length(cols)!=0}">
			 <c:forEach items="${cols}" var="curr">
				<td class="ui-state-default"><input type="text" name="search_option" value="" class="search_init" /></td>
			 </c:forEach>
		    </c:if>
		</tr>
	  </thead> 
	  <tbody>
	  </tbody>
	  <tfoot>
	  </tfoot>
