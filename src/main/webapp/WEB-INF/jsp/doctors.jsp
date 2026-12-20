<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>Врачи</title>
</head>
<body>

<h1>Врачи</h1>

<p>
    <a href="${pageContext.request.contextPath}/">На главную</a>
    |
    <a href="${pageContext.request.contextPath}/rooms">Палаты</a>
    |
    <a href="${pageContext.request.contextPath}/patients">Пациенты</a>
</p>

<h2>Добавить врача</h2>

<form method="post" action="${pageContext.request.contextPath}/doctors">
    <input type="hidden" name="action" value="add">

    <input type="text" name="fullName" placeholder="ФИО" required>
    <input type="text" name="specialty" placeholder="Специальность">

    <button type="submit">Добавить</button>
</form>

<h2>Список врачей</h2>

<table border="1" cellpadding="5">
    <tr>
        <th>ID</th>
        <th>Редактирование</th>
        <th>Удаление</th>
    </tr>

    <c:forEach var="doctor" items="${doctors}">
        <tr>
            <td>${doctor.id}</td>

            <td>
                <form method="post" action="${pageContext.request.contextPath}/doctors">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="id" value="${doctor.id}">

                    <input type="text" name="fullName"
                           value='<c:out value="${doctor.fullName}"/>'
                           required>

                    <input type="text" name="specialty"
                           value='<c:out value="${doctor.specialty}"/>'>

                    <button type="submit">Сохранить</button>
                </form>
            </td>

            <td>
                <form method="post" action="${pageContext.request.contextPath}/doctors">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${doctor.id}">

                    <button type="submit"
                            onclick="return confirm('Удалить врача?')">
                        Удалить
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>