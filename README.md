
# 1. An Overview of what your project is
## Customer Statement of Requirements
![](media/login.png)
Motivation: Our chat app aims to provide a user-friendly interface and efficient platform for communication between individuals and groups, with the added benefit of strong encryption to ensure the privacy and security of users’ conversations. With the growing trend of remote work, social distancing, and online learning, there is a greater need for reliable and accessible communication tools that can also protect users’ sensitive information. Our app seeks to address this need by offering a secure and streamlined messaging platform that can be accessed on multiple devices. Our app aims to provide the privacy benefits of solutions such as Matrix alongside the ease-of-use and the universal appeal of Discord. We aim to create an interface that is easy to use and is aesthetically pleasing in order to appeal to both the “normie” who just wants to chat with their online friends, as well as the more knowledgeable, “redpilled”, end user who seeks out features like encryption, and software made by more trustworthy developers (we are very trustworthy).

Solutions: Our chat app solves these problems with strong encryption technology to protect users’ conversations from unauthorized access. Users can quickly create and join chat rooms, and send messages without the need to share personal information. The encryption technology ensures that all messages are scrambled in the transit and can only be unscrambled by authorized users with the proper decryption keys. This app is also designed to be user-friendly, with a clean and intuitive interface that can be easily navigated by users of all technical backgrounds. 

Privacy: The growing threat to online security and privacy creates a need for a secure messaging solution that is easy to use and understand. The added security benefits of our application allow for not even the server to know what your messages say, meaning you can be sure that no matter who is hosting your messages, they can’t snoop in on your private conversations. Alternative insecure platforms such as Discord could allow for a hacker or rogue employee to listen in on your conversations. Discord additionally collects your data for “analytical purposes.” Although they are not known to sell it, users of peercord will be sure to find more peace of mind knowing that we will not be collecting user’s private data at all, and that users are free to host their own instance of peercord in order to make sure they’re the only ones handling their data. We will accomplish end-to-end military-grade AES encryption. The AES encryption algorithm itself was adopted by the NSA in 2003 to protect top-secret classified government documents, and is considered the golden standard of encryption. 

# 2. What features are implemented and what has not yet been implemented
We were able to implement end-to-end encryption, replies, a nice interface, and multi-user messaging.
From our project proposal, we were not yet able to implement image support, emojis, editing/deleting messages, and reactions.

## Stakeholders
  For our project, stakeholders would include anybody who has any kind of interest in the outcome of our project. This includes the professor and TA of the COMP 55 class as they will be interested in the final status of our app, how it aligns with the curriculum, and how much we have learned from the project. The students of the COMP 55 class are also stakeholders as they are potential users of the app and will be presented the app at the end of the semester. Members of our team, NullPointerException, are also stakeholders as we will be affected and graded by the outcome of our project. The University of the Pacific admin may also be considered stakeholders since we, as students, represent the University. Lastly, other potential users of our app are also stakeholders. This can range from people interested in chat app alternatives, people that feel unsafe sending messages online and are searching for encrypted messaging platforms, and many more.
  
## Actors and Goals
  The actors are people who are involved in the development of our project. This includes all the members of our team, NullPointerException. It also includes the professor and TA of the COMP 55 class who will help give us feedback and guidance. Additionally, any other peers that aid us in developing our app will also be considered actors. The application itself may also be considered an actor.
  The goal for our team is to work together and create a functioning chat app with encryption that can satisfy all the features that we listed in the project proposal.
  The goal for the professor and TA is to see that we have successfully created an application in Java that is fully functional and meets the rubric requirements, as well as to see that we have gained some value from this experience.

## Use Cases
### Casual Use-Case Descriptions (from the previous report, designated what is implemented and not) 
1. **One user wants to continue chatting with his friend. He can open the app, send and receive messages, delete a message that he sent, send images. - Not fully implemented, only partial. Can be considered for future work. We were not able to implement image support or deleting messages.
2. One user wants to start a new chat with a new friend.
3. **A user wants to add a friend. - Not implemented, can be considered for future work. We got rid of the friends option.
4. One user opens up the app to check to see if he received any new messages. 
5. A user wants to join a private room with multiple users. 
6. **A user wants to leave a room. - Not implemented, can be considered for future work.
7. A user wants to start a new room with multiple other users.
8. **A user wants to open the app and check the chat log of all the messages sent/changes done to one of the rooms that he is in. - Not implemented, can be considered for future work. 

