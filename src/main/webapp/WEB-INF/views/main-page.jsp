<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="resources/css/main-page.css">
<title>Мои финансы</title>
</head>
<body>

<div class="alerts">
<c:if test="${not empty addOperationFail}">
<div class="alert error"><span>${addOperationFail}</span><input type="checkbox" class="close" aria-label="Скрыть уведомление" title="Скрыть"></div>
</c:if>

<c:if test ="${not empty budgetExceeded}">
<div class="alert warn">${budgetExceeded}</span><input type="checkbox" class="close" aria-label="Скрыть уведомление" title="Скрыть"></div>
</c:if>
</div>

<header class="top"><h1>Мои финансы</h1>
<div>


<form action="/exit" style="display:flex; align-items:center" method="post">
  <c:if test="${not empty userName}">
  <span>Пользователь:
   <b>
   ${userName}
  </b>
  </span>
  </c:if>
<button class="btn ghost" type="submit">Выйти</button>
</form>



</div>
</header>

<main>


<section class="card stats">
<div class="stat"><small>Доходы</small><b>${amountIncome}</b></div>
<div class="stat exp"><small>Расходы</small><b>${amountExpend}</b></div>
<div class="stat"><small>Баланс</small><b>${balance}</b></div></section>

<div class="grid">
<section class="card"><h2>Категории доходов</h2>
<table>

<tr><th>Категория</th><th>Доходы</th></tr>
<c:choose>
<c:when test="${not empty incomes}">
<c:forEach items="${incomes}" var="income">
<tr><td>${income.nameCategory}</td><td class="in">${income.amount}</td></tr>
</c:forEach>
</c:when>
<c:otherwise>
 <tr class="empty-row"><td colspan="2">Категорий доходов пока нет</td></tr>
</c:otherwise>
</c:choose>

</table></section>

<section class="card"><h2>Категории расходов</h2>
<table>

<tr><th>Категория</th><th>Расходы</th><th>Бюджет</th><th>Остаток лимита</th></tr>

<c:choose>
<c:when test="${not empty expends}">
<c:forEach items="${expends}" var="expend">
<tr><td>${expend.nameCategory}</td><td class="out">${expend.amount}</td><td>${expend.budgetCategory}</td>
<td class="${expend.limit < 0 ? 'out' : ''}">${expend.limit}</td></tr>
</c:forEach>
</c:when>
<c:otherwise>
<tr class="empty-row"><td colspan="4">Категорий расходов пока нет</td></tr>
</c:otherwise>
</c:choose>

</table></section></div>


<div class="grid">
<section class="card"><h2>Новая операция</h2><form action="/add-operation" method="post">
<div class="radios" role="radiogroup" aria-label="Тип операции">
<label><input type="radio" name="type" id="t-expense" value="расход" checked>Расход</label>
<label><input type="radio" name="type" id="t-income" value="доход">Доход</label></div>
<label>Категория (выберите или введите новую)<input name="category" list="cats" maxlength="30" required>
<datalist id="cats"><option value="Зарплата"><option value="Подработка"><option value="Жильё"><option value="Еда"><option value="Транспорт"><option value="Развлечения"></datalist></label>
<label>Сумма<input name="amount" inputmode="decimal" placeholder="0.00" required></label>
<label class="budget">Бюджет на категорию (лимит расходов)<input name="budget" inputmode="decimal" placeholder="0.00"></label>
<button type="submit">Добавить</button></form></section>

</div>

<section class="card"><h2>Операции</h2>
<table><tr><th>Дата</th><th>Тип</th><th>Категория</th><th>Сумма</th></tr>
<c:choose>
<c:when test="${not empty operations}">
<c:forEach items="${operations}" var="operation">
<tr><td>${operation.time}</td><td>${operation.type}</td><td>${operation.category}</td>
<td class="${operation.type eq 'Расход'? 'out' : 'in' }"> ${operation.amount > 0 ? "+" : ""}${operation.amount}</td></tr>
</c:forEach>
</c:when>
<c:otherwise>
   <tr class="empty-row"><td colspan="4">Операций пока нет</td></tr>
</c:otherwise>
</c:choose>
</table></section>
</main></body></html>

