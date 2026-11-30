package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final String BASE_URL = "https://pokeapi.co/api/v2/";
    private HttpClient client;

    public API(){
        this.client = HttpClient.newHttpClient();
    }

    public Pokemon getPokemonByName(String name) throws URISyntaxException, IOException, InterruptedException {
        //buildato la richiesta
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .GET()
                //.POST(HttpRequest.BodyPublishers.ofString(name))  --> da Errore 403
                .uri(new URI(BASE_URL + "pokemon/" + name))
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if(httpResponse.statusCode() != 200)
            throw new RuntimeException("Error " + httpResponse.statusCode() + "\n");

        Gson gson = new Gson();

        return gson.fromJson(httpResponse.body(), Pokemon.class);          //gli passiamo la struttura della classe

    }





}
