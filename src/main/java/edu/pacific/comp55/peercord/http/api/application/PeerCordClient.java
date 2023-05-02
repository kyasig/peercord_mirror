package edu.pacific.comp55.peercord.http.api.application;

import edu.pacific.comp55.peercord.http.api.cache.ClientCache;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.ResponseStatus;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.application.Account;
import edu.pacific.comp55.peercord.http.api.data.application.Invite;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.data.edit.AccountEditSpec;
import edu.pacific.comp55.peercord.http.api.data.edit.UserEditSpec;
import edu.pacific.comp55.peercord.http.api.data.request.ApiAuthRequestsV1;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequest;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequestsV1;
import edu.pacific.comp55.peercord.http.api.data.response.ApiFailureResponse;
import edu.pacific.comp55.peercord.http.api.data.response.ApiResponse;
import edu.pacific.comp55.peercord.http.api.data.response.ApiSuccessResponse;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import edu.pacific.comp55.peercord.http.api.exception.UnexpectedResponseException;
import com.google.gson.Gson;
import edu.pacific.comp55.peercord.http.util.RoomPasswordV1Util;
import reactor.core.publisher.Mono;
import reactor.core.publisher.MonoSink;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import static edu.pacific.comp55.peercord.http.api.data.EncryptionPasswordType.PASSWORD_VERSION_1;

public class PeerCordClient {
    private final HttpClient client;
    private final Gson gson;
    private final PeerCordConfig conf;
    private final PeerCordStoredData data;
    private final ClientCache clientCache;

    public PeerCordClient(PeerCordConfig conf, PeerCordStoredData data) {
        client = HttpClient.newBuilder()
                .build();
        gson = new Gson();

        this.conf = conf;
        this.data = data;
        clientCache = new ClientCache();
    }

    public Mono<User> getUserByUsername(String username) {
        // check cache
        User cached = clientCache.getUserByUsername(username);
        if (cached != null) return Mono.fromCallable(() -> cached);

        // get api
        return getUserByUsernameNoCache(username);
    }

    public Mono<User> getUserByUsernameNoCache(String username) {
        return doAsyncApiRequest(
                "/api/v1/user",
                "GET",
                new ApiRequestsV1.UserGetRequestContent()
                        .setUsername(username),
                ApiRequestsV1.UserGetResponseContent.class)
                .map(r -> r.toUser(this))
                .doOnNext(clientCache::insertCache)
                .checkpoint();
    }

    public Mono<User> getUserByUuid(String userUuid) {
        // check cache
        User cached = clientCache.getUserByUuid(userUuid);
        if (cached != null) return Mono.fromCallable(() -> cached);

        // get from api
        return getUserByUuidNoCache(userUuid);
    }


    public Mono<User> getUserByUuidNoCache(String userUuid) {
        return doAsyncApiRequest(
                "/api/v1/user",
                "GET",
                new ApiRequestsV1.UserGetRequestContent()
                        .setUuid(userUuid),
                ApiRequestsV1.UserGetResponseContent.class)
                .map(r -> r.toUser(this))
                .doOnNext(clientCache::insertCache)
                .checkpoint();
    }


    /**
     * Gets a room based on its uuid. In the future, the user will have to be in the room to get it
     */
    public Mono<Room> getRoomByUuid(String roomUuid) {
        // check cache
        Room cached = clientCache.getRoomByUuid(roomUuid);
        if (cached != null) return Mono.fromCallable(() -> cached);

        // get from api
        return getRoomByUuidNoCache(roomUuid);
    }

    public Mono<Room> getRoomByUuidNoCache(String roomUuid) {
        ApiRequestsV1.RoomGetRequestContent req =
                new ApiRequestsV1
                        .RoomGetRequestContent()
                        .setUuid(roomUuid);
        return doAsyncApiRequest(
                "/api/v1/room",
                "GET",
                req,
                ApiRequestsV1.RoomGetResponseContent.class)
                .map(r -> r.toRoom(this, req))
                .doOnNext(clientCache::insertCache)
                .checkpoint();
    }


