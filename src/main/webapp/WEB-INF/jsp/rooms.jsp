<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>Палаты</title>
</head>
<body>

<h1>Палаты</h1>

<p>
    <a href="${pageContext.request.contextPath}/">На главную</a>
    |
    <a href="${pageContext.request.contextPath}/doctors">Врачи</a>
    |
    <a href="${pageContext.request.contextPath}/patients">Пациенты</a>
</p>

<h2>Добавить палату</h2>

<form method="post" action="${pageContext.request.contextPath}/rooms">
    <input type="hidden" name="action" value="add">

    <input type="text" name="roomNumber" placeholder="Номер палаты" required>
    <input type="text" name="floor" placeholder="Этаж">
    <input type="text" name="capacity" placeholder="Вместимость">

    <button type="submit">Добавить</button>
</form>

<h2>Список палат</h2>

<table border="1" cellpadding="5">
    <tr>
        <th>ID</th>
        <th>Редактирование</th>
        <th>Удаление</th>
    </tr>

    <c:forEach var="room" items="${rooms}">
        <tr>
            <td>${room.id}</td>

            <td>
                <form method="post" action="${pageContext.request.contextPath}/rooms">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="id" value="${room.id}">

                    <input type="text" name="roomNumber"
                           value='<c:out value="${room.roomNumber}"/>'
                           required>

                    <input type="text" name="floor"
                           value='<c:out value="${room.floor}"/>'>

                    <input type="text" name="capacity"
                           value='<c:out value="${room.capacity}"/>'>

                    <button type="submit">Сохранить</button>
                </form>
            </td>

            <td>
                <form method="post" action="${pageContext.request.contextPath}/rooms">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${room.id}">

                    <button type="submit"
                            onclick="return confirm('Удалить палату?')">
                        Удалить
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>