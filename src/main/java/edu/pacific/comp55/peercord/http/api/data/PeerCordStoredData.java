package edu.pacific.comp55.peercord.http.api.data;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

public class PeerCordStoredData {
    private String authenticationToken;
    private String accountUuid;
    private final Map<String, String> roomUuidToPasswordMap;

    private PeerCordStoredData() {
        roomUuidToPasswordMap = new HashMap<>();
    }

    public static PeerCordStoredData getDefault() {

        return new PeerCordStoredData()
                .setAuthenticationToken(null)
                .setAccountUuid(null);
    }

    public String getAuthenticationToken() {
        return authenticationToken;
    }

    public PeerCordStoredData setAuthenticationToken(String authenticationToken) {
        this.authenticationToken = authenticationToken;
        return this;
    }

    public Map<String, String> getRoomUuidToPasswordMap() {
        return roomUuidToPasswordMap;
    }

    public String getAccountUuid() {
        return accountUuid;
    }

    public PeerCordStoredData setAccountUuid(String accountUuid) {
        this.accountUuid = accountUuid;
        return this;
    }


    public boolean save() {
    	Gson gson = new Gson();
    	gson.toJson(this);
    	gson.fromJson("tihng", PeerCordStoredData.class);
    	return true;
    	//File inputFile = new File(args[0]);
        //File outputFile = new File(args[1]);

    }


}
