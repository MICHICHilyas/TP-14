/**
 * Énumération des catégories de comptes bancaires.
 * Définit les types de comptes disponibles dans l'application.
 *
 * @author Ilyas MICHICH
 * @version 1.0
 * @since 2024
 */
package com.example.soap_project2.beans

/**
 * Types de comptes bancaires supportés.
 *
 * @author Ilyas MICHICH
 */
enum class CategorieCompte {
    /** Compte courant pour les opérations quotidiennes */
    COURANT,
    
    /** Compte épargne pour la capitalisation */
    EPARGNE
}
