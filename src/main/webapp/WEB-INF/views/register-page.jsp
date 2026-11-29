<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="resources/css/register-page.css">
<title>Регистрация — Мои финансы</title>
</head>
<body>
<div class="alerts">
<c:if test="${passwordsCorrect == false}">
<div class="alert error">Пароли не совпадают</div>
</c:if>
<c:if test="${hasUser == true}">
<div class="alert error">Пользователь зарегистрирован, выполните вход</div>
</c:if>
</div>
<div class="auth"><div class="card">
<h1>Мои финансы</h1>
<form id="regForm" action="/add-user" method="post"><h2>Регистрация</h2>
<label>Логин (3–20 символов: латиница, цифры)<input name="login" pattern="[A-Za-z0-9_]{3,20}" autocomplete="username" required></label>
<label>Пароль (не менее 6 символов)<input name="password" type="password" minlength="6" autocomplete="new-password" required></label>
<label>Повтор пароля<input name="passwordRepeat" type="password" minlength="6" autocomplete="new-password" required></label>
<button type="submit">Создать аккаунт</button>
<div class="sw">Уже есть аккаунт? <a href="/login">Войти</a></div></form>
</div></div></body></html>
