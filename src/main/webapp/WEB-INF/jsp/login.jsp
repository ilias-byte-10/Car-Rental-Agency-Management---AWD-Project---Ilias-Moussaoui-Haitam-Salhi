<c:set var="titre" value="Connexion"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="row justify-content-center">
    <div class="col-md-6 col-lg-5">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-3"><i class="bi bi-box-arrow-in-right"></i> Connexion</h1>
                <form method="post" action="<c:url value='/connecter'/>" novalidate>
                    <ui:csrf/>
                    <div class="mb-3">
                        <label class="form-label" for="email">E-mail</label>
                        <input class="form-control${not empty fieldErrors.email ? ' is-invalid' : ''}" type="email"
                               id="email" name="email" value="${fn:escapeXml(email)}" autocomplete="username" required autofocus>
                        <ui:erreur champ="email"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="motDePasse">Mot de passe</label>
                        <input class="form-control${not empty fieldErrors.motDePasse ? ' is-invalid' : ''}" type="password"
                               id="motDePasse" name="motDePasse" autocomplete="current-password" required>
                        <ui:erreur champ="motDePasse"/>
                    </div>
                    <button class="btn btn-uir w-100" type="submit">Se connecter</button>
                </form>
                <p class="small text-center mt-3 mb-0">Pas encore de compte ?
                    <a href="<c:url value='/inscription'/>">Créer un compte client</a></p>
            </div>
        </div>
        <details class="small text-muted mt-3">
            <summary>Comptes de démonstration (données de seed)</summary>
            <ul class="mt-2 mb-0">
                <li>Administrateur : admin@agence.ma / admin123</li>
                <li>Agent : agent1@agence.ma / agent123</li>
                <li>Client : client@mail.ma / client123</li>
            </ul>
        </details>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
