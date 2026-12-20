<c:set var="titre" value="Retour"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="l" value="${location}"/>

<h1 class="h3 mb-3"><i class="bi bi-arrow-return-left"></i> Retour de la location n° ${l.id}</h1>

<div class="row g-4">
    <div class="col-lg-5">
        <div class="card ${l.enRetard ? 'carte-retard' : ''}">
            <div class="card-body">
                <div class="d-flex justify-content-between">
                    <div class="fw-semibold"><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/></div>
                    <ui:statutLocation location="${l}"/>
                </div>
                <div class="small text-muted mb-2"><c:out value="${l.reservation.vehicule.immatriculation}"/></div>
                <div class="small">Client : <c:out value="${l.reservation.client.nomComplet}"/></div>
                <div class="small">Départ le ${f:date(l.dateDepart)} · retour prévu le ${f:date(l.dateRetourPrevue)}</div>
                <div class="small">Au départ : ${f:entier(l.kmDepart)} km, carburant ${l.carburantDepart} %</div>
                <div class="small">Tarif : ${f:mad(l.reservation.vehicule.tarifJournalier)} / jour</div>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/agent/enregistrerRetour'/>" novalidate>
            <ui:csrf/>
            <input type="hidden" name="locationId" value="${l.id}">
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label" for="dateRetour">Date de retour</label>
                    <input class="form-control${not empty fieldErrors.dateRetour ? ' is-invalid' : ''}" type="date" id="dateRetour"
                           name="dateRetour" value="${fn:escapeXml(dateRetour)}" min="${l.dateDepart}" max="${aujourdhui}" required>
                    <ui:erreur champ="dateRetour"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label" for="kmRetour">Kilométrage</label>
                    <input class="form-control${not empty fieldErrors.kmRetour ? ' is-invalid' : ''}" type="number"
                           min="${l.kmDepart}" id="kmRetour" name="kmRetour" value="${fn:escapeXml(kmRetour)}" required>
                    <ui:erreur champ="kmRetour"/>
                </div>
                <div class="col-md-4">
                    <label class="form-label" for="carburantRetour">Carburant (%)</label>
                    <input class="form-control${not empty fieldErrors.carburantRetour ? ' is-invalid' : ''}" type="number"
                           min="0" max="100" id="carburantRetour" name="carburantRetour" value="${fn:escapeXml(carburantRetour)}" required>
                    <ui:erreur champ="carburantRetour"/>
                </div>
            </div>
            <p class="small text-muted mt-3 mb-0">À la validation : la location passe à « Terminée », le véhicule redevient
                « Disponible » et la facture est calculée (jours, options, pénalités de retard, TVA).</p>
            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-uir" type="submit"><i class="bi bi-receipt"></i> Enregistrer et facturer</button>
                <a class="btn btn-outline-secondary" href="<c:url value='/agent/enCours'/>">Annuler</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
