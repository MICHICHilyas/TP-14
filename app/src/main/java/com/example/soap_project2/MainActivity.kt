/**
 * Activité principale de l'application Android client SOAP.
 * Gère l'interface utilisateur et les interactions avec le service SOAP.
 *
 * @author Ilyas MICHICH
 * @version 1.0
 * @since 2024
 */
package com.example.soap_project2

import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.soap_project2.adapter.AdaptateurCompte
import com.example.soap_project2.beans.CategorieCompte
import com.example.soap_project2.beans.CompteBancaire
import com.example.soap_project2.ws.ServiceSoap

/**
 * Activité principale affichant la liste des comptes bancaires.
 * Permet d'ajouter et supprimer des comptes via le service SOAP.
 *
 * @author Ilyas MICHICH
 */
class MainActivity : AppCompatActivity() {

    /** RecyclerView pour afficher la liste des comptes */
    private lateinit var listeVueRecyclage: RecyclerView
    
    /** Bouton flottant pour ajouter un nouveau compte */
    private lateinit var boutonAjouter: ExtendedFloatingActionButton
    
    /** Adaptateur pour gérer les éléments de la liste */
    private val adaptateurListe = AdaptateurCompte()
    
    /** Service SOAP pour communiquer avec le backend */
    private val serviceBancaire = ServiceSoap()

    /**
     * Méthode appelée lors de la création de l'activité.
     * Initialise les vues et charge les données initiales.
     *
     * @param savedInstanceState État sauvegardé de l'activité
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialisation des composants visuels
        listeVueRecyclage = findViewById(R.id.recyclerView)
        boutonAjouter = findViewById(R.id.fabAdd)

        configurerListeRecyclage()

        boutonAjouter.setOnClickListener { afficherDialogueAjout() }

        // Chargement des données au démarrage
        chargerDonnees()
    }

    /**
     * Configure le RecyclerView avec son adaptateur et son layout manager.
     */
    private fun configurerListeRecyclage() {
        listeVueRecyclage.layoutManager = LinearLayoutManager(this)
        listeVueRecyclage.adapter = adaptateurListe

        // Gestionnaire de clic sur le bouton supprimer
        adaptateurListe.surClicSuppression = { compteBancaire ->
            confirmerSuppression(compteBancaire)
        }
    }

    /**
     * Charge les données depuis le service SOAP distant.
     */
    private fun chargerDonnees() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val listeComptes = serviceBancaire.recupererTousLesComptes()
                withContext(Dispatchers.Main) {
                    if (listeComptes.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity, 
                            "[Ilyas MICHICH] Aucun compte bancaire disponible", 
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    adaptateurListe.mettreAJourComptes(listeComptes)
                }
            } catch (erreur: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity, 
                        "[Ilyas MICHICH] Erreur de connexion: ${erreur.message}", 
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /**
     * Affiche la boîte de dialogue pour créer un nouveau compte.
     */
    private fun afficherDialogueAjout() {
        val vueDialogue = layoutInflater.inflate(R.layout.popup, null)

        MaterialAlertDialogBuilder(this)
            .setTitle("Nouveau Compte Bancaire - Ilyas MICHICH")
            .setView(vueDialogue)
            .setPositiveButton("Créer") { _, _ ->
                val champSolde = vueDialogue.findViewById<TextInputEditText>(R.id.etSolde)
                val radioCompteCourant = vueDialogue.findViewById<RadioButton>(R.id.radioCourant)

                val texteSolde = champSolde.text.toString()
                if (texteSolde.isNotEmpty()) {
                    val montantSolde = texteSolde.toDoubleOrNull() ?: 0.0
                    val categorieCompte = if (radioCompteCourant.isChecked) 
                        CategorieCompte.COURANT else CategorieCompte.EPARGNE

                    creerNouveauCompte(montantSolde, categorieCompte)
                } else {
                    Toast.makeText(this, "[Ilyas MICHICH] Veuillez saisir un montant valide", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * Crée un nouveau compte via le service SOAP.
     *
     * @param montantSolde Solde initial du compte
     * @param categorieCompte Type du compte à créer
     */
    private fun creerNouveauCompte(montantSolde: Double, categorieCompte: CategorieCompte) {
        lifecycleScope.launch(Dispatchers.IO) {
            val operationReussie = serviceBancaire.ajouterCompte(montantSolde, categorieCompte)
            withContext(Dispatchers.Main) {
                if (operationReussie) {
                    Toast.makeText(
                        this@MainActivity, 
                        "[Ilyas MICHICH] Compte bancaire créé avec succès!", 
                        Toast.LENGTH_SHORT
                    ).show()
                    chargerDonnees()
                } else {
                    Toast.makeText(
                        this@MainActivity, 
                        "[Ilyas MICHICH] Échec de la création du compte", 
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    /**
     * Affiche une confirmation avant la suppression d'un compte.
     *
     * @param compteBancaire Compte à supprimer
     */
    private fun confirmerSuppression(compteBancaire: CompteBancaire) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Confirmation de suppression")
            .setMessage("[Ilyas MICHICH] Confirmer la suppression du compte N°${compteBancaire.identifiant} ?")
            .setPositiveButton("Supprimer") { _, _ ->
                supprimerCompte(compteBancaire)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * Supprime un compte via le service SOAP.
     *
     * @param compteBancaire Compte à supprimer
     */
    private fun supprimerCompte(compteBancaire: CompteBancaire) {
        lifecycleScope.launch(Dispatchers.IO) {
            if (compteBancaire.identifiant != null) {
                val operationReussie = serviceBancaire.retirerCompte(compteBancaire.identifiant)
                withContext(Dispatchers.Main) {
                    if (operationReussie) {
                        adaptateurListe.enleverCompte(compteBancaire)
                        Toast.makeText(
                            this@MainActivity, 
                            "[Ilyas MICHICH] Compte supprimé avec succès", 
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity, 
                            "[Ilyas MICHICH] Erreur lors de la suppression", 
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}
