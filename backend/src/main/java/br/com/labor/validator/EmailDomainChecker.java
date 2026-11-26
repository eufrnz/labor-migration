package br.com.labor.validator;

import java.util.Hashtable;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Checks that an e-mail domain has MX or A records (the "dns" part of {@code email:rfc,dns}).
 * Network failures accept the address so that sign-ups are not blocked by DNS instability.
 */
@Component
public class EmailDomainChecker {

    private static final Logger log = LoggerFactory.getLogger(EmailDomainChecker.class);

    private final boolean enabled;
    private final Map<String, Boolean> cache = new ConcurrentHashMap<>();

    public EmailDomainChecker(@Value("${labor.validation.email-dns:true}") boolean enabled) {
        this.enabled = enabled;
    }

    public boolean acceptsMail(String domain) {
        return !enabled || cache.computeIfAbsent(domain.toLowerCase(Locale.ROOT), this::lookup);
    }

    private boolean lookup(String domain) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        env.put("com.sun.jndi.dns.timeout.initial", "2000");
        env.put("com.sun.jndi.dns.timeout.retries", "1");
        try {
            InitialDirContext context = new InitialDirContext(env);
            try {
                Attributes attributes = context.getAttributes("dns:/" + domain, new String[]{"MX", "A", "AAAA"});
                return attributes.size() > 0;
            } finally {
                context.close();
            }
        } catch (NameNotFoundException e) {
            return false;
        } catch (NamingException e) {
            log.debug("DNS lookup failed for {}: {}", domain, e.getClass().getSimpleName());
            return true;
        }
    }
}
