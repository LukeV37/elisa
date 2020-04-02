<!DOCTYPE html>
<%@ include file="/WEB-INF/jsp/include.jsp" %>
<html>
<style>
#loginform {
    width: 60%;
    color: #333333;
    margin: 0 auto;
    overflow: hidden;
    align-items: center;
    justify-content: space-around;
    display: flex;
    float: none;
}
/*this is to remove the yellow background in the autofill input text type*/
input {
  filter: none;
}
</style>
<head>
    <title>Login ELisA</title>
    <meta http-equiv="Content-type" content="text/html; charset=utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" type="image/ico" href="images/favicon.ico?ver=<fmt:message key="versionNumber"/>">
    <link rel="stylesheet" type="text/css" href="css/datatables.min.css"/>
    <link rel="stylesheet" href="css/bootstrap-select.css"/>
    <script type="text/javascript" src="js/datatables.min.js"></script>
    <script src="js/bootstrap-select.min.js"></script>
</head>
<body style="background:url('images/solid.png')">
<div class="container-fluid">
      <div class="jumbotron">
          <div class="d-flex align-items-center justify-content-between">
                <h2>Login to ELisA (<u>E</u>lectronic <u>L</u>ogbook for the <u>i</u>nformation <u>s</u>torage of <u>A</u>tlas)</h2>
                <img class="rounded" src="images/logoELISA.gif" height="100px"/>
          </div>
      </div>
    <div id="loginform">
    <div class="col-6 form-group-lg">
     <c:if test="${not empty param.fail}">
      <span class="badge badge-danger m-5">Your login attempt was not successful, try again. Reason: <c:out value="${SPRING_SECURITY_LAST_EXCEPTION.message}"/>.</span>
     </c:if>
     <c:if test="${not empty param.timeout}">
      <span class="badge badge-info m-5">Your session timeout (current setting is 9h). Please login again.</span>
     </c:if>
     <c:if test="${not empty param.logout}">
      <span class="badge badge-info m-5">You've been logged out. Please login again.</span>
     </c:if>
      <form name="f" action="${pageContext.servletContext.contextPath}/login" method="POST" class="form-signin form-group">
              <label class="mt-4" for="username"><b>Username</b></label>
              <input type="text" class="form-control form-control-lg" placeholder="Enter Username" name="username" value='<c:if test="${not empty param.fail}"><c:out value="${SPRING_SECURITY_LAST_USERNAME}"/></c:if>' required >
              <label class="mt-4" for="password"><b>Password</b></label>
              <input type="password" class="form-control form-control-lg" placeholder="Enter Password" name="password" required>
              <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
              <button class="btn btn-success btn-block mt-4" type="submit">Login</button>
      </form>
    </div>
</div>
</div>
</body>
</html>


