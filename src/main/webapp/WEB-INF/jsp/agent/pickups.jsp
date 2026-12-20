<c:set var="titre" value="Pick-up"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-key"></i> Pick-up : réservations à convertir</h1>
    <a class="btn btn-outline-danger" href="<c:url value='/agent/enCours'/>">
        <i class="bi bi-exclamation-octagon"></i> Locations en retard : ${nbEnRetard}
    </a>
</div>

<h2 class="h5 mt-4">À démarrer aujourd'hui <span class="badge bg-secondary">${fn:length(pickupsDuJour)}</span></h2>
<c:choose>
    <c:when test="${empty pickupsDuJour}">
        <div class="alert alert-light border">Aucun départ prévu aujourd'hui.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive card mb-4">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Statut véhicule</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${pickupsDuJour}">
                    <tr>
                        <td>${r.id}</td>
                        <td><c:out value="${r.client.nomComplet}"/></td>
                        <td><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/>
                            <div class="small text-muted"><c:out value="${r.vehicule.immatriculation}"/></div></td>
                        <td>${f:date(r.dateDebut)} → ${f:date(r.dateFin)}
                            <c:if test="${r.dateDebut lt aujourdhui}"><div class="small texte-retard">départ prévu dépassé</div></c:if></td>
                        <td><ui:statutVehicule statut="${r.vehicule.statut}"/></td>
                        <td class="text-end">
                            <c:url var="lien" value="/agent/pickup"><c:param name="reservationId" value="${r.id}"/></c:url>
                            <a class="btn btn-sm btn-uir" href="${lien}">Démarrer</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<h2 class="h5">Prochains départs <span class="badge bg-secondary">${fn:length(pickupsAVenir)}</span></h2>
<div class="table-responsive card">
    <table class="table table-sm align-middle mb-0">
        <thead class="table-light">
        <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour</th></tr>
        </thead>
        <tbody>
        <c:forEach var="r" items="${pickupsAVenir}">
            <tr>
                <td>${r.id}</td>
                <td><c:out value="${r.client.nomComplet}"/></td>
                <td><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/></td>
                <td>${f:date(r.dateDebut)}</td>
                <td>${f:date(r.dateFin)}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty pickupsAVenir}">
            <tr><td colspan="5" class="text-muted">Aucun départ à venir.</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
