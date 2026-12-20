<c:set var="titre" value="Mes locations"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-journal-text"></i> Les locations que j'ai traitées</h1>

<c:set var="liste" value="${mesLocations}"/>
<c:choose>
    <c:when test="${empty liste}">
        <div class="alert alert-info">Vous n'avez encore démarré aucune location.</div>
    </c:when>
    <c:otherwise>
        <p class="text-muted">${fn:length(liste)} location(s).</p>
        <div class="table-responsive card">
            <table class="table table-sm align-middle mb-0">
                <thead class="table-light">
                <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour prévu</th><th>Retour réel</th>
                    <th>Statut</th><th class="text-end">Facture</th></tr>
                </thead>
                <tbody>
                <c:forEach var="l" items="${liste}">
                    <tr class="${l.enRetard ? 'ligne-retard' : ''}">
                        <td>${l.id}</td>
                        <td><c:out value="${l.reservation.client.nomComplet}"/></td>
                        <td><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/></td>
                        <td>${f:date(l.dateDepart)}</td>
                        <td>${f:date(l.dateRetourPrevue)}</td>
                        <td>${f:date(l.dateRetourReelle)}</td>
                        <td><ui:statutLocation location="${l}"/></td>
                        <td class="text-end">
                            <c:if test="${not empty l.facture}">
                                <c:url var="lien" value="/agent/facture"><c:param name="id" value="${l.facture.id}"/></c:url>
                                <a href="${lien}">${f:mad(l.facture.montantTTC)}</a>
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
