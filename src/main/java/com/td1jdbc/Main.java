package com.td1jdbc;

import java.sql.SQLException;
import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        DataRetriever retriever = new DataRetriever();

        try {
            System.out.println("=== TOUTES LES CATÉGORIES ===");
            retriever.getAllCategories().forEach(System.out::println);

            System.out.println("\n=== PAGINATION SIMPLE ===");
            int[][] tests = {{1, 10}, {1, 5}, {1, 3}, {2, 2}};
            for (int[] t : tests) {
                System.out.printf("%n--- Page %d | Taille %d ---%n", t[0], t[1]);
                retriever.getProductList(t[0], t[1]).forEach(System.out::println);
            }

            System.out.println("\n=== RECHERCHE PAR CRITÈRES ===");
            retriever.getProductsByCriteria("Dell", null, null, null)
                    .forEach(p -> System.out.println("→ " + p));
            retriever.getProductsByCriteria(null, "info", null, null)
                    .forEach(p -> System.out.println("→ " + p));
            retriever.getProductsByCriteria("iPhone", "mobile", null, null)
                    .forEach(p -> System.out.println("→ " + p));
            retriever.getProductsByCriteria(null, null,
                            Instant.parse("2024-02-01T00:00:00Z"),
                            Instant.parse("2024-03-01T23:59:59Z"))
                    .forEach(p -> System.out.println("→ " + p));

            System.out.println("\n=== TOUS LES PRODUITS (sans filtre) ===");
            retriever.getProductsByCriteria(null, null, null, null)
                    .forEach(System.out::println);

            System.out.println("\n=== RECHERCHE + PAGINATION ===");
            retriever.getProductsByCriteria(null, null, null, null, 1, 10)
                    .forEach(p -> System.out.println("Tout → " + p));
            retriever.getProductsByCriteria("Dell", null, null, null, 1, 5)
                    .forEach(p -> System.out.println("Dell → " + p));
            retriever.getProductsByCriteria(null, "informatique", null, null, 1, 10)
                    .forEach(p -> System.out.println("Info → " + p));

        } catch (SQLException e) {
            System.err.println("Erreur de connexion ou requête : " + e.getMessage());
        }
    }
}