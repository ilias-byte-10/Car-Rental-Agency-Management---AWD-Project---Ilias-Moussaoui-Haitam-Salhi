<c:set var="titre" value="Réserver"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="v" value="${vehicule}"/>

<h1 class="h3 mb-3"><i class="bi bi-calendar-check"></i> Réserver un véhicule</h1>

<div class="row g-4">
    <div class="col-lg-4">
        <div class="card carte-vehicule overflow-hidden">
            <ui:photo vehicule="${v}"/>
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <h2 class="h5 mb-0"><c:out value="${v.marque} ${v.modele}"/></h2>
                        <span class="small text-muted"><c:out value="${v.categorie.libelle}"/> · <c:out value="${v.immatriculation}"/></span>
                    </div>
                    <ui:statutVehicule statut="${v.statut}"/>
                </div>
                <ul class="list-unstyled small text-muted my-3">
                    <li><i class="bi bi-fuel-pump"></i> <c:out value="${v.carburant.libelle}"/></li>
                    <li><i class="bi bi-gear"></i> Boîte <c:out value="${fn:toLowerCase(v.boite.libelle)}"/></li>
                    <li><i class="bi bi-people"></i> ${v.nbPlaces} places</li>
                </ul>
                <div class="fw-bold fs-4">${f:mad(v.tarifJournalier)} <span class="fs-6 fw-normal text-muted">/ jour</span></div>
            </div>
        </div>
    </div>

    <div class="col-lg-8">
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/client/reserver'/>" novalidate
              id="formReservation" data-tarif="${v.tarifJournalier}">
            <ui:csrf/>
            <input type="hidden" name="vehiculeId" value="${v.id}">
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label" for="dateDebut">Date de départ</label>
                    <input class="form-control${not empty fieldErrors.dateDebut ? ' is-invalid' : ''}" type="date" id="dateDebut"
                           name="dateDebut" value="${fn:escapeXml(dateDebut)}" min="${aujourdhui}" required>
                    <ui:erreur champ="dateDebut"/>
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="dateFin">Date de retour</label>
                    <input class="form-control${not empty fieldErrors.dateFin ? ' is-invalid' : ''}" type="date" id="dateFin"
                           name="dateFin" value="${fn:escapeXml(dateFin)}" min="${aujourdhui}" required>
                    <ui:erreur champ="dateFin"/>
                </div>
            </div>

            <fieldset class="mt-4">
                <legend class="h6">Équipements en option</legend>
                <div class="row g-2">
                    <c:forEach var="e" items="${equipements}">
                        <div class="col-md-6">
                            <div class="form-check border rounded p-2 ps-5">
                                <input class="form-check-input option" type="checkbox" name="equipementIds" value="${e.id}"
                                       id="eq${e.id}" data-prix="${e.prixJournalier}" ${equipementIds.contains(e.id) ? 'checked' : ''}>
                                <label class="form-check-label w-100" for="eq${e.id}">
                                    <c:out value="${e.libelle}"/>
                                    <span class="float-end text-muted small">${f:mad(e.prixJournalier)} / jour</span>
                                </label>
                            </div>
                        </div>
                    </c:forEach>
                </div>
                <ui:erreur champ="equipementIds"/>
            </fieldset>

            <div class="estimation mt-4 p-3 rounded">
                <div class="d-flex justify-content-between">
                    <span>Estimation HT (<span id="estJours">–</span> jour(s))</span>
                    <strong id="estTotal">–</strong>
                </div>
                <div class="small text-muted">Indicatif : la facture définitive est calculée au retour (TVA, éventuel retard).</div>
            </div>

            <div class="d-flex gap-2 mt-4">
                <button class="btn btn-uir" type="submit"><i class="bi bi-check2-circle"></i> Confirmer la réservation</button>
                <a class="btn btn-outline-secondary" href="<c:url value='/recherche'/>">Retour à la recherche</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
