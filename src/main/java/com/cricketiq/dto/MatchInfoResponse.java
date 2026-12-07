
package com.cricketiq.dto;

public class MatchInfoResponse {

    private String status;
    private MatchDetailsDTO data;

    public MatchInfoResponse() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public MatchDetailsDTO getData() {
        return data;
    }

    public void setData(MatchDetailsDTO data) {
        this.data = data;
    }
}
