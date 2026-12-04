<%--
  Created by IntelliJ IDEA.
  User: xuehua
  Date: 2026/11/20
  Time: 11:09
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>用户登录</title>
    <script type="text/javascript">
        function checkForm() {
            let username = document.getElementById("username").value.trim();
            let password = document.getElementById("password").value.trim();

            if (username === "") {
                alert("用户名不能为空");
                return false;
            }
            if (password === "") {
                alert("密码不能为空");
                return false;
            }
            return true;
        }
    </script>
</head>
<body>
<form method="post" action="${pageContext.request.contextPath }/user/login" onsubmit="return checkForm()">
    <p>用户名：<input type="text" id="username" name="username"></p>
    <p>密码：<input type="password" id="password" name="password"></p>
    <p><input type="submit" value="登录"><input type="reset" value="重置"></p>
</form>
</body>
</html>

