<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>全部订单</title>
</head>
<body>
<p>欢迎用户：${sessionScope.user.username}</p>
<h3>所有订单信息</h3>
<table border="1" cellpadding="5">
    <tr>
        <th>订单ID</th>
        <th>下单用户</th>
        <th>下单时间</th>
        <th>商品明细</th>
        <th>总金额</th>
    </tr>
    <c:forEach items="${orderList}" var="vo">
        <tr>
            <td>${vo.orderId}</td>
            <td>${vo.username}</td>
            <td>${vo.createTime}</td>
            <td>${vo.goodsDetail}</td>
            <td>${vo.totalPrice}</td>
        </tr>
    </c:forEach>
</table>
<br>
<a href="${pageContext.request.contextPath}/goods/findAll">继续购买商品</a>
</body>
</html>
