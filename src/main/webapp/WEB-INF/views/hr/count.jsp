<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
	<head>
		<meta charset="UTF-8">
		<title>사원의 수</title>
	</head>
	<body>
		<%
			out.println("Hello World");
			out.println("<br>");
			out.println(request.getAttribute("count"));
		%>
		<h2>사원의 수: ${count}</h2>
	</body>
</html>