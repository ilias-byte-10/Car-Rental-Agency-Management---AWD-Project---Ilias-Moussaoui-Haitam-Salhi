<%@ tag body-content="empty" pageEncoding="UTF-8" description="Statut d'un véhicule : couleur ET texte" %>
<%@ attribute name="statut" required="true" type="ma.uir.awd.model.StatutVehicule" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<span class="badge-statut statut-${statut}"><c:out value="${fn:toUpperCase(statut.libelle)}"/></span>
