/**
 * Classe de données représentant un compte bancaire.
 * Modèle de données pour l'application client SOAP.
 *
 * @author Ilyas MICHICH
 * @version 1.0
 * @since 2024
 */
package com.example.soap_project2.beans

import java.util.Date

/**
 * Data class représentant un compte bancaire.
 *
 * @property identifiant Identifiant unique du compte
 * @property montantSolde Solde actuel du compte en dirhams
 * @property dateOuverture Date d'ouverture du compte
 * @property categorieCompte Type/catégorie du compte
 *
 * @author Ilyas MICHICH
 */
data class CompteBancaire(
    val identifiant: Long?,
    val montantSolde: Double,
    val dateOuverture: Date,
    val categorieCompte: CategorieCompte
)