    /**
     * create a room
     */
    public Mono<Room> createRoom(String name, String password) throws Exception {

        int algo = PASSWORD_VERSION_1;
        int iterations = 1024; // v1 uses 1024 iterations
        byte[] salt = RoomPasswordV1Util.generateSecureSalt(algo);
        byte[] hash = RoomPasswordV1Util.hashPassword(password, salt, algo, iterations);

        ApiRequestsV1.RoomPostRequestContent req =
                new ApiRequestsV1
                        .RoomPostRequestContent(name, hash, salt, iterations, algo);
        return doAsyncApiRequest(
                "/api/v1/room",
                "POST",
                req,
                ApiRequestsV1.RoomPostResponseContent.class)
                .map(r -> r.toRoom(this, req))
                .doOnNext(room -> {
                    clientCache.insertCache(room);
                    data.getRoomUuidToPasswordMap().put(room.getUuid(), password);
                    data.save();
                })
                .checkpoint();
    }


    public String getSelfUserUuid() {
        return data.getAccountUuid();
    }


    public Mono<User> getSelfAsUser() {
        return getUserByUuid(getSelfUserUuid());
    }

    public Mono<Account> getSelfAsAccount() {
        return doAsyncApiRequest(
                "/api/v1/account",
                "GET",
                new ApiRequest(),
                ApiRequestsV1.AccountGetResponseContent.class)
                .map(r -> r.toAccount(this))
                .checkpoint();
    }

    public Mono<Account> editAccount(AccountEditSpec spec) {
        ApiRequestsV1.AccountPostRequestContent req = new ApiRequestsV1.AccountPostRequestContent(spec.getEmail(), spec.getPassword());
        return doAsyncApiRequest(
                        "/api/v1/account",
                        "POST",
                        req,
                        ApiRequestsV1.AccountPostResponseContent.class)
                .flatMap(i -> i.toAccount(this))
                .checkpoint();
    }



    public Mono<User> editUser(UserEditSpec spec) {
        ApiRequestsV1.UserPostRequestContent req = new ApiRequestsV1.UserPostRequestContent(spec.getUsername(), spec.getAbout(), spec.getIcon());
        return doAsyncApiRequest(
                        "/api/v1/user",
                        "POST",
                        req,
                        ApiRequestsV1.UserPostResponseContent.class)
                .flatMap(i -> i.toUser(this))
                .doOnNext(clientCache::insertCache)
                .checkpoint();
    }


    public Mono<User> getSelfAsUserNoCache() {
        return getUserByUuidNoCache(getSelfUserUuid());
    }

    public boolean hasAuthToken() {
        return data.getAuthenticationToken() != null;
    }

    public Mono<Optional<Boolean>> isLoggedIn() {
        if (!hasAuthToken()) return Mono.fromCallable(() -> Optional.of(false));
        return getSelfAsUser().map(user -> Optional.of(true))
                .onErrorResume(t -> {
                    if (t instanceof ApiException) {
                        // todo: check for unauthorized
                        return Mono.fromCallable(() -> Optional.of(false));
                    }
                    return Mono.fromCallable(Optional::empty);
                })
                .checkpoint();
    }

    public PeerCordStoredData getData() {
        return data;
    }

    public Mono<ApiSuccessResponse> createAccount(String username, String email, String password) {
         return doAsyncApiRequest(
                "/api/auth/v1/register",
                "POST",
                new ApiRequestsV1.RegisterPostRequestContent()
                        .setEmail(email)
                        .setUsername(username)
                        .setPassword(password),
                ApiSuccessResponse.class)
                .checkpoint();
    }


    public Mono<Invite> getInviteByUuid(String uuid) {
        ApiRequestsV1.InviteGetRequestContent req = new ApiRequestsV1.InviteGetRequestContent(uuid);
        return doAsyncApiRequest(
                "/api/v1/invite",
                "GET",
                req,
                ApiRequestsV1.InviteGetResponseContent.class)
                .map(i -> i.toInvite(this, req))
                .checkpoint();
    }

