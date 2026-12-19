package tn.unishop.rest;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.service.CommandeService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/commandes")
public class CommandeRestServlet extends HttpServlet {

    private final CommandeService commandeService = new CommandeService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            CommandeRequest commande =
                    gson.fromJson(request.getReader(), CommandeRequest.class);

            if (commande == null) {
                envoyerErreur(response, 400, "Corps JSON obligatoire.");
                return;
            }

            int commandeId = commandeService.enregistrerCommande(
                    commande.getNom(),
                    commande.getEmail(),
                    commande.getProduitId(),
                    commande.getQuantite()
            );

            response.setStatus(HttpServletResponse.SC_CREATED);

            response.getWriter().write(
                    gson.toJson(Map.of(
                            "message", "Commande créée avec succès.",
                            "commandeId", commandeId
                    ))
            );

        } catch (JsonSyntaxException e) {

            getServletContext().log(
                    "ERREUR GSON : lecture du JSON impossible", e
            );

            envoyerErreur(response, 400, "Format JSON invalide.");

        } catch (IllegalArgumentException e) {

            envoyerErreur(response, 400, e.getMessage());

        } catch (SQLException e) {

            getServletContext().log("Erreur API commandes", e);

            envoyerErreur(
                    response,
                    500,
                    "Erreur lors de l'enregistrement de la commande."
            );
        }
    }

    private void envoyerErreur(
            HttpServletResponse response,
            int statut,
            String message
    ) throws IOException {

        response.setStatus(statut);

        response.getWriter().write(
                gson.toJson(Map.of("erreur", message))
        );
    }

    private static class CommandeRequest {

        private String nom;
        private String email;
        private int produitId;
        private int quantite;

        public String getNom() {
            return nom;
        }

        public String getEmail() {
            return email;
        }

        public int getProduitId() {
            return produitId;
        }

        public int getQuantite() {
            return quantite;
        }
    }
}