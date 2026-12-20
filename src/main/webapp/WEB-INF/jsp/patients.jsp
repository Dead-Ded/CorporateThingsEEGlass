<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>Пациенты</title>
</head>
<body>

<h1>Пациенты</h1>

<p>
    <a href="${pageContext.request.contextPath}/">На главную</a>
    |
    <a href="${pageContext.request.contextPath}/doctors">Врачи</a>
    |
    <a href="${pageContext.request.contextPath}/rooms">Палаты</a>
</p>

<h2>Добавить пациента</h2>

<form method="post" action="${pageContext.request.contextPath}/patients">
    <input type="hidden" name="action" value="add">

    <input type="text" name="fullName" placeholder="ФИО" required>
    <input type="date" name="birthDate">

    <select name="doctorId">
        <option value="">Без врача</option>

        <c:forEach var="doctor" items="${doctors}">
            <option value="${doctor.id}">
                <c:out value="${doctor.fullName}"/>
            </option>
        </c:forEach>
    </select>

    <select name="roomId">
        <option value="">Без палаты</option>

        <c:forEach var="room" items="${rooms}">
            <option value="${room.id}">
                Палата <c:out value="${room.roomNumber}"/>
            </option>
        </c:forEach>
    </select>

    <button type="submit">Добавить</button>
</form>

<h2>Список пациентов</h2>

<table border="1" cellpadding="5">
    <tr>
        <th>ID</th>
        <th>ФИО</th>
        <th>Дата рождения</th>
        <th>Врач</th>
        <th>Палата</th>
        <th>Удаление</th>
    </tr>

    <c:forEach var="patient" items="${patients}">
        <tr>
            <td>${patient.id}</td>
            <td><c:out value="${patient.fullName}"/></td>
            <td><c:out value="${patient.birthDate}"/></td>

            <td>
                <c:out value="${patient.doctor.fullName}"/>
            </td>

            <td>
                <c:out value="${patient.room.roomNumber}"/>
            </td>

            <td>
                <form method="post" action="${pageContext.request.contextPath}/patients">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${patient.id}">

                    <button type="submit"
                            onclick="return confirm('Удалить пациента?')">
                        Удалить
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>