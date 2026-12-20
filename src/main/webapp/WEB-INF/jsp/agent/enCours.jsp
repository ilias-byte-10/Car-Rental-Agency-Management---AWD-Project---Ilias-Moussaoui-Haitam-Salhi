<c:set var="titre" value="Locations en cours"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-car-front"></i> Locations en cours</h1>
    <span class="badge-statut badge-retard"><i class="bi bi-exclamation-octagon-fill"></i> ${nbEnRetard} en retard</span>
</div>

<c:choose>
    <c:when test="${empty locationsEnCours}">
        <div class="alert alert-info">Aucune location en cours.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive card">
            <table class="table align-middle mb-0">
                <thead class="table-light">
                <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour prévu</th><th>Statut</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="l" items="${locationsEnCours}">
                    <tr class="${l.enRetard ? 'ligne-retard' : ''}">
                        <td>${l.id}</td>
                        <td><c:out value="${l.reservation.client.nomComplet}"/>
                            <div class="small text-muted"><c:out value="${l.reservation.client.telephone}"/></div></td>
                        <td><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/>
                            <div class="small text-muted"><c:out value="${l.reservation.vehicule.immatriculation}"/></div></td>
                        <td>${f:date(l.dateDepart)}</td>
                        <td>${f:date(l.dateRetourPrevue)}</td>
                        <td><ui:statutLocation location="${l}"/></td>
                        <td class="text-end">
                            <c:url var="lien" value="/agent/retour"><c:param name="locationId" value="${l.id}"/></c:url>
                            <a class="btn btn-sm btn-uir" href="${lien}">Enregistrer le retour</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
