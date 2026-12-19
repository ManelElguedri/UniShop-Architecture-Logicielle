package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.service.ProduitService;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet responsable de la recherche des produits.
 */
@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {

    private final ProduitService produitService = new ProduitService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String terme = request.getParameter("q");

        try {
            request.setAttribute(
                    "produits",
                    produitService.rechercherProduits(terme)
            );

            request.setAttribute("terme", terme == null ? "" : terme);

            request.getRequestDispatcher(
                    "/WEB-INF/views/recherche.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Impossible d'effectuer la recherche.",
                    e
            );
        }
    }
}
