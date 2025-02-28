<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Error</title>
</head>
<body>
<h2>An Error Occurred</h2>
<p style="color:red;">${errorMessage}</p>
<a href="${pageContext.request.contextPath}/display">Go back to ELisA home page</a>
</body>
</html>
