package lk.ijse.its1140bidapp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ServerController {

    static ServerSocket serverSocket;
    static List<DataOutputStream> dataOutputStreams = new ArrayList<>();

    static double currentHighest = 0;
    static String currentHighestName = "";

    static String itemInfo = "";
    static String status = "";


    private static final Object lock = new Object();

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        String itemName = "Vintage Watch";
        double itemPrice = 5000;
        currentHighest = itemPrice;

        itemInfo = "[Item: " + itemName + " | Starting price: LKR " + itemPrice + "]";

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(6000);
                System.out.println("[Action server Started - Port 6000]");

                while (!status.equals("END")) {

                    Socket localSocket = serverSocket.accept();
                    DataOutputStream dos = new DataOutputStream(localSocket.getOutputStream());
                    dos.writeUTF(itemInfo);
                    dos.flush();

                    synchronized (lock) {
                        dataOutputStreams.add(dos);
                    }

                    DataInputStream dis = new DataInputStream(localSocket.getInputStream());
                    String name = dis.readUTF();

                    System.out.println("Client Connected:" + name);
                    new Thread(() -> listenToClient(localSocket)).start();
                }

            } catch (IOException e) {
                System.out.println("Client Disconnected!");
            }
        }).start();

        while (!status.equals("END")) {
            status = input.nextLine().toUpperCase();
        }

        String finalBroadcast = "\n[Auction Closed]  WINNER: " + currentHighestName + " - LKR " + currentHighest;
        System.out.println(finalBroadcast);
        broadcastMessage(finalBroadcast);
    }

    public static void listenToClient(Socket localSocket) {

        try {
            DataInputStream dis = new DataInputStream(localSocket.getInputStream());

            while (true) {
                String msg = dis.readUTF();
                int l = Integer.parseInt(msg.substring(0, 1));
                String finalMSG = "";

                try {
                    double amount = Double.parseDouble(msg.substring(l + 2));


                    synchronized (lock) {
                        if (amount > currentHighest) {
                            currentHighest = amount;
                            currentHighestName = msg.substring(1, l + 1);
                            finalMSG = "BID ACCEPTED - " + msg.substring(1, l + 1)
                                    + " LKR " + msg.substring(l + 2) + " (new highest)";
                        } else {
                            finalMSG = "BID REJECTED - " + msg.substring(1, l + 1)
                                    + " LKR " + msg.substring(l + 2) + " (too low)";
                        }
                    }

                    if (finalMSG.contains("ACCEPTED")) {
                        broadcastMessage(finalMSG);
                    } else {
                        DataOutputStream d = new DataOutputStream(localSocket.getOutputStream());
                        d.writeUTF("REJECTED: Your bid is too low");
                        d.flush();
                    }

                    System.out.println(finalMSG);

                } catch (NumberFormatException ne) {
                    DataOutputStream d = new DataOutputStream(localSocket.getOutputStream());
                    d.writeUTF("Invalid Bid!");
                    d.flush();
                }
            }

        } catch (IOException e) {
            System.out.println("Client Disconnected!");
        }
    }

    public static void broadcastMessage(String text) {

        synchronized (lock) {
            for (DataOutputStream dos : dataOutputStreams) {
                try {
                    dos.writeUTF(text);
                    dos.flush();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}