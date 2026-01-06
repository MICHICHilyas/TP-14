/**
 * Adaptateur RecyclerView pour l'affichage des comptes bancaires.
 * Gère la liaison des données avec les vues de la liste.
 *
 * @author Ilyas MICHICH
 * @version 1.0
 * @since 2024
 */
package com.example.soap_project2.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.soap_project2.R
import com.example.soap_project2.beans.CompteBancaire
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adaptateur pour afficher les comptes bancaires dans un RecyclerView.
 * Gère les événements de clic pour la suppression.
 *
 * @author Ilyas MICHICH
 */
class AdaptateurCompte : RecyclerView.Adapter<AdaptateurCompte.VueCompte>() {
    
    /** Liste mutable des comptes bancaires */
    private var listeComptesBancaires = mutableListOf<CompteBancaire>()
    
    /** Callback pour le clic sur le bouton de suppression */
    var surClicSuppression: ((CompteBancaire) -> Unit)? = null

    /**
     * Met à jour la liste complète des comptes.
     *
     * @param nouvelleListeComptes Nouvelle liste de comptes à afficher
     */
    fun mettreAJourComptes(nouvelleListeComptes: List<CompteBancaire>) {
        listeComptesBancaires.clear()
        listeComptesBancaires.addAll(nouvelleListeComptes)
        notifyDataSetChanged()
    }

    /**
     * Retire un compte de la liste affichée.
     *
     * @param compteBancaire Compte à retirer
     */
    fun enleverCompte(compteBancaire: CompteBancaire) {
        val position = listeComptesBancaires.indexOfFirst { it.identifiant == compteBancaire.identifiant }
        if (position != -1) {
            listeComptesBancaires.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(conteneurParent: ViewGroup, typeVue: Int): VueCompte {
        val vueElement = LayoutInflater.from(conteneurParent.context).inflate(R.layout.item, conteneurParent, false)
        return VueCompte(vueElement)
    }

    override fun onBindViewHolder(detenteurVue: VueCompte, position: Int) {
        detenteurVue.lierDonnees(listeComptesBancaires[position])
    }

    override fun getItemCount() = listeComptesBancaires.size

    /**
     * ViewHolder pour les éléments de compte bancaire.
     *
     * @param vueElement Vue racine de l'élément
     */
    inner class VueCompte(vueElement: View) : RecyclerView.ViewHolder(vueElement) {
        private val texteIdentifiant: TextView = vueElement.findViewById(R.id.textId)
        private val texteMontant: TextView = vueElement.findViewById(R.id.textSolde)
        private val etiquetteCategorie: Chip = vueElement.findViewById(R.id.textType)
        private val texteDateOuverture: TextView = vueElement.findViewById(R.id.textDate)
        private val boutonSupprimer: ImageButton = vueElement.findViewById(R.id.btnDelete)

        /**
         * Lie les données d'un compte aux vues.
         *
         * @param compteBancaire Compte à afficher
         */
        fun lierDonnees(compteBancaire: CompteBancaire) {
            texteIdentifiant.text = "Compte Bancaire N° ${compteBancaire.identifiant}"
            texteMontant.text = "${compteBancaire.montantSolde} DH"
            etiquetteCategorie.text = compteBancaire.categorieCompte.name

            val formateurDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            texteDateOuverture.text = "Ouvert le : ${formateurDate.format(compteBancaire.dateOuverture)}"

            boutonSupprimer.setOnClickListener {
                surClicSuppression?.invoke(compteBancaire)
            }
        }
    }
}
