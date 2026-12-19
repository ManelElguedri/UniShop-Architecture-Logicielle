package tn.unishop.service;

import tn.unishop.dao.CommandeDAO;

import java.sql.SQLException;

/**
 * Couche Service : logique métier liée aux commandes.
 */
public class CommandeService {

    private final CommandeDAO commandeDAO;

    public CommandeService() {
        this.commandeDAO = new CommandeDAO();
    }

    /**
     * Valide et enregistre une commande.
     */
    public int enregistrerCommande(
            String nom,
            String email,
            int produitId,
            int quantite
    ) throws SQLException {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }

        if (email == null ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }

        if (produitId <= 0) {
            throw new IllegalArgumentException("Identifiant du produit invalide.");
        }

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }

        return commandeDAO.enregistrer(
                nom.trim(),
                email.trim(),
                produitId,
                quantite
        );
    }
}
