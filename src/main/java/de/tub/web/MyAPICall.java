package de.tub.web;

import org.apache.hc.core5.net.URIBuilder;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MyAPICall {
    public static void main(String[] args) throws URISyntaxException, IOException, InterruptedException {
        //https://restcountries.com/v3.1/region/{region}
        Scanner scanner = new Scanner(System.in);
        System.out.println("This is an application, which allows you to learn about the countries in a certain religion"
                +"\nYou can also learn about the recipes of some foods from these countries.");

        boolean runApp = true;
        while(runApp){
        System.out.println("Pleas enter one of the following region to get the list of country : Africa, Americas, Asia, Europe, Oceania ");

        String userInput = scanner.nextLine().toLowerCase();

        URI uri = new URIBuilder()
                .setScheme("https")
                .setHost("restcountries.com")
                .setPath("v3.1/region/"+userInput)
                .build();

        HttpClient client = HttpClient.newBuilder().build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(response);
        //System.out.println(response.body());

        JSONArray jO = new JSONArray(response.body());

        for (Object obj : jO) {
            JSONObject country = (JSONObject) obj;
            JSONObject nameObject = country.getJSONObject("name");
            String commonName = nameObject.getString("common");
            System.out.println(commonName);
        }

        List<String> countriesList = new ArrayList<>();

        System.out.println("\nDo you want to have more details about any country(yes/no)");

        String userInput2 = scanner.nextLine().toLowerCase();

        boolean run = true;
        while (run){
            switch (userInput2) {
                case "yes":
                    System.out.println("Which country ?");
                    String userInput3 = scanner.nextLine().toLowerCase();
                    countriesList.add(userInput3);
                    System.out.println("Any other country (yes/no)");
                    userInput2 = scanner.nextLine().toLowerCase();
                    break;
                case "no":
                    System.out.println("Okey!");
                    run = false;
                    break;
                default:
                    System.out.println("Yes or no please!!!");
                    userInput2 = scanner.nextLine().toLowerCase();
                    break;
            }
        }

        for (String i : countriesList) {
            System.out.println(" ");
            //https://restcountries.com/v3.1/name/{name}
            URI uri2 = new URIBuilder()
                    .setScheme("https")
                    .setHost("restcountries.com")
                    .setPath("v3.1/name/" + i)
                    .build();
            HttpRequest request2 = HttpRequest.newBuilder()
                    .uri(uri2)
                    .GET()
                    .build();
            HttpResponse<String> response2 = client.send(request2, HttpResponse.BodyHandlers.ofString());

            JSONArray jO2 = new JSONArray(response2.body());

            System.out.println("The API sends back data about "+jO2.length()+" country/countries");

            for (Object obj : jO2) {
                JSONObject country = (JSONObject) obj;
                JSONObject nameObject = country.getJSONObject("name");
                String common = nameObject.getString("common");
                //name
                System.out.println(common);
                String officialName = nameObject.getString("official");
                //official name
                System.out.println("  -The official name: " + officialName);
                //independent
                if (!country.getBoolean("independent")) System.out.println("  -This country is not independent");
                else System.out.println("  -This country is independent");
                //population
                System.out.println("  -Population: " + country.getLong("population"));
                //capital
                JSONArray capi = country.getJSONArray("capital");
                for (Object c : capi) {
                    System.out.println("  -Number of capital: " + capi.length());
                    String capital = (String) c;
                    System.out.println("    -Capital: " + capital);
                }

                //Latitude and Longitude of capital
                if (country.has("capitalInfo")) {
                    JSONObject capitalInfo = country.getJSONObject("capitalInfo");
                    if (capitalInfo.has("latlng")) {
                        JSONArray latlng = capitalInfo.getJSONArray("latlng");
                        for (int i2 = 0; i2 < latlng.length(); i2++) {
                            double coordinate = latlng.getDouble(i2);
                            if (i2 % 2 == 0) {
                                System.out.println("     -Latitude: " + coordinate);
                            } else {
                                System.out.println("     -Longitude: " + coordinate);
                            }
                        }
                    }
                }
                //time zone
                JSONArray timeZone = country.getJSONArray("timezones");
                for (Object t : timeZone) {
                    System.out.println("  -Number of time zone: " + capi.length());
                    String capital = (String) t;
                    System.out.println("    -" + capital);
                }
                //another
                System.out.println("  -Status: " + country.getString("status"));
                System.out.println("  -Region: " + country.getString("region"));
                System.out.println("  -Subregion: " + country.getString("subregion"));

                System.out.println("\nDo you want to learn more about the food of this country? Before we continuous");

                String userInput4 = scanner.nextLine().toLowerCase();

                boolean requestFoodDetails = true;
                while (requestFoodDetails) {
                    switch (userInput4) {
                        case "yes":
                            // https://api.api-ninjas.com/v1/recipe?query={country}
                            URI uri3 = new URIBuilder()
                                    .setScheme("https")
                                    .setHost("api.api-ninjas.com")
                                    .setPath("v1/recipe")
                                    .addParameter("query", common) // common name from API 1
                                    .build();
                            HttpRequest request3 = HttpRequest.newBuilder()
                                    .uri(uri3)
                                    .GET()
                                    .header("X-Api-Key", "FfDNWzrBAcHBr7lEJTUhAA==vk154oOQDIw2ptQk")
                                    .build();
                            HttpResponse<String> response3 = client.send(request3, HttpResponse.BodyHandlers.ofString());
                            JSONArray recipeJson = new JSONArray(response3.body());
                            if (!recipeJson.isEmpty()) {
                                for (Object r : recipeJson) {
                                    System.out.println(" ");
                                    JSONObject recipe = (JSONObject) r;
                                    System.out.println("Titel: " + recipe.getString("title"));
                                    String[] material = recipe.getString("ingredients").split("\\|");
                                    System.out.println("Ingredients:");
                                    for (String m : material) {
                                        System.out.println("  -" + m);
                                    }
                                    String[] introduction = recipe.getString("instructions").split("\\.");
                                    System.out.println("Introductions");
                                    for (String i3 : introduction) {
                                        System.out.println("  -" + i3);
                                    }
                                }
                            } else
                                System.out.println("We still not update the recipes of this country, sorry for the inconvenient");
                            requestFoodDetails = false;
                            break;
                        case "no":
                            System.out.println("Okey!");
                            requestFoodDetails = false;
                            break;
                        default:
                            System.out.println("Yes or no");
                            userInput4 = scanner.nextLine().toLowerCase();
                            break;
                    }
                }
            }
        }
            System.out.println("\nDo you want to learn about another countries (yes/no)");

            String ask = scanner.nextLine().toLowerCase();
            while (true) {
                if (ask.contains("yes")){break;}
                else if (ask.contains("no")) {
                    runApp = false;
                    break;
                }
                else {
                    System.out.println("Yes or no");
                    ask = scanner.nextLine().toLowerCase();
                }
            }
        }
        System.out.println("Have a nice days !!!");

    }
}
