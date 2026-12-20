<c:set var="titre" value="Maintenance"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="v" value="${vehicule}"/>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-wrench"></i> Maintenance · <c:out value="${v.marque} ${v.modele}"/>
        <span class="fs-6 text-muted">(<c:out value="${v.immatriculation}"/>)</span></h1>
    <ui:statutVehicule statut="${v.statut}"/>
</div>

<div class="row g-4">
    <div class="col-lg-5">
        <c:choose>
            <c:when test="${v.statut == 'EN_MAINTENANCE'}">
                <form class="card card-body shadow-sm" method="post" action="<c:url value='/agent/terminerMaintenance'/>" novalidate>
                    <ui:csrf/>
                    <input type="hidden" name="vehiculeId" value="${v.id}">
                    <h2 class="h5">Terminer la maintenance</h2>
                    <div class="mb-3">
                        <label class="form-label" for="dateFin">Date de fin</label>
                        <input class="form-control${not empty fieldErrors.dateFin ? ' is-invalid' : ''}" type="date" id="dateFin"
                               name="dateFin" value="${fn:escapeXml(dateFin)}" required>
                        <ui:erreur champ="dateFin"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="cout">Coût (MAD, facultatif)</label>
                        <input class="form-control${not empty fieldErrors.cout ? ' is-invalid' : ''}" type="number" min="0" step="0.01"
                               id="cout" name="cout" value="${fn:escapeXml(cout)}">
                        <ui:erreur champ="cout"/>
                    </div>
                    <button class="btn btn-uir" type="submit"><i class="bi bi-check2-circle"></i> Véhicule réparé : le rendre disponible</button>
                </form>
            </c:when>
            <c:when test="${v.statut == 'LOUE'}">
                <div class="alert alert-info">Ce véhicule est loué : enregistrez d'abord son retour.</div>
            </c:when>
            <c:otherwise>
                <form class="card card-body shadow-sm" method="post" action="<c:url value='/agent/demarrerMaintenance'/>" novalidate>
                    <ui:csrf/>
                    <input type="hidden" name="vehiculeId" value="${v.id}">
                    <h2 class="h5">Mettre en maintenance</h2>
                    <div class="mb-3">
                        <label class="form-label" for="type">Type</label>
                        <input class="form-control${not empty fieldErrors.type ? ' is-invalid' : ''}" id="type" name="type"
                               value="${fn:escapeXml(type)}" list="typesMaintenance" maxlength="40" required>
                        <datalist id="typesMaintenance">
                            <option value="Révision"><option value="Vidange"><option value="Pneumatiques">
                            <option value="Freinage"><option value="Carrosserie"><option value="Contrôle technique">
                        </datalist>
                        <ui:erreur champ="type"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="dateDebut">Date de début</label>
                        <input class="form-control${not empty fieldErrors.dateDebut ? ' is-invalid' : ''}" type="date" id="dateDebut"
                               name="dateDebut" value="${fn:escapeXml(dateDebut)}" required>
                        <ui:erreur champ="dateDebut"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="description">Description (facultatif)</label>
                        <textarea class="form-control${not empty fieldErrors.description ? ' is-invalid' : ''}" id="description"
                                  name="description" rows="3" maxlength="500"><c:out value="${description}"/></textarea>
                        <ui:erreur champ="description"/>
                    </div>
                    <p class="small text-muted">Le véhicule passera « En maintenance » : il ne sera plus réservable.</p>
                    <button class="btn btn-warning" type="submit"><i class="bi bi-wrench"></i> Mettre en maintenance</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="col-lg-7">
        <h2 class="h5">Historique</h2>
        <div class="table-responsive card">
            <table class="table table-sm align-middle mb-0">
                <thead class="table-light">
                <tr><th>Type</th><th>Début</th><th>Fin</th><th class="text-end">Km</th><th class="text-end">Coût</th></tr>
                </thead>
                <tbody>
                <c:forEach var="m" items="${maintenances}">
                    <tr>
                        <td><c:out value="${m.type}"/>
                            <c:if test="${not empty m.description}"><div class="small text-muted"><c:out value="${m.description}"/></div></c:if></td>
                        <td>${f:date(m.dateDebut)}</td>
                        <td><c:choose>
                            <c:when test="${m.enCours}"><span class="badge-statut statut-EN_MAINTENANCE">EN COURS</span></c:when>
                            <c:otherwise>${f:date(m.dateFin)}</c:otherwise>
                        </c:choose></td>
                        <td class="text-end">${f:entier(m.kilometrage)}</td>
                        <td class="text-end">${f:mad(m.cout)}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty maintenances}"><tr><td colspan="5" class="text-muted">Aucune maintenance.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
