<c:set var="titre" value="Mes factures"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-receipt"></i> Mes factures</h1>

<c:choose>
    <c:when test="${empty factures}">
        <div class="alert alert-info">Aucune facture : elles sont émises au retour du véhicule.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive card">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr><th>N° facture</th><th>Émise le</th><th>Véhicule</th><th class="text-end">Jours</th>
                    <th class="text-end">Retard</th><th class="text-end">Total TTC</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="fa" items="${factures}">
                    <tr>
                        <td class="fw-semibold"><c:out value="${fa.numero}"/></td>
                        <td>${f:date(fa.dateEmission)}</td>
                        <td><c:out value="${fa.location.reservation.vehicule.marque} ${fa.location.reservation.vehicule.modele}"/></td>
                        <td class="text-end">${fa.nbJours}</td>
                        <td class="text-end">
                            <c:choose>
                                <c:when test="${fa.joursRetard > 0}"><span class="texte-retard">${fa.joursRetard} j</span></c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-end fw-semibold">${f:mad(fa.montantTTC)}</td>
                        <td class="text-end">
                            <c:url var="lien" value="/client/facture"><c:param name="id" value="${fa.id}"/></c:url>
                            <a class="btn btn-sm btn-outline-primary" href="${lien}">Voir</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
