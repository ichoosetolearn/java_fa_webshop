<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>Заказ ${order.id}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/header.jsp"/>
    <div class="container">
        <h1>Заказ ${order.id}</h1>
        <c:if test="${not empty orderItems}">
            <td>
                <c:if test="${order.status eq 'PENDING'}">
                    <form action="${pageContext.request.contextPath}/order/remove" method="get">
                        <input type="hidden" name="id" value="${order.id}">
                        <button type="submit">Удалить</button>
                    </form>
                </c:if>
            </td>
            <table>
                <tr>
                    <th>Товар</th>
                    <th>Цена</th>
                    <th>Количество</th>
                    <th>Сумма</th>
                </tr>
                <c:forEach var="item" items="${orderItems}">
                    <tr>
                        <td>${item.product.name}</td>
                        <td>${item.price} руб.</td>
                        <td>${item.quantity}</td>
                        <td>${item.price * item.quantity} руб.</td>
                    </tr>
                </c:forEach>
            </table>
            <p><strong>Общая сумма: ${total} руб.</strong></p>
        </c:if>
    </div>
    <jsp:include page="/WEB-INF/views/footer.jsp"/>
</body>
</html>
