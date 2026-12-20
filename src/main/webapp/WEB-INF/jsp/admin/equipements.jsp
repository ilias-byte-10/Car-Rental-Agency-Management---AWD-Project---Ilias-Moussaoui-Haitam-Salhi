<c:set var="titre" value="Équipements"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-plug"></i> Équipements en option</h1>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="table-responsive card">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>Libellé</th><th class="text-end">Prix / jour</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="e" items="${equipements}">
                    <tr>
                        <td class="fw-semibold"><c:out value="${e.libelle}"/></td>
                        <td class="text-end">${f:mad(e.prixJournalier)}</td>
                        <td class="text-end text-nowrap">
                            <c:url var="lien" value="/admin/equipements"><c:param name="id" value="${e.id}"/></c:url>
                            <a class="btn btn-sm btn-outline-primary" href="${lien}" title="Modifier"><i class="bi bi-pencil"></i></a>
                            <form class="d-inline" method="post" action="<c:url value='/admin/supprimerEquipement'/>"
                                  data-confirmer="Supprimer l'équipement ${fn:escapeXml(e.libelle)} ?">
                                <ui:csrf/>
                                <input type="hidden" name="id" value="${e.id}">
                                <button class="btn btn-sm btn-outline-danger" type="submit" title="Supprimer"><i class="bi bi-trash"></i></button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div class="col-lg-5">
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/admin/enregistrerEquipement'/>" novalidate>
            <ui:csrf/>
            <h2 class="h5">${empty id ? 'Nouvel équipement' : "Modifier l'équipement"}</h2>
            <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
            <div class="mb-3">
                <label class="form-label" for="libelle">Libellé</label>
                <input class="form-control${not empty fieldErrors.libelle ? ' is-invalid' : ''}" id="libelle" name="libelle"
                       value="${fn:escapeXml(libelle)}" maxlength="60" required>
                <ui:erreur champ="libelle"/>
            </div>
            <div class="mb-3">
                <label class="form-label" for="prixJournalier">Prix journalier (MAD)</label>
                <input class="form-control${not empty fieldErrors.prixJournalier ? ' is-invalid' : ''}" type="number" min="0.01"
                       step="0.01" id="prixJournalier" name="prixJournalier" value="${fn:escapeXml(prixJournalier)}" required>
                <ui:erreur champ="prixJournalier"/>
            </div>
            <div class="d-flex gap-2">
                <button class="btn btn-uir" type="submit"><i class="bi bi-save"></i> Enregistrer</button>
                <c:if test="${not empty id}"><a class="btn btn-outline-secondary" href="<c:url value='/admin/equipements'/>">Annuler</a></c:if>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
