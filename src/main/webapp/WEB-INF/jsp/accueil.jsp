<c:set var="titre" value="Accueil"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<section class="hero rounded-4 p-4 p-lg-5 mb-4">
    <div class="row align-items-center g-4">
        <div class="col-lg-7">
            <h1 class="display-6 fw-bold">Votre agence de location, <span class="text-anis">en ligne</span></h1>
            <p class="lead mb-4"><c:out value="${message}"/></p>
            <form class="row g-2 bg-white rounded-3 p-3 shadow-sm" method="get" action="<c:url value='/recherche'/>">
                <div class="col-sm-4">
                    <label class="form-label small text-muted mb-1" for="h-debut">Départ</label>
                    <input class="form-control" type="date" id="h-debut" name="dateDebut" required>
                </div>
                <div class="col-sm-4">
                    <label class="form-label small text-muted mb-1" for="h-fin">Retour</label>
                    <input class="form-control" type="date" id="h-fin" name="dateFin" required>
                </div>
                <div class="col-sm-4 d-grid align-self-end">
                    <button class="btn btn-uir" type="submit"><i class="bi bi-search"></i> Voir les véhicules</button>
                </div>
            </form>
        </div>
        <div class="col-lg-5 text-center d-none d-lg-block">
            <i class="bi bi-car-front-fill hero-icone"></i>
        </div>
    </div>
</section>

<div class="row g-4 mb-4">
    <div class="col-md-4">
        <div class="card h-100 carte-role">
            <div class="card-body">
                <h2 class="h5"><i class="bi bi-person"></i> Client</h2>
                <p class="small text-muted mb-0">Créez un compte, recherchez un véhicule disponible, réservez en ligne avec vos
                    équipements (GPS, siège enfant…) et retrouvez vos factures.</p>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100 carte-role">
            <div class="card-body">
                <h2 class="h5"><i class="bi bi-person-badge"></i> Agent</h2>
                <p class="small text-muted mb-0">Gère la flotte et la maintenance, effectue les pick-up (kilométrage, carburant)
                    et les retours ; voit le risque de retard prédit.</p>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card h-100 carte-role">
            <div class="card-body">
                <h2 class="h5"><i class="bi bi-shield-lock"></i> Administrateur</h2>
                <p class="small text-muted mb-0">Comptes et catégories, TVA et pénalités, tableau de bord du chiffre d'affaires,
                    pilotage du modèle de machine learning.</p>
            </div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-body">
        <h2 class="h6 text-muted text-uppercase mb-3">Lire les statuts</h2>
        <div class="d-flex flex-wrap gap-3 align-items-center small">
            <span><span class="badge-statut statut-DISPONIBLE">DISPONIBLE</span> réservable</span>
            <span><span class="badge-statut statut-LOUE">LOUÉ</span> location en cours</span>
            <span><span class="badge-statut statut-EN_MAINTENANCE">EN MAINTENANCE</span> non réservable</span>
            <span><span class="badge-statut badge-retard">EN RETARD</span> retour dépassé</span>
            <span><span class="badge-statut badge-prediction"><i class="bi bi-cpu"></i> Prédiction</span> sortie du modèle ML</span>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
