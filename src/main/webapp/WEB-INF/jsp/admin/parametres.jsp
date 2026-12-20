<c:set var="titre" value="Paramètres"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<h1 class="h3 mb-3"><i class="bi bi-sliders"></i> Paramètres globaux</h1>

<div class="row">
    <div class="col-lg-7">
        <form class="card card-body shadow-sm" method="post" action="<c:url value='/admin/enregistrerParametres'/>" novalidate>
            <ui:csrf/>
            <div class="mb-3">
                <label class="form-label" for="tvaPourcent">Taux de TVA (%)</label>
                <div class="input-group">
                    <input class="form-control${not empty fieldErrors.tvaPourcent ? ' is-invalid' : ''}" type="number" min="0" max="100"
                           step="0.01" id="tvaPourcent" name="tvaPourcent" value="${fn:escapeXml(tvaPourcent)}" required>
                    <span class="input-group-text">%</span>
                </div>
                <ui:erreur champ="tvaPourcent"/>
            </div>
            <div class="mb-3">
                <label class="form-label" for="tauxRetard">Pénalité de retard (× tarif journalier, par jour de retard)</label>
                <div class="input-group">
                    <span class="input-group-text">×</span>
                    <input class="form-control${not empty fieldErrors.tauxRetard ? ' is-invalid' : ''}" type="number" min="0" max="10"
                           step="0.01" id="tauxRetard" name="tauxRetard" value="${fn:escapeXml(tauxRetard)}" required>
                </div>
                <div class="form-text">Ex. 1,5 : un jour de retard sur un véhicule à 400 MAD coûte 600 MAD HT.</div>
                <ui:erreur champ="tauxRetard"/>
            </div>
            <p class="small text-muted">Les factures déjà émises conservent leurs taux : seules les prochaines sont concernées.</p>
            <button class="btn btn-uir" type="submit"><i class="bi bi-save"></i> Enregistrer</button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
