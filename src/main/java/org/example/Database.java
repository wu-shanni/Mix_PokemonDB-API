package org.example;

import java.sql.*;

public class Database {
    private static Database instance;
    private Connection connection;

    private Database() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:database.db");
        creaTabella();
    }

    public static Database getInstance() throws SQLException {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    private void creaTabella() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    livello INTEGER NOT NULL
                )
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    public boolean insertPokemon(String nome, String tipo, int livello) {
        String query = "INSERT INTO pokemon (nome, tipo, livello) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, nome);
            statement.setString(2, tipo);
            statement.setInt(3, livello);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Errore inserimento: " + e.getMessage());
            return false;
        }
    }

    public void selectAll() {
        String query = "SELECT * FROM pokemon";
        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("id\tnome\ttipo\tlivello");
            while (resultSet.next()) {
                System.out.print(resultSet.getInt("id") + "\t");
                System.out.print(resultSet.getString("nome") + "\t");
                System.out.print(resultSet.getString("tipo") + "\t");
                System.out.print(resultSet.getInt("livello") + "\t");
                System.out.println();
            }
        } catch (SQLException e) {
            System.out.println("Errore lettura: " + e.getMessage());
        }
    }

    public boolean deletePokemon(int id) {
        String query = "DELETE FROM pokemon WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Errore rimozione: " + e.getMessage());
            return false;
        }
    }

    public boolean updatePokemon(int id, String nome, String tipo, int livello) {
        String query = "UPDATE pokemon SET nome = ?, tipo = ?, livello = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, nome);
            statement.setString(2, tipo);
            statement.setInt(3, livello);
            statement.setInt(4, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Errore modifica: " + e.getMessage());
            return false;
        }
    }
}