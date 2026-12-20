<c:set var="titre" value="Flotte"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-truck-front"></i> Flotte</h1>
    <a class="btn btn-anis" href="<c:url value='/agent/vehicule'/>"><i class="bi bi-plus-lg"></i> Ajouter un véhicule</a>
</div>

<div class="d-flex flex-wrap gap-3 mb-3">
    <c:forEach var="e" items="${compteurs}">
        <div class="kpi-mini"><ui:statutVehicule statut="${e.key}"/> <strong class="ms-1">${e.value}</strong></div>
    </c:forEach>
</div>

<div class="table-responsive card">
    <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
        <tr><th>Véhicule</th><th>Immatriculation</th><th>Catégorie</th><th>Carburant</th><th class="text-end">Km</th>
            <th class="text-end">Tarif / jour</th><th>Statut</th><th class="text-end">Actions</th></tr>
        </thead>
        <tbody>
        <c:forEach var="v" items="${vehicules}">
            <tr>
                <td class="fw-semibold text-nowrap"><ui:photo vehicule="${v}" taille="mini"/><c:out value="${v.marque} ${v.modele}"/></td>
                <td><c:out value="${v.immatriculation}"/></td>
                <td><c:out value="${v.categorie.libelle}"/></td>
                <td><c:out value="${v.carburant.libelle}"/> · <c:out value="${v.boite.libelle}"/></td>
                <td class="text-end">${f:entier(v.kilometrage)}</td>
                <td class="text-end">${f:mad(v.tarifJournalier)}</td>
                <td><ui:statutVehicule statut="${v.statut}"/></td>
                <td class="text-end text-nowrap">
                    <c:url var="lienModifier" value="/agent/vehicule"><c:param name="id" value="${v.id}"/></c:url>
                    <c:url var="lienMaintenance" value="/agent/maintenance"><c:param name="vehiculeId" value="${v.id}"/></c:url>
                    <a class="btn btn-sm btn-outline-primary" href="${lienModifier}" title="Modifier"><i class="bi bi-pencil"></i></a>
                    <a class="btn btn-sm btn-outline-warning" href="${lienMaintenance}" title="Maintenance"><i class="bi bi-wrench"></i></a>
                    <form class="d-inline" method="post" action="<c:url value='/agent/supprimerVehicule'/>"
                          data-confirmer="Supprimer ${fn:escapeXml(v.marque)} ${fn:escapeXml(v.modele)} ?">
                        <ui:csrf/>
                        <input type="hidden" name="id" value="${v.id}">
                        <button class="btn btn-sm btn-outline-danger" type="submit" title="Supprimer"><i class="bi bi-trash"></i></button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
