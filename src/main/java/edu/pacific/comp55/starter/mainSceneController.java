package edu.pacific.comp55.starter;
import javafx.scene.control.ScrollPane;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import javax.swing.Timer;
import java.util.concurrent.atomic.AtomicBoolean;

import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Invite;
import edu.pacific.comp55.peercord.http.api.data.application.Message;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import reactor.core.publisher.Mono;


public class mainSceneController implements Initializable, ActionListener {

	//Variables

	/*Channel testChannel = Main.peerCordClient.getRoomByUuid("a5cced09-8b90-478b-b5e2-060b7af40fbb")
            .flatMap(Room::getChannel)
            .block();*/
	Room testRoom = null;

	Channel testChannel = null;
	//Channel testChannel;
	private Stage stage;
	private Scene scene;
	private Parent root;
	private Instant oldestTime;

	@FXML
    private AnchorPane anchorRoot;
	@FXML
	private Button settingButton;
	@FXML
	private StackPane parentContainer;
	@FXML
	private TextField chatInputTxt;
	@FXML
	private TextArea chatTextArea;
	@FXML
	private Button sendMessButton;
	@FXML
	private VBox roomsVBox;
	@FXML
	private ScrollPane roomScrollPane;
	@FXML
	private Button roomSettingsButton;

	@FXML
	private ScrollPane memberthing;
	@FXML
	private VBox membersVbox;

	private LinkedList<Message> cachedMessages;

	private peercordEncryption encrypter = new peercordEncryption();

	private Timer timer = new Timer(700, this);

	private Map<String, Button> roomUuidToSidebarButton;

	//Functions

	@FXML
	public void settingPopUp(ActionEvent e) throws IOException {
		root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
		scene = settingButton.getScene();
		root.translateXProperty().set((scene.getWidth()/2));
		parentContainer.getChildren().add(root);
		Timeline timeline = new Timeline();
		KeyValue kv = new KeyValue (root.translateXProperty(), (scene.getWidth()/2) - 151, Interpolator.EASE_IN);
		KeyFrame kf = new KeyFrame (Duration.seconds(0.15), kv);
		timeline.getKeyFrames ().add (kf);
		timeline.play();
		return;
	}


	private String members = "Room Members: ";
	@FXML
    public void roomSettingPopUp(ActionEvent e) throws IOException {
        final Stage mystage = new Stage();
        mystage.initModality(Modality.APPLICATION_MODAL);
        mystage.initOwner(stage);

        VBox roomSettings = new VBox(20);
        roomSettings.setAlignment(Pos.CENTER);
        roomSettings.getChildren().addAll(new Label("Room Settings"));

        Label roomName = new Label();
        roomName.setText("Room Name: "+testRoom.getName());
        roomSettings.getChildren().addAll(roomName);

        Label roomOwner = new Label();
        roomOwner.setText("Room Owner: "+testRoom.getOwnerId());
        
        Label roomMembers = new Label();
        ArrayList<String> members = new ArrayList<String>();
        testRoom.getMembers().subscribe( User -> {
//        	members = members + User.getUsername() + "   ";
        	members.add(User.getUsername());
        	String memberNames = String.join(", ", members);
        	roomMembers.setText("Room Members: "+ memberNames);
        });
        roomSettings.getChildren().add(1, roomMembers);

//        roomSettings.getChildren().addAll(roomOwner);

        TextArea inv = new TextArea();
        inv.setEditable(false);
        inv.setVisible(false);


        Button getInvite = new Button("Generate Invite Code");
        roomSettings.getChildren().addAll(getInvite);
        roomSettings.getChildren().addAll(inv);
        getInvite.onMouseClickedProperty().set(mouseEvent -> {
            try {
                testRoom.createInvite().subscribe( invite -> {
                    String str = invite.getUuid();
                    System.out.println(str);
                    Platform.runLater(() -> {
                        inv.setText(str);
                        inv.setVisible(true);
                    });
                });

            } catch(Exception ex) {
                System.out.println("no invite code for you");
                ex.printStackTrace();
            }
        });


        Scene myscene = new Scene(roomSettings, 400, 200);
        mystage.setScene(myscene);
        mystage.show();
    }

	public String decrypt(Message message, peercordEncryption encrypter) {
		String messageContent;
        if (message.getEncryption() == EncryptionType.AES.ordinal()) {
            try {
                messageContent = encrypter.decrypt(message.getContent(), message.getAuthor());
            } catch (Exception e) {
                messageContent = "[[[ Failed to decrypt - " + e.getMessage() + " ]]]";
            }
        } else if (message.getEncryption() == EncryptionType.NO_ENCRYPTION.ordinal()) {
            messageContent = new String(message.getContent(), StandardCharsets.UTF_8);
        } else {
            messageContent = "[[[ Failed to decrypt - message uses unsupported encryption type, you may need to update your client ]]]";
        }
        return messageContent;
	}

