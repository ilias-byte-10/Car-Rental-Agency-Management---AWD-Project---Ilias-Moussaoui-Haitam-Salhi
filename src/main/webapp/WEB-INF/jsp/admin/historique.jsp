<c:set var="titre" value="Historique des locations"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<c:set var="liste" value="${historique}"/>
<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-clock-history"></i> Historique des locations <span class="fs-6 text-muted">(${fn:length(liste)})</span></h1>
    <input class="form-control w-auto" type="search" placeholder="Filtrer (client, véhicule…)" data-filtre="#tableHistorique"
           aria-label="Filtrer l'historique">
</div>

<div class="table-responsive card">
    <table class="table table-sm table-hover align-middle mb-0" id="tableHistorique">
        <thead class="table-light">
        <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Agent</th><th>Départ</th><th>Retour prévu</th><th>Retour réel</th>
            <th>Statut</th><th class="text-end">Facture TTC</th></tr>
        </thead>
        <tbody>
        <c:forEach var="l" items="${liste}">
            <tr class="${l.enRetard ? 'ligne-retard' : ''}">
                <td>${l.id}</td>
                <td><c:out value="${l.reservation.client.nomComplet}"/></td>
                <td><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/></td>
                <td><c:out value="${l.agent.nomComplet}"/></td>
                <td>${f:date(l.dateDepart)}</td>
                <td>${f:date(l.dateRetourPrevue)}</td>
                <td>${f:date(l.dateRetourReelle)}</td>
                <td><ui:statutLocation location="${l}"/></td>
                <td class="text-end">
                    <c:if test="${not empty l.facture}">
                        <c:url var="lien" value="/admin/facture"><c:param name="id" value="${l.facture.id}"/></c:url>
                        <a href="${lien}">${f:mad(l.facture.montantTTC)}</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