    public PeerCordConfig getConf() {
        return conf;
    }

    /**
     * Attempts to log in to an account
     * todo: require https (we can't do development very easily over https, but it's important for security
     * @param usernameOrEmail username or email of the account (cannot contain a ':')
     * @param password password of the account
     * @return A login response containing the session token (it will be automatically added to the PeerCordStored data)
     */
    public Mono<ApiAuthRequestsV1.LoginResponseContent> login(String usernameOrEmail, String password) {
        Base64.Encoder e = Base64.getEncoder();
        String authString = "Basic " + e.encodeToString((usernameOrEmail + ':' + password).getBytes(StandardCharsets.UTF_8));

        return doAsyncApiRequest("/api/auth/v1/login", "GET", null, ApiAuthRequestsV1.LoginResponseContent.class, authString)
                .doOnSuccess(r -> {
                    data.setAuthenticationToken(r.getSession_token());
                    data.setAccountUuid(r.getAccount_uuid())
                    .save();
                }).checkpoint();
    }

    /**
     * Executes an api request asynchronously
     * The async aspect of this function should be heavily utilized, as it allows for a responsive interface
     * this function should also not be used directly by aspects of the UI
     * @param endpoint The endpoint to access (ex: "/api/v1/user")
     * @param method The http method (one of "GET", "POST", "PUT", "DELETE")
     * @param apiRequest The api request object with the parameters for the request
     * @param expectedResponseType The type of response object that should be given by the api if everything goes well
     * @return A mono asynchronous response object
     */
    public <T extends ApiSuccessResponse> Mono<T> doAsyncApiRequest(String endpoint, String method, ApiRequest apiRequest, Class<T> expectedResponseType) {
        return doAsyncApiRequest(endpoint, method, apiRequest, expectedResponseType, data.getAuthenticationToken());
    }


    public <T extends ApiSuccessResponse> Mono<T> doAsyncApiRequest(String endpoint, String method, ApiRequest apiRequest, Class<T> expectedResponseType, String auth) {

        HttpRequest.Builder httpRequestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(conf.getApiHostname() + endpoint))
                .method(method, HttpRequest.BodyPublishers.ofString(gson.toJson(apiRequest)));

        if (auth != null) {
            httpRequestBuilder = httpRequestBuilder
                    .setHeader("Authorization", auth);
        }

        HttpRequest httpRequest = httpRequestBuilder.build();

        //todo: create a callback for auth errors for the ui
        return Mono.create((MonoSink<T> monoSink) -> {
                    Thread thread = new Thread(() -> {
                        try {
                            HttpResponse<String> resp = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                            ApiResponse baseResponse = gson.fromJson(resp.body(), ApiResponse.class);

                            switch (baseResponse.getStatus()) {
                                case ResponseStatus.SUCCESS -> {
                                    T success = gson.fromJson(resp.body(), expectedResponseType);
                                    success.setHttpResponse(resp);
                                    monoSink.success(success);
                                }
                                case ResponseStatus.FAILURE -> {
                                    ApiFailureResponse fail = gson.fromJson(resp.body(), ApiFailureResponse.class);
                                    fail.setHttpResponse(resp);
                                    throw new ApiException(fail);
                                }
                                default -> throw new UnexpectedResponseException(resp, expectedResponseType);
                            }
                        } catch (Throwable t) {
                            monoSink.error(t);
                        }
                    });
                    thread.start();
                    monoSink.onCancel(thread::interrupt);

                })
                .doOnError(throwable -> {
                    if (throwable instanceof ApiException e) {
                        if (e.getApiFailureResponse().getHttpResponse().statusCode() == 401) {
                            System.out.println("User needs to log in again");
                        }
                    }
                });
    }
    public void logOut(){
        PeerCordStoredData data = getData();
        boolean loggedout = PeerCordStoredData.logout();
        if(! loggedout) System.out.println("failed to logout");
        else {
        	PeerCordStoredData.load();
        	data.getRoomUuidToPasswordMap().clear();
        }
    }
}

