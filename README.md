-----As specified by Final Github Documentation Template
# 1. An Overview of what your project is
### Customer Statement of Requirements
Motivation: Our chat app aims to provide a user-friendly interface and efficient platform for communication between individuals and groups, with the added benefit of strong encryption to ensure the privacy and security of users’ conversations. With the growing trend of remote work, social distancing, and online learning, there is a greater need for reliable and accessible communication tools that can also protect users’ sensitive information. Our app seeks to address this need by offering a secure and streamlined messaging platform that can be accessed on multiple devices. Our app aims to provide the privacy benefits of solutions such as Matrix alongside the ease-of-use and the universal appeal of Discord. We aim to create an interface that is easy to use and is aesthetically pleasing in order to appeal to both the “normie” who just wants to chat with their online friends, as well as the more knowledgeable, “redpilled”, end user who seeks out features like encryption, and software made by more trustworthy developers (we are very trustworthy).

Solutions: Our chat app solves these problems by using the MQTT protocol for lightweight and efficient messaging, along with strong encryption technology to protect users’ conversations from unauthorized access. Users can quickly create and join chat rooms, send messages, and share media files without the need to share personal information. The encryption technology ensures that all messages are scrambled in the transit and can only be unscrambled by authorized users with the proper decryption keys. This app is also designed to be user-friendly, with a clean and intuitive interface that can be easily navigated by users of all technical backgrounds. 

Privacy: The growing threat to online security and privacy creates a need for a secure messaging solution that is easy to use and understand. The added security benefits of our application allow for not even the server to know what your messages say, meaning you can be sure that no matter who is hosting your messages, they can’t snoop in on your private conversations. Alternative insecure platforms such as Discord could allow for a hacker or rogue employee to listen in on your conversations. Discord additionally collects your data for “analytical purposes.” Although they are not known to sell it, users of peercord will be sure to find more peace of mind knowing that we will not be collecting user’s private data at all, and that users are free to host their own instance of peercord in order to make sure they’re the only ones handling their data. We will accomplish end-to-end military-grade AES 256-bit encryption using the Google tink library, which although is from google, is open-source and receives frequent vetting from members of the community. The AES encryption algorithm itself was adopted by the NSA in 2003 to protect top-secret classified government documents, and is considered the golden standard of encryption. 

# 2. What features are implemented and what has not yet been implemented
We were able to implement end-to-end encryption, replies, a nice interface, and multi-user messaging.
From our project proposal, we were not yet able to implement image support, emojis, editing/deleting messages, and reactions.

### Stakeholders
  For our project, stakeholders would include anybody who has any kind of interest in the outcome of our project. This includes the professor and TA of the COMP 55 class as they will be interested in the final status of our app, how it aligns with the curriculum, and how much we have learned from the project. The students of the COMP 55 class are also stakeholders as they are potential users of the app and will be presented the app at the end of the semester. Members of our team, NullPointerException, are also stakeholders as we will be affected and graded by the outcome of our project. The University of the Pacific admin may also be considered stakeholders since we, as students, represent the University. Lastly, other potential users of our app are also stakeholders. This can range from people interested in chat app alternatives, people that feel unsafe sending messages online and are searching for encrypted messaging platforms, and many more.
  
### Actors and Goals
  The actors are people who are involved in the development of our project. This includes all the members of our team, NullPointerException. It also includes the professor and TA of the COMP 55 class who will help give us feedback and guidance. Additionally, any other peers that aid us in developing our app will also be considered actors. The application itself may also be considered an actor.
  The goal for our team is to work together and create a functioning chat app with encryption that can satisfy all the features that we listed in the project proposal.
  The goal for the professor and TA is to see that we have successfully created an application in Java that is fully functional and meets the rubric requirements, as well as to see that we have gained some value from this experience.

### Use Cases ** need 3 screenshots of implementation of app, and include screenshots in project file
Casual Descriptions: 
1. One user wants to continue chatting with his friend. He can open the app, send and receive messages, delete a message that he sent, send images. - Not fully implemented, only partial. We were not able to implement image support.
2. One user wants to start a new chat with a new friend. 
3. **A user wants to add a friend. - Not implemented, can be considered for future work. We got rid of the friends option.
4. One user opens up the app to check to see if he received any new messages. 
5. A user wants to join a private room with multiple users. 
6. A user wants to leave a room. - Will possibly be implemented
7. A user wants to start a new room with multiple other users.
8. A user wants to open the app and check the chat log of all the messages sent/changes done to one of the rooms that he is in. - Not implemented, can be considered for future work. 

