<%@ tag body-content="empty" pageEncoding="UTF-8" description="Erreurs de validation serveur d'un champ" %>
<%@ attribute name="champ" required="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:forEach var="message" items="${fieldErrors[champ]}">
    <div class="invalid-feedback d-block"><c:out value="${message}"/></div>
</c:forEach>
