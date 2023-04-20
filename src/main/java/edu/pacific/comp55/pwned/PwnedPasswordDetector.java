package edu.pacific.comp55.pwned;

import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public class PwnedPasswordDetector {
    private final HttpClient client;

    public PwnedPasswordDetector() {
        client = HttpClient.newBuilder()
                .build();
    }

    /**
     * Checks how many data breaches given a password has been included in
     *
     * @param password The password
     * @return The number of breaches
     */
    public Mono<Long> checkPassword(String password) {
        return Mono.fromCallable(() -> {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
            byte[] digest = messageDigest.digest(password.getBytes(StandardCharsets.UTF_8));
            String sha1 = HexFormat.of().formatHex(digest);
            return sha1.toUpperCase();
        }).flatMap(sha1 ->
                doApiRequest(sha1.substring(0, 5))
                        .map(breachEntries -> {
                            for (BreachEntry breachEntry : breachEntries) {
                                if (breachEntry.sha1().equals(sha1)) {
                                    return breachEntry.breaches();  // password located
                                }
                            }
                            return 0L;   // password is not included
                        })
        );
    }

    /**
     * Does an api request to the have i been pwned password checker
     *
     * @param hashStart the first 5 characters of the sha1 hash
     * @return a list of password breach entries
     */
    public Mono<List<BreachEntry>> doApiRequest(String hashStart) {
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.pwnedpasswords.com/range/" + hashStart))
                .GET()
                .build();

        return Mono.fromCallable(() -> {
            HttpResponse<String> resp = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) return null;
            List<BreachEntry> entries = new ArrayList<>();

            resp.body()
                    .lines()
                    .map(line -> line.split(":"))
                    .filter(arr -> arr.length == 2)
                    .forEach(arr -> entries.add(new BreachEntry(hashStart + arr[0], Long.parseLong(arr[1]))));

            return entries;
        });
    }
}
