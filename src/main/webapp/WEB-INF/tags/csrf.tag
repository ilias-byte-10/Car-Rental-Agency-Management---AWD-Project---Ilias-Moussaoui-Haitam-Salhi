<%@ tag body-content="empty" pageEncoding="UTF-8" description="Jeton anti-CSRF à placer dans chaque formulaire POST" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>">
