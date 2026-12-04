<%--
  Created by IntelliJ IDEA.
  User: xuehua
  Date: 2026/11/20
  Time: 11:15
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>商品列表</title>
</head>
<body>
<p>欢迎用户：${sessionScope.user.username}</p>
<form action="${pageContext.request.contextPath}/order/buy" method="post">
    <table border="1" cellpadding="5">
        <tr>
            <th>ID</th>
            <th>商品名称</th>
            <th>单价</th>
            <th>库存</th>
            <th>购买数量</th>
        </tr>
        <c:forEach items="${goodsList}" var="g">
            <tr>
                <td>${g.id}</td>
                <td>${g.name}</td>
                <td>${g.price}</td>
                <td>${g.count}</td>
                <td>
                    <input type="number" name="nums[${g.id}]" min="0" value="0" style="width:60px">
                </td>
            </tr>
        </c:forEach>
    </table>
    <br>
    <input type="submit" value="购买">
</form>
</body>
</html>
