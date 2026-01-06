/**
 * Service client SOAP utilisant KSOAP2 pour Android.
 * Gère la communication avec le service Web SOAP distant.
 *
 * @author Ilyas MICHICH
 * @version 1.0
 * @since 2024
 */
package com.example.soap_project2.ws

import android.util.Log
import com.example.soap_project2.beans.CompteBancaire
import com.example.soap_project2.beans.CategorieCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.*

/**
 * Service de communication SOAP avec le backend bancaire.
 * Utilise la bibliothèque KSOAP2 pour les appels SOAP.
 *
 * @author Ilyas MICHICH
 */
class ServiceSoap {
    
    /** Espace de noms du service Web SOAP */
    private val espaceNoms = "http://ws.demo.example.org/"
    
    /** URL du point de terminaison SOAP */
    private val urlServiceSoap = "http://192.168.1.48:8080/services/ws"

    /** Nom de la méthode pour récupérer tous les comptes */
    private val methodeRecupererComptes = "getComptes"
    
    /** Nom de la méthode pour créer un compte */
    private val methodeCreerCompte = "createCompte"
    
    /** Nom de la méthode pour supprimer un compte */
    private val methodeSupprimerCompte = "deleteCompte"

    /**
     * Récupère la liste de tous les comptes bancaires.
     *
     * @return Liste des comptes ou liste vide en cas d'erreur
     */
    fun recupererTousLesComptes(): List<CompteBancaire> {
        val listeComptes = mutableListOf<CompteBancaire>()
        val requeteSoap = SoapObject(espaceNoms, methodeRecupererComptes)
        val enveloppeSoap = SoapSerializationEnvelope(SoapEnvelope.VER11)
        enveloppeSoap.dotNet = false
        enveloppeSoap.setOutputSoapObject(requeteSoap)

        try {
            val transportHttp = HttpTransportSE(urlServiceSoap)
            transportHttp.debug = true
            transportHttp.call("", enveloppeSoap)
            
            if (enveloppeSoap.bodyIn is org.ksoap2.SoapFault) {
                val messageErreur = (enveloppeSoap.bodyIn as org.ksoap2.SoapFault).faultstring
                Log.e("ILYAS_SOAP_ERREUR", "Erreur serveur SOAP : $messageErreur")
                return emptyList()
            }
            
            val reponse = enveloppeSoap.bodyIn as SoapObject

            for (index in 0 until reponse.propertyCount) {
                val propriete = reponse.getProperty(index)
                if (propriete is SoapObject) {
                    val compteBancaire = convertirSoapEnCompte(propriete)
                    listeComptes.add(compteBancaire)
                }
            }
            Log.i("ILYAS_SOAP", "Récupération réussie de ${listeComptes.size} comptes")
        } catch (erreur: Exception) {
            Log.e("ILYAS_SOAP_ERREUR", "Exception lors de la récupération: ${erreur.message}")
            erreur.printStackTrace()
        }
        return listeComptes
    }

    /**
     * Crée un nouveau compte bancaire via le service SOAP.
     *
     * @param montantSolde Solde initial du compte
     * @param categorieCompte Type du compte
     * @return true si création réussie, false sinon
     */
    fun ajouterCompte(montantSolde: Double, categorieCompte: CategorieCompte): Boolean {
        val requeteSoap = SoapObject(espaceNoms, methodeCreerCompte)
        requeteSoap.addProperty("solde", montantSolde.toString())
        requeteSoap.addProperty("type", categorieCompte.name)

        val enveloppeSoap = SoapSerializationEnvelope(SoapEnvelope.VER11)
        enveloppeSoap.dotNet = false
        enveloppeSoap.setOutputSoapObject(requeteSoap)

        return try {
            val transportHttp = HttpTransportSE(urlServiceSoap)
            transportHttp.call("", enveloppeSoap)
            Log.i("ILYAS_SOAP", "Compte créé avec succès - Solde: $montantSolde DH")
            true
        } catch (erreur: Exception) {
            Log.e("ILYAS_SOAP_ERREUR", "Échec création compte: ${erreur.message}")
            erreur.printStackTrace()
            false
        }
    }

    /**
     * Supprime un compte bancaire via le service SOAP.
     *
     * @param identifiantCompte ID du compte à supprimer
     * @return true si suppression réussie, false sinon
     */
    fun retirerCompte(identifiantCompte: Long): Boolean {
        val requeteSoap = SoapObject(espaceNoms, methodeSupprimerCompte)
        requeteSoap.addProperty("id", identifiantCompte)

        val enveloppeSoap = SoapSerializationEnvelope(SoapEnvelope.VER11)
        enveloppeSoap.dotNet = false
        enveloppeSoap.setOutputSoapObject(requeteSoap)

        return try {
            val transportHttp = HttpTransportSE(urlServiceSoap)
            transportHttp.call("", enveloppeSoap)
            Log.i("ILYAS_SOAP", "Compte N°$identifiantCompte supprimé avec succès")
            true
        } catch (erreur: Exception) {
            Log.e("ILYAS_SOAP_ERREUR", "Échec suppression compte: ${erreur.message}")
            erreur.printStackTrace()
            false
        }
    }

    /**
     * Convertit un objet SOAP en objet CompteBancaire.
     *
     * @param objetSoap Objet SOAP à convertir
     * @return CompteBancaire créé à partir des données SOAP
     */
    private fun convertirSoapEnCompte(objetSoap: SoapObject): CompteBancaire {
        val identifiant = objetSoap.obtenirProprieteSecurisee("id").toLongOrNull()
        val montantSolde = objetSoap.obtenirProprieteSecurisee("solde").toDoubleOrNull() ?: 0.0
        val chaineDate = objetSoap.obtenirProprieteSecurisee("dateCreation")

        // Parsing robuste de la date (format yyyy-MM-dd)
        val dateOuverture = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(chaineDate.take(10))
        } catch (erreur: Exception) { 
            Date() 
        }

        val chaineCategorie = objetSoap.obtenirProprieteSecurisee("type")
        val categorieCompte = try { 
            CategorieCompte.valueOf(chaineCategorie) 
        } catch (erreur: Exception) { 
            CategorieCompte.COURANT 
        }

        return CompteBancaire(identifiant, montantSolde, dateOuverture ?: Date(), categorieCompte)
    }

    /**
     * Extension pour récupérer une propriété SOAP de manière sécurisée.
     *
     * @param nomPropriete Nom de la propriété à récupérer
     * @return Valeur de la propriété ou chaîne vide si erreur
     */
    private fun SoapObject.obtenirProprieteSecurisee(nomPropriete: String): String {
        return try {
            if (this.hasProperty(nomPropriete)) {
                this.getProperty(nomPropriete).toString()
            } else { "" }
        } catch (erreur: Exception) { "" }
    }
}
