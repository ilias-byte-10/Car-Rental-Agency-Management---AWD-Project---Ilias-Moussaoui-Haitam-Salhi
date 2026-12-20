<%@ tag body-content="empty" pageEncoding="UTF-8" description="Statut d'une réservation : couleur ET texte" %>
<%@ attribute name="statut" required="true" type="ma.uir.awd.model.StatutReservation" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<span class="badge-statut reservation-${statut}"><c:out value="${statut.libelle}"/></span>
