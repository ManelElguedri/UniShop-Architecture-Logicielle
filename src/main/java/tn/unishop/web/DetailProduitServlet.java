package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.model.Produit;
import tn.unishop.service.ProduitService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Servlet responsable de l'affichage des détails d'un produit.
 */
@WebServlet("/produit")
public class DetailProduitServlet extends HttpServlet {

    private final ProduitService produitService = new ProduitService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            Optional<Produit> resultat =
                    produitService.trouverProduitParId(id);

            if (resultat.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Produit introuvable."
                );
                return;
            }

            request.setAttribute("produit", resultat.get());

            request.getRequestDispatcher(
                    "/WEB-INF/views/detailProduit.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant du produit invalide."
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {
            throw new ServletException(
                    "Impossible de charger les détails du produit.",
                    e
            );
        }
    }
}
