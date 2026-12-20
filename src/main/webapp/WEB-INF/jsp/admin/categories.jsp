<c:set var="titre" value="Catégories"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-tags"></i> Catégories de véhicules</h1>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="table-responsive card">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light"><tr><th>Libellé</th><th>Description</th><th class="text-end">Véhicules</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="cat" items="${categories}">
                    <tr>
                        <td class="fw-semibold"><c:out value="${cat.libelle}"/></td>
                        <td class="small"><c:out value="${cat.description}"/></td>
                        <td class="text-end">${fn:length(cat.vehicules)}</td>
                        <td class="text-end text-nowrap">
                            <c:url var="lien" value="/admin/categories"><c:param name="id" value="${cat.id}"/></c:url>
                            <a class="btn btn-sm btn-outline-primary" href="${lien}" title="Modifier"><i class="bi bi-pencil"></i></a>
                            <form class="d-inline" method="post" action="<c:url value='/admin/supprimerCategorie'/>"
                                  data-confirmer="Supprimer la catégorie ${fn:escapeXml(cat.libelle)} ?">
                                <ui:csrf/>
                                <input type="hidden" name="id" value="${cat.id}">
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
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/admin/enregistrerCategorie'/>" novalidate>
            <ui:csrf/>
            <h2 class="h5">${empty id ? 'Nouvelle catégorie' : 'Modifier la catégorie'}</h2>
            <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
            <div class="mb-3">
                <label class="form-label" for="libelle">Libellé</label>
                <input class="form-control${not empty fieldErrors.libelle ? ' is-invalid' : ''}" id="libelle" name="libelle"
                       value="${fn:escapeXml(libelle)}" maxlength="60" required>
                <ui:erreur champ="libelle"/>
            </div>
            <div class="mb-3">
                <label class="form-label" for="description">Description</label>
                <textarea class="form-control${not empty fieldErrors.description ? ' is-invalid' : ''}" id="description"
                          name="description" rows="3" maxlength="255"><c:out value="${description}"/></textarea>
                <ui:erreur champ="description"/>
            </div>
            <div class="d-flex gap-2">
                <button class="btn btn-uir" type="submit"><i class="bi bi-save"></i> Enregistrer</button>
                <c:if test="${not empty id}"><a class="btn btn-outline-secondary" href="<c:url value='/admin/categories'/>">Annuler</a></c:if>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
