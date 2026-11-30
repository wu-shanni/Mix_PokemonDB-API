import org.example.API;
import org.example.Database;
import java.util.Scanner;
import java.sql.SQLException;

import static java.lang.IO.println;
import static java.lang.IO.readln;


void main(){
    API api = new API();

    try{
        Scanner scanner = new Scanner(System.in);
        Database db;

        try {
            db = Database.getInstance();
        } catch (SQLException e) {
            System.out.println("Impossibile connettersi al database: " + e.getMessage());
            return;
        }

        int scelta;
        do {
            System.out.println("\n1. Inserire pokemon");
            System.out.println("2. Stampare tabella");
            System.out.println("3. Rimuovere pokemon");
            System.out.println("4. Modificare record");
            System.out.println("5. Esci");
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
                        try{
                            println(api.getPokemonByName(readln("\nInserisci il nome del pokemon:  ")));

                        } catch (Exception e){
                            System.err.println(e.getMessage());             //err lo scrive in rosso
                        }
                    }
                }
                case 5 -> System.out.println("Esci...");
                default -> System.out.println("Scelta non valida.");
            }
        } while (scelta != 5);

        scanner.close();

    } catch (Exception e){
        System.err.println(e.getMessage());             //err lo scrive in rosso
    }
}