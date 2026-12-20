package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import ma.uir.awd.model.Role;
import org.apache.struts2.ServletActionContext;

/**
 * Intercepteur de rôles : chaque package Struts (client, agent, admin) déclare les rôles admis.
 * <ul>
 *   <li>pas de session → résultat « login » (l'URL demandée est retenue pour y revenir après connexion) ;</li>
 *   <li>mauvais rôle → résultat « interdit » (page 403).</li>
 * </ul>
 * Paramètre : roles="CLIENT" ou roles="AGENT,ADMIN". Sans paramètre : session seule exigée.
 */
public class RoleInterceptor extends AbstractInterceptor {

    private static final long serialVersionUID = 1L;

    public static final String APRES_CONNEXION = "apresConnexion";

    private Set<Role> roles = EnumSet.noneOf(Role.class);

    public void setRoles(String liste) {
        Set<Role> r = EnumSet.noneOf(Role.class);
        for (String s : liste.split(",")) {
            if (!s.isBlank()) {
                r.add(Role.valueOf(s.trim()));
            }
        }
        this.roles = r;
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        UtilisateurSession u = (UtilisateurSession) session.get(UtilisateurSession.CLE);
        if (u == null) {
            memoriserUrl(session);
            return "login";
        }
        if (!roles.isEmpty() && !roles.contains(u.getRole())) {
            return ActionBase.INTERDIT;
        }
        return invocation.invoke();
    }

    /** Retient l'URL d'une page (GET) pour y revenir après la connexion ; toujours un chemin interne. */
    private static void memoriserUrl(Map<String, Object> session) {
        HttpServletRequest req = ServletActionContext.getRequest();
        if (req != null && "GET".equalsIgnoreCase(req.getMethod())) {
            String chemin = req.getRequestURI().substring(req.getContextPath().length());
            String query = req.getQueryString();
            session.put(APRES_CONNEXION, query == null ? chemin : chemin + "?" + query);
        }
    }
}
