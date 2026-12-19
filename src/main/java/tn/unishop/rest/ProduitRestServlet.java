
package tn.unishop.rest;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.model.Produit;
import tn.unishop.service.ProduitService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * API REST : gestion des produits.
 *
 * GET /api/produits       : liste des produits
 * GET /api/produits/{id}  : détail d'un produit
 * GET /api/produits?q=... : recherche des produits
 */
@WebServlet("/api/produits/*")
public class ProduitRestServlet extends HttpServlet {

    private final ProduitService produitService = new ProduitService();
    private final Gson gson = new Gson();

    /**
     * Traite les requêtes GET.
     */
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String idPath = request.getPathInfo();
            String terme = request.getParameter("q");

            // Recherche par nom ou catégorie
            if (terme != null && !terme.isBlank()) {
                List<Produit> produits =
                        produitService.rechercherProduits(terme);

                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(gson.toJson(produits));
                return;
            }

            // Détail d'un produit par son identifiant
            if (idPath != null && !idPath.equals("/")) {

                String idTexte = idPath.substring(1);

                int id;

                try {
                    id = Integer.parseInt(idTexte);
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write(
                            "{\"erreur\":\"Identifiant invalide.\"}"
                    );
                    return;
                }

                Optional<Produit> produit =
                        produitService.trouverProduitParId(id);

                if (produit.isPresent()) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().write(gson.toJson(produit.get()));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write(
                            "{\"erreur\":\"Produit introuvable.\"}"
                    );
                }

                return;
            }

            // Liste de tous les produits
            List<Produit> produits = produitService.listerProduits();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(produits));

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                    "{\"erreur\":\"Erreur lors de l'accès à la base de données.\"}"
            );

            getServletContext().log("Erreur API produits", e);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                    gson.toJson(java.util.Map.of("erreur", e.getMessage()))
            );
        }
    }
}
