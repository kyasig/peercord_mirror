package edu.pacific.comp55.peercord.http.api.data;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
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
    	String str = gson.toJson(this);
    	try {
    	    BufferedWriter writer = new BufferedWriter(new FileWriter("data.json"));
    	    writer.write(str);  
    	    writer.close();
        	return true;
    	}catch(Exception e) {
    		e.printStackTrace();
    		return false;
    	}
    }

    public static PeerCordStoredData load() {
    	Gson gson = new Gson();
    	try {
    	    BufferedReader reader= new BufferedReader(new FileReader("data.json")); 
        	PeerCordStoredData data = gson.fromJson(reader.readLine(), PeerCordStoredData.class);
        	reader.close();
        	return data;
    	}catch(Exception e) {
    		e.printStackTrace();
    		return PeerCordStoredData.getDefault();
    	}
    }
    public static boolean logout() {
    	try {
    	    BufferedWriter writer = new BufferedWriter(new FileWriter("data.json"));
    	    writer.write("{}");  
    	    writer.close();
        	return true;
    	}catch(Exception e) {
    		e.printStackTrace();
    		return false;
    	}
    }

}
