<!DOCTYPE html>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>
        Login ELisA
    </title>
    <meta http-equiv="X-UA-Compatible" content="IE=9">
    <link rel="shortcut icon" type="image/ico" href="images/favicon.ico?ver=<fmt:message key="version"/>">
    <link href="themes/alina/jquery-ui-1.8.24.custom.css?ver=<fmt:message key="version"/>" rel="stylesheet" type="text/css">
    <link href="css/elisaTopPage.css?ver=<fmt:message key="version"/>" rel="stylesheet" type="text/css">
    <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
    <script type="text/javascript" language="javascript" src="js/jquery-ui-1.8.24.custom.min.js?ver=<fmt:message key="version"/>"></script>
</head>
<script>
    $(window).on("load", function () {
        $("input:submit").button();
        $("input:reset").button();
    });
</script>

<body background="images/bkg-small.jpg">
<img src="images/logoELISA.gif" align="right" height="100px"/>
</br></br></br>
<h4>Login to ELisA (<u>E</u>lectronic <u>L</u>ogbook for the <u>i</u>nformation <u>s</u>torage of <u>A</u>tlas)</h4>

<c:choose>
    <c:when test="${param.auth eq 'SSO'}">
        You've been logged out from SSO. Please authenticate yourself. <br/><br/>
        <a href="${pageContext.servletContext.contextPath}/">SSO Login</a>
    </c:when>
    <c:otherwise>
        <c:if test="${not empty param.fail}">
            <font color="red">
                Your login attempt was not successful, try again.<br/><br/>
                Reason: <c:out value="${SPRING_SECURITY_LAST_EXCEPTION.message}"/>.
            </font>
        </c:if>
        <c:if test="${not empty param.timeout}">
            <font color="red">
                Your session timeout. Please login again.<br/><br/>
            </font>
        </c:if>
        <c:if test="${not empty param.logout}">
            You've been logged out. Please authenticate again.<br/><br/>
        </c:if>

        <form name="f" action="${pageContext.servletContext.contextPath}/login" method="POST" class="form-signin">
            <table>
                <tr>
                    <td>User name:</td>
                    <td><input type='text' name='username'
                               value='<c:if test="${not empty param.fail}"><c:out value="${SPRING_SECURITY_LAST_USERNAME}"/></c:if>'/>
                    </td>
                </tr>
                <tr>
                    <td>Password:</td>
                    <td><input type='password' name='password'></td>
                    <td><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"></td>
                </tr>
                <tr>
                    <td colspan='2'><input name="submit" type="submit" value="Validate"></td>
                </tr>
                <tr>
                    <td colspan='2'><input name="reset" type="reset" value="Cancel"></td>
                </tr>
            </table>

        </form>
    </c:otherwise>
</c:choose>

</body>
</html>


