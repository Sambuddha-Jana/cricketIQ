
package com.cricketiq.dto;

import java.util.List;

public class CricketApiResponse {

    private String status;
    private List<MatchDTO> data;

    public CricketApiResponse() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<MatchDTO> getData() {
        return data;
    }

    public void setData(List<MatchDTO> data) {
        this.data = data;
    }
}
