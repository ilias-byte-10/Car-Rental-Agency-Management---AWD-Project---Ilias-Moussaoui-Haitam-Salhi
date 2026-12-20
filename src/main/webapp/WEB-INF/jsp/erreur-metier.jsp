<c:set var="titre" value="Opération refusée"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<div class="text-center py-5">
    <i class="bi bi-hand-thumbs-down display-1 text-maintenance"></i>
    <h1 class="h3 mt-3">Opération refusée</h1>
    <p class="lead"><c:out value="${exception.message}"/></p>
    <p class="text-muted small">Aucune modification n'a été enregistrée.</p>
    <a class="btn btn-uir" href="javascript:history.back()">Revenir</a>
</div>

<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
