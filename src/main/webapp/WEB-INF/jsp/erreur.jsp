${pageContext.response.setStatus(500)}
<c:set var="titre" value="Erreur"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="text-center py-5">
    <i class="bi bi-exclamation-octagon display-1 text-retard"></i>
    <h1 class="h3 mt-3">Une erreur est survenue</h1>
    <p class="text-muted">L'opération n'a pas été enregistrée. Réessayez ; si le problème persiste, contactez l'agence.</p>
    <a class="btn btn-uir" href="<c:url value='/accueil'/>">Retour à l'accueil</a>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