### First Use Case: user wants to continue chatting with a friend
```
1. A user named Brian opens up the application on his computer.
2. He enters his username and password to log in.
	2.1 He enters the incorrect username and/or password and gets a small error message. He must try again.
3. His screen switches to the main screen.
4. He wants to talk to his friend Bill so from a menu of current chats, he chooses the one with his friend Bill.
5. He inputs the password for his chatroom with Bill.
	5.1 He inputs the wrong password and is not able to view his chatroom with Bill. He must try again.
6. He opens the chat and sends Bill a message.
7. He receives a message from Bill in response.
8. After exchanging messages with Bill for a while, he is tired so he exits out of his chat with Bill and closes the app.
```


### Second Use Case: user wants to start a new chat with friend
```
1. A user named Brian opens up the application on his computer.
	1.1 If he has not recently logged in, he will enter his username and password to log in.
	1.2 If he has recently logged in, opening the app will immediately load the menu screen and bypass the log in screen.
3. He wants to start to create a new chatroom with his friend Bob.
4. He clicks on the button to create a new chatroom. He enters a room name along with a password for that room. 
5. This generates an invite code for the user will have to send to Bob through some third-party platform.
6. Brian sends a couple messages into their new chatroom.
7. Bob accepts the invite and sends the Brian a message.
```
![](media/invite_user.png)


### Third Use Case: user accepts invite to chat with a friend
```
1. Bob gets an email/text invite from his friend Brian to start chatting on peercord.
2. Bob opens the peercord app. He signs up by entering a username, email, and password.
	2.2 He gets an error message saying that either his username or email is already linked to an account, and he must enter a new one.
	2.3 He gets an error message saying that his chosen password is too short. He must enter a new one.
	2.3 He gets a message saying his password has been found in security breaches. He has the option to modify his password or keep it.
3. Bob then clicks on the join room button and enters the invite link and password provided by Brian.
	3.1 He inputs the code incorrectly and gets an error message, he must try again.
4. The room pops on his menu of chat rooms on the left side of his screen.
5. He clicks on the room, and puts in the room password that Brian sent to him with the invite code.
	5.2 He inputs the wrong password, so although he is in the room, he cannot view the messages. He must try again. 
5. The roomname and previous messages populates his screen.
	5.1 Bob sees the list of users in the chatroom on the left side of the screen and clicks on one to see when they joined.
6. Bob sends a message and chats with Brian and the other users he has invited to the room.
7. Bob gets tired and closes the app.
```
![](media/signup.png)


### Fourth Use Case: a user wants to modify his account details
```
1. Bob opens the peercord app.
2. Bob logs into the app with his username and password.
3. He clicks on the settings button on the upper right corner.
4. He modifies his account.
	4.1 He wants to modify his username so he inputs a new username and clicks save.
	4.2 He wants to change his email associated with the account so he inputs a different email and clicks save.
	4.3 He wants to change his account password so he inputs a new password and clicks save.
	4.4 He wants to modify his about me section so he types up a fun description and clicks save. 
5. He logs out and closes app.
```
![](media/modify_account.png)


### Use Case Diagram
![](media/newnewusecase.png)




# 3. How to build and use the project / play the game

## Building the development server

