package projet_frais;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.Date;
import java.util.*;

/**
 *
 * @author tboyer
 */
public class AccesBDD {
    
    private Connection connexion;
    

    /**
     *Connexion à la BDD
     */
    public AccesBDD(){
    Properties config = new Properties();
        try (FileInputStream fichier =
                new FileInputStream("config.properties")){
        // Lecture de la configuration
        config.load(fichier);
        
        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");
        
        // Ouverture de la connexion
        connexion = DriverManager.getConnection(
                url,
                user,
                password
        );
        
        System.out.println("Connexion réussie !");
        } catch (IOException e){
            System.out.println(
                    "Erreur de lecture du fichier de configuration : "
                    + e.getMessage()
            );
        } catch (SQLException e){
            System.out.println(
                    "Erreur SQL : " + e.getMessage()
            );
        }
   }
    
    /**
     *
     * @return la connexion
     */
    public Connection getConnection(){
       return connexion;
   }

    /**
     *
     * @return Renvoie les visiteurs dans la BDD
     */
   public ResultSet getlesVisiteurs(){
       ResultSet result = null;
       Statement statement;
       String sql = "SELECT * FROM visiteur";
        try {
            statement = connexion.createStatement();
            result = statement.executeQuery(sql);
            return result;
        }
        catch (SQLException ex) {
            Logger.getLogger(AccesBDD.class.getName()).log(Level.SEVERE, null, ex);
        }
       return result;
   }
   

    /**
     * 
     * @param id id du visiteur
     * @return Renvoie un visiteur dans la BDD
     */
   public ResultSet getVisiteur(String id){
       ResultSet result = null;
       String sql = "SELECT * FROM visiteur WHERE id = ?";
        try {
            PreparedStatement statement = connexion.prepareStatement(sql);
            statement.setString(1,id);
            result = statement.executeQuery();
            return result;
        }
        catch (SQLException ex) {
            Logger.getLogger(AccesBDD.class.getName()).log(Level.SEVERE, null, ex);
        }
       return result;
   }
   

    /**
     *Ajoute un visiteur dans la BDD
     * @param id id du visiteur
     * @param nom nom du visiteur
     * @param prenom prenom du visiteur
     * @param adresse adresse du visiteur
     * @param cp code postal
     * @param ville ville où habite
     * @param dateEmbauche date de début
     * @return Renvoie une ligne à ajouter dans la BDD
     */
   public int ajoutVisiteur(String id, String nom,String prenom,String adresse,String cp,String ville,Date dateEmbauche){
       String sql="INSERT INTO visiteur (id, nom, prenom, login, mdp, adresse, cp, ville, dateEmbauche) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
       int rowsInserted = 0;
       try {
            
            PreparedStatement statement = connexion.prepareStatement(sql);
            statement.setString(1, id);
            statement.setString(2, nom);
            statement.setString(3, prenom);
            statement.setString(4, genererLogin(prenom,nom));
            statement.setString(5, genererMDP().toString());
            statement.setString(6, adresse);
            statement.setString(7, cp);
            statement.setString(8, ville);
            statement.setDate(9, dateEmbauche);
            rowsInserted = statement.executeUpdate();
            return rowsInserted ;
        } catch (SQLException ex) {
            Logger.getLogger(AccesBDD.class.getName()).log(Level.SEVERE, null, ex);
        }
       return rowsInserted ;
   }
   

    /**
     * Génère un mot de passe aleatoire
     * @return Renvoie le mot de passe générer aléatoirement
     */
   public StringBuilder genererMDP(){
       String c = "abcdefghijklmnopqrstuvwxyz0123456789";
       Random r = new Random();
       StringBuilder mdp = new StringBuilder();
       for(int i=0;i<5;i=i+1){
           int n = r.nextInt(1,37);
           mdp.append(c.substring(n-1,n));
       }
       return mdp;
   }

    /**
     * Génère un login grâce à la première lettre du prenom et toutes les lettres du nom, si un login existe déjà on lui ajoute + 1 à la fin
     * @param prenom prenom Renvoie les visiteurs dans la BDD
     * @param nom nom du visiteur
     * @return Renvoie le login générer avec le nom et prénom
     * @throws SQLException SQL
     */
   public String genererLogin(String prenom, String nom) throws SQLException{
       String login = prenom.substring(0,1).toLowerCase()+nom.toLowerCase().replaceAll("\\s+", "");
       String loginCandidat = login;
       int compteur = 1;

       // Tant que le login existe dans la table visiteur, on ajoute un chiffre à la fin
       while (loginExiste(loginCandidat)) {
            loginCandidat = login + compteur;
            compteur++;
       }

    return loginCandidat;
   }
   
    // Vérifie si le login existe déjà dans la table visiteur
    private boolean loginExiste(String login) throws SQLException {
         String sql = "SELECT COUNT(*) FROM visiteur WHERE login = ?";
         try (PreparedStatement statement = connexion.prepareStatement(sql)) {
             statement.setString(1, login);
             try (ResultSet result = statement.executeQuery()) {
                 if (result.next()) {
                     return result.getInt(1) > 0;
                 }
             }
         }
         return false;
     }
    

    /**
     * Renvoie un utilisateur dans la BDD
     * @param login login de l'utilisateur
     * @param mdp mdp de l'utilisateur
     * @return Renvoie le login et mot de passe de l'utilisateur
     * @throws SQLException SQL
     */
    public ResultSet getUtilisateur(String login,String mdp)throws SQLException{
        String sql = "SELECT login, mdp FROM utilRH WHERE login = ? AND mdp = ?";
        PreparedStatement statement = connexion.prepareStatement(sql);
        statement.setString(1,login);
        statement.setString(2,mdp);
        return statement.executeQuery();
   }
    
}  