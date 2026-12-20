<c:set var="titre" value="Modèle ML"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="m" value="${metriques}"/>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0"><i class="bi bi-cpu"></i> Modèle de risque de retard</h1>
    <form method="post" action="<c:url value='/admin/reentrainer'/>"
          data-confirmer="Réentraîner le modèle sur toutes les locations terminées ? (quelques secondes)">
        <ui:csrf/>
        <button class="btn btn-uir" type="submit" data-attente="Entraînement en cours…"><i class="bi bi-arrow-repeat"></i> Réentraîner</button>
    </form>
</div>

<p class="text-muted">Classification binaire : au pick-up, probabilité que la location se termine en retard.
    Random Forest (Smile 3.1.1), split temporel 80 / 20 (le test porte sur les locations les plus récentes),
    comparé à deux baselines. Le modèle est chargé une fois au démarrage et utilisé tel quel jusqu'au prochain réentraînement.</p>

<c:choose>
    <c:when test="${empty m}">
        <div class="alert alert-warning">Aucun modèle n'a encore été entraîné : cliquez sur « Réentraîner ».</div>
    </c:when>
    <c:otherwise>
        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <div class="card kpi h-100"><div class="card-body">
                    <div class="kpi-libelle">Dernier entraînement</div>
                    <div class="fw-semibold">${f:dateHeure(m.entraineLe)}</div>
                    <div class="small text-muted"><c:out value="${m.algorithme}"/></div>
                    <div class="small">${f:entier(m.nbTrain)} locations d'entraînement · ${f:entier(m.nbTest)} de test</div>
                    <div class="small">${pret ? 'Chargé en mémoire' : 'Non chargé'}</div>
                </div></div>
            </div>
            <div class="col-md-4">
                <div class="card kpi h-100"><div class="card-body">
                    <div class="kpi-libelle">F1 sur le test</div>
                    <div class="kpi-valeur">${f:ratio(m.f1Modele)}</div>
                    <c:choose>
                        <c:when test="${m.meilleurQueBaseline}">
                            <span class="text-success small"><i class="bi bi-check-circle-fill"></i> bat la meilleure baseline (${f:ratio(m.f1Baseline)})</span>
                        </c:when>
                        <c:otherwise>
                            <span class="texte-retard small"><i class="bi bi-x-circle-fill"></i> ne bat pas la baseline (${f:ratio(m.f1Baseline)})</span>
                        </c:otherwise>
                    </c:choose>
                </div></div>
            </div>
            <div class="col-md-4">
                <div class="card kpi h-100"><div class="card-body">
                    <div class="kpi-libelle">Taux de retard réel (test)</div>
                    <div class="kpi-valeur">${f:pct(m.tauxRetardTest)}</div>
                    <div class="small text-muted">seuil de décision : ${f:ratio(m.seuil)} (choisi sur une validation interne)</div>
                </div></div>
            </div>
        </div>

        <div class="row g-4">
            <div class="col-lg-7">
                <h2 class="h5">Modèle face aux baselines (jeu de test jamais vu)</h2>
                <div class="table-responsive card">
                    <table class="table align-middle mb-0">
                        <thead class="table-light"><tr><th></th><th class="text-end">Précision</th><th class="text-end">Rappel</th><th class="text-end">F1</th></tr></thead>
                        <tbody>
                        <tr class="ligne-modele">
                            <th><span class="badge-statut badge-prediction">Random Forest</span></th>
                            <td class="text-end">${f:ratio(m.precision)}</td>
                            <td class="text-end">${f:ratio(m.rappel)}</td>
                            <td class="text-end fw-bold">${f:ratio(m.f1Modele)}</td>
                        </tr>
                        <tr>
                            <th>Règle « client déjà en retard une fois »</th>
                            <td class="text-end">${f:ratio(m.precisionRegle)}</td>
                            <td class="text-end">${f:ratio(m.rappelRegle)}</td>
                            <td class="text-end">${f:ratio(m.f1Regle)}</td>
                        </tr>
                        <tr>
                            <th>Classe majoritaire (« jamais en retard »)</th>
                            <td class="text-end">—</td>
                            <td class="text-end">${f:ratio(0)}</td>
                            <td class="text-end">${f:ratio(m.f1Majoritaire)}</td>
                        </tr>
                        </tbody>
                    </table>
                </div>
                <p class="small text-muted mt-2">Accuracy du modèle : ${f:ratio(m.accuracy)}. Avec ~1 retard sur 4, l'accuracy
                    seule est trompeuse : on compare donc le F1 de la classe « retard ».</p>
            </div>
            <div class="col-lg-5">
                <h2 class="h5">Importance des variables</h2>
                <c:forEach var="imp" items="${m.importances}">
                    <div class="small d-flex justify-content-between"><span><c:out value="${imp.key}"/></span><span>${f:pct(imp.value / 100)}</span></div>
                    <div class="progress mb-2" style="height: 8px" role="progressbar" aria-label="${fn:escapeXml(imp.key)}">
                        <div class="progress-bar barre-importance" style="width: ${imp.value}%"></div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<h2 class="h5 mt-4">Historique des entraînements</h2>
<div class="table-responsive card">
    <table class="table table-sm align-middle mb-0">
        <thead class="table-light"><tr><th>Date</th><th>Algorithme</th><th class="text-end">Train / test</th>
            <th class="text-end">F1 modèle</th><th class="text-end">F1 baseline</th><th class="text-end">Accuracy</th><th>Actif</th></tr></thead>
        <tbody>
        <c:forEach var="h" items="${historique}">
            <tr>
                <td>${f:dateHeure(h.entraineLe)}</td>
                <td class="small"><c:out value="${h.algorithme}"/></td>
                <td class="text-end">${h.nbTrain} / ${h.nbTest}</td>
                <td class="text-end">${f:ratio(h.f1Modele)}</td>
                <td class="text-end">${f:ratio(h.f1Baseline)}</td>
                <td class="text-end">${f:ratio(h.accuracy)}</td>
                <td>${h.actif ? '✔' : ''}</td>
            </tr>
        </c:forEach>
        <c:if test="${empty historique}"><tr><td colspan="7" class="text-muted">Aucun entraînement.</td></tr></c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