	public Mono<Void> getRecentMessagesOnStartup() {
		AtomicBoolean oldestMessageStamp = new AtomicBoolean(true);
		//AtomicReference<Message> latestMessage = new AtomicReference<>(testChannel.getLatestMessages(1).blockLast());
		return testChannel.getLatestMessages(20).collectList().doOnNext(list-> {
			cachedMessages = new LinkedList<Message>(list);
			List<Message> rev = new LinkedList<>(list);
			Collections.reverse(rev);
			for (Message message : rev) {
				if(oldestMessageStamp.get()) {
					oldestTime = message.getTimestamp();
					oldestMessageStamp.set(false);
				}
				String username = message.getAuthorAsUser().map(User::getUsername).block();
				String timestamp = message.getTimestamp().toString();
				String msgText = username + "  "+ timestamp + " : "  + decrypt(message, encrypter);

				chatTextArea.setText(msgText + "\n" + chatTextArea.getText());
			}

		}).then();

	}
	@FXML
	public Mono<Void> getOlderMessages() {
		final boolean[] oldestMessageStamp = {true};
		//AtomicReference<Message> latestMessage = new AtomicReference<>(testChannel.getLatestMessages(1).blockLast());
		return testChannel.getMessagesAroundTimestamp(10, oldestTime, true).collectList().doOnNext(list -> {
			cachedMessages.addAll(list);
			List<Message> rev = new LinkedList<>(list);
			Collections.reverse(rev);
			for (Message message : rev) {
				if(oldestMessageStamp[0]) {
					oldestTime = message.getTimestamp();
					oldestMessageStamp[0] = false;
				}
				String username = message.getAuthorAsUser().map(User::getUsername).block();
				String timestamp = message.getTimestamp().toString();
				String msgText = username + "  "+ timestamp + " : "  + decrypt(message, encrypter);

				chatTextArea.setText(msgText + "\n" + chatTextArea.getText());
			}
		}).then();

	}

	public Mono<Void> getMostRecentMessage() {
		if (cachedMessages != null && cachedMessages.size() > 0 && cachedMessages.getLast() != null) {
			return cachedMessages.getLast().getMessagesAfterThisOne(10).doOnNext(
					message-> {
						cachedMessages.add(message);
						String username = message.getAuthorAsUser().map(User::getUsername).block();
						String timestamp = message.getTimestamp().toString();
						chatTextArea.appendText(username + "  "+ timestamp + " : "  + decrypt(message, encrypter) + "\n");
					}
			).then();
		} else {
			return getRecentMessagesOnStartup();
		}
	}

//	public void showMess(String mes) {
//		StackPane layout = new StackPane();
//		chatTextArea.setEditable(false);
//		Text text = createText(mes);
//        Rectangle rec = enRect(text);
//		chatInputTxt.setText("");
//		layout.getChildren().addAll(
//                rec,
//                text
//        );
//		layout.setAlignment(Pos.CENTER_RIGHT);
//		VBoxPane.getChildren().add(layout);
//		Timeline timeline = new Timeline();
//		KeyValue kv = new KeyValue (layout.translateYProperty(), 10 , Interpolator.EASE_OUT);
//		KeyFrame kf = new KeyFrame (Duration.seconds(0.5), kv);
//		timeline.getKeyFrames().add(kf);
//		timeline.play();
//	}

	private Text createText(String string) {
        Text text = new Text(string);
        text.setBoundsType(TextBoundsType.VISUAL);
        text.setStyle(
                "-fx-font-family: \"Times New Roman\";" +
                "-fx-font-style: regular;" +
                "-fx-font-size: 20px;"
        );
        return text;
    }
//	private Circle encircle(Text text) {
//        Circle circle = new Circle();
//        circle.setFill(Color.web("#a9b7cc"));
//        final double PADDING = 10;
//        circle.setRadius(getWidth(text) / 2 + PADDING);
//
//        return circle;
//    }

	private Rectangle enRect(Text text) {
        Rectangle rect = new Rectangle((int) getWidth(text), (int) getHeight(text));
        rect.setFill(Color.web("#a9b7cc"));
        rect.setStyle("-fx-blend-mode: multiply ;");
        return rect;
    }

