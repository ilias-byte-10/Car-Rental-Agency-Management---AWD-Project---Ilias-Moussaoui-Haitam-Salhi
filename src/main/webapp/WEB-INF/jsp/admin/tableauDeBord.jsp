<c:set var="titre" value="Tableau de bord"/>
<c:set var="avecGraphiques" value="${true}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-speedometer2"></i> Tableau de bord ${annee}</h1>
    <form class="d-flex gap-2" method="get" action="<c:url value='/admin/tableauDeBord'/>">
        <label class="visually-hidden" for="annee">Année</label>
        <select class="form-select" id="annee" name="annee" data-soumettre-auto>
            <c:forEach var="a" items="${annees}">
                <option value="${a}" ${a == annee ? 'selected' : ''}>${a}</option>
            </c:forEach>
        </select>
        <noscript><button class="btn btn-uir" type="submit">OK</button></noscript>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-sm-6 col-xl-3">
        <div class="card kpi h-100"><div class="card-body">
            <div class="kpi-libelle">Chiffre d'affaires HT ${annee}</div>
            <div class="kpi-valeur">${f:mad(caTotal)}</div>
            <div class="small text-muted">factures émises</div>
        </div></div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="card kpi h-100"><div class="card-body">
            <div class="kpi-libelle">Locations en cours</div>
            <div class="kpi-valeur">${nbEnCours}</div>
            <div class="small">
                <c:choose>
                    <c:when test="${nbEnRetard > 0}"><span class="badge-statut badge-retard">${nbEnRetard} EN RETARD</span></c:when>
                    <c:otherwise><span class="text-muted">aucun retard</span></c:otherwise>
                </c:choose>
            </div>
        </div></div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="card kpi h-100"><div class="card-body">
            <div class="kpi-libelle">Flotte</div>
            <c:forEach var="e" items="${flotte}">
                <div class="d-flex justify-content-between align-items-center small mb-1">
                    <ui:statutVehicule statut="${e.key}"/> <strong>${e.value}</strong>
                </div>
            </c:forEach>
        </div></div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="card kpi h-100"><div class="card-body">
            <div class="kpi-libelle">Modèle de risque de retard</div>
            <c:choose>
                <c:when test="${not empty modele}">
                    <div class="kpi-valeur">F1 ${f:ratio(modele.f1Modele)}</div>
                    <div class="small text-muted">meilleure baseline : ${f:ratio(modele.f1Baseline)}</div>
                </c:when>
                <c:otherwise><div class="text-muted">aucun modèle entraîné</div></c:otherwise>
            </c:choose>
            <a class="small" href="<c:url value='/admin/modele'/>">Piloter le modèle →</a>
        </div></div>
    </div>
</div>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card h-100"><div class="card-body">
            <h2 class="h5">Chiffre d'affaires HT par mois</h2>
            <canvas id="graphiqueMois" height="130" role="img" aria-label="Chiffre d'affaires par mois"
                    data-libelles="<c:out value='${libellesMoisJson}'/>" data-valeurs="<c:out value='${valeursMoisJson}'/>"></canvas>
            <details class="mt-2 small">
                <summary>Voir les valeurs</summary>
                <table class="table table-sm mt-2 mb-0">
                    <c:forEach var="m" items="${caMois}">
                        <tr><td>${f:mois(m.key)}</td><td class="text-end">${f:mad(m.value)}</td></tr>
                    </c:forEach>
                </table>
            </details>
        </div></div>
    </div>
    <div class="col-lg-4">
        <div class="card h-100"><div class="card-body">
            <h2 class="h5">Par catégorie</h2>
            <canvas id="graphiqueCategories" height="220" role="img" aria-label="Chiffre d'affaires par catégorie"
                    data-libelles="<c:out value='${libellesCategoriesJson}'/>" data-valeurs="<c:out value='${valeursCategoriesJson}'/>"></canvas>
            <table class="table table-sm mt-3 mb-0 small">
                <c:forEach var="c" items="${caCategories}">
                    <tr><td><c:out value="${c.key}"/></td><td class="text-end">${f:mad(c.value)}</td></tr>
                </c:forEach>
                <c:if test="${empty caCategories}"><tr><td class="text-muted">Aucune facture cette année.</td></tr></c:if>
            </table>
        </div></div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
