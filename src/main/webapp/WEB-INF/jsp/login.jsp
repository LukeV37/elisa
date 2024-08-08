<!DOCTYPE html>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login ELisA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/webjars/bootstrap/css/bootstrap.min.css">
    <link rel="shortcut icon" type="image/ico" href="${pageContext.request.contextPath}/images/favicon.ico"/>
    <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/jquery/jquery.min.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/jquery-migrate-1.0.0.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/webjars/bootstrap/js/bootstrap.min.js"></script>

    <style type="text/css">
        .body-login {
            background: url('images/solid.png');
        }
        .login-form {
            width: 340px;
            margin: 30px auto;
        }
        .login-form form {
            margin-bottom: 15px;
            background: #f7f7f7;
            box-shadow: 0px 2px 2px rgba(0, 0, 0, 0.3);
            padding: 30px;
        }
        .login-form h2 {
            margin: 0 0 15px;
        }
        .login-form .hint-text {
            color: #777;
            padding-bottom: 15px;
            text-align: center;
        }
        .form-control, .btn {
            min-height: 38px;
            border-radius: 2px;
        }
        .login-btn {
            font-size: 15px;
            font-weight: bold;
        }
        .or-separator {
            margin: 20px 0 10px;
            text-align: center;
            border-top: 1px solid #ccc;
        }
        .or-separator i {
            padding: 0 10px;
            background: #f7f7f7;
            position: relative;
            top: -11px;
            z-index: 1;
        }
        .social-btn .btn {
            margin: 10px 0;
            font-size: 15px;
            text-align: left;
            line-height: 24px;
        }
        .social-btn .btn i {
            float: left;
            margin: 4px 15px  0 5px;
            min-width: 15px;
        }
        .input-group-addon .fa{
            font-size: 18px;
        }
    </style>
</head>

<body class="body-login"><img src="images/logoELISA.gif" align="right" height="100px" style="margin-right:30px"/>
<div class="login-form">
    <c:choose>
        <c:when test="${param.auth eq 'SSO'}">
            <span style="color: #080807; font-size: larger;">
                <h4>You've been logged out from SSO. Please authenticate yourself.<br/>
                <a href="${pageContext.servletContext.contextPath}/">SSO Login</a></h4>
            </span>
        </c:when>
        <c:otherwise>
            <c:if test="${not empty param.fail}">
                <span style="color: red; font-size: larger;">
                    <h4>Your login attempt was not successful, try again.<br/>
                    Reason: <c:out value="${SPRING_SECURITY_LAST_EXCEPTION.message}"/>.</h4>
                </span>
            </c:if>
            <c:if test="${not empty param.timeout}">
                <span style="color: #080807; font-size: larger;">
                    <h4>Your session timeout. Please login again.<br/></h4>
                </span>
            </c:if>
            <c:if test="${not empty param.logout}">
                <span style="color: #080807; font-size: larger;">
                    <h4>You've been logged out. Please authenticate again.<br/></h4>
                </span>
            </c:if>

            <form name="f" action="${pageContext.servletContext.contextPath}/login" method="POST" class="form-signin">
                <spring:eval expression="@environment.getProperty('spring.security.oauth2.client.registration.cern.client-id')" var="cernoauth2"/>
                <c:if test="${cernoauth2 ne 'none'}">
                    <div class="text-center social-btn">
                        <a href="/elisa/oauth2/authorization/cern" class="btn btn-info btn-block"><i class="fa fa-google"></i> Sign in with <b>CERN OAuth2</b></a>
                    </div>
                    <div class="or-separator"><i>or</i></div>
                </c:if>
                <spring:eval expression="@environment.getProperty('spring.security.oauth2.client.registration.google.client-id')" var="googleoauth2"/>
                <c:if test="${googleoauth2 ne 'none'}">
                    <div class="text-center social-btn">
                        <a href="/elisa/oauth2/authorization/google" class="btn btn-info btn-block"><i class="fa fa-google"></i> Sign in with <b>Google</b></a>
                    </div>
                    <div class="or-separator"><i>or</i></div>
                </c:if>

                <spring:eval expression="@environment.getProperty('spring.security.oauth2.client.registration.github.client-id')" var="githuboauth2"/>
                <c:if test="${githuboauth2 ne 'none'}">
                    <div class="text-center social-btn">
                        <a href="/elisa/oauth2/authorization/github" class="btn btn-info btn-block"><i class="fa fa-github"></i> Sign in with <b>Github</b></a>
                    </div>
                    <div class="or-separator"><i>or</i></div>
                </c:if>

                <c:if test="${not empty param.error}">
                    <div style="color: red"><c:out value="${SPRING_SECURITY_LAST_EXCEPTION.message}"/></div>
                </c:if>
                <h6 class="text-center">LDAP (NICE) credentials</h6>
                <div class="form-group">
                    <div class="input-group">
                        <span class="input-group-addon"><i class="fa fa-user"></i></span>
                        <input type='text' class="form-control" name='username' placeholder="User name" required="required" value='<c:if test="${not empty param.fail}"><c:out value="${SPRING_SECURITY_LAST_USERNAME}"/></c:if>'/>
                    </div>
                </div>
                <div class="form-group">
                    <div class="input-group">
                        <span class="input-group-addon"><i class="fa fa-lock"></i></span>
                        <input type="password" class="form-control" name="password" placeholder="Password">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    </div>
                </div>
                <div class="form-group">
                    <button type="submit" name="submit" class="btn btn-success btn-block login-btn">Sign in</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<span style="margin:2%;">Electronic Logbook developed by the ATLAS T/DAQ Controls&Configuration group</span>
</body>
</html>