	private double getWidth(Text text) {
        new Scene(new Group(text));
        text.applyCss();

        return text.getLayoutBounds().getWidth()*1.5;
    }

	private double getHeight(Text text) {
        new Scene(new Group(text));
        text.applyCss();

        return text.getLayoutBounds().getHeight()*2;
    }


	@FXML
	public void sendingMessage(ActionEvent e) throws Exception {
		if (testRoom == null) return;
		String message = chatInputTxt.getText();
        //peercordEncryption encrypter = new peercordEncryption();
		//showMess(chatInputTxt.getText());
//		VBoxPane.setSpacing(2);
		testChannel.sendMessage(encrypter.encrypt(message, Main.peerCordClient.getSelfUserUuid()), EncryptionType.AES.ordinal()).subscribe(messsage -> System.out.println("sent " + messsage.getTimestamp()),
                throwable->throwable.printStackTrace());
        chatInputTxt.setText("");
	}

	@FXML
	public void addingRoom(ActionEvent e) throws Exception {
		final Stage dialog = new Stage();
		dialog.initModality(Modality.APPLICATION_MODAL);
		dialog.initOwner(stage);
		VBox dialogVbox = new VBox(20);
		ObservableList<Node> children = dialogVbox.getChildren();

		children.add(new Label("Add a room"));

		TextField nameTF = new TextField();
		nameTF.setPromptText("Name");
		children.add(nameTF);

		TextField passTF = new TextField();
		passTF.setPromptText("Encryption Password");
		children.add(passTF);

		Label errorText = new Label();
		errorText.setVisible(false);
		children.add(errorText);

		Button submitButton = new Button("Create");
		submitButton.onMouseClickedProperty().set(mouseEvent -> {
			try {
				Main.peerCordClient.createRoom(nameTF.getText(), passTF.getText())
						.subscribe(
								room -> {
									Platform.runLater(() -> {
										refreshRooms();
										dialog.close();
									});
								},
								throwable -> {
									if (!(throwable instanceof ApiException)) {
										throwable.printStackTrace();
									}
									Platform.runLater(() -> {
										if (throwable instanceof ApiException err) {
											errorText.setText(err.getMessage());
											errorText.setVisible(true);
										} else {
											errorText.setText("Unexpected failure: " + throwable.getClass().getSimpleName() + " : " + throwable.getMessage());
										}
									});

								}
						);
			} catch (Exception ex) {
				System.out.println("failed to hash password");
				ex.printStackTrace();
				errorText.setText("Failure to hash password: " + ex.getClass().getSimpleName() + " : " + ex.getMessage());
				errorText.setVisible(true);
			}
		});
		children.add(submitButton);


		Scene dialogScene = new Scene(dialogVbox, 300, 200);
		dialog.setScene(dialogScene);
		dialog.show();
	}


	@FXML
	public void joinRoom(ActionEvent e) throws Exception {
		final Stage mystage = new Stage();
		mystage.initModality(Modality.APPLICATION_MODAL);
		mystage.initOwner(stage);
		VBox joinPop = new VBox(20);
		joinPop.setAlignment(Pos.CENTER);
		joinPop.getChildren().addAll(new Label("Join Room With Invite"));
		TextField inviteTextField = new TextField();
		inviteTextField.setPromptText("Enter Invite Code");
		joinPop.getChildren().addAll(inviteTextField);
		Label errorMessage = new Label();
		errorMessage.setVisible(false);
		joinPop.getChildren().addAll(errorMessage);
		Button joinButton = new Button("Join");
		joinButton.setLayoutX(130.0);
		joinPop.getChildren().addAll(joinButton);
		Scene myscene = new Scene(joinPop, 300, 200);
		mystage.setScene(myscene);
		mystage.show();

		joinButton.onMouseClickedProperty().set(mouseEvent -> {
			try {
				Invite invite = Main.peerCordClient.getInviteByUuid(inviteTextField.getText()).block();

				invite.useInvite().subscribe(
						room -> {
							Platform.runLater(() -> {
								errorMessage.setText("Room "+room.getName()+" successfully joined");
								errorMessage.setStyle("-fx-text-fill: #40b840");
								errorMessage.setVisible(true);
								System.out.println("Joined " + room.getName() + " - " + room.getDescription());
								refreshRooms();
							});
						},
						throwable -> {
							if (throwable instanceof ApiException ex) {
								System.out.println("Failed to join - " + ex.getMessage());
							} else {
								throwable.printStackTrace();
							}
						}
				);

//				Main.peerCordClient.getInviteByUuid(inviteTextField.getText())
//			    .subscribe(invite -> {
//			        invite.useInvite();
//			        refreshRooms();
//			    });

			} catch(Exception ex) {
				System.out.println("did not join room");
				errorMessage.setText("Room was not joined");
				errorMessage.setStyle("-fx-text-fill: #FF5733");

				errorMessage.setVisible(true);
			}


		});
	}


