<%@ include file="/WEB-INF/jsp/include.jsp" %>
<html>
<body>
<h2 style="color:#C11B17;">ERROR:</h2>
<table>
        <tr>
            <td>Date</td>
            <td>${timestamp}</td>
        </tr>
        <tr>
            <td>Error</td>
            <td>${error}</td>
        </tr>
        <tr>
            <td>Status</td>
            <td>${status}</td>
        </tr>
        <tr>
            <td>Message</td>
            <td>${message}</td>
        </tr>
        <tr>
            <td>Exception</td>
            <td>${exception}</td>
        </tr>
    </table>
</body>
</html>