package tn.unishop.service;

import tn.unishop.dao.ProduitDAO;
import tn.unishop.model.Produit;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Couche Service : logique métier liée aux produits.
 */
public class ProduitService {

    private final ProduitDAO produitDAO;

    public ProduitService() {
        this.produitDAO = new ProduitDAO();
    }

    /**
     * Retourne la liste de tous les produits.
     */
    public List<Produit> listerProduits() throws SQLException {
        return produitDAO.lister();
    }

    /**
     * Recherche les produits par nom ou catégorie.
     */
    public List<Produit> rechercherProduits(String terme) throws SQLException {
        String recherche = terme == null ? "" : terme.trim();
        return produitDAO.rechercher(recherche);
    }

    /**
     * Recherche un produit par son identifiant.
     */
    public Optional<Produit> trouverProduitParId(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant doit être positif.");
        }

        return produitDAO.trouverParId(id);
    }
}
