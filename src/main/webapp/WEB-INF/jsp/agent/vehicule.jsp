<c:set var="titre" value="${empty id ? 'Ajouter un véhicule' : 'Modifier un véhicule'}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-car-front"></i> <c:out value="${titre}"/></h1>

<form class="card card-body shadow-sm" method="post" action="<c:url value='/agent/enregistrerVehicule'/>" novalidate>
    <ui:csrf/>
    <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
    <div class="row g-3">
        <div class="col-md-4">
            <label class="form-label" for="marque">Marque</label>
            <input class="form-control${not empty fieldErrors.marque ? ' is-invalid' : ''}" id="marque" name="marque"
                   value="${fn:escapeXml(marque)}" maxlength="40" required>
            <ui:erreur champ="marque"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="modele">Modèle</label>
            <input class="form-control${not empty fieldErrors.modele ? ' is-invalid' : ''}" id="modele" name="modele"
                   value="${fn:escapeXml(modele)}" maxlength="60" required>
            <ui:erreur champ="modele"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="immatriculation">Immatriculation</label>
            <input class="form-control${not empty fieldErrors.immatriculation ? ' is-invalid' : ''}" id="immatriculation"
                   name="immatriculation" value="${fn:escapeXml(immatriculation)}" maxlength="20" placeholder="12345-A-6" required>
            <ui:erreur champ="immatriculation"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="categorieId">Catégorie</label>
            <select class="form-select${not empty fieldErrors.categorieId ? ' is-invalid' : ''}" id="categorieId" name="categorieId" required>
                <option value="">Choisir…</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${categorieId == cat.id ? 'selected' : ''}><c:out value="${cat.libelle}"/></option>
                </c:forEach>
            </select>
            <ui:erreur champ="categorieId"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="carburant">Carburant</label>
            <select class="form-select${not empty fieldErrors.carburant ? ' is-invalid' : ''}" id="carburant" name="carburant" required>
                <option value="">Choisir…</option>
                <c:forEach var="c" items="${carburants}">
                    <option value="${c}" ${carburant == c.name() ? 'selected' : ''}><c:out value="${c.libelle}"/></option>
                </c:forEach>
            </select>
            <ui:erreur champ="carburant"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="boite">Boîte de vitesses</label>
            <select class="form-select${not empty fieldErrors.boite ? ' is-invalid' : ''}" id="boite" name="boite" required>
                <option value="">Choisir…</option>
                <c:forEach var="b" items="${boites}">
                    <option value="${b}" ${boite == b.name() ? 'selected' : ''}><c:out value="${b.libelle}"/></option>
                </c:forEach>
            </select>
            <ui:erreur champ="boite"/>
        </div>
        <div class="col-md-3">
            <label class="form-label" for="nbPlaces">Places</label>
            <input class="form-control${not empty fieldErrors.nbPlaces ? ' is-invalid' : ''}" type="number" min="1" max="9"
                   id="nbPlaces" name="nbPlaces" value="${fn:escapeXml(nbPlaces)}" required>
            <ui:erreur champ="nbPlaces"/>
        </div>
        <div class="col-md-3">
            <label class="form-label" for="tarifJournalier">Tarif journalier (MAD)</label>
            <input class="form-control${not empty fieldErrors.tarifJournalier ? ' is-invalid' : ''}" type="number" min="1" step="0.01"
                   id="tarifJournalier" name="tarifJournalier" value="${fn:escapeXml(tarifJournalier)}" required>
            <ui:erreur champ="tarifJournalier"/>
        </div>
        <div class="col-md-3">
            <label class="form-label" for="kilometrage">Kilométrage</label>
            <input class="form-control${not empty fieldErrors.kilometrage ? ' is-invalid' : ''}" type="number" min="0"
                   id="kilometrage" name="kilometrage" value="${fn:escapeXml(kilometrage)}" required>
            <ui:erreur champ="kilometrage"/>
        </div>
        <div class="col-md-3">
            <label class="form-label" for="photo">Photo (URL, facultatif)</label>
            <input class="form-control${not empty fieldErrors.photo ? ' is-invalid' : ''}" id="photo" name="photo"
                   value="${fn:escapeXml(photo)}" maxlength="255">
            <ui:erreur champ="photo"/>
        </div>
    </div>
    <c:if test="${not empty statut}">
        <p class="small text-muted mt-3 mb-0">Statut actuel : <c:out value="${statut}"/>. Il évolue automatiquement
            (pick-up, retour, maintenance) et ne se modifie pas ici.</p>
    </c:if>
    <div class="d-flex gap-2 mt-4">
        <button class="btn btn-uir" type="submit"><i class="bi bi-save"></i> Enregistrer</button>
        <a class="btn btn-outline-secondary" href="<c:url value='/agent/flotte'/>">Annuler</a>
    </div>
</form>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
