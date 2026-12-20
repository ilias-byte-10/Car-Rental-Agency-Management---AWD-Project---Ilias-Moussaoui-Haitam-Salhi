${pageContext.response.setStatus(403)}
<c:set var="titre" value="Accès interdit"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="text-center py-5">
    <i class="bi bi-shield-lock display-1 text-retard"></i>
    <h1 class="h3 mt-3">Accès interdit</h1>
    <p class="text-muted">Votre rôle ne permet pas d'ouvrir cette page, ou le formulaire a expiré (jeton de sécurité invalide).</p>
    <a class="btn btn-uir" href="<c:url value='/accueil'/>">Retour à l'accueil</a>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
