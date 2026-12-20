<c:set var="titre" value="Pick-up"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="r" value="${reservation}"/>
<c:set var="p" value="${prediction}"/>

<h1 class="h3 mb-3"><i class="bi bi-key"></i> Pick-up de la réservation n° ${r.id}</h1>

<div class="row g-4">
    <div class="col-lg-5">
        <div class="card mb-3">
            <div class="card-body">
                <h2 class="h6 text-uppercase text-muted">Client</h2>
                <div class="fw-semibold"><c:out value="${r.client.nomComplet}"/></div>
                <div class="small"><c:out value="${r.client.email}"/> · <c:out value="${r.client.telephone}"/></div>
                <div class="small">Permis <c:out value="${r.client.numeroPermis}"/></div>
                <hr>
                <h2 class="h6 text-uppercase text-muted">Véhicule</h2>
                <ui:photo vehicule="${r.vehicule}"/>
                <div class="d-flex justify-content-between">
                    <div class="fw-semibold"><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/>
                        <span class="small text-muted">(<c:out value="${r.vehicule.immatriculation}"/>)</span></div>
                    <ui:statutVehicule statut="${r.vehicule.statut}"/>
                </div>
                <div class="small">Compteur actuel : ${f:entier(r.vehicule.kilometrage)} km</div>
                <hr>
                <div class="small">Période : ${f:date(r.dateDebut)} → ${f:date(r.dateFin)} (${r.nbJours} j)</div>
                <div class="small">Options :
                    <c:forEach var="e" items="${r.equipements}" varStatus="s"><c:out value="${e.libelle}"/>${s.last ? '' : ', '}</c:forEach>
                    <c:if test="${empty r.equipements}">aucune</c:if>
                </div>
            </div>
        </div>

        <div class="card carte-prediction">
            <div class="card-body">
                <h2 class="h6 text-uppercase text-muted mb-2">Risque de retard</h2>
                <c:choose>
                    <c:when test="${not empty p}">
                        <ui:prediction prediction="${p}"/>
                        <p class="small text-muted mt-2 mb-0">Estimation du modèle de machine learning à partir de la durée, de la date,
                            de la catégorie, de l'âge et de l'historique du client. C'est une aide à la décision, pas une certitude.</p>
                    </c:when>
                    <c:otherwise>
                        <span class="badge-statut badge-prediction">Prédiction : indisponible</span>
                        <p class="small text-muted mt-2 mb-0">Aucun modèle n'est chargé : l'administrateur peut l'entraîner
                            depuis la page « Modèle ML ».</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="col-lg-7">
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/agent/demarrer'/>" novalidate>
            <ui:csrf/>
            <input type="hidden" name="reservationId" value="${r.id}">
            <h2 class="h5 mb-3">État du véhicule au départ</h2>
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label" for="kmDepart">Kilométrage de départ</label>
                    <input class="form-control${not empty fieldErrors.kmDepart ? ' is-invalid' : ''}" type="number"
                           min="${r.vehicule.kilometrage}" id="kmDepart" name="kmDepart" value="${fn:escapeXml(kmDepart)}" required>
                    <ui:erreur champ="kmDepart"/>
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="carburantDepart">Carburant (% du réservoir)</label>
                    <input class="form-control${not empty fieldErrors.carburantDepart ? ' is-invalid' : ''}" type="number"
                           min="0" max="100" id="carburantDepart" name="carburantDepart" value="${fn:escapeXml(carburantDepart)}" required>
                    <ui:erreur champ="carburantDepart"/>
                </div>
            </div>
            <p class="small text-muted mt-3 mb-0">À la validation : la réservation passe à « Convertie en location »,
                le véhicule à « Loué » et le retour est attendu le ${f:date(r.dateFin)}.</p>
            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-uir" type="submit"><i class="bi bi-play-circle"></i> Démarrer la location</button>
                <a class="btn btn-outline-secondary" href="<c:url value='/agent/pickups'/>">Annuler</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
