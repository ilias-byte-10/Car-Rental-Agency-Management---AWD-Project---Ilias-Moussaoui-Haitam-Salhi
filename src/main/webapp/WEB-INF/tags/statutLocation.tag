<%@ tag body-content="empty" pageEncoding="UTF-8" description="Statut d'une location ; « En retard » est calculé (EN_COURS et aujourd'hui > retour prévu)" %>
<%@ attribute name="location" required="true" type="ma.uir.awd.model.Location" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
    <c:when test="${location.enRetard}">
        <span class="badge-statut badge-retard"><i class="bi bi-exclamation-octagon-fill"></i> EN RETARD · retard de ${location.joursRetard} j</span>
    </c:when>
    <c:when test="${location.statut == 'EN_COURS'}">
        <span class="badge-statut statut-LOUE">En cours</span>
    </c:when>
    <c:when test="${location.termineeEnRetard}">
        <span class="badge-statut location-TERMINEE">Terminée</span>
        <span class="small texte-retard">rendue avec ${location.facture.joursRetard} j de retard</span>
    </c:when>
    <c:otherwise>
        <span class="badge-statut location-TERMINEE">Terminée</span>
    </c:otherwise>
</c:choose>
