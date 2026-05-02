<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<html>
<head>
    <title>История заказов</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/header.jsp"/>
    <div class="container">
        <h1>История заказов</h1>
        <c:if test="${not empty orders}">
            <table>
                <tr>
                    <th>Номер заказа</th>
                    <th>Дата</th>
                    <th>Статус</th>
                    <th>Сумма</th>
                    <th>Действия</th>
                </tr>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td><a href="${pageContext.request.contextPath}/order/details?id=${order.id}">#${order.id}</a></td>
                        <td><fmt:formatDate value="${order.orderDate}" pattern="dd.MM.yyyy HH:mm"/></td>
                        <td>${order.status}</td>
                        <td>${order.total} руб.</td>
                        <td>
                            <c:if test="${order.status eq 'PENDING'}">
                                <form action="${pageContext.request.contextPath}/order/remove" method="get">
                                    <input type="hidden" name="id" value="${order.id}">
                                    <button type="submit">Удалить</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
        <c:if test="${empty orders}">
            <p>Нет заказов</p>
        </c:if>
    </div>
    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