	@FXML
    public void roomScrollPane () {
//		try {
//			root = FXMLLoader.load(getClass().getResource ("/mainScene.fxml"));
//		} catch (IOException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		//scene = roomsVBox.getScene();
//		
		roomsVBox.setAlignment(Pos.TOP_CENTER);
    }

	@FXML
	private Label roomName;

	public void updateRoomScrollPane(List<Room> rooms) {
		Platform.runLater(() -> {
			roomsVBox.getChildren().clear();

			for (int i = 0; i < rooms.size(); ++i) {
				Button box = new Button();
				box.setPrefWidth(127);
				box.setPrefHeight(94);
				Room newRoom = rooms.get(i);
				box.setText(newRoom.getName());
				box.setStyle("-fx-background-color:#8082ad");
				int finalI = i;
				roomUuidToSidebarButton.put(newRoom.getUuid(), box);
				box.onMouseClickedProperty().set(e -> {
					try {
						System.out.println("Unhighlight the past room");
						roomUuidToSidebarButton.get(testRoom.getUuid()).setStyle("-fx-background-color:#8082ad");
						roomName.setVisible(true);

					} catch (NullPointerException ignored) {}

					box.setStyle("-fx-background-color:#60629d");
					chatTextArea.clear();
					chatTextArea.setText("loading...");

					rooms.get(finalI).update().subscribe(
							room -> {
								Platform.runLater(() -> {
									testRoom = room;
									testChannel = room.getChannel().block();
									System.out.println("displaying room label");
									refresh();
									roomSettingsButton.setVisible(true);
									System.out.println(room.getName());
									roomName.setText(room.getName());
								});
							},
							throwable -> {
								Platform.runLater(() -> {
									if (throwable instanceof ApiException ex) {
										chatTextArea.setText("\nProblem loading: " + ex.getMessage());
									} else {
										chatTextArea.setText("\nFailed to load: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
									}
								});
							}
					);
				});

				roomsVBox.getChildren().add(0,box);
			}
		});

	}
	
	
	
	
	public void refresh() {
		chatTextArea.clear();
		refreshMembers();

		final Stage mystage = new Stage();
		mystage.initModality(Modality.APPLICATION_MODAL);
		mystage.initOwner(stage);
		
		VBox passPop = new VBox(20);
		passPop.setAlignment(Pos.CENTER);
		passPop.getChildren().addAll(new Label("Enter Room Password"));
		
		TextField passTextField = new TextField();
		passTextField.setPromptText("Enter Room Password");
		passPop.getChildren().addAll(passTextField);
		
		Label errorText = new Label();
		passPop.getChildren().addAll(errorText);
		errorText.setVisible(false);
		
		Button Enter = new Button("enter");
		Enter.setLayoutX(130.0);
		passPop.getChildren().addAll(Enter);
		
		Scene myscene = new Scene(passPop, 300, 200);
		mystage.setScene(myscene);

		try {
			if (testRoom.getStoredPassword().isEmpty() || !testRoom.checkPassword(testRoom.getStoredPassword().get())) {
				mystage.show();
				Enter.onMouseClickedProperty().set(mouseEvent -> {
					boolean isValid = false;
					String passAttempt;
					passAttempt = passTextField.getText();
					try {
						isValid = testRoom.checkPassword(passAttempt);
					} catch (Exception e) {
						e.printStackTrace();
					}
					if (isValid) {
						mystage.close();
						System.out.println("Password is valid!");
						// start message check timer after getting messages to avoid race condition
						Main.peerCordClient.getData().getRoomUuidToPasswordMap().put(testRoom.getUuid(), passAttempt);
						Main.peerCordClient.getData().save();
						getRecentMessagesOnStartup()
							.doFinally(ignored -> timer.start())
							.subscribe();
					} else {
						System.out.println("Password is invalid");
						errorText.setText("Room password is invalid. Try again.");
						errorText.setStyle("-fx-text-fill: #FF5733");
						errorText.setVisible(true);
						return;
					}
				});
			} else {
				getRecentMessagesOnStartup()
				.doFinally(ignored -> timer.start())
				.subscribe();
			}
		} catch (Exception exe) {
			System.out.println("Failed to hash password: " + exe.getMessage());
			throw new RuntimeException(exe);
		}
		chatTextArea.clear();
	}

	public void refreshMembers() {

		Platform.runLater(() -> {
			membersVbox.getChildren().clear();


			testRoom.getMembers()
					.take(100)
					.subscribe(
							u -> {
								Button box = new Button();
								box.setPrefWidth(200);
								box.setPrefHeight(40);
								box.setText(u.getUsername());
								box.setStyle("-fx-background-color:#8082ad");

								box.setOnMouseClicked(mouseEvent -> {
									u.update().subscribe(user -> {
										Platform.runLater(() -> {
											final Stage dialog = new Stage();
											dialog.initModality(Modality.APPLICATION_MODAL);
											dialog.initOwner(stage);
											VBox dialogVbox = new VBox(20);
											ObservableList<Node> children = dialogVbox.getChildren();

											children.add(new Label(user.getUsername()));
											children.add(new Text("Joined: " + user.getTimestamp().toString()));
											children.add(new Text("About: "));
											children.add(new Text(user.getAbout()));
											Scene dialogScene = new Scene(dialogVbox, 300, 200);
											dialog.setScene(dialogScene);
											dialog.show();
										});
									});
								});

								Platform.runLater(() -> membersVbox.getChildren().add(box));

							}
					);

//			membersVbox.getChildren().add(0,box);

//			for (int i = 0; i < rooms.size(); ++i) {
//				Button box = new Button();
//				box.setPrefWidth(127);
//				box.setPrefHeight(94);
//				Room newRoom = rooms.get(i);
//				box.setText(newRoom.getName());
//				box.setStyle("-fx-background-color:#8082ad");
//				int finalI = i;
//				roomUuidToSidebarButton.put(newRoom.getUuid(), box);
//				box.onMouseClickedProperty().set(e -> {
//					try {
//						System.out.println("Unhighlight the past room");
//						roomUuidToSidebarButton.get(testRoom.getUuid()).setStyle("-fx-background-color:#8082ad");
//						roomName.setVisible(true);
//
//					} catch (NullPointerException ignored) {}
//
//					box.setStyle("-fx-background-color:#60629d");
//					chatTextArea.clear();
//					chatTextArea.setText("loading...");
//
//					rooms.get(finalI).update().subscribe(
//							room -> {
//								Platform.runLater(() -> {
//									testRoom = room;
//									testChannel = room.getChannel().block();
//									System.out.println("displaying room label");
//									refresh();
//									roomSettingsButton.setVisible(true);
//									System.out.println(room.getName());
//									roomName.setText(room.getName());
//								});
//							},
//							throwable -> {
//								Platform.runLater(() -> {
//									if (throwable instanceof ApiException ex) {
//										chatTextArea.setText("\nProblem loading: " + ex.getMessage());
//									} else {
//										chatTextArea.setText("\nFailed to load: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
//									}
//								});
//							}
//					);
//				});

//			}
		});

	}

	public void refreshRooms() {
		System.out.println("Getting rooms");
		// collect a list of rooms in the background and send it to the sidebar
		Main.peerCordClient.getSelfAsAccount().flatMap(
				account -> account.getRooms().collectList()
		).subscribe(
				rooms ->
						Platform.runLater(() ->
								updateRoomScrollPane(rooms))
		);
	}

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		roomUuidToSidebarButton = new HashMap<>();
		roomSettingsButton.setVisible(false);

		System.out.println("Getting rooms");
		Main.peerCordClient.getSelfAsAccount().subscribe(account -> {
			// rooms are already cached in the client, no need for caching them here
			List<Room> rooms = account.getRooms()
					.collectList().blockOptional().orElseThrow();

			// this needs to be inside the subscribe now, otherwise it gets called before the rooms are fetched
			System.out.println("Displaying Rooms");
			updateRoomScrollPane(rooms);
		});

		chatTextArea.setText("<-- Click a room to chat");

		// init room scroll pane
		roomScrollPane();


		chatTextArea.setEditable(false);
	}

	@Override
	public void actionPerformed(java.awt.event.ActionEvent e) {
		// use blocking here because it's in the timer thread and avoids duplicate jobs
		try {
			getMostRecentMessage().block();
		} catch (Throwable t) {
			System.out.println("problem happened while getting most recent message. This doesn't mean much unless it happens a lot");
			System.out.println(t.getClass().getSimpleName() + " - " + t.getMessage());
		}

	}

	public void getOlderMessagesWrapper(ActionEvent actionEvent) {
		getOlderMessages().subscribe();
	}
}
