package lk.ijse.its1140bidapp;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientController {

    Socket remoteSocket;
    DataInputStream dataInputStream;
    DataOutputStream dataOutputStream;
    String name = "";

    @FXML
    private TextArea c_textArea;

    @FXML
    private TextField c_textField;

    @FXML
    private Label lbl_highestBid;

    @FXML
    private Label lbl_itemName;

    @FXML
    private Label lbl_userName;

    private static final Object lock = new Object();

    public void initialize(){

        TextInputDialog dialog = new TextInputDialog("User");
        dialog.setTitle("Join Bid");
        dialog.setHeaderText("Enter Name: ");
        name = dialog.showAndWait().orElse("Anonymous");

        lbl_userName.setText("Name: " + name);


        new Thread(()->{

            try{
                remoteSocket = new Socket("127.0.0.1", 6000);
                dataInputStream = new DataInputStream(remoteSocket.getInputStream());
                dataOutputStream = new DataOutputStream(remoteSocket.getOutputStream());

                dataOutputStream.writeUTF(name);
                dataOutputStream.flush();

                while(true){
                    String msg = dataInputStream.readUTF();

                    synchronized (lock){
                        if(msg.contains("Item:")){
                            int c = msg.indexOf("|");
                            lbl_itemName.setText(msg.substring(1,c));

                            int p = msg.indexOf("LKR");

                            lbl_highestBid.setText(msg.substring(p, msg.length()-1) + "(Starting price)");

                        }
                        else if(msg.contains("new")){
                            int p = msg.indexOf("LKR");

                            Platform.runLater(()->lbl_highestBid.setText(msg.substring(p)));

                        }
                    }

                    c_textArea.appendText(msg + "\n");
                }


            } catch (IOException e) {
                System.out.println("Client Disconnected!");
            }

        }).start();

    }

    @FXML
    void sendBid() throws IOException {
        dataOutputStream.writeUTF(name.length() + name + ":" + c_textField.getText());
        dataOutputStream.flush();
        c_textField.setText("");
    }

    @FXML
    void closeWindow(ActionEvent event){
        try{
            if (dataOutputStream != null){
                dataOutputStream.close();
            }
            if(dataInputStream != null){
                dataInputStream.close();
            }
            if(remoteSocket != null){
                remoteSocket.close();
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();

        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
