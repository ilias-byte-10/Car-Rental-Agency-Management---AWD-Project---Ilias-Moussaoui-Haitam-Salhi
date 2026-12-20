<%@ tag body-content="empty" pageEncoding="UTF-8" description="Photo d'un véhicule, ou une icône s'il n'en a pas" %>
<%@ attribute name="vehicule" required="true" type="ma.uir.awd.model.Vehicule" %>
<%@ attribute name="taille" required="false" description="carte (défaut) ou mini" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="classe" value="${taille == 'mini' ? 'photo-mini' : 'photo-carte'}"/>
<c:choose>
    <c:when test="${not empty vehicule.photo}">
        <%-- photo locale (img/vehicules/…) ou URL complète saisie par l'agent --%>
        <c:choose>
            <c:when test="${fn:startsWith(vehicule.photo, 'http://') or fn:startsWith(vehicule.photo, 'https://')}">
                <c:set var="src" value="${vehicule.photo}"/>
            </c:when>
            <c:otherwise><c:url var="src" value="/${vehicule.photo}"/></c:otherwise>
        </c:choose>
        <img class="${classe}" src="${fn:escapeXml(src)}" loading="lazy" referrerpolicy="no-referrer"
             alt="${fn:escapeXml(vehicule.marque)} ${fn:escapeXml(vehicule.modele)}">
    </c:when>
    <c:otherwise>
        <div class="${classe} photo-absente" role="img" aria-label="Pas de photo"><i class="bi bi-car-front"></i></div>
    </c:otherwise>
</c:choose>
