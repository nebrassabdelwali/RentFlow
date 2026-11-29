package ma.rentflow.util;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static ma.rentflow.util.Constantes.*;

/**
 * Limite les tentatives de connexion : 5 échecs consécutifs = blocage de 15 minutes,
 * clé = email normalisé + adresse IP. État en mémoire (perdu au redémarrage, non partagé
 * entre serveurs : limite assumée, voir rapport).
 * Le nettoyage des entrées expirées se fait au fil des appels : aucun thread à arrêter.
 */
public final class LoginThrottle {

    /** Même message que le compte existe ou non. */
    public static final String MESSAGE_BLOCAGE =
            "Trop de tentatives de connexion. Veuillez réessayer dans quelques minutes.";

    private record Entree(int echecs, long dernierEchec, long bloqueJusqua) {
    }

    private static final ConcurrentHashMap<String, Entree> ENTREES = new ConcurrentHashMap<>();
    private static final AtomicLong PROCHAIN_NETTOYAGE = new AtomicLong(0);

    private LoginThrottle() {
    }

    public static boolean estBloque(String email, String ip) {
        long maintenant = System.currentTimeMillis();
        nettoyerSiNecessaire(maintenant);
        Entree e = ENTREES.get(cle(email, ip));
        return e != null && e.bloqueJusqua() > maintenant;
    }

    public static void enregistrerEchec(String email, String ip) {
        long maintenant = System.currentTimeMillis();
        nettoyerSiNecessaire(maintenant);
        String cle = cle(email, ip);
        if (ENTREES.size() >= THROTTLE_MAX_ENTREES) {
            nettoyer(maintenant);
            // Table toujours pleine (attaque par emails aléatoires) : on n'ajoute rien, pour borner la mémoire.
            if (ENTREES.size() >= THROTTLE_MAX_ENTREES && !ENTREES.containsKey(cle)) {
                return;
            }
        }
        ENTREES.compute(cle, (k, ancien) -> {
            if (ancien == null || expiree(ancien, maintenant)) {
                return new Entree(1, maintenant, 0L);
            }
            int echecs = ancien.echecs() + 1;
            long bloque = echecs >= THROTTLE_MAX_ECHECS ? maintenant + THROTTLE_DUREE_MS : ancien.bloqueJusqua();
            return new Entree(echecs, maintenant, bloque);
        });
    }

    public static void reinitialiser(String email, String ip) {
        ENTREES.remove(cle(email, ip));
    }

    private static boolean expiree(Entree e, long maintenant) {
        if (e.bloqueJusqua() > 0L) {
            return maintenant >= e.bloqueJusqua();
        }
        return maintenant - e.dernierEchec() >= THROTTLE_DUREE_MS;
    }

    private static void nettoyerSiNecessaire(long maintenant) {
        long prochain = PROCHAIN_NETTOYAGE.get();
        if (maintenant >= prochain && PROCHAIN_NETTOYAGE.compareAndSet(prochain, maintenant + 60_000L)) {
            nettoyer(maintenant);
        }
    }

    private static void nettoyer(long maintenant) {
        ENTREES.entrySet().removeIf(entree -> expiree(entree.getValue(), maintenant));
    }

    private static String cle(String email, String ip) {
        String e = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (e.length() > EMAIL_LONGUEUR_MAX) {
            e = e.substring(0, EMAIL_LONGUEUR_MAX); // évite des clés énormes
        }
        return e + "|" + (ip == null ? "inconnue" : ip);
    }
}