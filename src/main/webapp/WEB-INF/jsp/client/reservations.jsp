<c:set var="titre" value="Mes réservations"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-calendar3"></i> Mes réservations</h1>
    <a class="btn btn-anis" href="<c:url value='/recherche'/>"><i class="bi bi-plus-lg"></i> Nouvelle réservation</a>
</div>

<c:choose>
    <c:when test="${empty reservations}">
        <div class="alert alert-info">Vous n'avez pas encore de réservation.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive card">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr><th>N°</th><th>Véhicule</th><th>Période</th><th>Jours</th><th>Équipements</th><th>Statut</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${reservations}">
                    <tr>
                        <td>${r.id}</td>
                        <td><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/>
                            <div class="small text-muted"><c:out value="${r.vehicule.categorie.libelle}"/></div></td>
                        <td>${f:date(r.dateDebut)} → ${f:date(r.dateFin)}</td>
                        <td>${r.nbJours}</td>
                        <td class="small">
                            <c:forEach var="e" items="${r.equipements}" varStatus="s">
                                <c:out value="${e.libelle}"/>${s.last ? '' : ', '}
                            </c:forEach>
                            <c:if test="${empty r.equipements}"><span class="text-muted">—</span></c:if>
                        </td>
                        <td><ui:statutReservation statut="${r.statut}"/></td>
                        <td class="text-end">
                            <c:if test="${r.statut == 'CONFIRMEE'}">
                                <form method="post" action="<c:url value='/client/annuler'/>" data-confirmer="Annuler la réservation n° ${r.id} ?">
                                    <ui:csrf/>
                                    <input type="hidden" name="reservationId" value="${r.id}">
                                    <button class="btn btn-sm btn-outline-danger" type="submit">Annuler</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
