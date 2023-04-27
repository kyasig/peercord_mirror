package endpoints.v1.room.text_channel;

import api.data.ApiMessage;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import api.data.response.SuccessResponse;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Message;
import endpoints.Endpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static endpoints.EndpointUtil.*;

public class MessageEndpoint implements Endpoint {

    static class MessageGetRequestContent {
        String room_uuid;
        String channel_uuid;
        Long timestamp;
        Integer nanosecond_offset;
        Boolean before;
        Integer max_number;
        // attachments don't exist yet
    }
    static class MessageGetResponseContent extends SuccessResponse {
        ApiMessage[] messages;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ### Fetch last X messages in a `TEXT_CHANNEL`
        - Method `GET`
        - Authentication: required
        - Params:
            - `room_uuid`: uuid of the room
            - `channel_uuid`: uuid of the channel
            - `max_number`: the maximum number of messages to fetch (max 100)
        - Response:
            - `messages`: list of message objects
        ### Fetch last X messages in a text_channel before/after timestamp
        - Method `GET`
        - Authentication: required
        - Params:
            - `room_uuid`: uuid of the room
            - `channel_uuid`: uuid of the channel
            - `timestamp`: timestamp to search around
            - `before`: boolean (if true, messages will be fetched before the timestamp, and vice versa)
            - `max_number`: the maximum number of messages to fetch (max 100)
        - Response:
            - `messages`: list of message objects
         */

        Gson gson = new Gson();

        String requestData = getFullRequestData(req);

        MessageGetRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, MessageGetRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check for required fields
        if (requestContent == null || requestContent.room_uuid == null || requestContent.channel_uuid == null || requestContent.max_number == null) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }


        // ensure max_number is between 1 and 100:
        if (requestContent.max_number > 100) requestContent.max_number = 100;
        else if (requestContent.max_number < 1) requestContent.max_number = 1;

        // ensure nanosecond exists
        if (requestContent.nanosecond_offset == null) requestContent.nanosecond_offset = 0;

        // default to "after" if timestamp is specified with no "before" value
        if (requestContent.timestamp != null && requestContent.before == null) requestContent.before = false;


        // connect to database and get information
        DatabaseWrapper db;
        try {

            // todo: also make it so users cant send in rooms they're not in (ideally implement this with caching)

            db = DatabaseWrapperFactory.getDatabaseWrapper();


            if (checkAuthToken(req, db) == null) {
                respondInvalidToken(resp);
                return;
            }

            // actually get the messages
            List<Message> messages;
            if (requestContent.timestamp != null) {
                messages = db.getMessagesInChannelAroundTimestamp(requestContent.room_uuid, requestContent.channel_uuid, requestContent.timestamp, requestContent.nanosecond_offset, requestContent.max_number, requestContent.before);
            } else {
                messages = db.getRecentMessagesInChannel(requestContent.room_uuid, requestContent.channel_uuid, requestContent.max_number);
            }

            // generate and send response
            MessageGetResponseContent responseContent = new MessageGetResponseContent();

            // convert the database messages list to an api messages array
            responseContent.messages = messages.stream()
                    .map(Message::toApiMessage)
                    .toList()
                    .toArray(new ApiMessage[0]); // god I love java streams
            //respond
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }


    }

    static class MessagePostRequestContent {
        String room_uuid;
        String channel_uuid;
        String encrypted_content;
        Integer encryption_type;
        // attachments don't exist yet
    }
    static class MessagePostResponseContent extends SuccessResponse {
        String message_uuid;
        long timestamp;
        Integer nanosecond_offset;
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ### Send message in text_channel
        - Method `POST`
        - Authentication: required
        - Params:
            - `room_uuid`: uuid of the room
            - `channel_uuid`: uuid of the channel
            - `encrypted_content`: content of the message (but encrypted)
            - `encryption_type`: type of encryption used (for backwards-compatibility)
            - `attachments`: optional list of attachments
        - Response:
            - `message_uuid`: message's uuid
            - `timestamp`: timestamp of the message
         */



        Instant received = Instant.now();
        Gson gson = new Gson();


        // get request content

        String requestData = getFullRequestData(req);

        // try to unpack the request
        MessagePostRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, MessagePostRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check required arguments
        if (requestContent.room_uuid == null || requestContent.channel_uuid == null || requestContent.encrypted_content == null || requestContent.encryption_type == null) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // continue unpacking arguments
        byte[] messageContent;
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            messageContent = decoder.decode(requestContent.encrypted_content);
        } catch (IllegalArgumentException e) {
            System.out.println("message content is not based-and-redpilled-64");
            respondMalformedRequest(resp);
            return;
        }


        // connect to database and do some data base-ing
        DatabaseWrapper db;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();


            String userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }

            UUID messageUUID = UUID.randomUUID();
            Message message = new Message(
                    messageUUID.toString(),
                    requestContent.channel_uuid,
                    requestContent.room_uuid,
                    userUuid,
                    messageContent,
                    requestContent.encryption_type,
                    received
            );

            if (!db.addMessage(message)){
                throw new ServerException("Failed to add message to database (statement returned false)");
            }

            // generate and send response
            MessagePostResponseContent responseContent = new MessagePostResponseContent();
            responseContent.message_uuid = messageUUID.toString();
            responseContent.timestamp = received.getEpochSecond();
            responseContent.nanosecond_offset = received.getNano();

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }


    }

    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // todo
    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // todo
    }

    @Override
    public boolean requiresAuth() {
        return true;
    }
}
