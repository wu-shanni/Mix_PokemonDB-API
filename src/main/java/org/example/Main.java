package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final String DB_URL = "jdbc:sqlite:database.db";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Database db;
        API api = new API();

        try {
            db = Database.getInstance();
        } catch (SQLException e) {
            System.out.println("Impossibile connettersi al database: " + e.getMessage());
            return;
        }

        int scelta;
        do {
            System.out.println("\n1. Inserire pokemon");
            System.out.println("\n2. Stampare tabella");
            System.out.println("\n3. Rimuovere pokemon");
            System.out.println("\n4. Modificare record");
            System.out.println("\n5. Cerca pokemon");
            System.out.println("\n6. Esci");
            System.out.print("\nScelta: ");

            scelta = Integer.parseInt(scanner.nextLine());

            switch (scelta) {
                case 1 -> {
                    System.out.print("Nome: ");
                    String nome = scanner.nextLine();
                    System.out.print("Tipo: ");
                    String tipo = scanner.nextLine();
                    System.out.print("Livello: ");
                    int livello = Integer.parseInt(scanner.nextLine());

                    if (db.insertPokemon(nome, tipo, livello)) {
                        System.out.println("Pokemon inserito!");
                    }
                }
                case 2 -> db.selectAll();
                case 3 -> {
                    System.out.print("ID da rimuovere: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    if (db.deletePokemon(id)) {
                        System.out.println("Pokemon rimosso!");
                    } else {
                        System.out.println("Nessun record con questo ID.");
                    }
                }
                case 4 -> {
                    System.out.print("ID da modificare: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    System.out.print("Nuovo nome: ");
                    String nome = scanner.nextLine();
                    System.out.print("Nuovo tipo: ");
                    String tipo = scanner.nextLine();
                    System.out.print("Nuovo livello: ");
                    int livello = Integer.parseInt(scanner.nextLine());

                    if (db.updatePokemon(id, nome, tipo, livello)) {
                        System.out.println("Record aggiornato!");
                    } else {
                        System.out.println("Nessun record con questo ID.");
                    }
                }
                case 5 -> {
                    System.out.print("\nInserisci il nome o l'ID del pokemon: ");
                    String input = scanner.nextLine().trim();

                    boolean trovato = false;
                    String sql = input.matches("\\d+")
                            ? "SELECT * FROM pokemon WHERE id = ?"
                            : "SELECT * FROM pokemon WHERE LOWER(nome) = LOWER(?)";

                    try (Connection conn = DriverManager.getConnection(DB_URL);
                         PreparedStatement ps = conn.prepareStatement(sql)) {

                        if (input.matches("\\d+")) {
                            ps.setInt(1, Integer.parseInt(input));
                        } else {
                            ps.setString(1, input);
                        }

                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                trovato = true;
                                System.out.println(
                                        rs.getInt("id") + "\t" +
                                                rs.getString("nome") + "\t" +
                                                rs.getString("tipo") + "\t" +
                                                rs.getInt("livello")
                                );
                            }
                        }
                    } catch (SQLException e) {
                        System.err.println(e.getMessage());
                    }

                    if (!trovato) {
                        try {
                            System.out.println(api.getPokemonByName(input));
                        } catch (Exception e) {
                            System.err.println(e.getMessage());
                        }
                    }
                }
                case 6 -> System.out.println("Esci...");
                default -> System.out.println("Scelta non valida.");
            }
        } while (scelta != 6);

        scanner.close();
    }
}