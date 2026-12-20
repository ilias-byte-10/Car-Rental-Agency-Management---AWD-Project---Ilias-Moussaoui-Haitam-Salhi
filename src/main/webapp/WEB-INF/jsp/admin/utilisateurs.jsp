<c:set var="titre" value="Utilisateurs"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-people"></i> Comptes utilisateurs</h1>
    <div class="d-flex gap-2">
        <c:forEach var="r" items="${roles}">
            <c:url var="lienNouveau" value="/admin/utilisateur"><c:param name="role" value="${r}"/></c:url>
            <a class="btn btn-sm btn-anis" href="${lienNouveau}"><i class="bi bi-plus-lg"></i> <c:out value="${r.libelle}"/></a>
        </c:forEach>
    </div>
</div>

<div class="table-responsive card">
    <table class="table table-hover align-middle mb-0" data-filtrable>
        <thead class="table-light">
        <tr><th>Nom</th><th>E-mail</th><th>Rôle</th><th>Créé le</th><th>État</th><th class="text-end">Actions</th></tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${utilisateurs}">
            <tr class="${u.actif ? '' : 'text-muted'}">
                <td class="fw-semibold"><c:out value="${u.nomComplet}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td><span class="badge bg-light text-dark border"><c:out value="${u.role.libelle}"/></span></td>
                <td>${f:dateHeure(u.creeLe)}</td>
                <td><c:choose>
                    <c:when test="${u.actif}"><span class="text-success"><i class="bi bi-check-circle"></i> Actif</span></c:when>
                    <c:otherwise><i class="bi bi-slash-circle"></i> Désactivé</c:otherwise>
                </c:choose></td>
                <td class="text-end text-nowrap">
                    <c:url var="lien" value="/admin/utilisateur"><c:param name="id" value="${u.id}"/></c:url>
                    <a class="btn btn-sm btn-outline-primary" href="${lien}" title="Modifier"><i class="bi bi-pencil"></i></a>
                    <form class="d-inline" method="post" action="<c:url value='/admin/activerUtilisateur'/>">
                        <ui:csrf/>
                        <input type="hidden" name="id" value="${u.id}">
                        <input type="hidden" name="actif" value="${not u.actif}">
                        <button class="btn btn-sm btn-outline-secondary" type="submit">${u.actif ? 'Désactiver' : 'Activer'}</button>
                    </form>
                    <form class="d-inline" method="post" action="<c:url value='/admin/supprimerUtilisateur'/>"
                          data-confirmer="Supprimer le compte ${fn:escapeXml(u.email)} ?">
                        <ui:csrf/>
                        <input type="hidden" name="id" value="${u.id}">
                        <button class="btn btn-sm btn-outline-danger" type="submit" title="Supprimer"><i class="bi bi-trash"></i></button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
