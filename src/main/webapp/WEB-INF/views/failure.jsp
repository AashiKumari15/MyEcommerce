<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <title>Request failed | MyEcommerce</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <style>
        body { font: 1rem/1.6 system-ui; margin: 10vh auto; max-width: 34rem; padding: 1rem; color: #20304a }
        a { color: #174c9c; margin-right: 1rem }
    </style>
</head>
<body>
    <h1>Request failed</h1>
    <p role="alert"><c:out value="${message}"/></p>
    <p>Use your browser's Back button to return to the previous page.</p>
    <a href="<c:url value='/customer/list'/>">Customers</a>
    <a href="<c:url value='/product/list'/>">Products</a>
</body>
</html>
