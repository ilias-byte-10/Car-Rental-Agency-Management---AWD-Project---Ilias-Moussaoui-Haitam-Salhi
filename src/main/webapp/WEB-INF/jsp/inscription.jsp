<c:set var="titre" value="Créer un compte"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-1"><i class="bi bi-person-plus"></i> Créer un compte client</h1>
                <p class="text-muted small mb-4">Tous les champs sont obligatoires, sauf l'adresse. Vous devez avoir 18 ans.</p>
                <form method="post" action="<c:url value='/inscrire'/>" novalidate>
                    <ui:csrf/>
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label" for="prenom">Prénom</label>
                            <input class="form-control${not empty fieldErrors.prenom ? ' is-invalid' : ''}" id="prenom" name="prenom"
                                   value="${fn:escapeXml(prenom)}" maxlength="60" required>
                            <ui:erreur champ="prenom"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="nom">Nom</label>
                            <input class="form-control${not empty fieldErrors.nom ? ' is-invalid' : ''}" id="nom" name="nom"
                                   value="${fn:escapeXml(nom)}" maxlength="60" required>
                            <ui:erreur champ="nom"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="email">E-mail</label>
                            <input class="form-control${not empty fieldErrors.email ? ' is-invalid' : ''}" type="email" id="email"
                                   name="email" value="${fn:escapeXml(email)}" autocomplete="email" required>
                            <ui:erreur champ="email"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="telephone">Téléphone</label>
                            <input class="form-control${not empty fieldErrors.telephone ? ' is-invalid' : ''}" type="tel" id="telephone"
                                   name="telephone" value="${fn:escapeXml(telephone)}" placeholder="06 12 34 56 78" required>
                            <ui:erreur champ="telephone"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="numeroPermis">N° de permis</label>
                            <input class="form-control${not empty fieldErrors.numeroPermis ? ' is-invalid' : ''}" id="numeroPermis"
                                   name="numeroPermis" value="${fn:escapeXml(numeroPermis)}" maxlength="30" required>
                            <ui:erreur champ="numeroPermis"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="dateNaissance">Date de naissance</label>
                            <input class="form-control${not empty fieldErrors.dateNaissance ? ' is-invalid' : ''}" type="date"
                                   id="dateNaissance" name="dateNaissance" value="${fn:escapeXml(dateNaissance)}" required>
                            <ui:erreur champ="dateNaissance"/>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="adresse">Adresse <span class="text-muted small">(facultatif)</span></label>
                            <input class="form-control${not empty fieldErrors.adresse ? ' is-invalid' : ''}" id="adresse" name="adresse"
                                   value="${fn:escapeXml(adresse)}" maxlength="255">
                            <ui:erreur champ="adresse"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="motDePasse">Mot de passe <span class="text-muted small">(6 caractères min.)</span></label>
                            <input class="form-control${not empty fieldErrors.motDePasse ? ' is-invalid' : ''}" type="password"
                                   id="motDePasse" name="motDePasse" autocomplete="new-password" required>
                            <ui:erreur champ="motDePasse"/>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label" for="confirmation">Confirmation</label>
                            <input class="form-control${not empty fieldErrors.confirmation ? ' is-invalid' : ''}" type="password"
                                   id="confirmation" name="confirmation" autocomplete="new-password" required>
                            <ui:erreur champ="confirmation"/>
                        </div>
                    </div>
                    <button class="btn btn-uir mt-4" type="submit">Créer mon compte</button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
