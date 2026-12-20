<c:set var="titre" value="Rechercher un véhicule"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-search"></i> Véhicules disponibles</h1>

<form class="card card-body mb-4 shadow-sm" method="get" action="<c:url value='/recherche'/>" novalidate>
    <div class="row g-3">
        <div class="col-md-3">
            <label class="form-label" for="dateDebut">Départ</label>
            <input class="form-control${not empty fieldErrors.dateDebut ? ' is-invalid' : ''}" type="date" id="dateDebut"
                   name="dateDebut" value="${fn:escapeXml(dateDebut)}" required>
            <ui:erreur champ="dateDebut"/>
        </div>
        <div class="col-md-3">
            <label class="form-label" for="dateFin">Retour</label>
            <input class="form-control${not empty fieldErrors.dateFin ? ' is-invalid' : ''}" type="date" id="dateFin"
                   name="dateFin" value="${fn:escapeXml(dateFin)}" required>
            <ui:erreur champ="dateFin"/>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="motCle">Marque ou modèle</label>
            <input class="form-control" id="motCle" name="motCle" value="${fn:escapeXml(motCle)}" placeholder="ex. Clio, Dacia…">
        </div>
        <div class="col-md-3">
            <label class="form-label" for="categorieId">Catégorie</label>
            <select class="form-select${not empty fieldErrors.categorieId ? ' is-invalid' : ''}" id="categorieId" name="categorieId">
                <option value="">Toutes</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${categorieId == cat.id ? 'selected' : ''}><c:out value="${cat.libelle}"/></option>
                </c:forEach>
            </select>
            <ui:erreur champ="categorieId"/>
        </div>
        <div class="col-md-2">
            <label class="form-label" for="carburant">Carburant</label>
            <select class="form-select" id="carburant" name="carburant">
                <option value="">Tous</option>
                <c:forEach var="c" items="${carburants}">
                    <option value="${c}" ${carburant == c.name() ? 'selected' : ''}><c:out value="${c.libelle}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <label class="form-label" for="boite">Boîte</label>
            <select class="form-select" id="boite" name="boite">
                <option value="">Toutes</option>
                <c:forEach var="b" items="${boites}">
                    <option value="${b}" ${boite == b.name() ? 'selected' : ''}><c:out value="${b.libelle}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <label class="form-label" for="nbPlacesMin">Places min.</label>
            <input class="form-control${not empty fieldErrors.nbPlacesMin ? ' is-invalid' : ''}" type="number" min="1" max="9"
                   id="nbPlacesMin" name="nbPlacesMin" value="${fn:escapeXml(nbPlacesMin)}">
            <ui:erreur champ="nbPlacesMin"/>
        </div>
        <div class="col-md-2">
            <label class="form-label" for="prixMax">Prix max / jour</label>
            <input class="form-control${not empty fieldErrors.prixMax ? ' is-invalid' : ''}" type="number" min="1" step="any"
                   id="prixMax" name="prixMax" value="${fn:escapeXml(prixMax)}">
            <ui:erreur champ="prixMax"/>
        </div>
        <div class="col-md-1 d-grid align-self-end">
            <button class="btn btn-uir" type="submit" aria-label="Rechercher"><i class="bi bi-search"></i></button>
        </div>
    </div>
</form>

<c:if test="${empty fieldErrors and empty actionErrors}">
    <p class="text-muted">
        <strong>${fn:length(vehicules)}</strong> véhicule(s) libre(s) du <c:out value="${dateDebut}"/> au <c:out value="${dateFin}"/>
        (${nbJours} jour(s) facturé(s)).
    </p>
    <div class="row g-3">
        <c:forEach var="v" items="${vehicules}">
            <div class="col-md-6 col-lg-4">
                <div class="card h-100 carte-vehicule overflow-hidden">
                    <ui:photo vehicule="${v}"/>
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <h2 class="h5 mb-0"><c:out value="${v.marque} ${v.modele}"/></h2>
                                <span class="small text-muted"><c:out value="${v.categorie.libelle}"/></span>
                            </div>
                            <ui:statutVehicule statut="${v.statut}"/>
                        </div>
                        <ul class="list-inline small text-muted mb-3">
                            <li class="list-inline-item"><i class="bi bi-fuel-pump"></i> <c:out value="${v.carburant.libelle}"/></li>
                            <li class="list-inline-item"><i class="bi bi-gear"></i> <c:out value="${v.boite.libelle}"/></li>
                            <li class="list-inline-item"><i class="bi bi-people"></i> ${v.nbPlaces} places</li>
                        </ul>
                        <div class="d-flex justify-content-between align-items-end">
                            <div>
                                <div class="fw-bold fs-5">${f:mad(v.tarifJournalier)}</div>
                                <div class="small text-muted">par jour</div>
                            </div>
                            <c:url var="lienReserver" value="/client/reservation">
                                <c:param name="vehiculeId" value="${v.id}"/>
                                <c:param name="dateDebut" value="${dateDebut}"/>
                                <c:param name="dateFin" value="${dateFin}"/>
                            </c:url>
                            <a class="btn btn-anis" href="${lienReserver}">Réserver</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
        <c:if test="${empty vehicules}">
            <div class="col-12"><div class="alert alert-info">Aucun véhicule libre pour ces critères : essayez d'autres dates.</div></div>
        </c:if>
    </div>
</c:if>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
