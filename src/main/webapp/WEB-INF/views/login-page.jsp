<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="resources/css/login-page.css">
<title>Вход — Мои финансы</title>
</head>
<body>
<c:if test="${hasUser == false}">
<div class="alerts"><div class="alert error">Неверный логин или пароль</div></div>
</c:if>
<div class="auth"><div class="card">
<h1>Мои финансы</h1>
<form id="loginForm" action="/auth" method="post"><h2>Вход</h2>
<label>Логин<input name="login" autocomplete="username" required></label>
<label>Пароль<input name="password" type="password" autocomplete="current-password" required></label>
<button type="submit">Войти</button>
<div class="sw">Нет аккаунта? <a href="/register">Зарегистрироваться</a></div></form>
</div></div></body></html>