You can either use the production server which will be up for a limited time at api.peercord.xyz (I just bought that domain as I'm typing this) or you can set up your own development server.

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

## Building the client
We built our app's interface using JavaFX. Therefore, you need to download JavaFx in order to run it.
1. Go to `https://gluonhq.com/products/javafx/` and download the JavaFX SDK for your OS.
2. Depending on the IDE that you are using, you will need to go to `https://openjfx.io/openjfx-docs/` and see what other settings you have to configure.
For example for running eclipse on MacOS, you will need to add the JavaFX library to your classpath as well as create a new launch configuration for the project adding the line below as a VM argument
```
--module-path /path/to/javafx-sdk-20/lib --add-modules javafx.controls,javafx.fxml 
```


## Using our App
To use our app:
1. Run the development server(unless the production server is still up, in that case you can skip this step.)
2. Run Main.java
3. Create an account
4. To create a room, simply click "add room" on the bottom left corner and specify a room name and password. To invite people to your room, click on the "Invite to Room" button on the top right corner of the screen. A dialog box will pop up where you can generate an invite code. You must then copy the generated invite code and send that code along with the room password to someone through some third-party platform.
5. To join an existing room, click "join room" on the bottom left corner and input an invite code that someone sent you. The room will pop up on the list of rooms on the left side. You can then click on that room, input the room password, and start chatting.
6. In the settings you can also do things like change your username, password, and about me section.


## Class Diagram and Interface Specification
### Server UML
![](media/server-final-uml.jpg)
This is probably hard to read, so here is the gigantic link to a more readable image of the server uml:
(https://www.plantuml.com/plantuml/svg/x5hDRkCu4hxtKmYOYnk93dCr1i6w7IVnRdu2__JCOZ0mQAdYS5iYDIILJZ2OVlOLfJ8jKfJPTXjpIWuMKlpgOx6gM2M9-fTKHAWoppvyI38YPNG9Bv3n8WUcvY1UG4H_VOYglxygeAB9tz5PJYWRp9MWRFFx7n-7qGkdwOU_j_gDqfYp9xhfg5vEhaRBsyLg_71_DRrUFOuMDyEeeQgHCIcAJqJ29HMGA2xUxD66fsVmcKirBKPfAa1APqYfuf4BDOmeKuseWA80COpMRmf-_wEHfKIHDP6m59cjRmOa2F_88v7oAnUf6RNNdN6I3j1Llg56gHzm9NX-HJCOw1y_xAkW2XQyHhLZS1xrwsn0NS8JAJEbZMjhQM0zFd82ee6DjGOonwZq8sxQeV6DOtpq46NAo1_h86dfBaoDrRj8UUWkM-7g7pOnSo7Ii-fctEiaQNiWZBQy4S0Qpr2c_1ZZfSP5Vf3biS2KblV2KCkJVhYTT8K0fUZJsxybPqO10x0h8zSPNvEi8gZqc9ATId8t-csrUFZFv7vUNLQZyVXXURzeiiTmZ4hr3Ap2LpgSVGOXgqkNwd4qd__wCBjSpHSFiz7rPFLvCfjF7-vNFxjy1TNhoa0XHmmiBNY5kIF5CAf-VccMSHvDSE2YyHLbL0rGjtQAjTT_Ilarg86EDM9cy6S9Kfr7bamMd4bmD1-vF5grF5Rp4genE4OvJZb23zJMOR1QpEGrWK875eDnPejDRla75y-2VoNh37h6ju5iuKmUB9aiYu8B1Uasy-UA2x81pB48NXMmjDVI886ntSnvpvbE72xoIkueXQRRfzkU2LYPHxgMbTrDCb-EnvFvt95UZQQtozbaP-OsQAWVIyrcT-EVjfX1CzL7gv6KqbEESG1DDVbW9elZ2xJRf4YP922bGQ27slRjZ9u8mKK_59SYW4ZERDjGqrhFEI9swvhLcfvruG3YtJmtHMIfQDO9YAXdJQTCWM0agoqPz6yVl_OToNHQG8eRy622LYRVWNhcwS4CK_P2Cfek-1TWtwsilNfLPXcQhVkGfvmOXplAzOH4rHsEaHnyqvee3gCrvnaGvYSnlU-7I2OveTaFCOpMl5H7CIJFa7pHhH93uAdAspx_go3wLiDgrrGdu1D9mAJhDbN9MYf14bNDqJGu0NyEVVGw4uQ1q5jikkcTbAuy8HisnvCHYagHLaewH8DT55jrGkUnSJxDYmnoO4ew0Jb154xX-XFu-qHExlTisx7NXdNCcGBZpMzbIStZ7agmdXYfGsIiG2RJQjnk5Px1ajA4Crj2T3MmHOhc81N9Ys6KSTSs7LHtbKVFw24_OELQrqhe-C8VXruKSlN3xFK6OJQTUHX84buozRxlJhxlZ6zFiMD0TrPR93ZFvLQ4BnM-FGcgYLjYrnhV7kcTet3V1xbiXsyAL6pbQB-V_63_Ci9W_mQOiXUgu3t_Jv__wDhlwpoEqe5x1hT3TuEikaK_4K0K5xOm9w-h_t7AXjNy2ZOWS4ky5dg5m-YMXneG6jw_lMWzlkfVDIeVlkpzdAN77gzcUydj5PSIfF6BX_xuujRlKcTNnXTzoRGNYJE7e7RCmj0mhTVp0QI_FCqupz-BqwcB4phsmDA4AWVcUxS2fI0JGUjtMw7xKVwLWV3KhreruwPyGRu6qRaRU2RosJfq-2P9fcm9LI1gFkdKFf9jk17PJl0NENUn_uGDnrSUZo_r19gwlK6zQTABmWdxORRlWZ1_JRW3ASdc_Pxbz6N1-FOQ3kkQoJDX3BBLtkQsQwcCC2uXuInTyQSd2Sh9-pKySTs4Fw5vvXw5bNgZ6xJ7xaCtHTueog4-5qAMQb-wn9Ysf_08i4Iy5GhILT8mUOSfPolrLe1_hMZIaOlT7wOi52Oqnjs6yKLlzWImQ6KGx8b24Eml8RTyGzbx0Jbf0J5dHnigrObVPRvxrtRkDHpqei-yn-X_gQBdC36ipn2GCYRDIuJbSdffwSUjcZ5j3lXHhhKxyBEQr9p8eeOvr_2S30cUQqVS04dRtp3KFDjJEGQ2A9X3KWh0qoVp1OMH6dnhAUuvdbcC7a3ZS4Jhsoec8AsciNLNfxR6s0fiOUTvFIRLMhcmPRuE4UywXDqsOr-lZGEzzcotWW5UFxe39cYXAnAVrzERVv5FEyRrEhh65MldkBB6FQuK7UIAToxI8sY79z36JMSTDxKLSMzuFaVn7kgEbekRrUUVL-QJbEbYCXijfW_tS_mooe8NH4ZuH2HDVEbk7cayvttcrBB9-LqWy7zpfKpLFxt7X_ennR25ML1aaRZRSKuoDMYZpQun9v7QUz9rNtmp-Mqrcir6_nr6LNw8pZIQJIxu3RpYkgrzkJlAT0yyEoUQ-4LFtv5Tad49lQCRKFXwTImWrHb1CldfhJa3Dj53oFTgcxFixo7GO5sNV6heZ_vfwwgePwm83Z7NqWZRvxDDI_hnI1_0wcT45wjbNYmam1JMCZbbOomwJlN2pBwbKls2u0iVNOTe97Z9qeMfAovlnf4TVt071kSYANQqTYFpVmZWwc5K1dZT0ouBy-M2OtXGwQ1wqM-h3l50_mGdrA10Bze_bSwGWVxP0wlVYK3pOdBGNFQWKyZ0eCD-apPnm6fCE9Uz-RyVAQ-uq8lqzX1RHm9BhmG5PZuTilxRRvS5bGjkVsfgZUgfGmJwVkym2f8aKAZZx4y8Io0xN1SpoRbbyjshw-UIZG29tQVz7EHlJ76w7kjxkkg7GQ8ePzsRukREDD5joPr0WtqTpQWd3QyUjQVmjRgpWYHVo0QwNMem0rbcQWxg_xrSouuKCGoyvoiu8eto2OpWmd_0RQJXW5QBn85_fvsjZEEgj2Sz3BktjfrEN7dKjEqi7V_7AV4n7Zn2VhNzkB8YCpEp9VOs-k149vabragfYlgqNJZjqyagPJDw7HRRpXkX7TfykLw7PY_pTaf2Jo7D_ywKH-XnWHENYV0VsI-Zl8TvBYEt1KPReB5bxhAl6LXE5shahvpUrZdj694znbuFKzPXdZfAJXaZmQBYE1_tIhYrucACUlLRWSueI7NgCxf8NXtk-ZXj4OdzwGNZFwyXTlMsz3aUOv_EBwyn_7BgJNdpZtj8unTuLGWDCV7NysrSXR-0OVFrMxjoX647nYTBwocAF3CGfb4WG52BC0Xtia8S3VRzG5CWO218e06LIYG1Ces5pOfKwhn8fQ98nSUJ1ITFE6tQ8FfCj_xxG--wFzzwlGMtUeTuhmWatfK7jj0XYz6l1h3Gcyp0B88PSyRxCo0XuxgNfA-IfA-QfA-UMCP0GYIK4_Lrdh-laZkldYaVBe5AGhrQtjmDJkRxOWnJ0jCULHDkzuTioWrQbWtWiihWPLa3c8KTOjs90FcZa2HWLeK1pVSp7UfmdzF0PbE36qQnPdX_mNcU8bzRN0ATx6mGySBiflFLHxOoCMrqBCptOQ1nlvHaZvOI_lwRZiRjP_ZbrqJHVbDiBPpcKt12ju8INi7mZCDYBtrWekf36p9OAyYyInu5orRoA9TxlB6O2WadXCE9H9AdL0m1VtgN18dxBWcIIyOXKlIyFqCne_YyCnoJlrKk89F9otvM35wv61okz-_0PERe0LrDAO5-EYS7ImF7XKy-UM54CCaMR40f0G0gLY3vQNBoSriK-9DyVptlfwcjWVvhYbhFmwtikK6yYrxSt9JXxXJhCDyxwbW0BrglJLCTDk-EEjIOY99HuziozHpkZHPoGWsY6weV7L4jkQ86mHbLipjgeVxDFu74qyIKV4uitVlKJd18J1sHt52nIMpBN6vD9Dnx5z4LA1Sml0lU2chtuLh2gPHnKSqjr2JSxov5nuAQ4ce8yTIzWRkrcPO8516P9PzgUqRp_u1HYaOQwZcSqsBW1vwgSDgf0kVhL15-Lquj09Fg_6Wc2CKBNUacc2vlo6HPkz-ocat0Snn6tfKVFeLvRsCpMHYh_NtU87dzSVqB)

### Client UML

### Interaction Diagrams Reflecting Use-Case Diagram

