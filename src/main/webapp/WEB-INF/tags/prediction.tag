<%@ tag body-content="empty" pageEncoding="UTF-8" description="Sortie ML : badge violet, toujours étiqueté « Prédiction »" %>
<%@ attribute name="prediction" required="true" type="ma.uir.awd.metier.ml.PredictionRisque" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<span class="badge-statut badge-prediction${prediction.eleve ? ' prediction-eleve' : ''}"
      title="Probabilité de retour en retard estimée par le modèle Random Forest (seuil de décision : ${prediction.seuil})">
    <i class="bi bi-cpu"></i> <c:out value="${prediction.libelle}"/>
</span>
