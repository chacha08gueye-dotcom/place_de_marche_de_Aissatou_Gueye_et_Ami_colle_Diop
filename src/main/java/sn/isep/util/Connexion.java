package sn.isep.util;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class Connexion {

  private static final Object VERROU = new Object();
  private static Pool pool;

  public static Connection obtenirConnexion() throws SQLException {
    return obtenirPool().obtenir();
  }

  private static Pool obtenirPool() throws SQLException {
    synchronized (VERROU) {
      if (pool == null) {
        pool = new Pool(lireConfiguration());
      }
      return pool;
    }
  }

  private static Configuration lireConfiguration() throws SQLException {
    Path fichier = Path.of("config.properties").toAbsolutePath();
    Properties proprietes = new Properties();
    try (InputStream flux = Files.newInputStream(fichier)) {
      proprietes.load(flux);
    } catch (IOException erreur) {
      throw new SQLException(
          "Impossible de lire " + fichier + ". Consultez config.properties.",
          erreur);
    }

    String url = lire(proprietes, "db.url");
    String utilisateur = lire(proprietes, "db.user");
    String motDePasse = proprietes.getProperty("db.password", "");
    int tailleMax = lireEntier(proprietes, "db.pool.max", 10);
    long delai = lireEntier(proprietes, "db.pool.timeout", 30000);
    if (tailleMax < 1 || delai < 1) {
      throw new SQLException(
          "db.pool.max et db.pool.timeout doivent être strictement positifs.");
    }
    return new Configuration(url, utilisateur, motDePasse,
        tailleMax, delai);
  }

  private static String lire(Properties proprietes, String cle)
      throws SQLException {
    String valeur = proprietes.getProperty(cle);
    if (valeur == null || valeur.isBlank()) {
      throw new SQLException("Propriété obligatoire manquante : " + cle);
    }
    return valeur;
  }

  private static int lireEntier(Properties proprietes, String cle,
      int defaut) throws SQLException {
    String valeur = proprietes.getProperty(cle);
    if (valeur == null || valeur.isBlank()) {
      return defaut;
    }
    try {
      return Integer.parseInt(valeur.trim());
    } catch (NumberFormatException erreur) {
      throw new SQLException("Valeur entière invalide pour " + cle, erreur);
    }
  }

  private static final class Configuration {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;
    private final int tailleMax;
    private final long delai;

    private Configuration(String url, String utilisateur,
        String motDePasse, int tailleMax, long delai) {
      this.url = url;
      this.utilisateur = utilisateur;
      this.motDePasse = motDePasse;
      this.tailleMax = tailleMax;
      this.delai = delai;
    }
  }

  private static final class Pool {
    private final Configuration configuration;
    private final BlockingQueue<Connection> disponibles;
    private int taille;

    private Pool(Configuration configuration) {
      this.configuration = configuration;
      this.disponibles = new ArrayBlockingQueue<>(configuration.tailleMax);
    }

    private Connection obtenir() throws SQLException {
      Connection candidat = disponibles.poll();
      if (candidat != null) {
        try {
          if (candidat.isValid(2)) {
            return creerProxy(candidat);
          }
        } catch (SQLException erreur) {
          // Le candidat est inutilisable : il sera fermé ci-dessous.
        }
        fermer(candidat);
        decrementerTaille();
      }

      synchronized (this) {
        if (taille < configuration.tailleMax) {
          taille++;
          try {
            return creerProxy(DriverManager.getConnection(
                configuration.url, configuration.utilisateur,
                configuration.motDePasse));
          } catch (SQLException erreur) {
            taille--;
            throw erreur;
          }
        }
      }

      try {
        Connection connexion = disponibles.poll(
            configuration.delai, TimeUnit.MILLISECONDS);
        if (connexion == null) {
          throw new SQLException(
              "Délai dépassé lors de l'attente d'une connexion.");
        }
        return creerProxy(connexion);
      } catch (InterruptedException erreur) {
        Thread.currentThread().interrupt();
        throw new SQLException(
            "Attente de connexion interrompue.", erreur);
      }
    }

    private void retourner(Connection connexion) {
      try {
        if (!connexion.isValid(2)) {
          fermer(connexion);
          decrementerTaille();
          return;
        }
        connexion.setAutoCommit(true);
        if (!disponibles.offer(connexion)) {
          fermer(connexion);
          decrementerTaille();
        }
      } catch (SQLException erreur) {
        fermer(connexion);
        decrementerTaille();
      }
    }

    private Connection creerProxy(Connection delegate) {
      InvocationHandler gestionnaire = new GestionnaireProxy(this, delegate);
      return (Connection) Proxy.newProxyInstance(
          Connection.class.getClassLoader(),
          new Class<?>[]{Connection.class}, gestionnaire);
    }

    private synchronized void decrementerTaille() {
      taille--;
    }

    private static void fermer(Connection connexion) {
      try {
        connexion.close();
      } catch (SQLException erreur) {
        // La connexion est déjà inutilisable.
      }
    }
  }

  private static final class GestionnaireProxy implements InvocationHandler {
    private final Pool pool;
    private final Connection delegate;
    private boolean retournee;

    private GestionnaireProxy(Pool pool, Connection delegate) {
      this.pool = pool;
      this.delegate = delegate;
    }

    @Override
    public Object invoke(Object proxy, Method methode, Object[] arguments)
        throws Throwable {
      if ("close".equals(methode.getName())) {
        if (!retournee) {
          retournee = true;
          pool.retourner(delegate);
        }
        return null;
      }
      if ("isClosed".equals(methode.getName())) {
        return retournee;
      }
      if ("unwrap".equals(methode.getName())) {
        return delegate.unwrap((Class<?>) arguments[0]);
      }
      if ("isWrapperFor".equals(methode.getName())) {
        return delegate.isWrapperFor((Class<?>) arguments[0]);
      }
      return methode.invoke(delegate, arguments);
    }
  }
}
