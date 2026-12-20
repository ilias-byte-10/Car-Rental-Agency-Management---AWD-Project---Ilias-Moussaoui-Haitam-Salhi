package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.apache.struts2.ServletActionContext;

/**
 * Protection CSRF : un jeton aléatoire est placé en session et recopié dans chaque formulaire
 * (champ caché « csrf ») ; toute requête POST sans le bon jeton est refusée.
 */
public class CsrfInterceptor extends AbstractInterceptor {

    private static final long serialVersionUID = 1L;

    public static final String CLE = "csrf";
    private static final SecureRandom ALEA = new SecureRandom();

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        String jeton = (String) session.get(CLE);
        if (jeton == null) {
            byte[] octets = new byte[32];
            ALEA.nextBytes(octets);
            jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
            session.put(CLE, jeton);
        }
        HttpServletRequest req = ServletActionContext.getRequest();
        if (req != null && "POST".equalsIgnoreCase(req.getMethod())) {
            String recu = req.getParameter(CLE);
            if (recu == null || !MessageDigest.isEqual(recu.getBytes(StandardCharsets.UTF_8),
                    jeton.getBytes(StandardCharsets.UTF_8))) {
                return ActionBase.INTERDIT;
            }
        }
        return invocation.invoke();
    }
}
