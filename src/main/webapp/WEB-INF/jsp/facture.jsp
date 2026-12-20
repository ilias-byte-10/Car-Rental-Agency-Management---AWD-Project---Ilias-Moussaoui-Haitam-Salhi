<c:set var="titre" value="Facture ${facture.numero}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="fa" value="${facture}"/>
<c:set var="l" value="${fa.location}"/>
<c:set var="r" value="${l.reservation}"/>

<div class="d-flex justify-content-between align-items-center mb-3 no-print">
    <h1 class="h3 mb-0"><i class="bi bi-receipt"></i> Facture</h1>
    <button class="btn btn-outline-secondary" type="button" data-imprimer><i class="bi bi-printer"></i> Imprimer</button>
</div>

<div class="card facture shadow-sm">
    <div class="card-body p-4 p-lg-5">
        <div class="d-flex justify-content-between flex-wrap gap-3 mb-4">
            <div>
                <div class="h4 fw-bold mb-0"><i class="bi bi-car-front-fill text-anis"></i> Car Rental Agency</div>
                <div class="small text-muted">Agence de location de voitures</div>
            </div>
            <div class="text-end">
                <div class="h5 mb-0">N° <c:out value="${fa.numero}"/></div>
                <div class="small text-muted">Émise le ${f:date(fa.dateEmission)}</div>
            </div>
        </div>

        <div class="row g-4 mb-4">
            <div class="col-md-6">
                <h2 class="h6 text-uppercase text-muted">Client</h2>
                <div class="fw-semibold"><c:out value="${r.client.nomComplet}"/></div>
                <div class="small"><c:out value="${r.client.email}"/></div>
                <div class="small"><c:out value="${r.client.telephone}"/></div>
            </div>
            <div class="col-md-6">
                <h2 class="h6 text-uppercase text-muted">Location n° ${l.id}</h2>
                <div class="fw-semibold"><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/>
                    (<c:out value="${r.vehicule.immatriculation}"/>)</div>
                <div class="small">Départ ${f:date(l.dateDepart)} · retour prévu ${f:date(l.dateRetourPrevue)}
                    · retour réel ${f:date(l.dateRetourReelle)}</div>
                <div class="small">Kilométrage ${f:entier(l.kmDepart)} → ${f:entier(l.kmRetour)} km
                    · carburant ${l.carburantDepart} % → ${l.carburantRetour} %</div>
            </div>
        </div>

        <table class="table">
            <thead class="table-light">
            <tr><th>Désignation</th><th class="text-end">Quantité</th><th class="text-end">Prix unitaire</th><th class="text-end">Montant</th></tr>
            </thead>
            <tbody>
            <tr>
                <td>Location <c:out value="${r.vehicule.categorie.libelle}"/></td>
                <td class="text-end">${fa.nbJours} j</td>
                <td class="text-end">${f:mad(r.vehicule.tarifJournalier)}</td>
                <td class="text-end">${f:mad(fa.montantLocation)}</td>
            </tr>
            <c:forEach var="e" items="${r.equipements}">
                <tr>
                    <td>Option : <c:out value="${e.libelle}"/></td>
                    <td class="text-end">${fa.nbJours} j</td>
                    <td class="text-end">${f:mad(e.prixJournalier)}</td>
                    <td class="text-end">${f:mad(e.prixJournalier * fa.nbJours)}</td>
                </tr>
            </c:forEach>
            <c:if test="${fa.joursRetard > 0}">
                <tr class="ligne-retard">
                    <td>Pénalités de retard</td>
                    <td class="text-end">${fa.joursRetard} j</td>
                    <td class="text-end">&nbsp;</td>
                    <td class="text-end">${f:mad(fa.penalites)}</td>
                </tr>
            </c:if>
            </tbody>
            <tfoot>
            <tr><th colspan="3" class="text-end">Total options</th><td class="text-end">${f:mad(fa.montantOptions)}</td></tr>
            <tr><th colspan="3" class="text-end">Total HT</th><td class="text-end">${f:mad(fa.montantHT)}</td></tr>
            <tr><th colspan="3" class="text-end">TVA (${f:taux(fa.tauxTva)})</th><td class="text-end">${f:mad(fa.montantTva)}</td></tr>
            <tr class="table-total"><th colspan="3" class="text-end">Total TTC</th><td class="text-end fw-bold">${f:mad(fa.montantTTC)}</td></tr>
            </tfoot>
        </table>
        <p class="small text-muted mb-0">Le taux de TVA est celui en vigueur à la date d'émission ; il n'est pas modifié
            par un changement ultérieur des paramètres.</p>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
