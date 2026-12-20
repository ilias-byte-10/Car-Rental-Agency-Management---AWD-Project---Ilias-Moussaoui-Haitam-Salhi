<c:set var="titre" value="${empty id ? 'Nouveau compte' : 'Modifier un compte'}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-person-gear"></i> <c:out value="${titre}"/></h1>

<form class="card card-body shadow-sm" method="post" action="<c:url value='/admin/enregistrerUtilisateur'/>" novalidate>
    <ui:csrf/>
    <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
    <div class="row g-3">
        <div class="col-md-4">
            <label class="form-label" for="role">Rôle</label>
            <c:choose>
                <c:when test="${empty id}">
                    <select class="form-select${not empty fieldErrors.role ? ' is-invalid' : ''}" id="role" name="role" data-bascule-role>
                        <c:forEach var="r" items="${roles}">
                            <option value="${r}" ${role == r.name() ? 'selected' : ''}><c:out value="${r.libelle}"/></option>
                        </c:forEach>
                    </select>
                </c:when>
                <c:otherwise>
                    <input type="hidden" name="role" value="${fn:escapeXml(role)}">
                    <input class="form-control" id="role" value="${fn:escapeXml(role)}" disabled>
                    <div class="form-text">Le rôle d'un compte existant ne change pas.</div>
                </c:otherwise>
            </c:choose>
            <ui:erreur champ="role"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="prenom">Prénom</label>
            <input class="form-control${not empty fieldErrors.prenom ? ' is-invalid' : ''}" id="prenom" name="prenom"
                   value="${fn:escapeXml(prenom)}" maxlength="60" required>
            <ui:erreur champ="prenom"/>
        </div>
        <div class="col-md-4">
            <label class="form-label" for="nom">Nom</label>
            <input class="form-control${not empty fieldErrors.nom ? ' is-invalid' : ''}" id="nom" name="nom"
                   value="${fn:escapeXml(nom)}" maxlength="60" required>
            <ui:erreur champ="nom"/>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="email">E-mail</label>
            <input class="form-control${not empty fieldErrors.email ? ' is-invalid' : ''}" type="email" id="email" name="email"
                   value="${fn:escapeXml(email)}" required>
            <ui:erreur champ="email"/>
        </div>
        <div class="col-md-6">
            <label class="form-label" for="motDePasse">Mot de passe
                <span class="text-muted small">${empty id ? '(6 caractères min.)' : '(laisser vide pour ne pas le changer)'}</span></label>
            <input class="form-control${not empty fieldErrors.motDePasse ? ' is-invalid' : ''}" type="password" id="motDePasse"
                   name="motDePasse" autocomplete="new-password">
            <ui:erreur champ="motDePasse"/>
        </div>

        <div class="col-md-6 champ-role" data-role="AGENT">
            <label class="form-label" for="matricule">Matricule (agent)</label>
            <input class="form-control${not empty fieldErrors.matricule ? ' is-invalid' : ''}" id="matricule" name="matricule"
                   value="${fn:escapeXml(matricule)}" maxlength="20" placeholder="AG-004">
            <ui:erreur champ="matricule"/>
        </div>

        <div class="col-md-4 champ-role" data-role="CLIENT">
            <label class="form-label" for="telephone">Téléphone</label>
            <input class="form-control${not empty fieldErrors.telephone ? ' is-invalid' : ''}" id="telephone" name="telephone"
                   value="${fn:escapeXml(telephone)}">
            <ui:erreur champ="telephone"/>
        </div>
        <div class="col-md-4 champ-role" data-role="CLIENT">
            <label class="form-label" for="numeroPermis">N° de permis</label>
            <input class="form-control${not empty fieldErrors.numeroPermis ? ' is-invalid' : ''}" id="numeroPermis"
                   name="numeroPermis" value="${fn:escapeXml(numeroPermis)}" maxlength="30">
            <ui:erreur champ="numeroPermis"/>
        </div>
        <div class="col-md-4 champ-role" data-role="CLIENT">
            <label class="form-label" for="dateNaissance">Date de naissance</label>
            <input class="form-control${not empty fieldErrors.dateNaissance ? ' is-invalid' : ''}" type="date" id="dateNaissance"
                   name="dateNaissance" value="${fn:escapeXml(dateNaissance)}">
            <ui:erreur champ="dateNaissance"/>
        </div>
        <div class="col-12 champ-role" data-role="CLIENT">
            <label class="form-label" for="adresse">Adresse</label>
            <input class="form-control${not empty fieldErrors.adresse ? ' is-invalid' : ''}" id="adresse" name="adresse"
                   value="${fn:escapeXml(adresse)}" maxlength="255">
            <ui:erreur champ="adresse"/>
        </div>
    </div>
    <div class="d-flex gap-2 mt-4">
        <button class="btn btn-uir" type="submit"><i class="bi bi-save"></i> Enregistrer</button>
        <a class="btn btn-outline-secondary" href="<c:url value='/admin/utilisateurs'/>">Annuler</a>
    </div>
</form>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
