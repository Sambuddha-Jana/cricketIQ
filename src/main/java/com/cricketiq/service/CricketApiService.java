
package com.cricketiq.service;

import com.cricketiq.dto.CricketApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.cricketiq.dto.MatchInfoResponse;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class CricketApiService {

    @Value("${cricket.api.key:}")
    private String apiKey;

    @Value("${cricket.api.url:}")
    private String apiUrl;

    private final RestClient restClient;

    public CricketApiService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public CricketApiResponse getMatches() {

        return restClient.get()
                .uri(apiUrl + "/matches?apikey=" + apiKey + "&offset=0")
                .retrieve()
                .body(CricketApiResponse.class);
    }

    public MatchInfoResponse getMatchDetails(String matchId) {

        return restClient.get()
                .uri(apiUrl + "/match_info?apikey=" + apiKey + "&id=" + matchId)
                .retrieve()
                .body(MatchInfoResponse.class);
    }
    public JsonNode getMatchScorecard(String matchId) {

        try {
            return restClient.get()
                    .uri(apiUrl + "/match_scorecard?apikey=" + apiKey + "&id=" + matchId)
                    .retrieve()
                    .body(JsonNode.class);

        } catch (org.springframework.web.client.HttpStatusCodeException e) {

            System.out.println("STATUS CODE: " + e.getStatusCode());
            System.out.println("ERROR RESPONSE: " + e.getResponseBodyAsString());

            throw e;
        }
    }
}