First Use Case: user wants to continue chatting with a friend
1. A user named Brian opens up the application on his computer.
2. He enters his username and password to log in.
	2.1 He enters the incorrect username and/or password and gets a small error message. He must try again.
3. He wants to talk to his friend Bill so from a menu of current chats, he chooses the one with his friend Bill.
4. He inputs the password for his chatroom with Bill.
	4.1 He inputs the wrong password and is not able to view his chatroom with Bill. He must try again.
5. He opens the chat and sends Bill a message.
6. He receives a message from Bill in response.
7. After exchanging messages with Bill for a while, he is tired so he exits out of his chat with Bill and closes the app.

Second Use Case: user wants to start a new chat with friend
1. A user named Brian opens up the application on his computer.
2. He enters his username and password to log in.
3. He wants to start to create a new chatroom with his friend Bob.
4. He clicks on the button to create a new chatroom. He enters a room name along with a password for that room. 
5. This generates an invite link for the user will have to send to Bob through some third-party method.
6. Brian sends a couple messages into their new chatroom.
7. Bob accepts the invite and sends the Brian a message.

Third Use Case: user accepts invite to chat with a friend
1. Bob gets an email/text invite from his friend Brian to start chatting on peercord.
2. Bob opens the peercord app. He signs up by entering a username, email, and password.
	2.1 He gets an error message saying that either his username or email is already linked to an account, and he must enter a new one.
	2.2 He gets an error message saying that his chosen password is not strong enough. He must enter a new one.
3. Bob then clicks on the join room button and enters the invite link and password provided by Brian.
4. A chatroom gets added to Bob's screen and he sees the messages that Brian sent.
5. Bob sends Brian a message.

### Use Case Diagrams
![](media/use_case.png)

# 3. How to build and use the project / play the game

## Building the development server

You can either use the production server which will be up for a limited time at api.peercord.xyz (I just bought that domain as I'm typing this) or you can set up your own development server.

### Building the development server

todo

### Setting up a development environment

Peercord requires the use of a Postgres 13 Database.
There are multiple ways to set this up depending on your operating system, however peercord is only tested with a database running under Debian 11.

The following steps should be executed on your server running Debian 11.

1. install postgres and enable it
```
sudo apt install postgresql-13
sudo systemctl enable --now postgresql@13-main
```

2. log into the cluster as the postgres user
```
sudo -u postgres psql
```

3. prepare the database for peercord
```
CREATE USER peercord WITH PASSWORD 'put a super secure password in here';
CREATE DATABASE peercord_db OWNER peercord;
\q
```

4. edit `pg_hba.conf` to allow you to connect to the database as peercord
```
sudo vim /etc/postgresql/13/main/pg_hba.conf
```

add the line: ``host    peercord_db        peercord     0.0.0.0/0               md5``

NOTE: these security settings are really bad for production since it means everyone can (attempt to) log into your database!


5. edit `config.json` to connect to your new database
- databaseUrl should be something like: `jdbc:postgresql://<YOUR DATABASE IP/HOSTNAME HERE>/peercord_db`
- databaseUser should be: `peercord`
- databasePassword should be: (whatever you set as the password);

6. format the database so the server can use it
- go to src.main.java.run.Debug
- uncomment `prepareCleanDebuggingEnvironment();`
- run Debug

If everything went according to plan, you should be able to launch DevelopmentServer and it should work

### using the development server with the client
On the login screen, spam click the PeerCord title text and you should get a dialogue that lets you change the API hostname. Change it to whatever your development server is hosted as (either hostname or IP address). Make sure to **not** have a '/' after the hostname

## Building the client (todo)
-idk but stuff about downloading javafx and changing the classpath to support it, etc



# 3. Class Diagram and Interface Specification - need brand new uml diagrams - one for client, one for server
### Class Diagrams
Client UML
Server UML
### User Interface Design and Implementation



# ****everything below is starter text that has to be deleted----------
55starterfiles
Starter Project for Comp 55

You will use this project as your base.
Make sure that you understand the two files provided here

## UML Class Diagram for files provided
![](media/55GroupProjectUML.jpg)

## UML Sequence Diagram for files provided
![](media/55GroupProjectSequenceDiagram.png)



